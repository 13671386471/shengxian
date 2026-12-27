package com.ruoyi.biz.service.impl;
import java.math.BigDecimal; import java.math.RoundingMode; import java.time.LocalDate; import java.time.format.DateTimeFormatter;
import java.util.ArrayList; import java.util.List; import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.biz.annotation.Idempotent;
import com.ruoyi.biz.domain.bo.StatementGenerateCmd; import com.ruoyi.biz.constant.BillPrefix; import com.ruoyi.biz.constant.BizErrorCode;
import com.ruoyi.biz.domain.entity.BizCustomer;
import com.ruoyi.biz.domain.entity.BizOperationLog; import com.ruoyi.biz.domain.entity.BizStatement; import com.ruoyi.biz.domain.entity.BizStatementItem;
import com.ruoyi.biz.mapper.BizCustomerMapper;
import com.ruoyi.biz.mapper.BizIdempotentMapper; import com.ruoyi.biz.mapper.BizOperationLogMapper; import com.ruoyi.biz.mapper.BizStatementItemMapper; import com.ruoyi.biz.mapper.BizStatementMapper;
import com.ruoyi.biz.service.BaseBizService; import com.ruoyi.biz.service.StatementService; import com.ruoyi.biz.util.BillNoUtil;
import com.ruoyi.common.exception.ServiceException; import com.ruoyi.common.utils.StringUtils;
/** 对账单生成（设计文档 6.9，阶段 5 / F-22 / D-03） */
@Service
public class StatementServiceImpl extends BaseBizService implements StatementService {
    @Autowired private BizStatementMapper statementMapper;
    @Autowired private BizStatementItemMapper itemMapper;
    @Autowired private BizIdempotentMapper idempotentMapper;
    @Autowired private BizOperationLogMapper logMapper;
    @Autowired private BillNoUtil billNoUtil;
    @Autowired private BizCustomerMapper customerMapper;
    @Override
    @Idempotent(bizType="STATEMENT")
    @Transactional(rollbackFor=Exception.class)
    public BizStatement generate(StatementGenerateCmd cmd){
        Long customerId=cmd.getCustomerId(); String period=cmd.getPeriod(); String requestNo=cmd.getRequestNo();
        if(customerId==null || StringUtils.isEmpty(period) || !period.matches("\\d{4}-\\d{2}"))
            throw new ServiceException("客户与账期(yyyy-MM)不能为空",BizErrorCode.PARAM_INVALID);
        BizStatement exists=statementMapper.selectByCustomerPeriod(customerId,period);
        if(exists!=null){ idempotentMapper.updateBizNo(requestNo,exists.getStatementNo()); return exists; }
        LocalDate first;
        try { first=LocalDate.parse(period+"-01"); }
        catch (Exception e) { throw new ServiceException("账期格式非法，应为 yyyy-MM",BizErrorCode.PARAM_INVALID); }
        String start=first.format(DateTimeFormatter.ISO_LOCAL_DATE);
        String end=first.withDayOfMonth(first.lengthOfMonth()).format(DateTimeFormatter.ISO_LOCAL_DATE);
        BigDecimal begin=nz(statementMapper.beginReceivable(customerId,start)).subtract(nz(statementMapper.beginReceived(customerId,start)));
        BigDecimal occurred=nz(statementMapper.occurredAmount(customerId,start,end));
        BigDecimal received=nz(statementMapper.receivedAmount(customerId,start,end));
        BigDecimal endAmount=begin.add(occurred).subtract(received).setScale(2,RoundingMode.HALF_UP);
        List<Map<String,Object>> orders=statementMapper.periodOrders(customerId,start,end);
        String statementNo=billNoUtil.next(BillPrefix.DZ); String username=currentUsername();
        BizStatement st=new BizStatement();
        st.setStatementNo(statementNo); st.setCustomerId(customerId); st.setPeriod(period);
        st.setBeginAmount(begin.setScale(2,RoundingMode.HALF_UP)); st.setOccurredAmount(occurred.setScale(2,RoundingMode.HALF_UP));
        st.setReceivedAmount(received.setScale(2,RoundingMode.HALF_UP)); st.setEndAmount(endAmount);
        st.setSalesOrderCount(orders.size()); st.setCreateBy(username); st.setUpdateBy(username);
        statementMapper.insert(st);
        List<BizStatementItem> items=new ArrayList<>();
        for(Map<String,Object> o:orders){
            BizStatementItem it=new BizStatementItem();
            it.setStatementId(st.getId()); it.setSalesId(((Number)o.get("sales_id")).longValue());
            it.setOrderNo(String.valueOf(o.get("order_no")));
            it.setDeliverTime(toDate(o.get("deliver_time")));
            it.setReceivableAmount(dec(o.get("receivable_amount")));
            it.setReceivedAmount(dec(o.get("received_amount")));
            it.setUnpaidAmount(dec(o.get("unpaid_amount")));
            items.add(it);
        }
        if(!items.isEmpty()) itemMapper.insertBatch(items);
        st.setItems(items);
        idempotentMapper.updateBizNo(requestNo,statementNo);
        BizOperationLog log=new BizOperationLog(); log.setOperatorId(currentUserId()); log.setBizType("STATEMENT");
        log.setBizNo(statementNo); log.setAction("CREATE");
        log.setDetail("账期 "+period+" 期初 "+st.getBeginAmount()+" 发生 "+occurred+" 收款 "+received+" 期末 "+endAmount);
        logMapper.insert(log);
        return st;
    }
    @Override public List<BizStatement> selectList(BizStatement q){
        if(isSalesmanOnly()) q.setSalesmanId(currentUserId());
        return statementMapper.selectList(q);
    }
    @Override public BizStatement selectById(Long id){
        BizStatement st=statementMapper.selectById(id);
        if(st==null) return null;
        if(isSalesmanOnly()){
            BizCustomer c=customerMapper.selectById(st.getCustomerId());
            if(c==null || !java.util.Objects.equals(c.getSalesmanId(),currentUserId()))
                throw new ServiceException("无权查看该对账单",BizErrorCode.ACCESS_DENIED);
        }
        st.setItems(itemMapper.selectByStatementId(id)); return st;
    }
    @Override public BizStatement selectByCustomerPeriod(Long c,String p){ return statementMapper.selectByCustomerPeriod(c,p); }
    /** MyBatis 对 DATETIME 可能返回 Timestamp / LocalDateTime，统一转 java.util.Date 落库 */
    private java.util.Date toDate(Object v){
        if(v==null) return null;
        if(v instanceof java.util.Date) return (java.util.Date)v;
        if(v instanceof java.time.LocalDateTime) return java.util.Date.from(((java.time.LocalDateTime)v).atZone(java.time.ZoneId.systemDefault()).toInstant());
        if(v instanceof java.time.LocalDate) return java.util.Date.from(((java.time.LocalDate)v).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
        try { return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(String.valueOf(v).replace('T',' ').substring(0,19)); }
        catch(Exception e){ return null; }
    }
    private BigDecimal nz(BigDecimal v){ return v==null?BigDecimal.ZERO:v; }
    private BigDecimal dec(Object v){ return v==null?BigDecimal.ZERO:new BigDecimal(v.toString()).setScale(2,RoundingMode.HALF_UP); }
}
