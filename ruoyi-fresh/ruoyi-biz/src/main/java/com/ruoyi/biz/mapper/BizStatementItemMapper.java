package com.ruoyi.biz.mapper;
import java.util.List;
import com.ruoyi.biz.domain.entity.BizStatementItem;
/** 对账单明细 Mapper（阶段 5） */
public interface BizStatementItemMapper {
    int insert(BizStatementItem entity);
    int insertBatch(@org.apache.ibatis.annotations.Param("list") List<BizStatementItem> list);
    List<BizStatementItem> selectByStatementId(Long statementId);
}
