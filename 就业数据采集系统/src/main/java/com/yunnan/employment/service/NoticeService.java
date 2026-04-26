package com.yunnan.employment.service;

import com.yunnan.employment.mapper.*;
import com.yunnan.employment.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通知服务类
 */
@Service
public class NoticeService {
    
    @Autowired
    private NoticeMapper noticeMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private OperationLogMapper operationLogMapper;
    
    /**
     * 获取所有已发布通知(公共浏览)
     */
    public List<Notice> getAllPublishedNotices() {
        return noticeMapper.findAllPublished();
    }
    
    /**
     * 获取省用户可见的通知
     */
    public List<Notice> getNoticesForProvince() {
        return noticeMapper.findAllPublished();
    }
    
    /**
     * 获取市用户可见的通知(省级+本市)
     */
    public List<Notice> getNoticesForCity(String regionCode) {
        return noticeMapper.findByRegionForView(regionCode);
    }
    
    /**
     * 获取企业用户可见的通知(省级+本企业所属地区)
     */
    public List<Notice> getNoticesForEnterprise(String regionCode) {
        return noticeMapper.findByRegionForView(regionCode);
    }
    
    /**
     * 获取发布人的所有通知
     */
    public List<Notice> getMyNotices(Long userId) {
        return noticeMapper.findByPublishUserId(userId);
    }
    
    /**
     * 根据ID获取通知
     */
    public Notice getNoticeById(Long id) {
        return noticeMapper.findById(id);
    }
    
    /**
     * 发布通知
     */
    public Map<String, Object> publishNotice(Notice notice, Long userId, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        User user = userMapper.findById(userId);
        
        notice.setPublishUserId(userId);
        notice.setPublishUserName(user.getRealName());
        notice.setPublishUserType(user.getUserType());
        notice.setStatus(Notice.STATUS_PUBLISHED);
        
        // 设置通知级别
        if (User.TYPE_PROVINCE.equals(user.getUserType())) {
            notice.setNoticeLevel(Notice.LEVEL_PROVINCE);
            notice.setRegionCode(null);
        } else if (User.TYPE_CITY.equals(user.getUserType())) {
            notice.setNoticeLevel(Notice.LEVEL_CITY);
            notice.setRegionCode(user.getRegionCode());
        }
        
        noticeMapper.insert(notice);
        
        // 记录日志
        saveLog(user, "通知发布", "发布通知: " + notice.getTitle(), ipAddress);
        
        result.put("success", true);
        result.put("message", "发布成功");
        
        return result;
    }
    
    /**
     * 更新通知
     */
    public Map<String, Object> updateNotice(Notice notice, Long userId, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        Notice existNotice = noticeMapper.findById(notice.getId());
        if (existNotice == null) {
            result.put("success", false);
            result.put("message", "通知不存在");
            return result;
        }
        
        noticeMapper.update(notice);
        
        User user = userMapper.findById(userId);
        saveLog(user, "通知管理", "修改通知: " + notice.getTitle(), ipAddress);
        
        result.put("success", true);
        result.put("message", "修改成功");
        
        return result;
    }
    
    /**
     * 删除通知
     */
    public Map<String, Object> deleteNotice(Long noticeId, Long userId, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        Notice notice = noticeMapper.findById(noticeId);
        if (notice == null) {
            result.put("success", false);
            result.put("message", "通知不存在");
            return result;
        }
        
        noticeMapper.deleteById(noticeId);
        
        User user = userMapper.findById(userId);
        saveLog(user, "通知管理", "删除通知: " + notice.getTitle(), ipAddress);
        
        result.put("success", true);
        result.put("message", "删除成功");
        
        return result;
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
