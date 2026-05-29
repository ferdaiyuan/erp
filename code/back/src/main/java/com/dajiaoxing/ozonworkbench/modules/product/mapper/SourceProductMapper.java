package com.dajiaoxing.ozonworkbench.modules.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dajiaoxing.ozonworkbench.modules.product.entity.SourceProductEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采集商品主表数据访问接口。
 */
@Mapper
public interface SourceProductMapper extends BaseMapper<SourceProductEntity> {
}
