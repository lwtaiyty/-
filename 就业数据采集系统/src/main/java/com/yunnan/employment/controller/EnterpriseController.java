package com.yunnan.employment.controller;

import com.yunnan.employment.model.*;
import com.yunnan.employment.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 企业用户控制器
 */
@Controller
@RequestMapping("/enterprise")
public class EnterpriseController {
    
    @Autowired
    private EnterpriseService enterpriseService;
    
    @Autowired
    private DataReportService dataReportService;
    
    @Autowired
    private NoticeService noticeService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 企业首页
     */
    @GetMapping("/index")
    public String index(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        Enterprise enterprise = enterpriseService.getEnterpriseByUserId(user.getId());
        
        model.addAttribute("user", user);
        model.addAttribute("enterprise", enterprise);
        
        // 获取当前调查期
        SurveyPeriod currentPeriod = dataReportService.getCurrentPeriod();
        model.addAttribute("currentPeriod", currentPeriod);
        
        // 获取通知
        List<Notice> notices = noticeService.getNoticesForEnterprise(enterprise.getRegionCode());
        model.addAttribute("notices", notices);
        
        return "enterprise/index";
    }
    
    /**
     * 企业信息页面
     */
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        Enterprise enterprise = enterpriseService.getEnterpriseByUserId(user.getId());
        
        model.addAttribute("user", user);
        model.addAttribute("enterprise", enterprise);
        
        return "enterprise/profile";
    }
    
    /**
     * 更新企业信息
     */
    @PostMapping("/profile/update")
    @ResponseBody
    public Map<String, Object> updateProfile(@ModelAttribute Enterprise enterprise,
                                             HttpServletRequest request,
                                             HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        return enterpriseService.updateEnterprise(enterprise, user.getId(), ipAddress);
    }
    
    /**
     * 提交备案
     */
    @PostMapping("/archive/submit")
    @ResponseBody
    public Map<String, Object> submitArchive(HttpServletRequest request, HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        return enterpriseService.submitArchive(user.getId(), ipAddress);
    }
    
    /**
     * 数据填报页面
     */
    @GetMapping("/report")
    public String reportPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        Enterprise enterprise = enterpriseService.getEnterpriseByUserId(user.getId());
        
        model.addAttribute("user", user);
        model.addAttribute("enterprise", enterprise);
        
        // 获取调查期列表
        List<SurveyPeriod> periods = dataReportService.getAllPeriods();
        model.addAttribute("periods", periods);
        
        // 获取填报数据列表
        List<DataReport> reports = dataReportService.getEnterpriseReports(enterprise.getId());
        model.addAttribute("reports", reports);
        
        // 获取当前调查期
        SurveyPeriod currentPeriod = dataReportService.getCurrentPeriod();
        model.addAttribute("currentPeriod", currentPeriod);
        
        return "enterprise/report";
    }
    
    /**
     * 获取填报表单数据
     */
    @GetMapping("/report/form")
    @ResponseBody
    public DataReport getReportForm(@RequestParam Long periodId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        Enterprise enterprise = enterpriseService.getEnterpriseByUserId(user.getId());
        
        DataReport report = dataReportService.getReportById(periodId);
        if (report != null && report.getEnterpriseId().equals(enterprise.getId())) {
            // 获取减少类型
            List<String> types = report.getReductionTypes();
            return report;
        }
        
        // 新建空表单
        report = new DataReport();
        report.setSurveyPeriodId(periodId);
        report.setArchiveEmployment(enterprise.getArchivePeriod() != null ? 500 : 0);
        return report;
    }
    
    /**
     * 保存填报数据
     */
    @PostMapping("/report/save")
    @ResponseBody
    public Map<String, Object> saveReport(@RequestBody DataReport report,
                                          HttpServletRequest request,
                                          HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        return dataReportService.saveReport(report, user.getId(), ipAddress);
    }
    
    /**
     * 提交上报
     */
    @PostMapping("/report/submit")
    @ResponseBody
    public Map<String, Object> submitReport(@RequestParam Long reportId,
                                            HttpServletRequest request,
                                            HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        return dataReportService.submitReport(reportId, user.getId(), ipAddress);
    }
    
    /**
     * 数据查询页面
     */
    @GetMapping("/query")
    public String queryPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        Enterprise enterprise = enterpriseService.getEnterpriseByUserId(user.getId());
        
        model.addAttribute("user", user);
        model.addAttribute("enterprise", enterprise);
        
        // 获取填报数据列表
        List<DataReport> reports = dataReportService.getEnterpriseReports(enterprise.getId());
        model.addAttribute("reports", reports);
        
        return "enterprise/query";
    }
    
    /**
     * 修改密码页面
     */
    @GetMapping("/password")
    public String passwordPage() {
        return "enterprise/password";
    }
    
    /**
     * 处理修改密码
     */
    @PostMapping("/password/change")
    @ResponseBody
    public Map<String, Object> changePassword(@RequestParam String oldPassword,
                                              @RequestParam String newPassword,
                                              HttpServletRequest request,
                                              HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        return userService.changePassword(user.getId(), oldPassword, newPassword, ipAddress);
    }
    
    /**
     * 通知浏览页面
     */
    @GetMapping("/notice")
    public String noticePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        Enterprise enterprise = enterpriseService.getEnterpriseByUserId(user.getId());
        
        List<Notice> notices = noticeService.getNoticesForEnterprise(enterprise.getRegionCode());
        model.addAttribute("notices", notices);
        model.addAttribute("user", user);
        
        return "common/notice";
    }
    
    /**
     * 通知详情
     */
    @GetMapping("/notice/detail")
    public String noticeDetail(@RequestParam Long id, Model model, HttpSession session) {
        Notice notice = noticeService.getNoticeById(id);
        model.addAttribute("notice", notice);
        model.addAttribute("user", session.getAttribute("user"));
        return "common/notice-detail";
    }
    
    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
