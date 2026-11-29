package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import com.baomidou.mybatisplus.spring.service.IService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.MenuItemDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.MenuItemDTO;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface IMenuItemService extends IService<MenuItemDO> {

    List<MenuItemDTO> listForMenu();

    Map<String, MenuItemDO> mapForOrder(Collection<String> itemCodes);

    Map<Long, String> mapEnabledCodesByIds(Collection<Long> itemIds);
}
