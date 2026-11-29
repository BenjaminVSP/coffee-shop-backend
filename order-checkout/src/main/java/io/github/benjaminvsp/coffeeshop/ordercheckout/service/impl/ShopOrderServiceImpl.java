package io.github.benjaminvsp.coffeeshop.ordercheckout.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.constants.ShopConstants;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.DeleteStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.OrderStatus;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.CreateOrderRequest;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderItemReqDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.OrderResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ComboOfferDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.MenuItemDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject.ShopOrderDO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.mapper.ShopOrderMapper;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IComboOfferService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IIdempotencyRecordService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IMenuItemService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IShopOrderComboOfferService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IShopOrderItemService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.IShopOrderService;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.converter.OrderPricingConverter;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.AppliedComboOfferDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderLineDTO;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.dto.OrderPricingDTO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ShopOrderServiceImpl extends ServiceImpl<ShopOrderMapper, ShopOrderDO>
        implements IShopOrderService {

    private final IMenuItemService itemService;
    private final IComboOfferService offerService;
    private final IShopOrderItemService orderItemService;
    private final IShopOrderComboOfferService orderComboOfferService;
    private final IIdempotencyRecordService idempotencyRecordService;
    private final OrderPricingConverter converter;

    @Override
    public ShopOrderDO getByCode(String code) {
        return lambdaQuery()
                .eq(ShopOrderDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .eq(ShopOrderDO::getCode, code)
                .one();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public ShopOrderDO getByCodeForUpdate(String code) {
        return lambdaQuery()
                .eq(ShopOrderDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .eq(ShopOrderDO::getCode, code)
                .last("FOR UPDATE")
                .one();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void markPaid(Long orderId, LocalDateTime paidAt) {
        if (!lambdaUpdate()
                .eq(ShopOrderDO::getId, orderId)
                .eq(ShopOrderDO::getDeleted, DeleteStatus.NOT_DELETED.getValue())
                .eq(ShopOrderDO::getStatus, OrderStatus.PENDING_PAYMENT.name())
                .set(ShopOrderDO::getStatus, OrderStatus.PAID.name())
                .set(ShopOrderDO::getPaidAt, paidAt)
                .update()) {
            throw new IllegalStateException("Order could not be marked paid");
        }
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
        List<AppliedComboOfferDTO> appliedOffers = calculateComboOffers(requestedItems, itemsByCode);
        long discountMinor = appliedOffers.stream()
                .mapToLong(AppliedComboOfferDTO::getDiscountMinor)
                .reduce(0L, Math::addExact);

        return OrderPricingDTO.builder()
                .currency(ShopConstants.CURRENCY)
                .lines(lines)
                .itemIdsByCode(itemsByCode.values().stream()
                        .collect(Collectors.toMap(MenuItemDO::getCode, MenuItemDO::getId)))
                .appliedOffers(appliedOffers)
                .subtotalMinor(subtotalMinor)
                .discountMinor(discountMinor)
                .totalMinor(Math.subtractExact(subtotalMinor, discountMinor))
                .build();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.REPEATABLE_READ,
            rollbackFor = Exception.class)
    public OrderResponse createOrder(CreateOrderRequest request, String idempotencyKey, byte[] requestHash) {
        // The external call starts the write transaction; pricing participates in that same transaction.
        OrderPricingDTO pricing = calculatePrice(request.getItems());

        String code = UUID.randomUUID().toString();
        ShopOrderDO order = converter.toShopOrderDO(request, pricing, code, "C-" + code.replace("-", ""));
        order.setStatus(OrderStatus.PENDING_PAYMENT.name());
        if (!save(order)) {
            throw new IllegalStateException("Order could not be saved");
        }

        orderItemService.saveForOrder(order.getId(), pricing.getLines(), pricing.getItemIdsByCode());
        orderComboOfferService.saveForOrder(order.getId(), pricing.getAppliedOffers());

        // Creation timestamps are generated by the database and must be read back before taking the response snapshot.
        ShopOrderDO savedOrder = getById(order.getId());
        if (savedOrder == null || savedOrder.getCreatedAt() == null) {
            throw new IllegalStateException("Saved order timestamp is missing");
        }
        OrderResponse response = converter.toOrderResponse(savedOrder, pricing.getLines());
        idempotencyRecordService.saveCreateOrderResult(idempotencyKey, requestHash, order.getId(), response);
        return response;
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

    private List<AppliedComboOfferDTO> calculateComboOffers(List<OrderItemReqDTO> requestedItems,
            Map<String, MenuItemDO> itemsByCode) {
        Map<Long, MenuItemDO> itemsById = itemsByCode.values().stream()
                .collect(Collectors.toMap(MenuItemDO::getId, Function.identity()));
        Map<Long, Long> remainingQuantities = new HashMap<>();
        // Aggregate repeated product lines for bundle eligibility.
        for (OrderItemReqDTO requested : requestedItems) {
            Long itemId = itemsByCode.get(requested.getItemId()).getId();
            remainingQuantities.merge(itemId, requested.getQuantity().longValue(), Math::addExact);
        }

        List<AppliedComboOfferDTO> appliedOffers = new ArrayList<>();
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
            if (bundles == 0) {
                continue;
            }
            appliedOffers.add(converter.toAppliedComboOfferDTO(offer, first.getCode(), second.getCode(),
                    Math.toIntExact(bundles), Math.multiplyExact(savingPerBundle, bundles)));
            // Consume eligible units so a unit cannot receive a second discount.
            remainingQuantities.compute(first.getId(), (id, quantity) -> quantity - bundles);
            remainingQuantities.compute(second.getId(), (id, quantity) -> quantity - bundles);
        }

        return appliedOffers;
    }
}
