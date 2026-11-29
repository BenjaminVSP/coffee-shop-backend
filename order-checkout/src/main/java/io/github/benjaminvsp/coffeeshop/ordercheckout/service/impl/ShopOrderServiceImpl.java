package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.DeleteStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.ShopOrderMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IShopOrderService;
import org.springframework.stereotype.Service;

@Service
public class ShopOrderServiceImpl extends ServiceImpl<ShopOrderMapper, ShopOrderDO>
        implements IShopOrderService {

    @Override
    public ShopOrderDO getByCode(String code) {
        return lambdaQuery()
                .eq(ShopOrderDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .eq(ShopOrderDO::getCode, code)
                .one();
    }
}
