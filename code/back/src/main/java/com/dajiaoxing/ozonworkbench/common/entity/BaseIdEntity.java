package com.dajiaoxing.ozonworkbench.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 实体主键基类。
 */
@Data
@Accessors(chain = true)
public class BaseIdEntity implements Serializable {

    /**
     * 序列化版本号。
     */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 自增主键。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
}
