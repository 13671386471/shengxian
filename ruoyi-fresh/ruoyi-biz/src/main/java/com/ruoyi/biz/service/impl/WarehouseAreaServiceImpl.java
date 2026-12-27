package com.ruoyi.biz.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.biz.constant.BizConstants;
import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.entity.BizWarehouseArea;
import com.ruoyi.biz.mapper.BizWarehouseAreaMapper;
import com.ruoyi.biz.service.BaseBizService;
import com.ruoyi.biz.service.WarehouseAreaService;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

@Service
public class WarehouseAreaServiceImpl extends BaseBizService implements WarehouseAreaService
{
    @Autowired
    private BizWarehouseAreaMapper areaMapper;

    @Override
    public List<BizWarehouseArea> selectList(BizWarehouseArea query)
    {
        return areaMapper.selectList(query);
    }

    @Override
    public BizWarehouseArea selectById(Long id)
    {
        return areaMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(BizWarehouseArea entity)
    {
        checkRequired(entity);
        checkCode(entity.getCode(), entity.getId());
        if (StringUtils.isEmpty(entity.getStatus()))
        {
            entity.setStatus(BizConstants.STATUS_NORMAL);
        }
        entity.setCreateBy(currentUsername());
        entity.setUpdateBy(currentUsername());
        return areaMapper.insert(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(BizWarehouseArea entity)
    {
        if (entity.getId() == null || areaMapper.selectById(entity.getId()) == null)
        {
            throw new ServiceException("库区不存在", BizErrorCode.PARAM_INVALID);
        }
        checkRequired(entity);
        checkCode(entity.getCode(), entity.getId());
        entity.setUpdateBy(currentUsername());
        return areaMapper.update(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteById(Long id)
    {
        if (id == null || areaMapper.selectById(id) == null)
        {
            throw new ServiceException("库区不存在", BizErrorCode.PARAM_INVALID);
        }
        return areaMapper.deleteById(id);
    }

    private void checkRequired(BizWarehouseArea entity)
    {
        if (entity == null || StringUtils.isEmpty(entity.getCode()) || StringUtils.isEmpty(entity.getName()))
        {
            throw new ServiceException("库区编码与名称不能为空", BizErrorCode.PARAM_INVALID);
        }
    }

    private void checkCode(String code, Long selfId)
    {
        BizWarehouseArea query = new BizWarehouseArea();
        query.setCode(code);
        for (BizWarehouseArea exists : areaMapper.selectList(query))
        {
            if (!java.util.Objects.equals(exists.getCode(), code) || java.util.Objects.equals(exists.getId(), selfId))
            {
                continue;
            }
            throw new ServiceException("库区编码已存在：" + code, BizErrorCode.PARAM_INVALID);
        }
    }
}
