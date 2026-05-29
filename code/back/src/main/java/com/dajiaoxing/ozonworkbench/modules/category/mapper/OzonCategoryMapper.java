package com.dajiaoxing.ozonworkbench.modules.category.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dajiaoxing.ozonworkbench.modules.category.entity.OzonCategoryEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * Ozon 类目主表数据访问接口。
 */
@Mapper
public interface OzonCategoryMapper extends BaseMapper<OzonCategoryEntity> {
}
