package com.ruoyi.biz.controller.pc;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * PC 业务骨架连通性探针（后续按 WBS B3~B8 替换为各业务 Controller）
 */
@RestController
@RequestMapping("/api/pc/biz")
public class BizHealthController
{
    @Anonymous
    @GetMapping("/health")
    public AjaxResult health()
    {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("module", "ruoyi-biz");
        data.put("status", "SKELETON_READY");
        data.put("apiGroup", "/api/pc/**");
        data.put("tables", 30);
        return AjaxResult.success(data);
    }
}
