package io.github.benjaminvsp.coffeeshop.ordercheckout.common.exception;

import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.ErrorCode;
import java.util.Map;
import java.util.Objects;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    private final Map<String, Object> details;

    public BusinessException(ErrorCode errorCode) {
        this(errorCode, null);
    }

    public BusinessException(ErrorCode errorCode, Map<String, Object> details) {
        super(Objects.requireNonNull(errorCode, "errorCode").getMessage());
        this.errorCode = errorCode;
        this.details = details == null ? null : Map.copyOf(details);
    }
}
