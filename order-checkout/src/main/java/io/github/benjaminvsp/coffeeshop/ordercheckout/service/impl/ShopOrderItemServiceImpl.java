package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.DeleteStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderItemDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.ShopOrderItemMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IShopOrderItemService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ShopOrderItemServiceImpl extends ServiceImpl<ShopOrderItemMapper, ShopOrderItemDO>
        implements IShopOrderItemService {

    @Override
    public List<ShopOrderItemDO> listByOrderId(Long orderId) {
        return lambdaQuery()
                .eq(ShopOrderItemDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .eq(ShopOrderItemDO::getOrderId, orderId)
                .orderByAsc(ShopOrderItemDO::getLineNumber)
                .list();
    }
}
