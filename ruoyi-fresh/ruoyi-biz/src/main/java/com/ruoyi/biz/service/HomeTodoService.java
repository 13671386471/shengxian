package com.ruoyi.biz.service;
import java.util.Map;
/** 首页待办（Redis Hash 按日期，TTL 2 天，天然同日去重） */
public interface HomeTodoService {
    Map<String,Object> todo();
    void write(String field,String value);
}
