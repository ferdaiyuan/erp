package com.dajiaoxing.ozonworkbench.modules.export.controller;

import com.dajiaoxing.ozonworkbench.common.result.ApiResult;
import com.dajiaoxing.ozonworkbench.modules.export.service.ExportService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/export")
public class ExportController {

    private final ExportService exportService;

    @PostMapping("/ozon-package")
    public ApiResult<Long> exportOzonPackage(@RequestBody List<Long> productIds) {
        Long taskId = exportService.exportOzonPackage(productIds);
        return ApiResult.ok(taskId);
    }
}
