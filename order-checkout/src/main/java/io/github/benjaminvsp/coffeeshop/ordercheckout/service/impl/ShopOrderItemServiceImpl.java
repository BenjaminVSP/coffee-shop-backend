package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.DeleteStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderItemDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.ShopOrderItemMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IShopOrderItemService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter.OrderPricingConverter;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderLineDTO;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShopOrderItemServiceImpl extends ServiceImpl<ShopOrderItemMapper, ShopOrderItemDO>
        implements IShopOrderItemService {

    private final OrderPricingConverter converter;

    @Override
    public List<ShopOrderItemDO> listByOrderId(Long orderId) {
        return lambdaQuery()
                .eq(ShopOrderItemDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .eq(ShopOrderItemDO::getOrderId, orderId)
                .orderByAsc(ShopOrderItemDO::getLineNumber)
                .list();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void saveForOrder(Long orderId, List<OrderLineDTO> lines, Map<String, Long> itemIdsByCode) {
        List<ShopOrderItemDO> items = new ArrayList<>();
        for (int index = 0; index < lines.size(); index++) {
            OrderLineDTO line = lines.get(index);
            items.add(converter.toShopOrderItemDO(line, orderId, itemIdsByCode.get(line.getItemId()), index + 1));
        }
        if (!saveBatch(items)) {
            throw new IllegalStateException("Order items could not be saved");
        }
    }
}
