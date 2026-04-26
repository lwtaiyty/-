package com.yunnan.employment.model;

import lombok.Data;

/**
 * 减少类型字典实体类
 */
@Data
public class ReductionTypeDict {
    private Long id;
    private String typeCode;           // 类型代码
    private String typeName;           // 类型名称
    private Integer sortOrder;         // 排序
}
