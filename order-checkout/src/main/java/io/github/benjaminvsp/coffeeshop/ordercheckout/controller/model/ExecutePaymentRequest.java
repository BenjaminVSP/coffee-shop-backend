package io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model;

import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.PaymentAction;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutePaymentRequest {

    @NotNull
    private PaymentAction outcome;
}
