package com.ruoyi.biz.filter;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.context.BizCustomerContext;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.web.service.TokenService;

/**
 * 小程序认证过滤器（设计文档 8.1）
 * - customer token：从 Redis 解析 customerId/openid，写入 BizCustomerContext，仅允许 /api/mini/customer/**
 * - staff token：委托 RuoYi TokenService 构造 LoginUser，复用角色权限
 */
public class MiniTokenFilter extends OncePerRequestFilter
{
    public static final String CUSTOMER_TOKEN_KEY = "biz:mini:token:";

    private final StringRedisTemplate redisTemplate;
    private final TokenService tokenService;

    public MiniTokenFilter(StringRedisTemplate redisTemplate, TokenService tokenService)
    {
        this.redisTemplate = redisTemplate;
        this.tokenService = tokenService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request)
    {
        return !request.getRequestURI().startsWith("/api/mini/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws ServletException, IOException
    {
        String uri = request.getRequestURI();
        if (uri.startsWith("/api/mini/auth/") || uri.equals("/api/mini/customer/bind"))
        {
            // 绑定接口由 MiniAuthService 校验服务端签发的 preToken，防止伪造 openid
            chain.doFilter(request, response);
            return;
        }
        String token = request.getHeader("Authorization");
        try
        {
            if (StringUtils.isNotEmpty(token) && token.startsWith(BizConstants.MINI_CUSTOMER_TOKEN))
            {
                String payload = redisTemplate.opsForValue().get(CUSTOMER_TOKEN_KEY + token);
                if (StringUtils.isEmpty(payload))
                {
                    reject(response, HttpServletResponse.SC_UNAUTHORIZED, "小程序登录态已失效", BizErrorCode.ACCESS_DENIED);
                    return;
                }
                String[] parts = payload.split("\\|", 2);
                Long customerId = Long.valueOf(parts[0]);
                String openid = parts.length > 1 ? parts[1] : "";
                BizCustomerContext.set(customerId, openid);
                if (!uri.startsWith("/api/mini/customer/"))
                {
                    reject(response, HttpServletResponse.SC_FORBIDDEN, "客户身份仅允许访问 /api/mini/customer/**", BizErrorCode.ACCESS_DENIED);
                    return;
                }
                // 写入最小权限认证对象，仅满足 Spring Security 的 authenticated() 校验；不授予任何 biz: 权限
                SecurityContextHolder.getContext().setAuthentication(
                    new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        customerId, null, java.util.Collections.singletonList(
                            new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))));
            }
            else
            {
                // 反向隔离：员工/其它 token 不得进入客户接口（否则 BizCustomerContext 为空会查到全量客户数据）
                if (uri.startsWith("/api/mini/customer/"))
                {
                    if (StringUtils.isEmpty(token))
                    {
                        reject(response, HttpServletResponse.SC_UNAUTHORIZED, "请先登录", BizErrorCode.ACCESS_DENIED);
                    }
                    else
                    {
                        reject(response, HttpServletResponse.SC_FORBIDDEN, "客户接口仅允许客户身份访问", BizErrorCode.ACCESS_DENIED);
                    }
                    return;
                }
                LoginUser loginUser = tokenService.getLoginUser(request);
                if (loginUser == null)
                {
                    reject(response, HttpServletResponse.SC_UNAUTHORIZED, "请先登录", BizErrorCode.ACCESS_DENIED);
                    return;
                }
                SecurityContextHolder.getContext().setAuthentication(
                    new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        loginUser, null, loginUser.getAuthorities()));
            }
            chain.doFilter(request, response);
        }
        finally
        {
            BizCustomerContext.clear();
        }
    }

    private void reject(HttpServletResponse response, int status, String message, int code) throws IOException
    {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"msg\":\"" + message + "\"}");
    }
}
