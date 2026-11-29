package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.ActiveStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.DeleteStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ComboOfferDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.ComboOfferMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IComboOfferService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IMenuItemService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter.MenuConverter;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.ComboOfferDTO;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ComboOfferServiceImpl
        extends ServiceImpl<ComboOfferMapper, ComboOfferDO>
        implements IComboOfferService {

    private final IMenuItemService itemService;
    private final MenuConverter converter;

    @Override
    public List<ComboOfferDO> listForOrder(Collection<Long> itemIds) {
        if (itemIds.isEmpty()) {
            return List.of();
        }
        return lambdaQuery()
                .eq(ComboOfferDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .eq(ComboOfferDO::getActive, ActiveStatus.ACTIVE.getValue())
                .in(ComboOfferDO::getFirstItemId, itemIds)
                .in(ComboOfferDO::getSecondItemId, itemIds)
                .orderByAsc(ComboOfferDO::getId)
                .list();
    }

    public List<ComboOfferDO> listComboOffers() {
        return lambdaQuery()
                .eq(ComboOfferDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .eq(ComboOfferDO::getActive, ActiveStatus.ACTIVE.getValue())
                .orderByAsc(ComboOfferDO::getId)
                .list();
    }
    @Override
    public List<ComboOfferDTO> listForMenu() {
        List<ComboOfferDO> offers = listComboOffers();

        Set<Long> itemIds = offers.stream()
                .flatMap(offer -> Stream.of(offer.getFirstItemId(), offer.getSecondItemId()))
                .collect(Collectors.toSet());

        Map<Long, String> itemCodes = itemService.mapEnabledCodesByIds(itemIds);

        return offers.stream()
                // Current policy: hide an offer if either associated item is no longer valid.
                .filter(offer -> itemCodes.containsKey(offer.getFirstItemId())
                        && itemCodes.containsKey(offer.getSecondItemId()))
                .map(offer -> converter.toComboOfferDTO(offer,
                        itemCodes.get(offer.getFirstItemId()), itemCodes.get(offer.getSecondItemId())))
                .toList();
    }
}
