package com.yunnan.employment.mapper;

import com.yunnan.employment.model.ReasonCategory;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 原因分类Mapper接口
 */
@Mapper
public interface ReasonCategoryMapper {
    
    /**
     * 查询所有
     */
    List<ReasonCategory> findAll();
    
    /**
     * 根据父级原因查询
     */
    List<ReasonCategory> findBySuperReason(String superReason);
    
    /**
     * 查询顶级原因(无父级)
     */
    @Select("SELECT * FROM reason_category WHERE super_reason = '无' ORDER BY sort_order")
    List<ReasonCategory> findTopLevel();
}
