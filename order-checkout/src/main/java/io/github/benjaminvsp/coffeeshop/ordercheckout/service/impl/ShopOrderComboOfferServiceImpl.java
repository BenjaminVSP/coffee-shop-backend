package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.DeleteStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderComboOfferDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.ShopOrderComboOfferMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IShopOrderComboOfferService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter.OrderPricingConverter;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.AppliedComboOfferDTO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShopOrderComboOfferServiceImpl extends ServiceImpl<ShopOrderComboOfferMapper, ShopOrderComboOfferDO>
        implements IShopOrderComboOfferService {

    private final OrderPricingConverter converter;

    @Override
    public List<ShopOrderComboOfferDO> listByOrderId(Long orderId) {
        return lambdaQuery()
                .eq(ShopOrderComboOfferDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .eq(ShopOrderComboOfferDO::getOrderId, orderId)
                .orderByAsc(ShopOrderComboOfferDO::getId)
                .list();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void saveForOrder(Long orderId, List<AppliedComboOfferDTO> offers) {
        if (offers.isEmpty()) {
            return;
        }
        List<ShopOrderComboOfferDO> snapshots = offers.stream()
                .map(offer -> converter.toShopOrderComboOfferDO(offer, orderId))
                .toList();
        if (!saveBatch(snapshots)) {
            throw new IllegalStateException("Applied order offers could not be saved");
        }
    }
}
