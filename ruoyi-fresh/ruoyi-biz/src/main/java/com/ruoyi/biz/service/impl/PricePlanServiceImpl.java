package com.ruoyi.biz.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.bo.PricePlanSaveCmd;
import com.ruoyi.biz.domain.entity.BizPriceItem;
import com.ruoyi.biz.domain.entity.BizPricePlan;
import com.ruoyi.biz.domain.entity.BizProduct;
import com.ruoyi.biz.mapper.BizPriceItemMapper;
import com.ruoyi.biz.mapper.BizPricePlanMapper;
import com.ruoyi.biz.mapper.BizProductMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.PricePlanService;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

@Service
public class PricePlanServiceImpl extends BaseBizService implements PricePlanService
{
    @Autowired
    private BizPricePlanMapper planMapper;

    @Autowired
    private BizPriceItemMapper itemMapper;

    @Autowired
    private BizProductMapper productMapper;

    @Override
    public List<BizPricePlan> selectList(BizPricePlan query)
    {
        return planMapper.selectList(query);
    }

    @Override
    public PricePlanSaveCmd selectById(Long id)
    {
        BizPricePlan plan = planMapper.selectById(id);
        if (plan == null)
        {
            return null;
        }
        PricePlanSaveCmd cmd = new PricePlanSaveCmd();
        cmd.setId(plan.getId());
        cmd.setName(plan.getName());
        cmd.setTargetType(plan.getTargetType());
        cmd.setTargetId(plan.getTargetId());
        cmd.setEffectiveTime(plan.getEffectiveTime());
        cmd.setExpireTime(plan.getExpireTime());
        cmd.setStatus(plan.getStatus());
        cmd.setCreateBy(plan.getCreateBy());
        cmd.setCreateTime(plan.getCreateTime());
        cmd.setUpdateBy(plan.getUpdateBy());
        cmd.setUpdateTime(plan.getUpdateTime());
        cmd.setRemark(plan.getRemark());
        BizPriceItem itemQuery = new BizPriceItem();
        itemQuery.setPlanId(id);
        cmd.setItems(itemMapper.selectList(itemQuery));
        return cmd;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(PricePlanSaveCmd entity)
    {
        checkPlan(entity);
        normalize(entity);
        entity.setCreateBy(currentUsername());
        entity.setUpdateBy(currentUsername());
        int rows = planMapper.insert(entity);
        saveItems(entity);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(PricePlanSaveCmd entity)
    {
        if (entity.getId() == null || planMapper.selectById(entity.getId()) == null)
        {
            throw new ServiceException("报价方案不存在", BizErrorCode.PARAM_INVALID);
        }
        checkPlan(entity);
        normalize(entity);
        entity.setUpdateBy(currentUsername());
        int rows = planMapper.update(entity);
        itemMapper.deleteByPlanId(entity.getId());
        saveItems(entity);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteById(Long id)
    {
        if (id == null || planMapper.selectById(id) == null)
        {
            throw new ServiceException("报价方案不存在", BizErrorCode.PARAM_INVALID);
        }
        itemMapper.deleteByPlanId(id);
        return planMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> matchPrice(Long customerId, Long productId)
    {
        if (customerId == null || productId == null)
        {
            throw new ServiceException("客户与商品不能为空", BizErrorCode.PARAM_INVALID);
        }
        Map<String, Object> matched = itemMapper.matchPrice(customerId, productId);
        if (matched == null || matched.get("sale_price") == null)
        {
            throw new ServiceException("商品未配置有效报价", BizErrorCode.PRICE_NOT_FOUND);
        }
        return matched;
    }

    private void saveItems(PricePlanSaveCmd entity)
    {
        if (entity.getItems() == null || entity.getItems().isEmpty())
        {
            return;
        }
        Set<Long> productIds = new HashSet<>();
        for (BizPriceItem item : entity.getItems())
        {
            if (item.getProductId() == null || !productIds.add(item.getProductId()))
            {
                throw new ServiceException("报价明细商品重复或为空", BizErrorCode.PARAM_INVALID);
            }
            BizProduct product = productMapper.selectById(item.getProductId());
            if (product == null)
            {
                throw new ServiceException("报价明细商品不存在：" + item.getProductId(), BizErrorCode.PARAM_INVALID);
            }
            if (item.getSalePrice() == null || item.getSalePrice().compareTo(BigDecimal.ZERO) < 0)
            {
                throw new ServiceException("销售单价不能为负数", BizErrorCode.PARAM_INVALID);
            }
            item.setPlanId(entity.getId());
            item.setCreateBy(currentUsername());
        }
        itemMapper.insertBatch(entity.getItems());
    }

    private void checkPlan(BizPricePlan entity)
    {
        if (entity == null || StringUtils.isEmpty(entity.getName()))
        {
            throw new ServiceException("方案名称不能为空", BizErrorCode.PARAM_INVALID);
        }
        if (!"CUSTOMER".equals(entity.getTargetType())
            && !"LEVEL".equals(entity.getTargetType())
            && !"DEFAULT".equals(entity.getTargetType()))
        {
            throw new ServiceException("适用类型必须为 CUSTOMER / LEVEL / DEFAULT", BizErrorCode.PARAM_INVALID);
        }
        if (!"DEFAULT".equals(entity.getTargetType()) && StringUtils.isEmpty(entity.getTargetId()))
        {
            throw new ServiceException("适用目标不能为空", BizErrorCode.PARAM_INVALID);
        }
    }

    private void normalize(BizPricePlan entity)
    {
        if (entity.getEffectiveTime() == null)
        {
            entity.setEffectiveTime(new Date());
        }
        if (StringUtils.isEmpty(entity.getStatus()))
        {
            entity.setStatus(BizConstants.STATUS_NORMAL);
        }
        if (StringUtils.isEmpty(entity.getTargetId()))
        {
            entity.setTargetId("0");
        }
    }
}
