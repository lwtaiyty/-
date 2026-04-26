package com.yunnan.employment.controller;

import com.yunnan.employment.mapper.*;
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
 * 省用户控制器
 */
@Controller
@RequestMapping("/province")
public class ProvinceController {
    
    @Autowired
    private EnterpriseService enterpriseService;
    
    @Autowired
    private DataReportService dataReportService;
    
    @Autowired
    private NoticeService noticeService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private RegionMapper regionMapper;
    
    @Autowired
    private ReasonCategoryMapper reasonCategoryMapper;
    
    @Autowired
    private ReductionTypeMapper reductionTypeMapper;
    
    /**
     * 省用户首页
     */
    @GetMapping("/index")
    public String index(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        model.addAttribute("user", user);
        
        // 获取统计数据
        List<Enterprise> allEnterprises = enterpriseService.getAllEnterprises();
        List<DataReport> pendingReports = dataReportService.getPendingReportsForProvince();
        List<DataReport> approvedReports = dataReportService.getApprovedReports();
        
        model.addAttribute("enterpriseCount", allEnterprises.size());
        model.addAttribute("pendingCount", pendingReports.size());
        model.addAttribute("approvedCount", approvedReports.size());
        
        // 获取通知
        List<Notice> notices = noticeService.getAllPublishedNotices();
        model.addAttribute("recentNotices", notices.size() > 5 ? notices.subList(0, 5) : notices);
        
        // 获取操作日志
        List<OperationLog> logs = userService.getOperationLogs();
        model.addAttribute("recentLogs", logs.size() > 10 ? logs.subList(0, 10) : logs);
        
        return "province/index";
    }
    
    /**
     * 企业备案管理页面
     */
    @GetMapping("/enterprise")
    public String enterprisePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        model.addAttribute("user", user);
        
        // 获取所有待审核企业
        List<Enterprise> pendingEnterprises = enterpriseService.getEnterprisesByStatus(Enterprise.STATUS_PENDING);
        List<Enterprise> allEnterprises = enterpriseService.getAllEnterprises();
        
        model.addAttribute("pendingEnterprises", pendingEnterprises);
        model.addAttribute("allEnterprises", allEnterprises);
        
        // 获取地区列表
        List<Region> regions = regionMapper.findCities();
        model.addAttribute("regions", regions);
        
        return "province/enterprise";
    }
    
    /**
     * 审核企业备案
     */
    @PostMapping("/enterprise/audit")
    @ResponseBody
    public Map<String, Object> auditEnterprise(@RequestParam Long enterpriseId,
                                                @RequestParam String status,
                                                @RequestParam(required = false) String rejectReason,
                                                HttpServletRequest request,
                                                HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        return enterpriseService.auditArchive(enterpriseId, status, rejectReason, user.getId(), ipAddress);
    }
    
    /**
     * 企业查询页面
     */
    @GetMapping("/enterprise/search")
    public String enterpriseSearchPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        model.addAttribute("user", user);
        
        // 获取地区列表
        List<Region> regions = regionMapper.findCities();
        model.addAttribute("regions", regions);
        
        return "province/enterprise-search";
    }
    
    /**
     * 查询企业
     */
    @PostMapping("/enterprise/search")
    @ResponseBody
    public List<Enterprise> searchEnterprise(@RequestBody Enterprise enterprise) {
        return enterpriseService.searchEnterprises(enterprise);
    }
    
    /**
     * 报表管理页面
     */
    @GetMapping("/report")
    public String reportPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        model.addAttribute("user", user);
        
        // 获取所有待终审数据
        List<DataReport> pendingReports = dataReportService.getPendingReportsForProvince();
        model.addAttribute("pendingReports", pendingReports);
        
        // 获取调查期列表
        List<SurveyPeriod> periods = dataReportService.getAllPeriods();
        model.addAttribute("periods", periods);
        
        return "province/report";
    }
    
    /**
     * 终审通过
     */
    @PostMapping("/report/approve")
    @ResponseBody
    public Map<String, Object> provinceApprove(@RequestParam Long reportId,
                                                 HttpServletRequest request,
                                                 HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        return dataReportService.provinceApprove(reportId, user.getId(), ipAddress);
    }
    
    /**
     * 终审退回
     */
    @PostMapping("/report/reject")
    @ResponseBody
    public Map<String, Object> provinceReject(@RequestParam Long reportId,
                                               @RequestParam String rejectReason,
                                               HttpServletRequest request,
                                               HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        return dataReportService.provinceReject(reportId, rejectReason, user.getId(), ipAddress);
    }
    
    /**
     * 数据汇总页面
     */
    @GetMapping("/summary")
    public String summaryPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        model.addAttribute("user", user);
        
        // 获取汇总数据
        Map<String, Object> summary = dataReportService.getSummaryData(null);
        model.addAttribute("summary", summary);
        
        // 获取调查期列表
        List<SurveyPeriod> periods = dataReportService.getAllPeriods();
        model.addAttribute("periods", periods);
        
        return "province/summary";
    }
    
    /**
     * 多维分析页面
     */
    @GetMapping("/analysis")
    public String analysisPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        model.addAttribute("user", user);
        
        // 获取已终审数据
        List<DataReport> approvedReports = dataReportService.getApprovedReports();
        model.addAttribute("reports", approvedReports);
        
        // 获取地区列表
        List<Region> regions = regionMapper.findCities();
        model.addAttribute("regions", regions);
        
        // 获取原因分类
        List<ReasonCategory> reasons = reasonCategoryMapper.findTopLevel();
        model.addAttribute("reasons", reasons);
        
        return "province/analysis";
    }
    
    /**
     * 图表分析页面
     */
    @GetMapping("/chart")
    public String chartPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        model.addAttribute("user", user);
        
        // 获取调查期列表
        List<SurveyPeriod> periods = dataReportService.getAllPeriods();
        model.addAttribute("periods", periods);
        
        // 获取地区列表
        List<Region> regions = regionMapper.findCities();
        model.addAttribute("regions", regions);
        
        return "province/chart";
    }
    
    /**
     * 通知管理页面
     */
    @GetMapping("/notice")
    public String noticePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        List<Notice> notices = noticeService.getMyNotices(user.getId());
        model.addAttribute("notices", notices);
        model.addAttribute("user", user);
        
        return "province/notice";
    }
    
    /**
     * 发布通知
     */
    @PostMapping("/notice/publish")
    @ResponseBody
    public Map<String, Object> publishNotice(@ModelAttribute Notice notice,
                                              HttpServletRequest request,
                                              HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        return noticeService.publishNotice(notice, user.getId(), ipAddress);
    }
    
    /**
     * 浏览通知页面
     */
    @GetMapping("/notice/browse")
    public String browseNoticePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        List<Notice> notices = noticeService.getAllPublishedNotices();
        model.addAttribute("notices", notices);
        model.addAttribute("user", user);
        
        return "common/notice";
    }
    
    /**
     * 系统管理页面
     */
    @GetMapping("/system")
    public String systemPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        return "province/system";
    }
    
    /**
     * 用户管理页面
     */
    @GetMapping("/system/user")
    public String userManagePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        
        List<User> allUsers = userService.getAllUsers();
        model.addAttribute("users", allUsers);
        
        List<Region> regions = regionMapper.findCities();
        model.addAttribute("regions", regions);
        
        return "province/user-manage";
    }
    
    /**
     * 创建用户
     */
    @PostMapping("/system/user/create")
    @ResponseBody
    public Map<String, Object> createUser(@ModelAttribute User newUser,
                                          HttpServletRequest request,
                                          HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        Map<String, Object> result = new HashMap<>();
        if (userService.createUser(newUser, user.getId(), ipAddress)) {
            result.put("success", true);
            result.put("message", "创建成功");
        } else {
            result.put("success", false);
            result.put("message", "用户名已存在或创建失败");
        }
        
        return result;
    }
    
    /**
     * 解锁账号
     */
    @PostMapping("/system/user/unlock")
    @ResponseBody
    public Map<String, Object> unlockUser(@RequestParam Long userId,
                                           HttpServletRequest request,
                                           HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        userService.unlockAccount(userId, user.getId(), ipAddress);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "解锁成功");
        
        return result;
    }
    
    /**
     * 调查期管理页面
     */
    @GetMapping("/system/period")
    public String periodManagePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        
        List<SurveyPeriod> periods = dataReportService.getAllPeriods();
        model.addAttribute("periods", periods);
        
        return "province/period-manage";
    }
    
    /**
     * 操作日志页面
     */
    @GetMapping("/log")
    public String logPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        
        List<OperationLog> logs = userService.getOperationLogs();
        model.addAttribute("logs", logs);
        
        return "province/log";
    }
    
    /**
     * 修改密码页面
     */
    @GetMapping("/password")
    public String passwordPage() {
        return "province/password";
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
     * 获取地区列表
     */
    @GetMapping("/region/list")
    @ResponseBody
    public List<Region> getRegionList() {
        return regionMapper.findCities();
    }
    
    /**
     * 获取原因分类
     */
    @GetMapping("/reason/list")
    @ResponseBody
    public List<ReasonCategory> getReasonList() {
        return reasonCategoryMapper.findTopLevel();
    }
    
    /**
     * 获取减少类型字典
     */
    @GetMapping("/reductionType/list")
    @ResponseBody
    public List<ReductionTypeDict> getReductionTypeList() {
        return reductionTypeMapper.findAll();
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
