package com.dajiaoxing.ozonworkbench.modules.image.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 图片方案实体。
 */
@Data
@Accessors(chain = true)
@TableName("image_schemes")
@EqualsAndHashCode(callSuper = true)
public class ImageSchemeEntity extends BaseLogicEntity {

    /**
     * 图片方案编码
     */
    private String schemeCode;

    /**
     * 图片方案名称
     */
    private String schemeName;

    /**
     * 平台编码
     */
    private String platformCode;

    /**
     * 描述
     */
    private String description;

    /**
     * 是否为默认方案
     */
    private Integer isDefault;

    /**
     * 是否启用
     */
    private Integer isEnabled;

    /**
     * 排序值
     */
    private Integer sortOrder;
}
