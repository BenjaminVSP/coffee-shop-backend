package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.CreateOrderRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderResponse;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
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

        return createOrReplay(request, idempotencyKey, requestHash);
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
