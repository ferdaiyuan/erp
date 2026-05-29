package com.dajiaoxing.ozonworkbench.modules.export.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OzonProductExportDto {

    @ExcelProperty("商品ID")
    private Long id;

    @ExcelProperty("商品中文标题")
    private String titleCn;

    @ExcelProperty("商品来源链接")
    private String sourceUrl;

    @ExcelProperty("最低价格")
    private BigDecimal priceMin;

    @ExcelProperty("最高价格")
    private BigDecimal priceMax;

    @ExcelProperty("币种")
    private String currency;

    @ExcelProperty("店铺名称")
    private String shopName;

    @ExcelProperty("SKU信息")
    private String skus; // JSON 字符串或者需要进一步处理

    @ExcelProperty("图片链接")
    private String imageUrls; // 逗号分隔的 URL 字符串

    @ExcelProperty("属性信息")
    private String attributes; // JSON 字符串或者需要进一步处理

    // 可以根据实际需求添加更多字段

}
