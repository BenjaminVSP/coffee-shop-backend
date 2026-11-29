package io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComboOfferDTO {

    private String id;

    private String name;

    private String firstItemId;

    private String secondItemId;

    private Long bundlePriceMinor;

    private Boolean active;
}
