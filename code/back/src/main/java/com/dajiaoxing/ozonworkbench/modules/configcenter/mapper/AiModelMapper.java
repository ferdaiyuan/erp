package com.dajiaoxing.ozonworkbench.modules.configcenter.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.AiModelEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI 模型数据访问接口。
 */
@Mapper
public interface AiModelMapper extends BaseMapper<AiModelEntity> {
}
