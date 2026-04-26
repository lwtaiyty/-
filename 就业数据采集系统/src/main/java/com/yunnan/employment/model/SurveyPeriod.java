package com.yunnan.employment.model;

import lombok.Data;
import java.util.Date;

/**
 * 调查期实体类
 */
@Data
public class SurveyPeriod {
    private Long id;
    private String periodName;         // 调查期名称
    private Date startTime;            // 开始时间
    private Date endTime;              // 结束时间
    private String status;             // 状态
    private Long createUserId;        // 创建人ID
    private Date createTime;
    private Date updateTime;
    
    // 常量定义
    public static final String STATUS_ACTIVE = "ACTIVE";     // 进行中
    public static final String STATUS_ENDED = "ENDED";       // 已结束
    public static final String STATUS_UPCOMING = "UPCOMING"; // 未开始
}
