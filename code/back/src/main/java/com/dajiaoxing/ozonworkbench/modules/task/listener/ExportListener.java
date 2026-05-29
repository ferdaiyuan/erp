package com.dajiaoxing.ozonworkbench.modules.task.listener;

import com.alibaba.excel.EasyExcel;
import com.dajiaoxing.ozonworkbench.modules.export.dto.OzonProductExportDto;
import com.dajiaoxing.ozonworkbench.modules.export.entity.ExportRecordEntity;
import com.dajiaoxing.ozonworkbench.modules.export.mapper.ExportRecordMapper;
import com.dajiaoxing.ozonworkbench.modules.export.service.ExportService;
import com.dajiaoxing.ozonworkbench.modules.file.service.FileService;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.SourceProductMapper;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductDetailVo;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductImageVo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExportListener {

    private final ExportService exportService;
    private final ExportRecordMapper exportRecordMapper;
    private final ObjectMapper objectMapper;
    private final SourceProductMapper sourceProductMapper;
    private final FileService fileService;

    @RabbitListener(queues = "q.export.ozon.package")
    public void onExportOzonPackageTask(String message) {
        Long exportRecordId = null;
        try {
            Map<String, Object> payload = objectMapper.readValue(message, new TypeReference<>() {});
            exportRecordId = ((Number) payload.get("exportRecordId")).longValue();
            List<Long> productIds = (List<Long>) payload.get("productIds");

            log.info("Received export task for record ID: {} with {} products.", exportRecordId, productIds.size());

            // 1. 更新导出记录状态为 processing
            ExportRecordEntity record = exportRecordMapper.selectById(exportRecordId);
            if (record == null) {
                log.warn("Export record not found for ID: {}, skipping task.", exportRecordId);
                return;
            }
            record.setStatus("processing");
            exportRecordMapper.updateById(record);

            // 2. 查询所有需要导出的数据 (已确认的字段、标题、图片等)
            List<ProductDetailVo> productDetails = exportService.getExportProductDetails(productIds);

            // 3. 准备 Excel 导出数据
            List<OzonProductExportDto> excelData = productDetails.stream()
                .map(this::toOzonProductExportDto)
                .collect(Collectors.toList());

            ByteArrayOutputStream excelOutputStream = new ByteArrayOutputStream();
            EasyExcel.write(excelOutputStream, OzonProductExportDto.class).sheet("Ozon Export").doWrite(excelData);
            byte[] excelBytes = excelOutputStream.toByteArray();

            // 4. 将最终选中的图片打包成 ZIP 文件
            List<String> imageUrls = productDetails.stream()
                .flatMap(detail -> detail.getImages().stream())
                .map(ProductImageVo::getStorageUrl) // 优先使用 MinIO URL
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());

            String imageZipObjectKey = fileService.createZipFromUrlsAndUpload(imageUrls, "ozon-export-images-" + record.getId() + ".zip", "exports/images");


            // 5. 将 Excel 和 ZIP 文件上传到 MinIO
            String excelObjectKey = fileService.uploadFile(excelBytes, "ozon-export-" + record.getId() + ".xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "exports/excel");

            // 6. 更新导出记录，写入 storage_url 和最终状态
            record.setStorageUrl(excelObjectKey + (StringUtils.isNotBlank(imageZipObjectKey) ? "," + imageZipObjectKey : ""));
            record.setStatus("completed");
            exportRecordMapper.updateById(record);

            log.info("Successfully processed export task for record ID: {}. Excel URL: {}, Image ZIP URL: {}", exportRecordId, excelObjectKey, imageZipObjectKey);

        } catch (Exception e) {
            log.error("Failed to process export task. Message: {}. Error: {}", message, e.getMessage());
            // 更新导出记录状态为 failed，并记录错误信息
            if (exportRecordId != null) {
                ExportRecordEntity record = exportRecordMapper.selectById(exportRecordId);
                if (record != null) {
                    record.setStatus("failed");
                    record.setErrorMessage(e.getMessage());
                    exportRecordMapper.updateById(record);
                }
            }
        }
    }

    private OzonProductExportDto toOzonProductExportDto(ProductDetailVo detailVo) {
        OzonProductExportDto dto = new OzonProductExportDto();
        dto.setId(detailVo.getId());
        dto.setTitleCn(detailVo.getTitleCn());
        dto.setSourceUrl(detailVo.getSourceUrl());
        dto.setPriceMin(detailVo.getPriceMin());
        dto.setPriceMax(detailVo.getPriceMax());
        dto.setCurrency(detailVo.getCurrency());
        dto.setShopName(detailVo.getShopName());

        // 将 SKU 列表转换为 JSON 字符串或特定格式
        try {
            dto.setSkus(objectMapper.writeValueAsString(detailVo.getSkus()));
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize SKUs for product {}: {}", detailVo.getId(), e.getMessage());
            dto.setSkus("[]");
        }

        // 将图片 URL 列表转换为逗号分隔的字符串
        String imageUrls = detailVo.getImages().stream()
            .map(image -> StringUtils.isNotBlank(image.getStorageUrl()) ? image.getStorageUrl() : image.getSourceImageUrl())
            .filter(StringUtils::isNotBlank)
            .collect(Collectors.joining(","));
        dto.setImageUrls(imageUrls);

        // 将属性列表转换为 JSON 字符串或特定格式
        try {
            dto.setAttributes(objectMapper.writeValueAsString(detailVo.getAttributes()));
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize attributes for product {}: {}", detailVo.getId(), e.getMessage());
            dto.setAttributes("{}");
        }

        return dto;
    }
}