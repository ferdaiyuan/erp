package com.dajiaoxing.ozonworkbench.modules.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductAttributeEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品属性数据访问接口。
 */
@Mapper
public interface ProductAttributeMapper extends BaseMapper<ProductAttributeEntity> {
}
