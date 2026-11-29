package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.CreateOrderRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderResponse;
import org.springframework.stereotype.Service;

/** Coordinates order creation without owning entity queries or a write transaction. */
@Service
public class OrderService {

    public OrderResponse createOrder(CreateOrderRequest request, String idempotencyKey) {
        // TODO: Validate and normalize the request, then calculate its business payload hash.
        // TODO: Replay a matching record before loading current prices; reject a mismatched payload.
        // TODO: Save the order, snapshots and idempotency record in one transaction.
        // TODO: After a competing key insertion rolls back, read the winning record in a new transaction.
        throw new IllegalStateException("Order creation");
    }
}
