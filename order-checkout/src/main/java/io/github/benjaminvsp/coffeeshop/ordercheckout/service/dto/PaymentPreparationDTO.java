package io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto;

import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.integration.payment.model.PaymentProviderRequest;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PaymentPreparationDTO {

    ExecutePaymentResponse completedResponse;

    PaymentProviderRequest providerRequest;
}
