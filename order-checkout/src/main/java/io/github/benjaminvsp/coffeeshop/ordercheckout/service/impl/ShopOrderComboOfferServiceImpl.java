package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.DeleteStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderComboOfferDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.ShopOrderComboOfferMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IShopOrderComboOfferService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ShopOrderComboOfferServiceImpl extends ServiceImpl<ShopOrderComboOfferMapper, ShopOrderComboOfferDO>
        implements IShopOrderComboOfferService {

    @Override
    public List<ShopOrderComboOfferDO> listByOrderId(Long orderId) {
        return lambdaQuery()
                .eq(ShopOrderComboOfferDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .eq(ShopOrderComboOfferDO::getOrderId, orderId)
                .orderByAsc(ShopOrderComboOfferDO::getId)
                .list();
    }
}
