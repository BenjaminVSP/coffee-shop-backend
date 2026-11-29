package io.github.benjaminvsp.coffeeshop.ordercheckout.controller;

import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.CreateOrderRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping(value = "/api/v1/orders/{orderId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public OrderResponse getOrder(@PathVariable("orderId") UUID orderId) {
        return orderService.getOrder(orderId.toString());
    }

    @PostMapping(value = "/api/v1/orders", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @RequestHeader("Idempotency-Key") @NotBlank @Size(min = 8, max = 128) String idempotencyKey,
            @Valid @RequestBody CreateOrderRequest request) {

        return orderService.createOrder(request, idempotencyKey);
    }

    @PostMapping(value = "/api/v1/orders/{orderId}/payments/mock", produces = MediaType.APPLICATION_JSON_VALUE)
    public ExecutePaymentResponse executePayment(
            @PathVariable("orderId") UUID orderId,
            @RequestHeader("Idempotency-Key") @NotBlank @Size(min = 8, max = 128) String idempotencyKey,
            @Valid @RequestBody ExecutePaymentRequest request) {

        return orderService.executePayment(orderId.toString(), request, idempotencyKey);
    }
}
