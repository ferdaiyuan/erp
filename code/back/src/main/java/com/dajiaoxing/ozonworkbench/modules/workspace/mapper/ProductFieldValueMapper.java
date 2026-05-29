package com.dajiaoxing.ozonworkbench.modules.workspace.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dajiaoxing.ozonworkbench.modules.workspace.entity.ProductFieldValueEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品事实字段值数据访问接口。
 */
@Mapper
public interface ProductFieldValueMapper extends BaseMapper<ProductFieldValueEntity> {
}
