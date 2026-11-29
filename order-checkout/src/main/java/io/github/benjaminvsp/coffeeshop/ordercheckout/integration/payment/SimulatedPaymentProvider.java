package io.github.benjaminvsp.coffeeshop.ordercheckout.integration.payment;

import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.PaymentOutcome;
import io.github.benjaminvsp.coffeeshop.ordercheckout.integration.payment.model.PaymentProviderRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SimulatedPaymentProvider implements PaymentProvider {

    @Override
    @Transactional(propagation = Propagation.NEVER)
    public PaymentOutcome executePayment(PaymentProviderRequest request) {
        // This deterministic simulator performs no charge or external side effect, so failed local writes can retry it.
        // A real adapter must use provider idempotency and reconcile unknown or uncommitted payment results.
        return switch (request.getAction()) {
            case APPROVE -> PaymentOutcome.APPROVED;
            case DECLINE -> PaymentOutcome.DECLINED;
        };
    }
}
