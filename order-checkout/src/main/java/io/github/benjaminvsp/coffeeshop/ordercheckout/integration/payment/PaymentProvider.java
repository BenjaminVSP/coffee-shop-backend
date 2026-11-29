package io.github.benjaminvsp.coffeeshop.ordercheckout.integration.payment;

import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.PaymentOutcome;
import io.github.benjaminvsp.coffeeshop.ordercheckout.integration.payment.model.PaymentProviderRequest;

public interface PaymentProvider {

    PaymentOutcome executePayment(PaymentProviderRequest request);
}
