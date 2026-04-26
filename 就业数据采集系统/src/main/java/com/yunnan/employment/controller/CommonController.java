package com.yunnan.employment.controller;

import com.yunnan.employment.model.Notice;
import com.yunnan.employment.model.User;
import com.yunnan.employment.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * 公共控制器
 */
@Controller
@RequestMapping("/common")
public class CommonController {
    
    @Autowired
    private NoticeService noticeService;
    
    /**
     * 通知浏览页面
     */
    @GetMapping("/notice")
    public String noticePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        List<Notice> notices;
        if (User.TYPE_PROVINCE.equals(user.getUserType())) {
            notices = noticeService.getAllPublishedNotices();
        } else if (User.TYPE_CITY.equals(user.getUserType())) {
            notices = noticeService.getNoticesForCity(user.getRegionCode());
        } else {
            notices = noticeService.getNoticesForEnterprise(user.getRegionCode());
        }
        
        model.addAttribute("notices", notices);
        model.addAttribute("user", user);
        
        return "common/notice";
    }
    
    /**
     * 通知详情页面
     */
    @GetMapping("/notice/detail")
    public String noticeDetail(@RequestParam Long id, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        Notice notice = noticeService.getNoticeById(id);
        
        model.addAttribute("notice", notice);
        model.addAttribute("user", user);
        
        return "common/notice-detail";
    }
}
