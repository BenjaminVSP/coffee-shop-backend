package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import com.baomidou.mybatisplus.spring.service.IService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.CreateOrderRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.IdempotencyRecordDO;
import java.util.Optional;

public interface IIdempotencyRecordService extends IService<IdempotencyRecordDO> {

    IdempotencyRecordDO getByOperationAndKey(String operation, String idempotencyKey);

    byte[] calculateRequestHash(CreateOrderRequest request);

    Optional<OrderResponse> findCreateOrderReplay(String idempotencyKey, byte[] requestHash);

    void saveCreateOrderResult(String idempotencyKey, byte[] requestHash, Long orderId, OrderResponse response);

    byte[] calculatePaymentRequestHash(String orderId, ExecutePaymentRequest request);

    Optional<ExecutePaymentResponse> findExecutePaymentReplay(String idempotencyKey, byte[] requestHash);

    void saveExecutePaymentResult(String idempotencyKey, byte[] requestHash, Long orderId, ExecutePaymentResponse response);
}
