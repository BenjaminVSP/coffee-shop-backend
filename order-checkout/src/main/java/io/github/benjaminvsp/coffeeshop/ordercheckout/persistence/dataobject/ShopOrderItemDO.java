package io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.model.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("shop_order_item")
public class ShopOrderItemDO extends BaseDO {

    @TableField("order_id")
    private Long orderId;

    @TableField("line_number")
    private Integer lineNumber;

    @TableField("item_id")
    private Long itemId;

    @TableField("item_code")
    private String itemCode;

    @TableField("item_name")
    private String itemName;

    @TableField("unit_price_minor")
    private Long unitPriceMinor;

    @TableField("quantity")
    private Integer quantity;

    @TableField("line_total_minor")
    private Long lineTotalMinor;
}
