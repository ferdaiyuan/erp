package com.dajiaoxing.ozonworkbench.modules.workspace.vo;

import com.dajiaoxing.ozonworkbench.modules.image.vo.ProductImageSlotDetailVo;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductImageVo;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductSkuVo;
import java.util.List;
import lombok.Data;

/**
 * 商品运营工作台详情视图对象。
 */
@Data
public class WorkspaceDetailVo {

    /**
     * 工作台摘要。
     */
    private WorkspaceSummaryVo workspace;

    /**
     * 商品 SKU 列表。
     */
    private List<ProductSkuVo> skus;

    /**
     * 商品事实字段分组列表。
     */
    private List<FieldDefinitionGroupVo> fieldGroups;

    /**
     * 标题候选列表。
     */
    private List<TitleCandidateVo> titleCandidates;

    /**
     * 简介候选列表。
     */
    private List<DescriptionCandidateVo> descriptionCandidates;

    /**
     * 商品素材图片列表。
     */
    private List<ProductImageVo> images;

    /**
     * 商品图片图位详情列表。
     */
    private List<ProductImageSlotDetailVo> imageSlots;
}
