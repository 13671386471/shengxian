package com.ruoyi.biz.service;

import java.util.Map;

/** 小程序认证与客户绑定（设计文档 8.2、P-03） */
public interface MiniAuthService
{
    Map<String, Object> wxLogin(String code);
    Map<String, Object> bind(String preToken, String bindCode, String phone);
    String staffLogin(String username, String password, String code, String uuid);
}
