package com.ruoyi.biz.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.ruoyi.biz.domain.entity.BizCustomer;

/** 客户档案与绑定码（F-01、P-02） */
public interface CustomerService
{
    List<BizCustomer> selectList(BizCustomer query);
    BizCustomer selectById(Long id);
    int insert(BizCustomer entity);
    int update(BizCustomer entity);
    int deleteById(Long id);
    Map<String, Object> generateBindCode(Long customerId);
}
