package com.yunnan.employment.model;

import lombok.Data;

/**
 * 原因分类实体类
 */
@Data
public class ReasonCategory {
    private Long id;
    private String reasonCode;         // 原因代码
    private String reasonName;         // 原因名称
    private String superReason;       // 上级原因
    private Integer sortOrder;         // 排序
}
