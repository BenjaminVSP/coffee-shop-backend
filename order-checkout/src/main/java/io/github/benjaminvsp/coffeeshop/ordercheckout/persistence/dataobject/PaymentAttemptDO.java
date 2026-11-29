package io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.model.BaseDO;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payment_attempt")
public class PaymentAttemptDO extends BaseDO {

    @TableField("code")
    private String code;

    @TableField("order_id")
    private Long orderId;

    @TableField("amount_minor")
    private Long amountMinor;

    @TableField("currency")
    private String currency;

    @TableField("outcome")
    private String outcome;

    @TableField("completed_at")
    private LocalDateTime completedAt;
}
