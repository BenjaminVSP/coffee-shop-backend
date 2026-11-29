package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.PaymentAttemptDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.PaymentAttemptMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IPaymentAttemptService;
import org.springframework.stereotype.Service;

@Service
public class PaymentAttemptServiceImpl extends ServiceImpl<PaymentAttemptMapper, PaymentAttemptDO>
        implements IPaymentAttemptService {
}
