package com.dajiaoxing.ozonworkbench.modules.export.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@TableName("export_records")
@EqualsAndHashCode(callSuper = true)
public class ExportRecordEntity extends BaseLogicEntity {

    private String taskName;
    private String fileType;
    private String status;
    private String storageUrl;
    private String errorMessage;
    private String productIdsJson;
    private String createdBy;
}
