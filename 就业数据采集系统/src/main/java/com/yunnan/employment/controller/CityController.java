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
 * 市用户控制器
 */
@Controller
@RequestMapping("/city")
public class CityController {
    
    @Autowired
    private DataReportService dataReportService;
    
    @Autowired
    private NoticeService noticeService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 市用户首页
     */
    @GetMapping("/index")
    public String index(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        model.addAttribute("user", user);
        
        // 获取待审核数据数量
        List<DataReport> pendingReports = dataReportService.getPendingReportsForCity(user.getRegionCode());
        model.addAttribute("pendingCount", pendingReports.size());
        
        // 获取通知
        List<Notice> notices = noticeService.getNoticesForCity(user.getRegionCode());
        model.addAttribute("notices", notices);
        
        return "city/index";
    }
    
    /**
     * 数据审核页面
     */
    @GetMapping("/audit")
    public String auditPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        model.addAttribute("user", user);
        
        // 获取待审核数据
        List<DataReport> pendingReports = dataReportService.getPendingReportsForCity(user.getRegionCode());
        model.addAttribute("reports", pendingReports);
        
        return "city/audit";
    }
    
    /**
     * 审核详情
     */
    @GetMapping("/audit/detail")
    public String auditDetail(@RequestParam Long id, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        DataReport report = dataReportService.getReportById(id);
        
        model.addAttribute("user", user);
        model.addAttribute("report", report);
        
        return "city/audit-detail";
    }
    
    /**
     * 审核通过
     */
    @PostMapping("/audit/approve")
    @ResponseBody
    public Map<String, Object> approve(@RequestParam Long reportId,
                                        HttpServletRequest request,
                                        HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        return dataReportService.cityApprove(reportId, user.getId(), ipAddress);
    }
    
    /**
     * 审核退回
     */
    @PostMapping("/audit/reject")
    @ResponseBody
    public Map<String, Object> reject(@RequestParam Long reportId,
                                       @RequestParam String rejectReason,
                                       HttpServletRequest request,
                                       HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        return dataReportService.cityReject(reportId, rejectReason, user.getId(), ipAddress);
    }
    
    /**
     * 通知发布页面
     */
    @GetMapping("/notice")
    public String noticePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        List<Notice> notices = noticeService.getMyNotices(user.getId());
        model.addAttribute("notices", notices);
        model.addAttribute("user", user);
        
        return "city/notice";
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
     * 删除通知
     */
    @PostMapping("/notice/delete")
    @ResponseBody
    public Map<String, Object> deleteNotice(@RequestParam Long noticeId,
                                             HttpServletRequest request,
                                             HttpSession session) {
        User user = (User) session.getAttribute("user");
        String ipAddress = getClientIp(request);
        
        return noticeService.deleteNotice(noticeId, user.getId(), ipAddress);
    }
    
    /**
     * 浏览通知页面
     */
    @GetMapping("/notice/browse")
    public String browseNoticePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        List<Notice> notices = noticeService.getNoticesForCity(user.getRegionCode());
        model.addAttribute("notices", notices);
        model.addAttribute("user", user);
        
        return "common/notice";
    }
    
    /**
     * 修改密码页面
     */
    @GetMapping("/password")
    public String passwordPage() {
        return "city/password";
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
