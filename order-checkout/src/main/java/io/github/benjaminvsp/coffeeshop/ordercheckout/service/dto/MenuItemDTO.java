package io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemDTO {

    private String id;

    private String categoryId;

    private String name;

    private Long priceMinor;

    private String currency;

    private Integer availableStock;

    private Boolean available;
}
