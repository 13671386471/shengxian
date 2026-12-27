package com.ruoyi.biz.service;

import java.util.List;
import com.ruoyi.biz.domain.entity.BizWarehouseArea;

/** 库区管理（F-01） */
public interface WarehouseAreaService
{
    List<BizWarehouseArea> selectList(BizWarehouseArea query);
    BizWarehouseArea selectById(Long id);
    int insert(BizWarehouseArea entity);
    int update(BizWarehouseArea entity);
    int deleteById(Long id);
}
