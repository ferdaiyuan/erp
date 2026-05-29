package com.dajiaoxing.ozonworkbench.modules.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductImageEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品图片数据访问接口。
 */
@Mapper
public interface ProductImageMapper extends BaseMapper<ProductImageEntity> {
}
