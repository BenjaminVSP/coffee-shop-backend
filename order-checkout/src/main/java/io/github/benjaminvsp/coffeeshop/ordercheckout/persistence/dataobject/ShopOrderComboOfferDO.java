package io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.model.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("shop_order_combo_offer")
public class ShopOrderComboOfferDO extends BaseDO {

    @TableField("order_id")
    private Long orderId;

    @TableField("combo_offer_id")
    private Long comboOfferId;

    @TableField("offer_code")
    private String offerCode;

    @TableField("offer_name")
    private String offerName;

    @TableField("first_item_code")
    private String firstItemCode;

    @TableField("second_item_code")
    private String secondItemCode;

    @TableField("bundle_price_minor")
    private Long bundlePriceMinor;

    @TableField("bundle_quantity")
    private Integer bundleQuantity;

    @TableField("discount_minor")
    private Long discountMinor;
}
