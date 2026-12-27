package com.ruoyi.biz.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.entity.BizProduct;
import com.ruoyi.biz.mapper.BizProductMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.ProductService;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

@Service
public class ProductServiceImpl extends BaseBizService implements ProductService
{
    @Autowired
    private BizProductMapper productMapper;

    @Override
    public List<BizProduct> selectList(BizProduct query)
    {
        return productMapper.selectList(query);
    }

    @Override
    public BizProduct selectById(Long id)
    {
        return productMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(BizProduct entity)
    {
        checkRequired(entity);
        checkBarcode(entity.getBarcode(), entity.getId());
        normalize(entity);
        entity.setCreateBy(currentUsername());
        entity.setUpdateBy(currentUsername());
        return productMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(BizProduct entity)
    {
        if (entity.getId() == null || selectById(entity.getId()) == null)
        {
            throw new ServiceException("商品不存在", BizErrorCode.PARAM_INVALID);
        }
        checkRequired(entity);
        checkBarcode(entity.getBarcode(), entity.getId());
        normalize(entity);
        entity.setUpdateBy(currentUsername());
        return productMapper.update(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteById(Long id)
    {
        if (id == null || selectById(id) == null)
        {
            throw new ServiceException("商品不存在", BizErrorCode.PARAM_INVALID);
        }
        return productMapper.deleteById(id);
    }

    @Override
    public List<Map<String, Object>> batchBarcode(List<Long> productIds)
    {
        List<Map<String, Object>> labels = new ArrayList<>();
        if (productIds == null || productIds.isEmpty())
        {
            return labels;
        }
        for (Long id : productIds)
        {
            BizProduct product = selectById(id);
            if (product == null)
            {
                continue;
            }
            Map<String, Object> label = new LinkedHashMap<>();
            label.put("productId", product.getId());
            label.put("name", product.getName());
            label.put("spec", product.getSpec());
            label.put("baseUnit", product.getBaseUnit());
            label.put("barcode", product.getBarcode());
            labels.add(label);
        }
        return labels;
    }

    private void checkRequired(BizProduct entity)
    {
        if (entity == null || StringUtils.isEmpty(entity.getName()))
        {
            throw new ServiceException("商品名称不能为空", BizErrorCode.PARAM_INVALID);
        }
        if (StringUtils.isEmpty(entity.getCategory()))
        {
            throw new ServiceException("商品分类不能为空", BizErrorCode.PARAM_INVALID);
        }
        if (StringUtils.isEmpty(entity.getBaseUnit()))
        {
            throw new ServiceException("基本单位不能为空", BizErrorCode.PARAM_INVALID);
        }
        if (entity.getConvertRate() != null && entity.getConvertRate().compareTo(BigDecimal.ZERO) <= 0)
        {
            throw new ServiceException("换算率必须大于 0", BizErrorCode.PARAM_INVALID);
        }
    }

    private void checkBarcode(String barcode, Long selfId)
    {
        if (StringUtils.isEmpty(barcode))
        {
            return;
        }
        BizProduct exists = productMapper.selectByBarcode(barcode);
        if (exists != null && !java.util.Objects.equals(exists.getId(), selfId))
        {
            throw new ServiceException("商品条码已存在：" + barcode, BizErrorCode.PARAM_INVALID);
        }
    }

    private void normalize(BizProduct entity)
    {
        if (entity.getConvertRate() == null)
        {
            entity.setConvertRate(BigDecimal.ONE);
        }
        entity.setConvertRate(entity.getConvertRate().setScale(3, java.math.RoundingMode.HALF_UP));
        if (entity.getMinStock() == null)
        {
            entity.setMinStock(BigDecimal.ZERO);
        }
        entity.setMinStock(entity.getMinStock().setScale(3, java.math.RoundingMode.HALF_UP));
        if (StringUtils.isEmpty(entity.getIsWeigh()))
        {
            entity.setIsWeigh("Y");
        }
        if (StringUtils.isEmpty(entity.getStatus()))
        {
            entity.setStatus(BizConstants.STATUS_NORMAL);
        }
    }
}
