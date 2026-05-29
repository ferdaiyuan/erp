package com.dajiaoxing.ozonworkbench.health;

import com.dajiaoxing.ozonworkbench.common.result.ApiResult;
import java.time.OffsetDateTime;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查控制器。
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    /**
     * 返回服务健康状态。
     *
     * @return 健康状态结果
     */
    @GetMapping
    public ApiResult<Map<String, Object>> health() {
        return ApiResult.ok(Map.of(
            "service", "ozon-workbench-back",
            "time", OffsetDateTime.now().toString()
        ));
    }
}
