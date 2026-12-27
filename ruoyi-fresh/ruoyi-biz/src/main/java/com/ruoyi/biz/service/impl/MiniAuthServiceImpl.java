package com.ruoyi.biz.service.impl;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.entity.BizCustomer;
import com.ruoyi.biz.domain.entity.BizCustomerWx;
import com.ruoyi.biz.filter.MiniTokenFilter;
import com.ruoyi.biz.mapper.BizCustomerMapper;
import com.ruoyi.biz.mapper.BizCustomerWxMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.MiniAuthService;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.web.service.SysLoginService;

@Service
public class MiniAuthServiceImpl extends BaseBizService implements MiniAuthService
{
    public static final String PRE_TOKEN_KEY = "biz:mini:pre:";
    private static final long PRE_TOKEN_TTL_HOURS = 24L;
    private static final long CUSTOMER_TOKEN_TTL_DAYS = 7L;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private BizCustomerWxMapper customerWxMapper;

    @Autowired
    private BizCustomerMapper customerMapper;

    @Autowired
    private SysLoginService sysLoginService;

    @Value("${biz.wx.appid:}")
    private String wxAppid;

    @Value("${biz.wx.secret:}")
    private String wxSecret;

    @Value("${biz.wx.mock-openid:mock_openid_dev}")
    private String mockOpenid;

    @Override
    public Map<String, Object> wxLogin(String code)
    {
        String openid = resolveOpenid(code);
        BizCustomerWx bound = customerWxMapper.selectBoundByOpenid(openid);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("openid", openid);
        if (bound != null)
        {
            BizCustomer customer = customerMapper.selectById(bound.getCustomerId());
            if (customer == null || BizConstants.STATUS_DISABLED.equals(customer.getStatus()))
            {
                throw new ServiceException("关联客户不存在或已停用", BizErrorCode.ACCESS_DENIED);
            }
            result.put("bindStatus", "BOUND");
            result.put("customerId", customer.getId());
            result.put("customerName", customer.getName());
            result.put("token", issueCustomerToken(customer.getId(), openid));
        }
        else
        {
            String preToken = UUID.randomUUID().toString().replace("-", "");
            redisTemplate.opsForValue().set(PRE_TOKEN_KEY + preToken, openid, PRE_TOKEN_TTL_HOURS, TimeUnit.HOURS);
            result.put("bindStatus", "UNBOUND");
            result.put("preToken", preToken);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> bind(String preToken, String bindCode, String phone)
    {
        if (StringUtils.isEmpty(preToken) || StringUtils.isEmpty(bindCode))
        {
            throw new ServiceException("缺少绑定凭证或绑定码", BizErrorCode.PARAM_INVALID);
        }
        String openid = redisTemplate.opsForValue().get(PRE_TOKEN_KEY + preToken);
        if (StringUtils.isEmpty(openid))
        {
            throw new ServiceException("登录凭证已失效，请重新进入小程序", BizErrorCode.ACCESS_DENIED);
        }
        BizCustomerWx exists = customerWxMapper.selectByOpenid(openid);
        if (exists != null && "1".equals(exists.getBindStatus()))
        {
            throw new ServiceException("该微信已绑定客户，不支持自由切换", BizErrorCode.ACCESS_DENIED);
        }
        String customerIdStr = redisTemplate.opsForValue().get(CustomerServiceImpl.BIND_CODE_KEY + bindCode);
        if (StringUtils.isEmpty(customerIdStr))
        {
            throw new ServiceException("绑定码无效或已过期", BizErrorCode.PARAM_INVALID);
        }
        Long customerId = Long.valueOf(customerIdStr);
        BizCustomer customer = customerMapper.selectById(customerId);
        if (customer == null || BizConstants.STATUS_DISABLED.equals(customer.getStatus()))
        {
            throw new ServiceException("客户不存在或已停用", BizErrorCode.PARAM_INVALID);
        }
        if (StringUtils.isNotEmpty(customer.getPhone()) && !customer.getPhone().equals(phone))
        {
            throw new ServiceException("预留手机号不匹配", BizErrorCode.ACCESS_DENIED);
        }

        BizCustomerWx record = exists != null ? exists : new BizCustomerWx();
        record.setOpenid(openid);
        record.setCustomerId(customerId);
        record.setPhone(phone);
        record.setBindCode(bindCode);
        record.setBindStatus("1");
        record.setBindTime(new Date());
        record.setUpdateBy(currentUsername());
        if (exists != null)
        {
            customerWxMapper.updateBindInfo(record);
        }
        else
        {
            record.setCreateBy(currentUsername());
            customerWxMapper.insert(record);
        }
        redisTemplate.delete(PRE_TOKEN_KEY + preToken);
        redisTemplate.delete(CustomerServiceImpl.BIND_CODE_KEY + bindCode);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("bindStatus", "BOUND");
        result.put("customerId", customerId);
        result.put("customerName", customer.getName());
        result.put("token", issueCustomerToken(customerId, openid));
        return result;
    }

    @Override
    public String staffLogin(String username, String password, String code, String uuid)
    {
        return sysLoginService.login(username, password, code, uuid);
    }

    private String issueCustomerToken(Long customerId, String openid)
    {
        String token = BizConstants.MINI_CUSTOMER_TOKEN + UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue().set(MiniTokenFilter.CUSTOMER_TOKEN_KEY + token,
            customerId + "|" + openid, CUSTOMER_TOKEN_TTL_DAYS, TimeUnit.DAYS);
        return token;
    }

    private String resolveOpenid(String code)
    {
        if (StringUtils.isEmpty(wxAppid) || StringUtils.isEmpty(wxSecret))
        {
            // 本地开发未配置小程序 AppID 时使用固定 openid 模拟，便于全流程联调
            return mockOpenid;
        }
        if (StringUtils.isEmpty(code))
        {
            throw new ServiceException("缺少微信登录 code", BizErrorCode.PARAM_INVALID);
        }
        String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + wxAppid
            + "&secret=" + wxSecret + "&js_code=" + code + "&grant_type=authorization_code";
        try
        {
            ResponseEntity<String> resp = new RestTemplate().getForEntity(url, String.class);
            String body = resp.getBody();
            com.alibaba.fastjson2.JSONObject node = com.alibaba.fastjson2.JSON.parseObject(body);
            String openid = node.getString("openid");
            if (StringUtils.isEmpty(openid))
            {
                throw new ServiceException("微信登录失败：" + node.getString("errmsg"), BizErrorCode.ACCESS_DENIED);
            }
            return openid;
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ServiceException("微信接口调用失败：" + e.getMessage(), BizErrorCode.ACCESS_DENIED);
        }
    }
}
