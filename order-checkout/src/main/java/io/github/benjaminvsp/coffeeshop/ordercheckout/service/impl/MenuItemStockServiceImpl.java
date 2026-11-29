package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.DeleteStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.ErrorCode;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.exception.BusinessException;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.MenuItemStockDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.MenuItemStockMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IMenuItemStockService;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MenuItemStockServiceImpl
        extends ServiceImpl<MenuItemStockMapper, MenuItemStockDO>
        implements IMenuItemStockService {

    @Override
    public Map<Long, Integer> mapAvailableStockByItemIds(Collection<Long> itemIds) {
        if (itemIds.isEmpty()) {
            return Map.of();
        }
        List<MenuItemStockDO> stocks = lambdaQuery()
                .eq(MenuItemStockDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .in(MenuItemStockDO::getItemId, itemIds)
                .list();
        for (MenuItemStockDO stock : stocks) {
            if (stock.getAvailableStock() < 0) {
                throw new IllegalStateException("Menu stock must not be negative.");
            }
        }
        return stocks.stream().collect(Collectors.toMap(
                MenuItemStockDO::getItemId, MenuItemStockDO::getAvailableStock));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void deductForOrder(Map<Long, Long> quantitiesByItemId) {
        // Acquire inventory row locks in a consistent order across all orders.
        for (var entry : new TreeMap<>(quantitiesByItemId).entrySet()) {
            Long itemId = entry.getKey();
            Long quantity = entry.getValue();
            if (itemId == null || quantity == null || quantity <= 0) {
                throw new IllegalStateException("Invalid order stock quantity");
            }
            boolean deducted = lambdaUpdate()
                    .eq(MenuItemStockDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                    .eq(MenuItemStockDO::getItemId, itemId)
                    .ge(MenuItemStockDO::getAvailableStock, quantity)
                    .setDecrBy(MenuItemStockDO::getAvailableStock, quantity)
                    .update();
            if (!deducted) {
                throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK);
            }
        }
    }
}
