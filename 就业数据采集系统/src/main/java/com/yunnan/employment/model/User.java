package com.yunnan.employment.model;

import lombok.Data;
import java.util.Date;

/**
 * 系统用户实体类
 */
@Data
public class User {
    private Long id;
    private String username;          // 登录账号
    private String password;          // 登录密码(MD5)
    private String realName;          // 真实姓名
    private String userType;          // 用户类型: ENTERPRISE-企业, CITY-市, PROVINCE-省
    private String regionCode;        // 所属地区编码
    private Long enterpriseId;        // 关联企业ID(企业用户)
    private Integer status;           // 状态: 0-禁用, 1-正常
    private Integer errorCount;       // 连续错误次数
    private Date lockedUntil;         // 锁定截止时间
    private Date createTime;          // 创建时间
    private Date updateTime;          // 更新时间
    private Date lastLoginTime;      // 最后登录时间
    
    // 扩展字段
    private String regionName;        // 地区名称
    private String enterpriseName;    // 企业名称
    
    // 常量定义
    public static final String TYPE_ENTERPRISE = "ENTERPRISE";
    public static final String TYPE_CITY = "CITY";
    public static final String TYPE_PROVINCE = "PROVINCE";
    
    public static final int STATUS_DISABLED = 0;
    public static final int STATUS_NORMAL = 1;
}
