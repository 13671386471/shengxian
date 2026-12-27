package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizCustomer;
import java.util.List;

/**
 * biz_customer Mapper
 */
public interface BizCustomerMapper
{
    int insert(BizCustomer entity);
    BizCustomer selectById(Long id);
    List<BizCustomer> selectList(BizCustomer query);
    int update(BizCustomer entity);
    int deleteById(Long id);
}
