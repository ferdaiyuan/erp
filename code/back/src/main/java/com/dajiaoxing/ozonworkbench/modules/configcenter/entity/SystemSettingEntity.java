package com.dajiaoxing.ozonworkbench.modules.configcenter.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseUpdateLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 系统参数实体。
 */
@Data
@Accessors(chain = true)
@TableName("system_settings")
@EqualsAndHashCode(callSuper = true)
public class SystemSettingEntity extends BaseUpdateLogicEntity {

    /**
     * 系统配置分组
     */
    private String settingGroup;

    /**
     * 系统配置键
     */
    private String settingKey;

    /**
     * 参数中文名称
     */
    private String settingName;

    /**
     * 系统配置值
     */
    private String settingValue;

    /**
     * 参数值类型
     */
    private String valueType;

    /**
     * 是否启用
     */
    private Integer isEnabled;

    /**
     * 备注
     */
    private String remark;
}
