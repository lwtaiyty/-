package com.yunnan.employment.controller;

import com.yunnan.employment.model.User;
import com.yunnan.employment.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Map;

/**
 * 登录控制器
 */
@Controller
public class LoginController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 登录页面
     */
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
    
    /**
     * 处理登录
     */
    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpServletRequest request,
                          Model model) {
        String ipAddress = getClientIp(request);
        
        Map<String, Object> result = userService.login(username, password, ipAddress);
        
        if ((boolean) result.get("success")) {
            User user = (User) result.get("user");
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            session.setAttribute("userType", user.getUserType());
            session.setAttribute("userId", user.getId());
            
            // 根据用户类型跳转到不同页面
            return "redirect:/" + getRedirectPath(user.getUserType());
        } else {
            model.addAttribute("error", result.get("message"));
            return "login";
        }
    }
    
    /**
     * 退出登录
     */
    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login";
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
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
    
    /**
     * 根据用户类型获取跳转路径
     */
    private String getRedirectPath(String userType) {
        switch (userType) {
            case User.TYPE_ENTERPRISE:
                return "enterprise/index";
            case User.TYPE_CITY:
                return "city/index";
            case User.TYPE_PROVINCE:
                return "province/index";
            default:
                return "login";
        }
    }
}
