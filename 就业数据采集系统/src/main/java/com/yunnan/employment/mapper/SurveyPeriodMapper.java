package com.yunnan.employment.mapper;

import com.yunnan.employment.model.SurveyPeriod;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 调查期Mapper接口
 */
@Mapper
public interface SurveyPeriodMapper {
    
    /**
     * 根据ID查询
     */
    SurveyPeriod findById(Long id);
    
    /**
     * 查询所有
     */
    List<SurveyPeriod> findAll();
    
    /**
     * 根据状态查询
     */
    List<SurveyPeriod> findByStatus(String status);
    
    /**
     * 查询当前进行中的调查期
     */
    SurveyPeriod findCurrentActive();
    
    /**
     * 新增
     */
    @Insert("INSERT INTO survey_period(period_name, start_time, end_time, status, create_user_id) " +
            "VALUES(#{periodName}, #{startTime}, #{endTime}, #{status}, #{createUserId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SurveyPeriod period);
    
    /**
     * 更新
     */
    int update(SurveyPeriod period);
}
