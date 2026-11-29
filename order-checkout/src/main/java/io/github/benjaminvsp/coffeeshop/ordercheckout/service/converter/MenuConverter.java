package io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter;

import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.ActiveStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.MenuResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ComboOfferDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.MenuCategoryDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.MenuItemDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.CategoryDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.ComboOfferDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.MenuItemDTO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MenuConverter {

    @Mapping(target = "id", source = "code")
    CategoryDTO toCategoryDTO(MenuCategoryDO category);

    @Mapping(target = "id", source = "item.code")
    @Mapping(target = "categoryId", source = "categoryCode")
    @Mapping(target = "name", source = "item.name")
    @Mapping(target = "priceMinor", source = "item.priceMinor")
    MenuItemDTO toMenuItemDTO(MenuItemDO item, String categoryCode, Integer availableStock,
                             boolean available, String currency);

    @Mapping(target = "id", source = "offer.code")
    @Mapping(target = "firstItemId", source = "firstItemCode")
    @Mapping(target = "secondItemId", source = "secondItemCode")
    @Mapping(target = "active", source = "offer.active", qualifiedByName = "activeFlag")
    ComboOfferDTO toComboOfferDTO(ComboOfferDO offer, String firstItemCode, String secondItemCode);

    MenuResponse toMenuResponse(String currency, List<CategoryDTO> categories,
                                List<MenuItemDTO> items, List<ComboOfferDTO> comboOffers);

    @Named("activeFlag")
    default boolean toActiveFlag(Integer value) {
        return ActiveStatus.ACTIVE.matches(value);
    }
}
