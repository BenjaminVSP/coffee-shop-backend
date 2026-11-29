package io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    INVALID_REQUEST("INVALID_REQUEST", "Request parameters are invalid.", HttpStatus.BAD_REQUEST),
    INVALID_ITEM("INVALID_ITEM", "Requested item is not available.", HttpStatus.UNPROCESSABLE_CONTENT),
    IDEMPOTENCY_KEY_REUSED("IDEMPOTENCY_KEY_REUSED",
            "Key has already been used with a different request body.", HttpStatus.CONFLICT),
    INSUFFICIENT_STOCK("INSUFFICIENT_STOCK", "Requested quantity is not available.", HttpStatus.CONFLICT),
    PAYMENT_IN_PROGRESS("PAYMENT_IN_PROGRESS", "Payment is already being processed. Please retry.",
            HttpStatus.CONFLICT),
    ORDER_ALREADY_PAID("ORDER_ALREADY_PAID", "A paid order cannot receive a declined payment.", HttpStatus.CONFLICT),
    INVALID_ORDER_STATE("INVALID_ORDER_STATE", "Order state does not support payment.", HttpStatus.CONFLICT),
    PAYMENT_DETAILS_CHANGED("PAYMENT_DETAILS_CHANGED", "Order payment details have changed. Please retry.",
            HttpStatus.CONFLICT),
    PAYMENT_SERVICE_UNAVAILABLE("PAYMENT_SERVICE_UNAVAILABLE", "Payment service is temporarily unavailable.",
            HttpStatus.SERVICE_UNAVAILABLE),
    RESOURCE_NOT_FOUND("RESOURCE_NOT_FOUND", "Requested resource was not found.", HttpStatus.NOT_FOUND),
    METHOD_NOT_ALLOWED("METHOD_NOT_ALLOWED", "Request method is not supported.", HttpStatus.METHOD_NOT_ALLOWED),
    NOT_ACCEPTABLE("NOT_ACCEPTABLE", "Requested response media type is not supported.", HttpStatus.NOT_ACCEPTABLE),
    UNSUPPORTED_MEDIA_TYPE("UNSUPPORTED_MEDIA_TYPE", "Request media type is not supported.",
            HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    INTERNAL_ERROR("INTERNAL_ERROR", "An unexpected server error occurred.", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;

    private final String message;

    private final HttpStatus httpStatus;
}
