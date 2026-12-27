package com.ruoyi.biz.service;

import java.util.List;
import com.ruoyi.biz.domain.entity.BizSupplier;

/** 供应商管理（F-01） */
public interface SupplierService
{
    List<BizSupplier> selectList(BizSupplier query);
    BizSupplier selectById(Long id);
    int insert(BizSupplier entity);
    int update(BizSupplier entity);
    int deleteById(Long id);
}
