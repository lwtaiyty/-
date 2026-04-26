package com.yunnan.employment.model;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 就业失业数据填报表实体类
 */
@Data
public class DataReport {
    private Long id;
    private Long enterpriseId;        // 企业ID
    private Long surveyPeriodId;       // 调查期ID
    private Integer archiveEmployment; // 建档期就业人数
    private Integer surveyEmployment;   // 调查期就业人数
    private String otherReason;        // 其他原因说明
    private String mainReason;         // 主要原因
    private String mainReasonDesc;     // 主要原因说明
    private String secondReason;       // 次要原因
    private String secondReasonDesc;   // 次要原因说明
    private String thirdReason;        // 第三原因
    private String thirdReasonDesc;   // 第三原因说明
    private String dataStatus;        // 数据状态
    private Date cityAuditTime;       // 市审核时间
    private Long cityAuditUserId;     // 市审核人
    private String cityRejectReason;  // 市退回原因
    private Date provinceAuditTime;    // 省审核时间
    private Long provinceAuditUserId; // 省审核人
    private String provinceRejectReason;// 省退回原因
    private Date submitTime;          // 提交时间
    private Date createTime;
    private Date updateTime;
    
    // 扩展字段
    private String enterpriseName;     // 企业名称
    private String orgCode;            // 组织机构代码
    private String regionCode;         // 地区编码
    private String regionName;         // 地区名称
    private String periodName;         // 调查期名称
    private List<String> reductionTypes; // 就业人数减少类型(多选)
    
    // 计算属性
    private Integer employmentChange;   // 就业人数变化 = 调查期 - 建档期
    private Double changeRate;         // 变化比例(%)
    
    // 常量定义
    public static final String STATUS_UNSUBMITTED = "UNSUBMITTED";        // 未上报
    public static final String STATUS_REVIEWING = "REVIEWING";           // 审核中
    public static final String STATUS_CITY_APPROVED = "CITY_APPROVED";    // 市已审核
    public static final String STATUS_PROVINCE_APPROVED = "PROVINCE_APPROVED"; // 省已终审
    public static final String STATUS_REJECTED = "REJECTED";              // 已退回
}
