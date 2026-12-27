package com.ruoyi.biz.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.CorsFilter;
import com.ruoyi.biz.filter.MiniTokenFilter;
import com.ruoyi.framework.security.handle.AuthenticationEntryPointImpl;
import com.ruoyi.framework.web.service.TokenService;

/**
 * 小程序安全过滤器链（@Order(1)，优先于 RuoYi 原链匹配 /api/mini/**）
 * 放在 ruoyi-biz 中，避免 ruoyi-framework 反向依赖业务模块。
 */
@Configuration
public class BizSecurityConfig
{
    @Autowired
    private AuthenticationEntryPointImpl unauthorizedHandler;

    @Autowired
    private CorsFilter corsFilter;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private TokenService tokenService;

    @Bean
    public MiniTokenFilter miniTokenFilter()
    {
        return new MiniTokenFilter(redisTemplate, tokenService);
    }

    /** 仅由 Security 链管理，禁止 Servlet 容器重复注册 */
    @Bean
    public FilterRegistrationBean<MiniTokenFilter> miniTokenFilterRegistration(MiniTokenFilter filter)
    {
        FilterRegistrationBean<MiniTokenFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain miniSecurityFilterChain(HttpSecurity httpSecurity) throws Exception
    {
        return httpSecurity
            .securityMatcher("/api/mini/**")
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.cacheControl(cache -> cache.disable())
                                        .frameOptions(options -> options.sameOrigin()))
            .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(requests -> requests
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/api/mini/auth/wxLogin", "/api/mini/auth/staffLogin",
                    "/api/mini/customer/bind").permitAll()
                .anyRequest().authenticated())
            // CORS 先于认证过滤器，保证 OPTIONS 预检直接放行
            .addFilterBefore(corsFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(miniTokenFilter(), UsernamePasswordAuthenticationFilter.class)
            .build();
    }
}
