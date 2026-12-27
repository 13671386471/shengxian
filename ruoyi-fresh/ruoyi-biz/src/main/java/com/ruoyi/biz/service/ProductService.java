package com.ruoyi.biz.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.biz.domain.entity.BizProduct;

/** 商品档案与条码标签（F-01、F-02、F-17） */
public interface ProductService
{
    List<BizProduct> selectList(BizProduct query);
    BizProduct selectById(Long id);
    int insert(BizProduct entity);
    int update(BizProduct entity);
    int deleteById(Long id);
    List<Map<String, Object>> batchBarcode(List<Long> productIds);
}
