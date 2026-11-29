package io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemReqDTO {

    @NotBlank
    private String itemId;

    @NotNull
    @Min(1)
    @Max(20)
    private Integer quantity;
}
