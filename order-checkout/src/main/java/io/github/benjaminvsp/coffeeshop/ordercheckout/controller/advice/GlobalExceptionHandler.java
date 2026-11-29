package io.github.benjaminvsp.coffeeshop.ordercheckout.controller.advice;

import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.ErrorCode;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.exception.BusinessException;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.model.ErrorResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Object> handleBusinessException(BusinessException exception, WebRequest request) {
        ErrorCode error = exception.getErrorCode();
        return handleExceptionInternal(exception, toResponse(error, exception.getDetails()),
                new HttpHeaders(), error.getHttpStatus(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpectedException(Exception exception, WebRequest request) {
        return handleExceptionInternal(exception, null, new HttpHeaders(),
                HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, List<String>> fields = new TreeMap<>();
        collectErrors(exception.getBindingResult(), fields);
        return handleExceptionInternal(exception, validationResponse(fields), headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        // Invalid return values are server errors, not invalid client input.
        if (exception.isForReturnValue()) {
            return handleExceptionInternal(exception, null, headers, status, request);
        }

        Map<String, List<String>> fields = new TreeMap<>();
        for (var result : exception.getParameterValidationResults()) {
            if (result instanceof ParameterErrors errors) {
                collectErrors(errors, fields);
            } else {
                String field = parameterName(result.getMethodParameter());
                result.getResolvableErrors().forEach(error -> addError(fields, field, error.getDefaultMessage()));
            }
        }
        exception.getCrossParameterValidationResults()
                .forEach(error -> addError(fields, "request", error.getDefaultMessage()));
        return handleExceptionInternal(exception, validationResponse(fields), headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception exception, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            // Do not log request values or exception messages that might contain credentials.
            log.error("Request processing failed; exceptionType={}", exception.getClass().getName());
        }

        ErrorResponse response = body instanceof ErrorResponse error
                ? error : toResponse(errorForStatus(status), null);
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.putAll(headers);
        responseHeaders.setContentType(MediaType.APPLICATION_JSON);
        // Keep framework status codes and headers such as Allow for method mismatches.
        return super.handleExceptionInternal(exception, response, responseHeaders, status, request);
    }

    private ErrorCode errorForStatus(HttpStatusCode status) {
        if (status.is5xxServerError()) {
            return ErrorCode.INTERNAL_ERROR;
        }
        return switch (status.value()) {
            case 404 -> ErrorCode.RESOURCE_NOT_FOUND;
            case 405 -> ErrorCode.METHOD_NOT_ALLOWED;
            case 406 -> ErrorCode.NOT_ACCEPTABLE;
            case 415 -> ErrorCode.UNSUPPORTED_MEDIA_TYPE;
            default -> ErrorCode.INVALID_REQUEST;
        };
    }

    private ErrorResponse validationResponse(Map<String, List<String>> fields) {
        Map<String, Object> details = fields.isEmpty() ? null : Map.of("fields", fields);
        return toResponse(ErrorCode.INVALID_REQUEST, details);
    }

    private ErrorResponse toResponse(ErrorCode error, Map<String, Object> details) {
        return ErrorResponse.builder()
                .code(error.getCode())
                .message(error.getMessage())
                .details(details)
                .build();
    }

    private void collectErrors(Errors errors, Map<String, List<String>> fields) {
        errors.getFieldErrors().forEach(error -> addError(fields, error.getField(), error.getDefaultMessage()));
        errors.getGlobalErrors().forEach(error -> addError(fields, "request", error.getDefaultMessage()));
    }

    private void addError(Map<String, List<String>> fields, String field, String message) {
        // Expose field names and validation messages, never the rejected values.
        List<String> messages = fields.computeIfAbsent(field, ignored -> new ArrayList<>());
        String safeMessage = message == null ? "Invalid value." : message;
        if (!messages.contains(safeMessage)) {
            messages.add(safeMessage);
        }
    }

    private String parameterName(MethodParameter parameter) {
        RequestHeader header = parameter.getParameterAnnotation(RequestHeader.class);
        if (header != null) {
            if (!header.name().isEmpty()) {
                return header.name();
            }
            if (!header.value().isEmpty()) {
                return header.value();
            }
        }
        String name = parameter.getParameterName();
        return name == null ? "argument" + parameter.getParameterIndex() : name;
    }
}
