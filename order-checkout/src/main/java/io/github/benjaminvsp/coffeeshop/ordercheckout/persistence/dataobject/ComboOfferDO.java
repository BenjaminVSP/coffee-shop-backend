package io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.model.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("combo_offer")
public class ComboOfferDO extends BaseDO {

    @TableField("code")
    private String code;

    @TableField("name")
    private String name;

    @TableField("first_item_id")
    private Long firstItemId;

    @TableField("second_item_id")
    private Long secondItemId;

    @TableField("bundle_price_minor")
    private Long bundlePriceMinor;

    @TableField("active")
    private Integer active;
}
