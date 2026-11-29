package io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.model.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("menu_item_stock")
public class MenuItemStockDO extends BaseDO {

    @TableField("item_id")
    private Long itemId;

    @TableField("available_stock")
    private Integer availableStock;
}
