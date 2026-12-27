package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizCustomerWx;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * biz_customer_wx Mapper
 */
public interface BizCustomerWxMapper
{
    int insert(BizCustomerWx entity);
    BizCustomerWx selectById(Long id);
    List<BizCustomerWx> selectList(BizCustomerWx query);
    int update(BizCustomerWx entity);
    int deleteById(Long id);

    BizCustomerWx selectByOpenid(@Param("openid") String openid);
    BizCustomerWx selectBoundByOpenid(@Param("openid") String openid);
    int updateBindInfo(BizCustomerWx entity);
}
