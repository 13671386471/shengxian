package com.ruoyi.biz.controller.pc;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.biz.service.HomeTodoService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
/** 工作台首页待办（阶段 5 / 设计文档 10.1） */
@RestController
@RequestMapping("/api/pc/home")
public class BizHomeController extends BaseController {
    @Autowired private HomeTodoService homeTodoService;
    @GetMapping("/todo") public AjaxResult todo(){ return success(homeTodoService.todo()); }
}
