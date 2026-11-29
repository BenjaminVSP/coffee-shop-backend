package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.ErrorCode;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.exception.BusinessException;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.CreateOrderRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.IdempotencyRecordDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.IdempotencyRecordMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IIdempotencyRecordService;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class IdempotencyRecordServiceImpl extends ServiceImpl<IdempotencyRecordMapper, IdempotencyRecordDO>
        implements IIdempotencyRecordService {

    private static final String CREATE_ORDER = "CREATE_ORDER";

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
        byte[] payload = jsonMapper.writeValueAsBytes(List.of(request.getCustomerName(), items));
        try {
            return MessageDigest.getInstance("SHA-256").digest(payload);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    @Override
    public Optional<OrderResponse> findCreateOrderReplay(String idempotencyKey, byte[] requestHash) {
        IdempotencyRecordDO record = getByOperationAndKey(CREATE_ORDER, idempotencyKey);
        if (record == null) {
            return Optional.empty();
        }
        if (!Arrays.equals(record.getRequestHash(), requestHash)) {
            throw new BusinessException(ErrorCode.IDEMPOTENCY_KEY_REUSED);
        }
        if (!Objects.equals(record.getHttpStatus(), HttpStatus.CREATED.value())) {
            throw new IllegalStateException("Invalid create-order response status");
        }
        // Retain the original response offset instead of converting UTC+8 timestamps to UTC.
        OrderResponse response = jsonMapper.readerFor(OrderResponse.class)
                .without(DateTimeFeature.ADJUST_DATES_TO_CONTEXT_TIME_ZONE)
                .readValue(record.getResponseBody());
        if (response == null) {
            throw new IllegalStateException("Missing create-order response snapshot");
        }
        return Optional.of(response);
    }
}
