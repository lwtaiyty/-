package com.yunnan.employment.model;

import lombok.Data;
import java.util.Date;

/**
 * 通知公告实体类
 */
@Data
public class Notice {
    private Long id;
    private String title;               // 通知标题
    private String content;            // 通知内容
    private Long publishUserId;        // 发布人ID
    private String publishUserName;   // 发布人姓名
    private String publishUserType;    // 发布人类型
    private String regionCode;         // 发布单位所属地区
    private String noticeLevel;       // 通知级别
    private String status;             // 状态
    private Date createTime;
    private Date updateTime;
    
    // 常量定义
    public static final String LEVEL_PROVINCE = "PROVINCE"; // 省级
    public static final String LEVEL_CITY = "CITY";         // 市级
    public static final String STATUS_PUBLISHED = "PUBLISHED"; // 已发布
    public static final String STATUS_DRAFT = "DRAFT";       // 草稿
    public static final String STATUS_DELETED = "DELETED";  // 已删除
}
