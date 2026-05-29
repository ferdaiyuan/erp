package com.dajiaoxing.ozonworkbench.modules.configcenter.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.SystemSettingEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统参数数据访问接口。
 */
@Mapper
public interface SystemSettingMapper extends BaseMapper<SystemSettingEntity> {
}
