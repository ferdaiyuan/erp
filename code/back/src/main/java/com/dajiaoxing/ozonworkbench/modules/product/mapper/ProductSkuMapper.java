package com.dajiaoxing.ozonworkbench.modules.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductSkuEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品 SKU 数据访问接口。
 */
@Mapper
public interface ProductSkuMapper extends BaseMapper<ProductSkuEntity> {
}
