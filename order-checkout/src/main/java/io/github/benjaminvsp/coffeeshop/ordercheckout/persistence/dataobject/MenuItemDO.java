package io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.model.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("menu_item")
public class MenuItemDO extends BaseDO {

    @TableField("code")
    private String code;

    @TableField("category_id")
    private Long categoryId;

    @TableField("name")
    private String name;

    @TableField("price_minor")
    private Long priceMinor;

    @TableField("enabled")
    private Boolean enabled;
}
