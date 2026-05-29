package com.dajiaoxing.ozonworkbench.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 带逻辑删除标记的实体基类。
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class BaseLogicEntity extends BaseTimeEntity {

    /**
     * 逻辑删除标记，0 表示未删除，1 表示已删除。
     */
    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted;
}
