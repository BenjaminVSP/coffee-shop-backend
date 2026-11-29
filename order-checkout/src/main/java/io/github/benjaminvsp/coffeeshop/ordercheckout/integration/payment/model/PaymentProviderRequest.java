package io.github.benjaminvsp.coffeeshop.ordercheckout.integration.payment.model;

import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.PaymentAction;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PaymentProviderRequest {

    String orderId;

    Long amountMinor;

    String currency;

    String idempotencyKey;

    PaymentAction action;
}
