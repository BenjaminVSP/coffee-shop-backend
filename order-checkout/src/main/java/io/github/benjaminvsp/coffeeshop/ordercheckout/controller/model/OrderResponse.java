package io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model;

import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.OrderStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderLineDTO;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private String id;

    private String orderNumber;

    private String customerName;

    private OrderStatus status;

    private String currency;

    private List<OrderLineDTO> lines;

    private Long subtotalMinor;

    private Long discountMinor;

    private Long totalMinor;

    private OffsetDateTime createdAt;

    private OffsetDateTime paidAt;
}
