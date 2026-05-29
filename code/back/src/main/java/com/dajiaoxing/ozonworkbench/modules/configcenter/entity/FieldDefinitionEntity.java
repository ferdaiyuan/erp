package com.dajiaoxing.ozonworkbench.modules.configcenter.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 字段定义实体。
 */
@Data
@Accessors(chain = true)
@TableName("field_definitions")
@EqualsAndHashCode(callSuper = true)
public class FieldDefinitionEntity extends BaseLogicEntity {

    /**
     * 分组主键
     */
    private Long groupId;

    /**
     * 字段编码
     */
    private String fieldCode;

    /**
     * 字段名称
     */
    private String fieldName;

    /**
     * 字段类型
     */
    private String fieldType;

    /**
     * 是否必填
     */
    private Integer isRequired;

    /**
     * 是否启用
     */
    private Integer isEnabled;

    /**
     * 是否允许 AI 生成
     */
    private Integer allowAiGenerate;

    /**
     * 是否允许人工编辑
     */
    private Integer allowManualEdit;

    /**
     * 是否允许多选
     */
    private Integer allowMultiple;

    /**
     * 是否允许自由输入
     */
    private Integer allowFreeText;

    /**
     * 是否使用标准选项
     */
    private Integer useStandardOptions;

    /**
     * 是否在工作台展示
     */
    private Integer showInWorkspace;

    /**
     * 是否参与标题生成
     */
    private Integer participateInTitle;

    /**
     * 是否参与简介生成
     */
    private Integer participateInDescription;

    /**
     * 是否参与图片提示词生成
     */
    private Integer participateInImagePrompt;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 帮助说明
     */
    private String helpText;

    /**
     * 备注
     */
    private String remark;
}
