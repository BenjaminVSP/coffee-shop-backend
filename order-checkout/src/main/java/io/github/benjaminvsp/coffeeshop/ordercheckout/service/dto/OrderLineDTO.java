package io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderLineDTO {

    private String itemId;

    private String name;

    private Long unitPriceMinor;

    private Integer quantity;

    // Line amount before order-level combo discounts.
    private Long lineTotalMinor;
}
