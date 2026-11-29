package io.github.benjaminvsp.coffeeshop.ordercheckout.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.github.benjaminvsp.coffeeshop.ordercheckout.common.enums.DeleteStatus;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public abstract class BaseDO {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("deleted")
    private Integer deleted = DeleteStatus.NOT_DELETED.getValue();

    @TableField(value = "created_at", insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
