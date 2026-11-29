package io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model;

import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.CategoryDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.ComboOfferDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.MenuItemDTO;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuResponse {

    private String currency;

    private List<CategoryDTO> categories;

    private List<MenuItemDTO> items;

    private List<ComboOfferDTO> comboOffers;
}
