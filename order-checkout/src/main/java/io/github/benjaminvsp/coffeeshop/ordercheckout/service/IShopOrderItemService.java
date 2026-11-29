package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import com.baomidou.mybatisplus.spring.service.IService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderItemDO;
import java.util.List;

public interface IShopOrderItemService extends IService<ShopOrderItemDO> {

    List<ShopOrderItemDO> listByOrderId(Long orderId);
}
