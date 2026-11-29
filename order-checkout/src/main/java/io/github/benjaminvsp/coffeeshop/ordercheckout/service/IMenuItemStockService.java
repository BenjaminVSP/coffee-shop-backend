package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import com.baomidou.mybatisplus.spring.service.IService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.MenuItemStockDO;
import java.util.Collection;
import java.util.Map;

public interface IMenuItemStockService extends IService<MenuItemStockDO> {

    Map<Long, Integer> mapAvailableStockByItemIds(Collection<Long> itemIds);

    void deductForOrder(Map<Long, Long> quantitiesByItemId);
}
