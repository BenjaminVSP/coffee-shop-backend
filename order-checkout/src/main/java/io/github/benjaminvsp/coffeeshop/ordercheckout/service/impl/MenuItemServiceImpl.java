package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.constants.ShopConstants;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.DeleteStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.ErrorCode;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.exception.BusinessException;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.MenuItemDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.MenuItemMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IMenuCategoryService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IMenuItemService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IMenuItemStockService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter.MenuConverter;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.MenuItemDTO;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MenuItemServiceImpl
        extends ServiceImpl<MenuItemMapper, MenuItemDO>
        implements IMenuItemService {

    private final IMenuCategoryService categoryService;
    private final IMenuItemStockService stockService;
    private final MenuConverter converter;

    public List<MenuItemDO> listMenuItems() {
        return lambdaQuery()
                .eq(MenuItemDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .orderByAsc(MenuItemDO::getId)
                .list();
    }

    @Override
    public List<MenuItemDTO> listForMenu() {
        List<MenuItemDO> items = listMenuItems();

        // Resolve public category codes in one batch instead of querying for each item.
        Map<Long, String> categoryCodes = categoryService.mapCodesByIds(
                items.stream().map(MenuItemDO::getCategoryId).distinct().toList());
        // Current policy: hide items whose category is missing or logically deleted.
        List<MenuItemDO> visibleItems = items.stream()
                .filter(item -> categoryCodes.containsKey(item.getCategoryId()))
                .toList();
        // Fetch stock only for visible items, using one batch query.
        Map<Long, Integer> availableStockByItemId = stockService.mapAvailableStockByItemIds(
                visibleItems.stream().map(MenuItemDO::getId).toList());

        return visibleItems.stream().map(item -> {
            // Current policy: a missing or logically deleted stock row means zero available stock.
            int availableStock = availableStockByItemId.getOrDefault(item.getId(), 0);
            // An item can be purchased only when enabled and in stock; sold-out items remain visible.
            boolean available = Boolean.TRUE.equals(item.getEnabled()) && availableStock > 0;
            // Expose business codes and integer minor-unit prices using the shop currency.
            return converter.toMenuItemDTO(item, categoryCodes.get(item.getCategoryId()),
                    availableStock, available, ShopConstants.CURRENCY);
        }).toList();
    }

    @Override
    public Map<String, MenuItemDO> mapForOrder(Collection<String> itemCodes) {
        if (itemCodes.isEmpty()) {
            return Map.of();
        }
        List<MenuItemDO> items = lambdaQuery()
                .eq(MenuItemDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .eq(MenuItemDO::getEnabled, true)
                .in(MenuItemDO::getCode, itemCodes)
                .list();
        Map<Long, String> categoryCodes = categoryService.mapCodesByIds(
                items.stream().map(MenuItemDO::getCategoryId).distinct().toList());
        Map<String, MenuItemDO> itemsByCode = items.stream()
                .filter(item -> categoryCodes.containsKey(item.getCategoryId()))
                .collect(Collectors.toMap(MenuItemDO::getCode, item -> item));
        // Compare exact codes even when the database collation ignores case or accents.
        if (!itemsByCode.keySet().containsAll(itemCodes)) {
            throw new BusinessException(ErrorCode.INVALID_ITEM);
        }
        if (itemsByCode.values().stream().anyMatch(item -> item.getPriceMinor() == null || item.getPriceMinor() < 0)) {
            throw new IllegalStateException("Invalid catalogue price");
        }
        return itemsByCode;
    }

    @Override
    public Map<Long, String> mapEnabledCodesByIds(Collection<Long> itemIds) {
        if (itemIds.isEmpty()) {
            return Map.of();
        }
        List<MenuItemDO> items = lambdaQuery()
                .eq(MenuItemDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .eq(MenuItemDO::getEnabled, true)
                .in(MenuItemDO::getId, itemIds)
                .list();
        Map<Long, String> categoryCodes = categoryService.mapCodesByIds(items.stream()
                .map(MenuItemDO::getCategoryId).distinct().toList());
        return items.stream()
                .filter(item -> categoryCodes.containsKey(item.getCategoryId()))
                .collect(Collectors.toMap(MenuItemDO::getId, MenuItemDO::getCode));
    }
}
