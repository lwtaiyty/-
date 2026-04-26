package com.yunnan.employment.mapper;

import com.yunnan.employment.model.Region;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 地区编码Mapper接口
 */
@Mapper
public interface RegionMapper {
    
    /**
     * 根据编码查询
     */
    Region findByCode(String regionCode);
    
    /**
     * 查询所有
     */
    List<Region> findAll();
    
    /**
     * 根据层级查询
     */
    List<Region> findByLevel(Integer regionLevel);
    
    /**
     * 根据父级编码查询
     */
    List<Region> findByParentCode(String parentCode);
    
    /**
     * 查询省级(第一级)
     */
    @Select("SELECT * FROM region WHERE parent_code IS NULL ORDER BY sort_order")
    List<Region> findProvinces();
    
    /**
     * 查询地市级
     */
    @Select("SELECT * FROM region WHERE region_level = 1 AND parent_code = '530000' ORDER BY sort_order")
    List<Region> findCities();
}
