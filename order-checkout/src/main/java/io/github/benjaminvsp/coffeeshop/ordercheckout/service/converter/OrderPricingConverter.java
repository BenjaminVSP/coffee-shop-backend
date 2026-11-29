package io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter;

import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.CreateOrderRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ComboOfferDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.MenuItemDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderComboOfferDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderItemDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.AppliedComboOfferDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderLineDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderPricingDTO;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface OrderPricingConverter {

    @Mapping(target = "itemId", source = "item.code")
    @Mapping(target = "unitPriceMinor", source = "item.priceMinor")
    OrderLineDTO toOrderLineDTO(MenuItemDO item, Integer quantity, Long lineTotalMinor);

    @Mapping(target = "itemId", source = "itemCode")
    @Mapping(target = "name", source = "itemName")
    OrderLineDTO toOrderLineDTO(ShopOrderItemDO item);

    @Mapping(target = "comboOfferId", source = "offer.id")
    @Mapping(target = "offerCode", source = "offer.code")
    @Mapping(target = "offerName", source = "offer.name")
    AppliedComboOfferDTO toAppliedComboOfferDTO(ComboOfferDO offer, String firstItemCode, String secondItemCode,
            Integer bundleQuantity, Long discountMinor);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "paidAt", ignore = true)
    ShopOrderDO toShopOrderDO(CreateOrderRequest request, OrderPricingDTO pricing, String code, String orderNumber);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "itemId", source = "itemId")
    @Mapping(target = "itemCode", source = "line.itemId")
    @Mapping(target = "itemName", source = "line.name")
    ShopOrderItemDO toShopOrderItemDO(OrderLineDTO line, Long orderId, Long itemId, Integer lineNumber);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ShopOrderComboOfferDO toShopOrderComboOfferDO(AppliedComboOfferDTO offer, Long orderId);

    @Mapping(target = "id", source = "order.code")
    @Mapping(target = "createdAt", source = "order.createdAt", qualifiedByName = "shopOffsetDateTime")
    @Mapping(target = "paidAt", source = "order.paidAt", qualifiedByName = "shopOffsetDateTime")
    OrderResponse toOrderResponse(ShopOrderDO order, List<OrderLineDTO> lines);

    @Named("shopOffsetDateTime")
    default OffsetDateTime toShopOffsetDateTime(LocalDateTime value) {
        return value == null ? null : value.atOffset(ZoneOffset.ofHours(8));
    }
}
