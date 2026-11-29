package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import com.baomidou.mybatisplus.spring.service.IService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.PaymentAttemptDO;

public interface IPaymentAttemptService extends IService<PaymentAttemptDO> {

    ExecutePaymentResponse executePayment(String orderId, ExecutePaymentRequest request, String idempotencyKey,
            byte[] requestHash);
}
