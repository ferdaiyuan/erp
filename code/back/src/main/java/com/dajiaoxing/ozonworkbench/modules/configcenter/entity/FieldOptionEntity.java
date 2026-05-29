package com.dajiaoxing.ozonworkbench.modules.configcenter.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 字段标准选项实体。
 */
@Data
@Accessors(chain = true)
@TableName("field_options")
@EqualsAndHashCode(callSuper = true)
public class FieldOptionEntity extends BaseLogicEntity {

    /**
     * 字段定义主键
     */
    private Long fieldDefinitionId;

    /**
     * 选项编码
     */
    private String optionCode;

    /**
     * 选项名称
     */
    private String optionName;

    /**
     * 英文选项名称
     */
    private String optionNameEn;

    /**
     * 俄文选项名称
     */
    private String optionNameRu;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Integer isEnabled;

    /**
     * 是否推荐用于标题。
     */
    private Integer isRecommendedForTitle;

    /**
     * 是否推荐用于图片提示词。
     */
    private Integer isRecommendedForImage;

    /**
     * 备注
     */
    private String remark;
}
