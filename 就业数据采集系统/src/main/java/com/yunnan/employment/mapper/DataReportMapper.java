package com.yunnan.employment.mapper;

import com.yunnan.employment.model.DataReport;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 数据填报表Mapper接口
 */
@Mapper
public interface DataReportMapper {
    
    /**
     * 根据ID查询
     */
    DataReport findById(Long id);
    
    /**
     * 根据企业和调查期查询
     */
    DataReport findByEnterpriseAndPeriod(@Param("enterpriseId") Long enterpriseId, 
                                          @Param("surveyPeriodId") Long surveyPeriodId);
    
    /**
     * 根据企业ID查询
     */
    List<DataReport> findByEnterpriseId(Long enterpriseId);
    
    /**
     * 根据调查期查询
     */
    List<DataReport> findBySurveyPeriodId(Long surveyPeriodId);
    
    /**
     * 根据数据状态查询
     */
    List<DataReport> findByDataStatus(String dataStatus);
    
    /**
     * 根据地区查询待审核数据(市用户)
     */
    List<DataReport> findPendingByRegion(String regionCode);
    
    /**
     * 查询所有待终审数据(省用户)
     */
    List<DataReport> findAllPending();
    
    /**
     * 查询所有已终审数据
     */
    List<DataReport> findAllApproved();
    
    /**
     * 多条件查询
     */
    List<DataReport> findByConditions(DataReport report);
    
    /**
     * 新增
     */
    @Insert("INSERT INTO data_report(enterprise_id, survey_period_id, archive_employment, survey_employment, " +
            "other_reason, main_reason, main_reason_desc, second_reason, second_reason_desc, " +
            "third_reason, third_reason_desc, data_status, submit_time) " +
            "VALUES(#{enterpriseId}, #{surveyPeriodId}, #{archiveEmployment}, #{surveyEmployment}, " +
            "#{otherReason}, #{mainReason}, #{mainReasonDesc}, #{secondReason}, #{secondReasonDesc}, " +
            "#{thirdReason}, #{thirdReasonDesc}, #{dataStatus}, #{submitTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DataReport report);
    
    /**
     * 更新
     */
    int update(DataReport report);
    
    /**
     * 提交上报
     */
    @Update("UPDATE data_report SET data_status = 'REVIEWING', submit_time = NOW() WHERE id = #{id}")
    void submit(Long id);
    
    /**
     * 市审核通过
     */
    @Update("UPDATE data_report SET data_status = 'CITY_APPROVED', city_audit_time = NOW(), " +
            "city_audit_user_id = #{auditUserId} WHERE id = #{id}")
    void cityApprove(@Param("id") Long id, @Param("auditUserId") Long auditUserId);
    
    /**
     * 市审核退回
     */
    @Update("UPDATE data_report SET data_status = 'REJECTED', city_audit_time = NOW(), " +
            "city_audit_user_id = #{auditUserId}, city_reject_reason = #{rejectReason} WHERE id = #{id}")
    void cityReject(@Param("id") Long id, @Param("auditUserId") Long auditUserId, 
                   @Param("rejectReason") String rejectReason);
    
    /**
     * 省审核通过
     */
    @Update("UPDATE data_report SET data_status = 'PROVINCE_APPROVED', province_audit_time = NOW(), " +
            "province_audit_user_id = #{auditUserId} WHERE id = #{id}")
    void provinceApprove(@Param("id") Long id, @Param("auditUserId") Long auditUserId);
    
    /**
     * 省审核退回
     */
    @Update("UPDATE data_report SET data_status = 'REJECTED', province_audit_time = NOW(), " +
            "province_audit_user_id = #{auditUserId}, province_reject_reason = #{rejectReason} WHERE id = #{id}")
    void provinceReject(@Param("id") Long id, @Param("auditUserId") Long auditUserId,
                       @Param("rejectReason") String rejectReason);
    
    /**
     * 删除
     */
    @Delete("DELETE FROM data_report WHERE id = #{id}")
    void deleteById(Long id);
    
    /**
     * 批量插入减少类型
     */
    void insertReductionTypes(@Param("reportId") Long reportId, @Param("types") List<String> types);
    
    /**
     * 查询减少类型
     */
    List<String> findReductionTypes(Long reportId);
    
    /**
     * 删除减少类型
     */
    @Delete("DELETE FROM reduction_type WHERE report_id = #{reportId}")
    void deleteReductionTypes(Long reportId);
}
