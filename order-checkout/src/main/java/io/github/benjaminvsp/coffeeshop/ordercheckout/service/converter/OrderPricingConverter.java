package io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter;

import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.MenuItemDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderLineDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface OrderPricingConverter {

    @Mapping(target = "itemId", source = "item.code")
    @Mapping(target = "unitPriceMinor", source = "item.priceMinor")
    OrderLineDTO toOrderLineDTO(MenuItemDO item, Integer quantity, Long lineTotalMinor);
}
