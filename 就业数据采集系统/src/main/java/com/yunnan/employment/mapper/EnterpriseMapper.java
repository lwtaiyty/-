package com.yunnan.employment.mapper;

import com.yunnan.employment.model.Enterprise;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 企业Mapper接口
 */
@Mapper
public interface EnterpriseMapper {
    
    /**
     * 根据ID查询企业
     */
    Enterprise findById(Long id);
    
    /**
     * 根据用户ID查询企业
     */
    Enterprise findByUserId(Long userId);
    
    /**
     * 根据组织机构代码查询
     */
    Enterprise findByOrgCode(String orgCode);
    
    /**
     * 查询所有企业
     */
    List<Enterprise> findAll();
    
    /**
     * 根据地区查询企业
     */
    List<Enterprise> findByRegionCode(String regionCode);
    
    /**
     * 根据状态查询企业
     */
    List<Enterprise> findByStatus(String status);
    
    /**
     * 多条件查询企业
     */
    List<Enterprise> findByConditions(Enterprise enterprise);
    
    /**
     * 新增企业
     */
    @Insert("INSERT INTO enterprise(user_id, org_code, enterprise_name, enterprise_nature, industry, " +
            "main_business, contact_person, contact_address, postal_code, phone, fax, email, " +
            "region_code, archive_period, status) " +
            "VALUES(#{userId}, #{orgCode}, #{enterpriseName}, #{enterpriseNature}, #{industry}, " +
            "#{mainBusiness}, #{contactPerson}, #{contactAddress}, #{postalCode}, #{phone}, #{fax}, " +
            "#{email}, #{regionCode}, #{archivePeriod}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Enterprise enterprise);
    
    /**
     * 更新企业
     */
    int update(Enterprise enterprise);
    
    /**
     * 更新备案状态
     */
    @Update("UPDATE enterprise SET status = #{status}, reject_reason = #{rejectReason}, " +
            "audit_time = NOW(), audit_user_id = #{auditUserId} WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") String status, 
                     @Param("rejectReason") String rejectReason, @Param("auditUserId") Long auditUserId);
    
    /**
     * 统计各地区企业数量
     */
    List<Enterprise> countByRegion();
}
