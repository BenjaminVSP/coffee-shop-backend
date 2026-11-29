package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import io.github.benjaminvsp.coffeeshop.ordercheckout.common.constants.ShopConstants;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.MenuResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter.MenuConverter;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.CategoryDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.ComboOfferDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.MenuItemDTO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final IMenuCategoryService categoryService;
    private final IMenuItemService itemService;
    private final IComboOfferService offerService;
    private final MenuConverter converter;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public MenuResponse getMenu() {
        List<CategoryDTO> categories = categoryService.listForMenu();
        List<MenuItemDTO> items = itemService.listForMenu();
        List<ComboOfferDTO> offers = offerService.listForMenu();
        return converter.toMenuResponse(ShopConstants.CURRENCY, categories, items, offers);
    }
}
