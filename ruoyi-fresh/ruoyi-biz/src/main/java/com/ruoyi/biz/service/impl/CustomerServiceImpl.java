package com.ruoyi.biz.service.impl;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.entity.BizCustomer;
import com.ruoyi.biz.mapper.BizCustomerMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.CustomerService;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

@Service
public class CustomerServiceImpl extends BaseBizService implements CustomerService
{
    public static final String BIND_CODE_KEY = "biz:mini:bind:";
    public static final long BIND_CODE_TTL_MINUTES = 30L;

    @Autowired
    private BizCustomerMapper customerMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public List<BizCustomer> selectList(BizCustomer query)
    {
        if (isSalesmanOnly())
        {
            Long userId = currentUserId();
            if (userId == null)
            {
                throw new ServiceException("无法识别当前业务员身份", BizErrorCode.ACCESS_DENIED);
            }
            if (query == null)
            {
                query = new BizCustomer();
            }
            query.setSalesmanId(userId);
        }
        return customerMapper.selectList(query);
    }

    @Override
    public BizCustomer selectById(Long id)
    {
        BizCustomer customer = customerMapper.selectById(id);
        if (customer == null)
        {
            return null;
        }
        if (isSalesmanOnly() && !java.util.Objects.equals(currentUserId(), customer.getSalesmanId()))
        {
            throw new ServiceException("无权访问该客户数据", BizErrorCode.ACCESS_DENIED);
        }
        return customer;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(BizCustomer entity)
    {
        checkRequired(entity);
        if (StringUtils.isEmpty(entity.getStatus()))
        {
            entity.setStatus(BizConstants.STATUS_NORMAL);
        }
        if (StringUtils.isEmpty(entity.getCreditStartBasis()))
        {
            entity.setCreditStartBasis("DELIVER");
        }
        if (entity.getCreditDays() == null)
        {
            entity.setCreditDays(0);
        }
        // 业务员新建客户默认归属本人，避免越权后看不到
        if (isSalesmanOnly() && entity.getSalesmanId() == null)
        {
            entity.setSalesmanId(currentUserId());
        }
        entity.setCreateBy(currentUsername());
        entity.setUpdateBy(currentUsername());
        return customerMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(BizCustomer entity)
    {
        if (entity.getId() == null || customerMapper.selectById(entity.getId()) == null)
        {
            throw new ServiceException("客户不存在", BizErrorCode.PARAM_INVALID);
        }
        checkRequired(entity);
        entity.setUpdateBy(currentUsername());
        return customerMapper.update(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteById(Long id)
    {
        if (id == null || customerMapper.selectById(id) == null)
        {
            throw new ServiceException("客户不存在", BizErrorCode.PARAM_INVALID);
        }
        return customerMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> generateBindCode(Long customerId)
    {
        BizCustomer customer = selectById(customerId);
        if (customer == null)
        {
            throw new ServiceException("客户不存在", BizErrorCode.PARAM_INVALID);
        }
        if (BizConstants.STATUS_DISABLED.equals(customer.getStatus()))
        {
            throw new ServiceException("客户已停用，无法生成绑定码", BizErrorCode.STATUS_ILLEGAL);
        }
        String bindCode = "BD" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        redisTemplate.opsForValue().set(BIND_CODE_KEY + bindCode, String.valueOf(customerId),
            BIND_CODE_TTL_MINUTES, TimeUnit.MINUTES);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("bindCode", bindCode);
        result.put("customerId", customerId);
        result.put("customerName", customer.getName());
        result.put("expireMinutes", BIND_CODE_TTL_MINUTES);
        result.put("expireTime", new Date(System.currentTimeMillis() + BIND_CODE_TTL_MINUTES * 60 * 1000));
        return result;
    }

    private void checkRequired(BizCustomer entity)
    {
        if (entity == null || StringUtils.isEmpty(entity.getName()))
        {
            throw new ServiceException("客户名称不能为空", BizErrorCode.PARAM_INVALID);
        }
        if (entity.getCreditDays() != null && entity.getCreditDays() < 0)
        {
            throw new ServiceException("账期天数不能为负数", BizErrorCode.PARAM_INVALID);
        }
    }
}
