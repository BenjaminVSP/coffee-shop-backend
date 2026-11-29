package io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter;

import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.PaymentAction;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.PaymentOutcome;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.integration.payment.model.PaymentProviderRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.PaymentAttemptDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderDO;
import java.time.LocalDateTime;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PaymentConverter {

    @Mapping(target = "order", source = "order")
    ExecutePaymentResponse toExecutePaymentResponse(PaymentOutcome outcome, OrderResponse order);

    @Mapping(target = "orderId", source = "order.code")
    @Mapping(target = "amountMinor", source = "order.totalMinor")
    PaymentProviderRequest toPaymentProviderRequest(ShopOrderDO order, PaymentAction action, String idempotencyKey);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "code", source = "code")
    @Mapping(target = "orderId", source = "order.id")
    @Mapping(target = "amountMinor", source = "order.totalMinor")
    PaymentAttemptDO toPaymentAttemptDO(ShopOrderDO order, String code, PaymentOutcome outcome,
            LocalDateTime completedAt);
}
