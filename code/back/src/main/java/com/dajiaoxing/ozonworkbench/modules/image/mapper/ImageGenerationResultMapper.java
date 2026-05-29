package com.dajiaoxing.ozonworkbench.modules.image.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dajiaoxing.ozonworkbench.modules.image.entity.ImageGenerationResultEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 图片生成结果数据访问接口。
 */
@Mapper
public interface ImageGenerationResultMapper extends BaseMapper<ImageGenerationResultEntity> {
}
