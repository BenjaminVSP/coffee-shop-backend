package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.ErrorCode;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.exception.BusinessException;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.CreateOrderRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.ExecutePaymentResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.IdempotencyRecordDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.IdempotencyRecordMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IIdempotencyRecordService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class IdempotencyRecordServiceImpl extends ServiceImpl<IdempotencyRecordMapper, IdempotencyRecordDO>
        implements IIdempotencyRecordService {

    private static final String CREATE_ORDER = "CREATE_ORDER";
    private static final String EXECUTE_PAYMENT = "EXECUTE_PAYMENT";

    private static final int MAX_RESPONSE_BYTES = 65_535;

    private final JsonMapper jsonMapper;

    @Override
    public IdempotencyRecordDO getByOperationAndKey(String operation, String idempotencyKey) {
        // Retained records still reserve their keys, regardless of the deletion flag.
        return lambdaQuery()
                .eq(IdempotencyRecordDO::getOperation, operation)
                .eq(IdempotencyRecordDO::getIdempotencyKey, idempotencyKey)
                .one();
    }

    @Override
    public byte[] calculateRequestHash(CreateOrderRequest request) {
        // Hash parsed business fields only; preserve names and submitted item order without normalization.
        List<List<Object>> items = request.getItems().stream()
                .map(item -> List.<Object>of(item.getItemId(), item.getQuantity()))
                .toList();
        return hashPayload(List.of(request.getCustomerName(), items));
    }

    @Override
    @Transactional(readOnly = true, propagation = Propagation.REQUIRES_NEW)
    public Optional<OrderResponse> findCreateOrderReplay(String idempotencyKey, byte[] requestHash) {
        return findReplay(CREATE_ORDER, idempotencyKey, requestHash, HttpStatus.CREATED, OrderResponse.class);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void saveCreateOrderResult(String idempotencyKey, byte[] requestHash, Long orderId, OrderResponse response) {
        saveResult(CREATE_ORDER, idempotencyKey, requestHash, orderId, HttpStatus.CREATED, response);
    }

    @Override
    public byte[] calculatePaymentRequestHash(String orderId, ExecutePaymentRequest request) {
        return hashPayload(List.of(orderId, request.getOutcome().name()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ExecutePaymentResponse> findExecutePaymentReplay(String idempotencyKey, byte[] requestHash) {
        // Joins the payment transaction when rechecking after the order locking read.
        return findReplay(EXECUTE_PAYMENT, idempotencyKey, requestHash, HttpStatus.OK, ExecutePaymentResponse.class);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void saveExecutePaymentResult(String idempotencyKey, byte[] requestHash, Long orderId,
            ExecutePaymentResponse response) {
        saveResult(EXECUTE_PAYMENT, idempotencyKey, requestHash, orderId, HttpStatus.OK, response);
    }

    private byte[] hashPayload(Object payload) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(jsonMapper.writeValueAsBytes(payload));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private <T> Optional<T> findReplay(String operation, String idempotencyKey, byte[] requestHash,
            HttpStatus status, Class<T> responseType) {
        IdempotencyRecordDO record = getByOperationAndKey(operation, idempotencyKey);
        if (record == null) {
            return Optional.empty();
        }
        if (!Arrays.equals(record.getRequestHash(), requestHash)) {
            throw new BusinessException(ErrorCode.IDEMPOTENCY_KEY_REUSED);
        }
        if (!Objects.equals(record.getHttpStatus(), status.value())) {
            throw new IllegalStateException("Invalid replay response status");
        }
        // Retain the original response offset instead of converting UTC+8 timestamps to UTC.
        T response = jsonMapper.readerFor(responseType)
                .without(DateTimeFeature.ADJUST_DATES_TO_CONTEXT_TIME_ZONE)
                .readValue(record.getResponseBody());
        if (response == null) {
            throw new IllegalStateException("Missing response snapshot");
        }
        return Optional.of(response);
    }

    private void saveResult(String operation, String idempotencyKey, byte[] requestHash, Long orderId,
            HttpStatus status, Object response) {
        String responseBody = jsonMapper.writeValueAsString(response);
        if (responseBody.getBytes(StandardCharsets.UTF_8).length > MAX_RESPONSE_BYTES) {
            Map<String, Object> details = CREATE_ORDER.equals(operation)
                    ? Map.of("fields", Map.of("items", List.of("Order is too large.")))
                    : Map.of("fields", Map.of("order", List.of("Payment response is too large.")));
            throw new BusinessException(ErrorCode.INVALID_REQUEST, details);
        }
        IdempotencyRecordDO record = new IdempotencyRecordDO();
        record.setOperation(operation);
        record.setIdempotencyKey(idempotencyKey);
        record.setRequestHash(requestHash);
        record.setOrderId(orderId);
        record.setHttpStatus(status.value());
        record.setResponseBody(responseBody);
        if (!save(record)) {
            throw new IllegalStateException("Replay record could not be saved");
        }
    }
}
