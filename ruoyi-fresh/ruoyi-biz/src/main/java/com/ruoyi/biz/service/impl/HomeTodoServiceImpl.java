package com.ruoyi.biz.service.impl;
import java.time.Duration; import java.time.LocalDate; import java.util.ArrayList; import java.util.LinkedHashMap; import java.util.List; import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired; import org.springframework.data.redis.core.StringRedisTemplate; import org.springframework.stereotype.Service;
import com.ruoyi.biz.service.HomeTodoService;
/** 首页待办 Redis Hash：key = biz:home:todo:yyyy-MM-dd，TTL 2 天，同日只写一次（设计文档 10.1） */
@Service
public class HomeTodoServiceImpl implements HomeTodoService {
    @Autowired private StringRedisTemplate redisTemplate;
    private String key(){ return "biz:home:todo:"+LocalDate.now(); }
    @Override public Map<String,Object> todo(){
        Map<Object,Object> raw=redisTemplate.opsForHash().entries(key());
        List<Object> credit=new ArrayList<>(), stock=new ArrayList<>();
        for(Map.Entry<Object,Object> e:raw.entrySet()){
            String k=String.valueOf(e.getKey()), v=String.valueOf(e.getValue());
            Map<String,Object> one=new LinkedHashMap<>(); one.put("key",k); one.put("value",v);
            if(k.startsWith("credit:")) credit.add(one); else if(k.startsWith("stock:")) stock.add(one);
        }
        Map<String,Object> data=new LinkedHashMap<>();
        data.put("date",LocalDate.now().toString()); data.put("creditReminds",credit); data.put("stockWarns",stock);
        return data;
    }
    @Override public void write(String field,String value){
        redisTemplate.opsForHash().put(key(),field,value);
        redisTemplate.expire(key(),Duration.ofDays(2));
    }
}
