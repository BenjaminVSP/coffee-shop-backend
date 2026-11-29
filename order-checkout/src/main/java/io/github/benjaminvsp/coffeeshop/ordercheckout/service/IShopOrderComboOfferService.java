package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import com.baomidou.mybatisplus.spring.service.IService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderComboOfferDO;
import java.util.List;

public interface IShopOrderComboOfferService extends IService<ShopOrderComboOfferDO> {

    List<ShopOrderComboOfferDO> listByOrderId(Long orderId);
}
