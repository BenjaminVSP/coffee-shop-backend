package io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPricingDTO {

    private String currency;

    private List<OrderLineDTO> lines;

    private Map<String, Long> itemIdsByCode;

    private List<AppliedComboOfferDTO> appliedOffers;

    private Long subtotalMinor;

    private Long discountMinor;

    private Long totalMinor;
}
