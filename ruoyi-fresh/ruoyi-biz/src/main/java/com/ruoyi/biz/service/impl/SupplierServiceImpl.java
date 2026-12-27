package com.ruoyi.biz.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.entity.BizSupplier;
import com.ruoyi.biz.mapper.BizSupplierMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.SupplierService;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

@Service
public class SupplierServiceImpl extends BaseBizService implements SupplierService
{
    @Autowired
    private BizSupplierMapper supplierMapper;

    @Override
    public List<BizSupplier> selectList(BizSupplier query)
    {
        return supplierMapper.selectList(query);
    }

    @Override
    public BizSupplier selectById(Long id)
    {
        return supplierMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(BizSupplier entity)
    {
        checkRequired(entity);
        if (StringUtils.isEmpty(entity.getStatus()))
        {
            entity.setStatus(BizConstants.STATUS_NORMAL);
        }
        entity.setCreateBy(currentUsername());
        entity.setUpdateBy(currentUsername());
        return supplierMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(BizSupplier entity)
    {
        if (entity.getId() == null || selectById(entity.getId()) == null)
        {
            throw new ServiceException("供应商不存在", BizErrorCode.PARAM_INVALID);
        }
        checkRequired(entity);
        entity.setUpdateBy(currentUsername());
        return supplierMapper.update(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteById(Long id)
    {
        if (id == null || selectById(id) == null)
        {
            throw new ServiceException("供应商不存在", BizErrorCode.PARAM_INVALID);
        }
        return supplierMapper.deleteById(id);
    }

    private void checkRequired(BizSupplier entity)
    {
        if (entity == null || StringUtils.isEmpty(entity.getName()))
        {
            throw new ServiceException("供应商名称不能为空", BizErrorCode.PARAM_INVALID);
        }
    }
}
