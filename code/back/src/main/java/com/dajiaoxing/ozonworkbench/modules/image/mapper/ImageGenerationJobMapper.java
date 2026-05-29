package com.dajiaoxing.ozonworkbench.modules.image.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dajiaoxing.ozonworkbench.modules.image.entity.ImageGenerationJobEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 图片生成任务数据访问接口。
 */
@Mapper
public interface ImageGenerationJobMapper extends BaseMapper<ImageGenerationJobEntity> {
}
