package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.ErrorCode;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.exception.BusinessException;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.CreateOrderRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter.OrderPricingConverter;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderLineDTO;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.redisson.client.RedisException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final IIdempotencyRecordService idempotencyRecordService;
    private final IShopOrderService shopOrderService;
    private final IPaymentAttemptService paymentAttemptService;
    private final IShopOrderItemService orderItemService;
    private final OrderPricingConverter converter;
    private final RedissonClient redissonClient;

    public OrderResponse getOrder(String orderId) {
        ShopOrderDO order = shopOrderService.getByCode(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
        }

        List<OrderLineDTO> lines = orderItemService.listByOrderId(order.getId()).stream()
                .map(converter::toOrderLineDTO)
                .toList();
        return converter.toOrderResponse(order, lines);
    }

    public OrderResponse createOrder(CreateOrderRequest request, String idempotencyKey) {
        // Basic request and header validation is performed by the controller before entering this method.
        byte[] requestHash = idempotencyRecordService.calculateRequestHash(request);

        Optional<OrderResponse> replay = idempotencyRecordService.findCreateOrderReplay(idempotencyKey, requestHash);

        if (replay.isPresent()) {
            return replay.get();
        }

        return createOrReplay(request, idempotencyKey, requestHash);
    }

    public ExecutePaymentResponse executePayment(String orderId, ExecutePaymentRequest request, String idempotencyKey) {
        byte[] requestHash = idempotencyRecordService.calculatePaymentRequestHash(orderId, request);
        Optional<ExecutePaymentResponse> replay =
                idempotencyRecordService.findExecutePaymentReplay(idempotencyKey, requestHash);
        if (replay.isPresent()) {
            return replay.get();
        }

        RLock lock = redissonClient.getLock("coffee-shop:order-checkout:payment:" + orderId);
        try {
            // Omitting leaseTime enables watchdog renewal throughout the payment flow.
            if (!lock.tryLock(2, TimeUnit.SECONDS)) {
                throw new BusinessException(ErrorCode.PAYMENT_IN_PROGRESS);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ErrorCode.PAYMENT_SERVICE_UNAVAILABLE);
        } catch (RedisException exception) {
            throw new BusinessException(ErrorCode.PAYMENT_SERVICE_UNAVAILABLE);
        }

        try {
            replay = idempotencyRecordService.findExecutePaymentReplay(idempotencyKey, requestHash);
            if (replay.isPresent()) {
                return replay.get();
            }
            try {
                return paymentAttemptService.executePayment(orderId, request, idempotencyKey, requestHash);
            } catch (DuplicateKeyException exception) {
                // Different orders can race for the same key. The losing transaction has rolled back.
                return idempotencyRecordService.findExecutePaymentReplay(idempotencyKey, requestHash)
                        .orElseThrow(() -> exception);
            }
        } finally {
            // All payment database transactions complete before the Redis lock is released.
            try {
                lock.unlock();
            } catch (IllegalMonitorStateException | RedisException exception) {
                // Do not replace a committed result or the original business error with a cleanup failure.
                log.warn("Payment lock release failed; exceptionType={}", exception.getClass().getName());
            }
        }
    }

    private OrderResponse createOrReplay(CreateOrderRequest request, String idempotencyKey, byte[] requestHash) {
        try {
            return shopOrderService.createOrder(request, idempotencyKey, requestHash);
        } catch (DuplicateKeyException exception) {
            // The write transaction has already rolled back. Read the winner using a fresh transaction.
            // Unrelated unique-key failures remain errors if no matching replay record exists.
            return idempotencyRecordService.findCreateOrderReplay(idempotencyKey, requestHash)
                    .orElseThrow(() -> exception);
        }
    }
}
