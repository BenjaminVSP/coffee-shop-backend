package io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model;

import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.PaymentOutcome;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutePaymentResponse {

    private PaymentOutcome outcome;

    private OrderResponse order;
}
