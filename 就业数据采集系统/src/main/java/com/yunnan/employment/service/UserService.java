package com.yunnan.employment.service;

import com.yunnan.employment.mapper.*;
import com.yunnan.employment.model.*;
import com.yunnan.employment.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户服务类
 */
@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private OperationLogMapper operationLogMapper;
    
    /**
     * 用户登录
     */
    @Transactional
    public Map<String, Object> login(String username, String password, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        User user = userMapper.findByUsername(username);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }
        
        // 检查账号状态
        if (user.getStatus() == User.STATUS_DISABLED) {
            result.put("success", false);
            result.put("message", "账号已被禁用");
            return result;
        }
        
        // 检查是否锁定
        if (user.getLockedUntil() != null && user.getLockedUntil().after(new Date())) {
            result.put("success", false);
            result.put("message", "账号已被锁定，请30分钟后再试");
            return result;
        }
        
        // 验证密码
        String encryptedPassword = PasswordUtil.md5(password);
        if (!encryptedPassword.equals(user.getPassword())) {
            userMapper.incrementErrorCount(user.getId());
            user = userMapper.findById(user.getId());
            
            // 连续5次错误，锁定账号
            if (user.getErrorCount() >= 5) {
                userMapper.lockAccount(user.getId());
                result.put("success", false);
                result.put("message", "连续5次密码错误，账号已被锁定30分钟");
            } else {
                result.put("success", false);
                result.put("message", "密码错误，剩余" + (5 - user.getErrorCount()) + "次机会");
            }
            return result;
        }
        
        // 登录成功
        userMapper.updateLoginInfo(user.getId());
        
        result.put("success", true);
        result.put("message", "登录成功");
        result.put("user", user);
        
        // 记录日志
        saveLog(user, "登录", "登录成功", ipAddress);
        
        return result;
    }
    
    /**
     * 修改密码
     */
    @Transactional
    public Map<String, Object> changePassword(Long userId, String oldPassword, String newPassword, String ipAddress) {
        Map<String, Object> result = new HashMap<>();
        
        // 验证旧密码
        User user = userMapper.findById(userId);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }
        
        String encryptedOld = PasswordUtil.md5(oldPassword);
        if (!encryptedOld.equals(user.getPassword())) {
            result.put("success", false);
            result.put("message", "原密码错误");
            return result;
        }
        
        // 验证新密码格式
        if (newPassword.length() < 8) {
            result.put("success", false);
            result.put("message", "新密码长度不能少于8位");
            return result;
        }
        
        // 修改密码
        String encryptedNew = PasswordUtil.md5(newPassword);
        int rows = userMapper.changePassword(userId, encryptedOld, encryptedNew);
        
        if (rows > 0) {
            result.put("success", true);
            result.put("message", "密码修改成功");
            saveLog(user, "密码修改", "密码修改成功", ipAddress);
        } else {
            result.put("success", false);
            result.put("message", "密码修改失败");
        }
        
        return result;
    }
    
    /**
     * 根据ID获取用户
     */
    public User getUserById(Long id) {
        return userMapper.findById(id);
    }
    
    /**
     * 根据用户名获取用户
     */
    public User getUserByUsername(String username) {
        return userMapper.findByUsername(username);
    }
    
    /**
     * 查询所有用户
     */
    public List<User> getAllUsers() {
        return userMapper.findAll();
    }
    
    /**
     * 根据用户类型查询
     */
    public List<User> getUsersByType(String userType) {
        return userMapper.findByUserType(userType);
    }
    
    /**
     * 创建用户
     */
    @Transactional
    public boolean createUser(User user, Long operatorId, String ipAddress) {
        // 检查用户名是否已存在
        if (userMapper.findByUsername(user.getUsername()) != null) {
            return false;
        }
        
        // 加密密码
        user.setPassword(PasswordUtil.md5(user.getPassword()));
        user.setStatus(User.STATUS_NORMAL);
        user.setErrorCount(0);
        
        int rows = userMapper.insert(user);
        
        if (rows > 0) {
            User operator = userMapper.findById(operatorId);
            saveLog(operator, "用户管理", "创建用户: " + user.getUsername(), ipAddress);
            return true;
        }
        
        return false;
    }
    
    /**
     * 解锁账号
     */
    @Transactional
    public void unlockAccount(Long userId, Long operatorId, String ipAddress) {
        userMapper.unlockAccount(userId);
        
        User operator = userMapper.findById(operatorId);
        User user = userMapper.findById(userId);
        saveLog(operator, "用户管理", "解锁账号: " + user.getUsername(), ipAddress);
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
        log.setOperationType("登录");
        log.setOperationDesc(desc);
        log.setOperationResult(OperationLog.RESULT_SUCCESS);
        log.setIpAddress(ipAddress);
        
        operationLogMapper.insert(log);
    }
    
    /**
     * 获取操作日志
     */
    public List<OperationLog> getOperationLogs() {
        return operationLogMapper.findAll();
    }
}
