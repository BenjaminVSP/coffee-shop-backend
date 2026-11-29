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
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final IIdempotencyRecordService idempotencyRecordService;
    private final IShopOrderService shopOrderService;
    private final IShopOrderItemService orderItemService;
    private final OrderPricingConverter converter;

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
        throw new BusinessException(ErrorCode.PAYMENT_NOT_IMPLEMENTED);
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
