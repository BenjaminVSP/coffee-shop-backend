package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.constants.ShopConstants;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.DeleteStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderItemReqDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ComboOfferDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.MenuItemDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.ShopOrderMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IComboOfferService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IMenuItemService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IShopOrderService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter.OrderPricingConverter;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderLineDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderPricingDTO;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShopOrderServiceImpl extends ServiceImpl<ShopOrderMapper, ShopOrderDO>
        implements IShopOrderService {

    private final IMenuItemService itemService;
    private final IComboOfferService offerService;
    private final OrderPricingConverter converter;

    @Override
    public ShopOrderDO getByCode(String code) {
        return lambdaQuery()
                .eq(ShopOrderDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .eq(ShopOrderDO::getCode, code)
                .one();
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public OrderPricingDTO calculatePrice(List<OrderItemReqDTO> requestedItems) {

        Map<String, MenuItemDO> itemsByCode = itemService.mapForOrder(requestedItems.stream()
                .map(OrderItemReqDTO::getItemId).distinct().toList());

        List<OrderLineDTO> lines = calculateOrderLines(requestedItems, itemsByCode);

        long subtotalMinor = lines.stream()
                .mapToLong(OrderLineDTO::getLineTotalMinor)
                .reduce(0L, Math::addExact);
        long discountMinor = calculateComboDiscount(requestedItems, itemsByCode);

        return OrderPricingDTO.builder()
                .currency(ShopConstants.CURRENCY)
                .lines(lines)
                .subtotalMinor(subtotalMinor)
                .discountMinor(discountMinor)
                .totalMinor(Math.subtractExact(subtotalMinor, discountMinor))
                .build();
    }

    private List<OrderLineDTO> calculateOrderLines(List<OrderItemReqDTO> requestedItems,
            Map<String, MenuItemDO> itemsByCode) {
        List<OrderLineDTO> lines = new ArrayList<>();
        // Preserve submitted lines and use server-side product names and prices.
        for (OrderItemReqDTO requested : requestedItems) {
            MenuItemDO item = itemsByCode.get(requested.getItemId());
            long lineTotalMinor = Math.multiplyExact(item.getPriceMinor(), requested.getQuantity().longValue());
            lines.add(converter.toOrderLineDTO(item, requested.getQuantity(), lineTotalMinor));
        }
        return lines;
    }

    private long calculateComboDiscount(List<OrderItemReqDTO> requestedItems, Map<String, MenuItemDO> itemsByCode) {
        Map<Long, MenuItemDO> itemsById = itemsByCode.values().stream()
                .collect(Collectors.toMap(MenuItemDO::getId, Function.identity()));
        Map<Long, Long> remainingQuantities = new HashMap<>();
        // Aggregate repeated product lines for bundle eligibility.
        for (OrderItemReqDTO requested : requestedItems) {
            Long itemId = itemsByCode.get(requested.getItemId()).getId();
            remainingQuantities.merge(itemId, requested.getQuantity().longValue(), Math::addExact);
        }

        long discountMinor = 0;
        for (ComboOfferDO offer : offerService.listForOrder(itemsById.keySet())) {
            if (offer.getFirstItemId().equals(offer.getSecondItemId())
                    || offer.getBundlePriceMinor() == null || offer.getBundlePriceMinor() < 0) {
                throw new IllegalStateException("Invalid combo offer configuration");
            }
            MenuItemDO first = itemsById.get(offer.getFirstItemId());
            MenuItemDO second = itemsById.get(offer.getSecondItemId());
            long regularPrice = Math.addExact(first.getPriceMinor(), second.getPriceMinor());
            long savingPerBundle = Math.subtractExact(regularPrice, offer.getBundlePriceMinor());
            if (savingPerBundle <= 0) {
                continue;
            }
            long bundles = Math.min(remainingQuantities.get(first.getId()), remainingQuantities.get(second.getId()));
            discountMinor = Math.addExact(discountMinor, Math.multiplyExact(savingPerBundle, bundles));
            // Consume eligible units so a unit cannot receive a second discount.
            remainingQuantities.compute(first.getId(), (id, quantity) -> quantity - bundles);
            remainingQuantities.compute(second.getId(), (id, quantity) -> quantity - bundles);
        }

        return discountMinor;
    }
}
