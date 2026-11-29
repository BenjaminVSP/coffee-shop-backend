package io.github.benjaminvsp.coffeeshop.ordercheckout.common.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private String code;

    private String message;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Map<String, Object> details;
}
