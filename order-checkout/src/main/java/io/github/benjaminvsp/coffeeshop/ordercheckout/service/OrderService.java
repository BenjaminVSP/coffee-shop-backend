package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.CreateOrderRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderPricingDTO;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Coordinates order creation without owning entity queries or a write transaction. */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final IIdempotencyRecordService idempotencyRecordService;
    private final IShopOrderService shopOrderService;

    public OrderResponse createOrder(CreateOrderRequest request, String idempotencyKey) {
        // Basic request and header validation is performed by the controller before entering this method.
        byte[] requestHash = idempotencyRecordService.calculateRequestHash(request);
        Optional<OrderResponse> replay = idempotencyRecordService.findCreateOrderReplay(idempotencyKey, requestHash);
        if (replay.isPresent()) {
            return replay.get();
        }

        // calculate order amount.
        OrderPricingDTO pricing = shopOrderService.calculatePrice(request.getItems());

        // TODO: Atomically persist the order, price snapshots and replay record using requestHash and pricing.
        // TODO: After a competing key insertion rolls back, read the winning record in a new transaction.
        throw new IllegalStateException("Order persistence is not implemented yet");
    }
}
