package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.ErrorCode;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.OrderStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.PaymentAction;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.PaymentOutcome;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.exception.BusinessException;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.integration.payment.PaymentProvider;
import io.github.benjaminvsp.coffeeshop.ordercheckout.integration.payment.model.PaymentProviderRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.PaymentAttemptDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderItemDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.PaymentAttemptMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IIdempotencyRecordService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IMenuItemStockService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IPaymentAttemptService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IShopOrderItemService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IShopOrderService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter.OrderPricingConverter;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter.PaymentConverter;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderLineDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.PaymentPreparationDTO;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class PaymentAttemptServiceImpl extends ServiceImpl<PaymentAttemptMapper, PaymentAttemptDO>
        implements IPaymentAttemptService {

    private final PaymentConverter converter;
    private final OrderPricingConverter orderConverter;
    private final IShopOrderService shopOrderService;
    private final IShopOrderItemService orderItemService;
    private final IMenuItemStockService stockService;
    private final IIdempotencyRecordService idempotencyRecordService;
    private final PaymentProvider paymentProvider;
    private final PlatformTransactionManager transactionManager;

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public ExecutePaymentResponse executePayment(String orderId,
            ExecutePaymentRequest request, String idempotencyKey, byte[] requestHash) {
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transaction.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);

        PaymentPreparationDTO preparation = Objects.requireNonNull(transaction.execute(status ->
                preparePayment(orderId, request, idempotencyKey, requestHash)));
        if (preparation.getCompletedResponse() != null) {
            return preparation.getCompletedResponse();
        }

        // No database transaction or row lock is held while the provider is executing.
        PaymentProviderRequest providerRequest = preparation.getProviderRequest();
        PaymentOutcome outcome = paymentProvider.executePayment(providerRequest);
        if (outcome == null) {
            throw new BusinessException(ErrorCode.PAYMENT_SERVICE_UNAVAILABLE);
        }

        return Objects.requireNonNull(transaction.execute(status ->
                completePayment(providerRequest, outcome, idempotencyKey, requestHash)));
    }

    private PaymentPreparationDTO preparePayment(String orderId, ExecutePaymentRequest request,
            String idempotencyKey, byte[] requestHash) {
        ShopOrderDO order = lockOrder(orderId);
        Optional<ExecutePaymentResponse> replay =
                idempotencyRecordService.findExecutePaymentReplay(idempotencyKey, requestHash);
        if (replay.isPresent()) {
            return PaymentPreparationDTO.builder().completedResponse(replay.get()).build();
        }

        if (validateOrderState(order, request.getOutcome())) {
            ExecutePaymentResponse response = saveResponse(order, readOrderItems(order.getId()), PaymentOutcome.APPROVED,
                    idempotencyKey, requestHash);
            return PaymentPreparationDTO.builder().completedResponse(response).build();
        }

        return PaymentPreparationDTO.builder()
                .providerRequest(converter.toPaymentProviderRequest(order, request.getOutcome(), idempotencyKey))
                .build();
    }

    private ExecutePaymentResponse completePayment(PaymentProviderRequest providerRequest, PaymentOutcome providerOutcome,
            String idempotencyKey, byte[] requestHash) {
        // Use a new transaction and current order state after the provider call, including after a Redis lease loss.
        ShopOrderDO order = lockOrder(providerRequest.getOrderId());
        Optional<ExecutePaymentResponse> replay =
                idempotencyRecordService.findExecutePaymentReplay(idempotencyKey, requestHash);
        if (replay.isPresent()) {
            return replay.get();
        }

        boolean paid = validateOrderState(order, providerRequest.getAction());
        if (!Objects.equals(order.getTotalMinor(), providerRequest.getAmountMinor())
                || !Objects.equals(order.getCurrency(), providerRequest.getCurrency())) {
            throw new BusinessException(ErrorCode.PAYMENT_DETAILS_CHANGED);
        }

        List<ShopOrderItemDO> items = readOrderItems(order.getId());
        PaymentOutcome outcome = paid ? PaymentOutcome.APPROVED : providerOutcome;
        if (!paid) {
            LocalDateTime completedAt;
            if (outcome == PaymentOutcome.APPROVED) {
                completedAt = approvePayment(order, items);
            } else {
                completedAt = LocalDateTime.now(ZoneOffset.ofHours(8)).truncatedTo(ChronoUnit.MICROS);
            }
            saveForOrder(order, outcome, completedAt);
        }

        return saveResponse(order, items, outcome, idempotencyKey, requestHash);
    }

    private ShopOrderDO lockOrder(String orderId) {
        ShopOrderDO order = shopOrderService.getByCodeForUpdate(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        return order;
    }

    private boolean validateOrderState(ShopOrderDO order, PaymentAction action) {
        boolean paid = OrderStatus.PAID.name().equals(order.getStatus());
        if (!paid && !OrderStatus.PENDING_PAYMENT.name().equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_STATE);
        }
        if (paid && action == PaymentAction.DECLINE) {
            throw new BusinessException(ErrorCode.ORDER_ALREADY_PAID);
        }
        return paid;
    }

    private List<ShopOrderItemDO> readOrderItems(Long orderId) {
        List<ShopOrderItemDO> items = orderItemService.listByOrderId(orderId);
        if (items.isEmpty()) {
            throw new IllegalStateException("Order item snapshots are missing");
        }
        return items;
    }

    private ExecutePaymentResponse saveResponse(ShopOrderDO order, List<ShopOrderItemDO> items, PaymentOutcome outcome,
            String idempotencyKey, byte[] requestHash) {
        List<OrderLineDTO> lines = items.stream().map(orderConverter::toOrderLineDTO).toList();
        ExecutePaymentResponse response = converter.toExecutePaymentResponse(outcome,
                orderConverter.toOrderResponse(order, lines));
        idempotencyRecordService.saveExecutePaymentResult(idempotencyKey, requestHash, order.getId(), response);
        return response;
    }

    private LocalDateTime approvePayment(ShopOrderDO order, List<ShopOrderItemDO> items) {
        Map<Long, Long> quantitiesByItemId = new HashMap<>();
        for (ShopOrderItemDO item : items) {
            if (item.getItemId() == null || item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new IllegalStateException("Invalid order item snapshot");
            }
            quantitiesByItemId.merge(item.getItemId(), item.getQuantity().longValue(), Math::addExact);
        }
        stockService.deductForOrder(quantitiesByItemId);

        LocalDateTime paidAt = LocalDateTime.now(ZoneOffset.ofHours(8)).truncatedTo(ChronoUnit.MICROS);
        shopOrderService.markPaid(order.getId(), paidAt);
        order.setStatus(OrderStatus.PAID.name());
        order.setPaidAt(paidAt);
        return paidAt;
    }

    private void saveForOrder(ShopOrderDO order, PaymentOutcome outcome, LocalDateTime completedAt) {
        PaymentAttemptDO attempt = converter.toPaymentAttemptDO(order, UUID.randomUUID().toString(), outcome, completedAt);
        if (!save(attempt)) {
            throw new IllegalStateException("Payment attempt could not be saved");
        }
    }
}
