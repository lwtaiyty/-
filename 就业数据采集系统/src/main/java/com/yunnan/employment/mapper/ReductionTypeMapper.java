package com.yunnan.employment.mapper;

import com.yunnan.employment.model.ReductionTypeDict;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 减少类型字典Mapper接口
 */
@Mapper
public interface ReductionTypeMapper {
    
    /**
     * 查询所有
     */
    @Select("SELECT * FROM reduction_type_dict ORDER BY sort_order")
    List<ReductionTypeDict> findAll();
    
    /**
     * 根据代码查询
     */
    ReductionTypeDict findByCode(String typeCode);
}
