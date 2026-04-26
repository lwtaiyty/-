package com.yunnan.employment.model;

import lombok.Data;

/**
 * 地区编码实体类
 */
@Data
public class Region {
    private Long id;
    private String regionCode;         // 地区编码
    private String regionName;         // 地区名称
    private String parentCode;         // 父级编码
    private Integer regionLevel;       // 层级
    private Integer sortOrder;         // 排序
}
