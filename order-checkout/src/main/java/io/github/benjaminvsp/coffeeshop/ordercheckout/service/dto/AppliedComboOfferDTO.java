package io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Snapshot of a combo actually applied to an order. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppliedComboOfferDTO {

    private Long comboOfferId;

    private String offerCode;

    private String offerName;

    private String firstItemCode;

    private String secondItemCode;

    private Long bundlePriceMinor;

    private Integer bundleQuantity;

    private Long discountMinor;
}
