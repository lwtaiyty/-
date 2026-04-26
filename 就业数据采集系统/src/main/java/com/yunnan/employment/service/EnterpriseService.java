package com.yunnan.employment.service;

import com.yunnan.employment.mapper.*;
import com.yunnan.employment.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 企业服务类
 */
@Service
public class EnterpriseService {
    
    @Autowired
    private EnterpriseMapper enterpriseMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private OperationLogMapper operationLogMapper;
    
    /**
     * 根据用户ID获取企业信息
     */
    public Enterprise getEnterpriseByUserId(Long userId) {
        return enterpriseMapper.findByUserId(userId);
    }
    
    /**
     * 根据ID获取企业信息
     */
    public Enterprise getEnterpriseById(Long id) {
        return enterpriseMapper.findById(id);
    }
    
    /**
     * 查询所有企业
     */
    public List<Enterprise> getAllEnterprises() {
        return enterpriseMapper.findAll();
    }
    
    /**
     * 根据地区查询企业
     */
    public List<Enterprise> getEnterprisesByRegion(String regionCode) {
        return enterpriseMapper.findByRegionCode(regionCode);
    }
    
    /**
     * 根据状态查询企业
     */
    public List<Enterprise> getEnterprisesByStatus(String status) {
        return enterpriseMapper.findByStatus(status);
    }
    
    /**
     * 多条件查询企业
     */
    public List<Enterprise> searchEnterprises(Enterprise enterprise) {
        return enterpriseMapper.findByConditions(enterprise);
    }
    
    /**
     * 更新企业信息
     */
    @Transactional
    public Map<String, Object> updateEnterprise(Enterprise enterprise, Long userId, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取当前企业信息
        Enterprise current = enterpriseMapper.findByUserId(userId);
        if (current == null) {
            result.put("success", false);
            result.put("message", "企业信息不存在");
            return result;
        }
        
        // 检查组织机构代码是否被其他企业使用
        if (!current.getOrgCode().equals(enterprise.getOrgCode())) {
            Enterprise exist = enterpriseMapper.findByOrgCode(enterprise.getOrgCode());
            if (exist != null) {
                result.put("success", false);
                result.put("message", "组织机构代码已被其他企业使用");
                return result;
            }
        }
        
        // 更新信息
        enterprise.setId(current.getId());
        enterprise.setStatus(Enterprise.STATUS_PENDING); // 修改后需重新审核
        enterpriseMapper.update(enterprise);
        
        // 记录日志
        User user = userMapper.findById(userId);
        saveLog(user, "企业信息", "修改企业信息: " + enterprise.getEnterpriseName(), ipAddress);
        
        result.put("success", true);
        result.put("message", "企业信息已更新，请等待审核");
        
        return result;
    }
    
    /**
     * 提交备案
     */
    @Transactional
    public Map<String, Object> submitArchive(Long userId, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        Enterprise enterprise = enterpriseMapper.findByUserId(userId);
        if (enterprise == null) {
            result.put("success", false);
            result.put("message", "企业信息不存在");
            return result;
        }
        
        // 更新状态为待审核
        enterprise.setStatus(Enterprise.STATUS_PENDING);
        enterpriseMapper.update(enterprise);
        
        // 记录日志
        User user = userMapper.findById(userId);
        saveLog(user, "备案上报", "提交备案: " + enterprise.getEnterpriseName(), ipAddress);
        
        result.put("success", true);
        result.put("message", "备案已提交，请等待省用户审核");
        
        return result;
    }
    
    /**
     * 省用户审核备案
     */
    @Transactional
    public Map<String, Object> auditArchive(Long enterpriseId, String status, 
                                              String rejectReason, Long auditUserId, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        Enterprise enterprise = enterpriseMapper.findById(enterpriseId);
        if (enterprise == null) {
            result.put("success", false);
            result.put("message", "企业信息不存在");
            return result;
        }
        
        // 更新备案状态
        enterpriseMapper.updateStatus(enterpriseId, status, rejectReason, auditUserId);
        
        // 如果审核通过，更新建档期
        if (Enterprise.STATUS_APPROVED.equals(status)) {
            Enterprise updateEnterprise = new Enterprise();
            updateEnterprise.setId(enterpriseId);
            updateEnterprise.setArchivePeriod("2026年" + 
                new java.text.SimpleDateFormat("MM").format(new java.util.Date()) + "月");
            enterpriseMapper.update(updateEnterprise);
        }
        
        // 记录日志
        User auditUser = userMapper.findById(auditUserId);
        String logMsg = Enterprise.STATUS_APPROVED.equals(status) 
                ? "审核通过: " + enterprise.getEnterpriseName()
                : "审核退回: " + enterprise.getEnterpriseName() + ", 原因: " + rejectReason;
        saveLog(auditUser, "备案审核", logMsg, ipAddress);
        
        result.put("success", true);
        result.put("message", Enterprise.STATUS_APPROVED.equals(status) ? "审核通过" : "已退回");
        
        return result;
    }
    
    /**
     * 创建企业用户
     */
    @Transactional
    public boolean createEnterpriseUser(Enterprise enterprise, User operator, String ipAddress) {
        // 检查组织机构代码
        if (enterpriseMapper.findByOrgCode(enterprise.getOrgCode()) != null) {
            return false;
        }
        
        // 创建用户账号
        User user = new User();
        user.setUsername("ENT" + System.currentTimeMillis());
        user.setPassword("Admin123");
        user.setRealName(enterprise.getContactPerson());
        user.setUserType(User.TYPE_ENTERPRISE);
        user.setRegionCode(enterprise.getRegionCode());
        user.setStatus(User.STATUS_NORMAL);
        
        userMapper.insert(user);
        
        // 关联用户ID
        enterprise.setUserId(user.getId());
        enterprise.setStatus(Enterprise.STATUS_APPROVED); // 直接创建的企业视为已审核
        
        // 保存企业信息
        enterpriseMapper.insert(enterprise);
        
        // 更新用户的企业关联
        user.setEnterpriseId(enterprise.getId());
        userMapper.update(user);
        
        // 记录日志
        saveLog(operator, "企业管理", "创建企业: " + enterprise.getEnterpriseName(), ipAddress);
        
        return true;
    }
    
    /**
     * 获取各地区企业统计
     */
    public List<Enterprise> getRegionStatistics() {
        return enterpriseMapper.countByRegion();
    }
    
    /**
     * 保存操作日志
     */
    private void saveLog(User user, String module, String desc, String ipAddress) {
        if (user == null) return;
        
        OperationLog log = new OperationLog();
        log.setUserId(user.getId());
        log.setUsername(user.getUsername());
        log.setUserType(user.getUserType());
        log.setOperationModule(module);
        log.setOperationType("操作");
        log.setOperationDesc(desc);
        log.setOperationResult(OperationLog.RESULT_SUCCESS);
        log.setIpAddress(ipAddress);
        
        operationLogMapper.insert(log);
    }
}
