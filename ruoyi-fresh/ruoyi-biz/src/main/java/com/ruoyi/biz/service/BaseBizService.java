package com.ruoyi.biz.service;

import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;

/**
 * 业务 Service 公共能力：审计字段与查询层数据隔离（设计文档 8.3）
 */
public abstract class BaseBizService
{
    protected String currentUsername()
    {
        try
        {
            return SecurityUtils.getUsername();
        }
        catch (Exception e)
        {
            return "system";
        }
    }

    protected LoginUser currentLoginUser()
    {
        try
        {
            return SecurityUtils.getLoginUser();
        }
        catch (Exception e)
        {
            return null;
        }
    }

    protected Long currentUserId()
    {
        LoginUser user = currentLoginUser();
        return user == null || user.getUser() == null ? null : user.getUser().getUserId();
    }

    /**
     * 业务员角色（且非 admin / finance）强制按本人客户隔离。
     * RuoYi 原生 @DataScope 基于 dept_id，无法实现 salesman_id 隔离，故在查询层强制拼接。
     */
    protected boolean isSalesmanOnly()
    {
        LoginUser loginUser = currentLoginUser();
        if (loginUser == null || loginUser.getUser() == null || loginUser.getUser().getRoles() == null)
        {
            return false;
        }
        boolean hasSalesman = false;
        for (Object role : loginUser.getUser().getRoles())
        {
            String key = ((com.ruoyi.common.core.domain.entity.SysRole) role).getRoleKey();
            if (StringUtils.equals("salesman", key))
            {
                hasSalesman = true;
            }
            if ("admin".equals(key) || "finance".equals(key))
            {
                return false;
            }
        }
        return hasSalesman;
    }
}
