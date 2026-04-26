package com.yunnan.employment.model;

import lombok.Data;
import java.util.Date;

/**
 * 企业备案信息实体类
 */
@Data
public class Enterprise {
    private Long id;
    private Long userId;              // 关联用户ID
    private String orgCode;            // 组织机构代码
    private String enterpriseName;     // 企业名称
    private String enterpriseNature;   // 企业性质
    private String industry;           // 所属行业
    private String mainBusiness;       // 主要经营业务
    private String contactPerson;      // 联系人
    private String contactAddress;     // 联系地址
    private String postalCode;         // 邮政编码
    private String phone;              // 联系电话
    private String fax;               // 传真
    private String email;              // 电子邮箱
    private String regionCode;         // 所属地区编码
    private String archivePeriod;     // 建档期
    private String status;             // 备案状态
    private String rejectReason;       // 退回原因
    private Date createTime;
    private Date updateTime;
    private Date auditTime;           // 审核时间
    private Long auditUserId;         // 审核人ID
    
    // 扩展字段
    private String regionName;         // 地区名称
    private String auditUserName;      // 审核人姓名
    
    // 常量定义
    public static final String STATUS_PENDING = "PENDING";          // 待审核
    public static final String STATUS_APPROVED = "APPROVED";       // 已通过
    public static final String STATUS_REJECTED = "REJECTED";        // 已退回
}
