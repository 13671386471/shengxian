package com.ruoyi.biz.controller.mini;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.biz.service.MiniAuthService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;

/** 小程序公共认证 /api/mini/auth/**（放行，设计文档 7.3） */
@RestController
@RequestMapping("/api/mini/auth")
public class MiniAuthController extends BaseController
{
    @Autowired
    private MiniAuthService miniAuthService;

    @PostMapping("/wxLogin")
    public AjaxResult wxLogin(@RequestBody(required = false) Map<String, String> body)
    {
        String code = body == null ? null : body.get("code");
        return success(miniAuthService.wxLogin(code));
    }

    @PostMapping("/staffLogin")
    public AjaxResult staffLogin(@RequestBody Map<String, String> body)
    {
        String token = miniAuthService.staffLogin(body.get("username"), body.get("password"),
            body.get("code"), body.get("uuid"));
        return success(token);
    }
}
