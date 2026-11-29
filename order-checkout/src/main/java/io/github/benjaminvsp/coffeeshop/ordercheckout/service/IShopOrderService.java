package io.github.benjaminvsp.coffeeshop.ordercheckout.service;

import com.baomidou.mybatisplus.spring.service.IService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.CreateOrderRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderItemReqDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderPricingDTO;
import java.time.LocalDateTime;
import java.util.List;

public interface IShopOrderService extends IService<ShopOrderDO> {

    ShopOrderDO getByCode(String code);

    ShopOrderDO getByCodeForUpdate(String code);

    void markPaid(Long orderId, LocalDateTime paidAt);

    OrderPricingDTO calculatePrice(List<OrderItemReqDTO> requestedItems);

    OrderResponse createOrder(CreateOrderRequest request, String idempotencyKey, byte[] requestHash);
}
