package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import com.baomidou.mybatisplus.spring.service.IService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderItemDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderLineDTO;
import java.util.List;
import java.util.Map;

public interface IShopOrderItemService extends IService<ShopOrderItemDO> {

    List<ShopOrderItemDO> listByOrderId(Long orderId);

    void saveForOrder(Long orderId, List<OrderLineDTO> lines, Map<String, Long> itemIdsByCode);
}
