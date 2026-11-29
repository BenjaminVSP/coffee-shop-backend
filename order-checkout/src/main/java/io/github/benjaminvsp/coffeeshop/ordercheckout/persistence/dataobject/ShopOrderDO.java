package io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.model.BaseDO;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("shop_order")
public class ShopOrderDO extends BaseDO {

    @TableField("code")
    private String code;

    @TableField("order_number")
    private String orderNumber;

    @TableField("customer_name")
    private String customerName;

    @TableField("status")
    private String status;

    @TableField("currency")
    private String currency;

    @TableField("subtotal_minor")
    private Long subtotalMinor;

    @TableField("discount_minor")
    private Long discountMinor;

    @TableField("total_minor")
    private Long totalMinor;

    @TableField("paid_at")
    private LocalDateTime paidAt;
}
