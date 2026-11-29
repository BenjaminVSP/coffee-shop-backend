package io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.model.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("idempotency_record")
public class IdempotencyRecordDO extends BaseDO {

    @TableField("operation")
    private String operation;

    @TableField("idempotency_key")
    private String idempotencyKey;

    @TableField("request_hash")
    private byte[] requestHash;

    @TableField("order_id")
    private Long orderId;

    @TableField("http_status")
    private Integer httpStatus;

    @TableField("response_body")
    private String responseBody;
}
