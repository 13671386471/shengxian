package com.ruoyi.biz.mapper;

import com.ruoyi.biz.domain.entity.BizProduct;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * biz_product Mapper
 */
public interface BizProductMapper
{
    int insert(BizProduct entity);
    BizProduct selectById(Long id);
    List<BizProduct> selectList(BizProduct query);
    int update(BizProduct entity);
    int deleteById(Long id);

    /** 扫码盘点检索：条码精确 / 名称或拼音码模糊 */
    java.util.List<com.ruoyi.biz.domain.entity.BizProduct> selectByKeyword(
        @org.apache.ibatis.annotations.Param("keyword") String keyword);

    BizProduct selectByBarcode(@Param("barcode") String barcode);
}
