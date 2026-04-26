package com.yunnan.employment.service;

import com.yunnan.employment.mapper.*;
import com.yunnan.employment.model.*;
import com.yunnan.employment.model.DataReport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 数据填报服务类
 */
@Service
public class DataReportService {
    
    @Autowired
    private DataReportMapper dataReportMapper;
    
    @Autowired
    private EnterpriseMapper enterpriseMapper;
    
    @Autowired
    private SurveyPeriodMapper surveyPeriodMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private OperationLogMapper operationLogMapper;
    
    /**
     * 获取当前调查期
     */
    public SurveyPeriod getCurrentPeriod() {
        return surveyPeriodMapper.findCurrentActive();
    }
    
    /**
     * 获取所有调查期
     */
    public List<SurveyPeriod> getAllPeriods() {
        return surveyPeriodMapper.findAll();
    }
    
    /**
     * 获取企业填报数据列表
     */
    public List<DataReport> getEnterpriseReports(Long enterpriseId) {
        List<DataReport> reports = dataReportMapper.findByEnterpriseId(enterpriseId);
        enrichReports(reports);
        return reports;
    }
    
    /**
     * 获取填报详情
     */
    public DataReport getReportById(Long id) {
        DataReport report = dataReportMapper.findById(id);
        if (report != null) {
            enrichReport(report);
            // 获取减少类型(多选)
            List<String> types = dataReportMapper.findReductionTypes(id);
            report.setReductionTypes(types);
        }
        return report;
    }
    
    /**
     * 保存或更新填报数据
     */
    @Transactional
    public Map<String, Object> saveReport(DataReport report, Long userId, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取企业信息
        Enterprise enterprise = enterpriseMapper.findByUserId(userId);
        if (enterprise == null) {
            result.put("success", false);
            result.put("message", "企业信息不存在");
            return result;
        }
        
        // 检查备案状态
        if (!Enterprise.STATUS_APPROVED.equals(enterprise.getStatus())) {
            result.put("success", false);
            result.put("message", "企业备案尚未审核通过，无法填报数据");
            return result;
        }
        
        // 检查调查期
        SurveyPeriod period = surveyPeriodMapper.findById(report.getSurveyPeriodId());
        if (period == null || !SurveyPeriod.STATUS_ACTIVE.equals(period.getStatus())) {
            result.put("success", false);
            result.put("message", "当前不在数据上报期内");
            return result;
        }
        
        // 检查是否已有填报记录
        DataReport existReport = dataReportMapper.findByEnterpriseAndPeriod(
                enterprise.getId(), report.getSurveyPeriodId());
        
        if (existReport != null) {
            // 更新
            report.setId(existReport.getId());
            report.setEnterpriseId(enterprise.getId());
            
            // 如果已上报，不能修改
            if (!DataReport.STATUS_UNSUBMITTED.equals(existReport.getDataStatus()) 
                && !DataReport.STATUS_REJECTED.equals(existReport.getDataStatus())) {
                result.put("success", false);
                result.put("message", "数据已上报或正在审核中，无法修改");
                return result;
            }
            
            dataReportMapper.update(report);
        } else {
            // 新增
            report.setEnterpriseId(enterprise.getId());
            report.setDataStatus(DataReport.STATUS_UNSUBMITTED);
            report.setArchiveEmployment(enterprise.getArchivePeriod() != null 
                    ? report.getArchiveEmployment() : 0);
            dataReportMapper.insert(report);
        }
        
        // 保存减少类型(多选)
        if (report.getReductionTypes() != null && !report.getReductionTypes().isEmpty()) {
            dataReportMapper.deleteReductionTypes(report.getId());
            dataReportMapper.insertReductionTypes(report.getId(), report.getReductionTypes());
        }
        
        // 记录日志
        User user = userMapper.findById(userId);
        saveLog(user, "数据填报", "保存数据: " + period.getPeriodName(), ipAddress);
        
        result.put("success", true);
        result.put("message", "保存成功");
        result.put("reportId", report.getId());
        
        return result;
    }
    
    /**
     * 提交上报
     */
    @Transactional
    public Map<String, Object> submitReport(Long reportId, Long userId, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        DataReport report = dataReportMapper.findById(reportId);
        if (report == null) {
            result.put("success", false);
            result.put("message", "填报记录不存在");
            return result;
        }
        
        // 验证必填项
        if (report.getArchiveEmployment() == null || report.getSurveyEmployment() == null) {
            result.put("success", false);
            result.put("message", "请填写建档期和调查期就业人数");
            return result;
        }
        
        // 如果就业人数减少，需填写原因
        if (report.getSurveyEmployment() < report.getArchiveEmployment()) {
            if (report.getReductionTypes() == null || report.getReductionTypes().isEmpty()) {
                result.put("success", false);
                result.put("message", "就业人数减少时，请选择减少类型");
                return result;
            }
        }
        
        // 提交
        dataReportMapper.submit(reportId);
        
        // 记录日志
        User user = userMapper.findById(userId);
        saveLog(user, "数据上报", "提交数据: " + report.getSurveyEmployment() + "人", ipAddress);
        
        result.put("success", true);
        result.put("message", "提交成功，请等待市用户审核");
        
        return result;
    }
    
    /**
     * 获取市用户待审核列表
     */
    public List<DataReport> getPendingReportsForCity(String regionCode) {
        List<DataReport> reports = dataReportMapper.findPendingByRegion(regionCode);
        enrichReports(reports);
        return reports;
    }
    
    /**
     * 获取省用户待审核列表
     */
    public List<DataReport> getPendingReportsForProvince() {
        List<DataReport> reports = dataReportMapper.findAllPending();
        enrichReports(reports);
        return reports;
    }
    
    /**
     * 获取所有已终审数据
     */
    public List<DataReport> getApprovedReports() {
        List<DataReport> reports = dataReportMapper.findAllApproved();
        enrichReports(reports);
        return reports;
    }
    
    /**
     * 市用户审核通过
     */
    @Transactional
    public Map<String, Object> cityApprove(Long reportId, Long userId, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        dataReportMapper.cityApprove(reportId, userId);
        
        DataReport report = dataReportMapper.findById(reportId);
        User user = userMapper.findById(userId);
        saveLog(user, "数据审核", "市审核通过: " + report.getEnterpriseName(), ipAddress);
        
        result.put("success", true);
        result.put("message", "审核通过");
        
        return result;
    }
    
    /**
     * 市用户审核退回
     */
    @Transactional
    public Map<String, Object> cityReject(Long reportId, String rejectReason, Long userId, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        dataReportMapper.cityReject(reportId, userId, rejectReason);
        
        DataReport report = dataReportMapper.findById(reportId);
        User user = userMapper.findById(userId);
        saveLog(user, "数据审核", "市审核退回: " + report.getEnterpriseName() + ", 原因: " + rejectReason, ipAddress);
        
        result.put("success", true);
        result.put("message", "已退回");
        
        return result;
    }
    
    /**
     * 省用户终审通过
     */
    @Transactional
    public Map<String, Object> provinceApprove(Long reportId, Long userId, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        dataReportMapper.provinceApprove(reportId, userId);
        
        DataReport report = dataReportMapper.findById(reportId);
        User user = userMapper.findById(userId);
        saveLog(user, "数据终审", "省终审通过: " + report.getEnterpriseName(), ipAddress);
        
        result.put("success", true);
        result.put("message", "终审通过");
        
        return result;
    }
    
    /**
     * 省用户终审退回
     */
    @Transactional
    public Map<String, Object> provinceReject(Long reportId, String rejectReason, Long userId, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        dataReportMapper.provinceReject(reportId, userId, rejectReason);
        
        DataReport report = dataReportMapper.findById(reportId);
        User user = userMapper.findById(userId);
        saveLog(user, "数据终审", "省终审退回: " + report.getEnterpriseName() + ", 原因: " + rejectReason, ipAddress);
        
        result.put("success", true);
        result.put("message", "已退回");
        
        return result;
    }
    
    /**
     * 获取汇总数据
     */
    public Map<String, Object> getSummaryData(Long surveyPeriodId) {
        Map<String, Object> summary = new HashMap<>();
        
        List<DataReport> approvedReports = dataReportMapper.findAllApproved();
        if (surveyPeriodId != null) {
            approvedReports.removeIf(r -> !r.getSurveyPeriodId().equals(surveyPeriodId));
        }
        
        int totalEnterprises = approvedReports.size();
        int totalArchiveEmployment = 0;
        int totalSurveyEmployment = 0;
        
        for (DataReport report : approvedReports) {
            totalArchiveEmployment += report.getArchiveEmployment() != null ? report.getArchiveEmployment() : 0;
            totalSurveyEmployment += report.getSurveyEmployment() != null ? report.getSurveyEmployment() : 0;
        }
        
        summary.put("totalEnterprises", totalEnterprises);
        summary.put("totalArchiveEmployment", totalArchiveEmployment);
        summary.put("totalSurveyEmployment", totalSurveyEmployment);
        summary.put("employmentChange", totalSurveyEmployment - totalArchiveEmployment);
        summary.put("changeRate", totalArchiveEmployment > 0 
                ? String.format("%.2f", (double)(totalSurveyEmployment - totalArchiveEmployment) / totalArchiveEmployment * 100) 
                : "0.00");
        
        return summary;
    }
    
    /**
     * 补充报告信息
     */
    private void enrichReport(DataReport report) {
        if (report == null) return;
        
        Enterprise enterprise = enterpriseMapper.findById(report.getEnterpriseId());
        if (enterprise != null) {
            report.setEnterpriseName(enterprise.getEnterpriseName());
            report.setOrgCode(enterprise.getOrgCode());
            report.setRegionCode(enterprise.getRegionCode());
        }
        
        SurveyPeriod period = surveyPeriodMapper.findById(report.getSurveyPeriodId());
        if (period != null) {
            report.setPeriodName(period.getPeriodName());
        }
        
        // 计算属性
        if (report.getArchiveEmployment() != null && report.getSurveyEmployment() != null) {
            report.setEmploymentChange(report.getSurveyEmployment() - report.getArchiveEmployment());
            if (report.getArchiveEmployment() > 0) {
                report.setChangeRate((double) report.getEmploymentChange() / report.getArchiveEmployment() * 100);
            }
        }
    }
    
    private void enrichReports(List<DataReport> reports) {
        for (DataReport report : reports) {
            enrichReport(report);
        }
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
