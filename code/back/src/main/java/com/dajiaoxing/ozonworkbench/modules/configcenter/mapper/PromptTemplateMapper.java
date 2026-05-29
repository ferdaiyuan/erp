package com.dajiaoxing.ozonworkbench.modules.configcenter.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.PromptTemplateEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 提示词模板主表数据访问接口。
 */
@Mapper
public interface PromptTemplateMapper extends BaseMapper<PromptTemplateEntity> {
}
