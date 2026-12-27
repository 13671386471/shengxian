package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizIdempotent;

/**
 * biz_idempotent Mapper（request_no 唯一索引抢占）
 */
public interface BizIdempotentMapper
{
    int insert(BizIdempotent entity);

    BizIdempotent selectById(Long id);

    BizIdempotent selectByRequestNo(String requestNo);

    int deleteByRequestNo(String requestNo);

    /** 业务成功后回填关联单号，便于重复提交提示 */
    int updateBizNo(@org.apache.ibatis.annotations.Param("requestNo") String requestNo,
                    @org.apache.ibatis.annotations.Param("bizNo") String bizNo);
}
