package com.yunnan.employment.model;

import lombok.Data;
import java.util.Date;

/**
 * 操作日志实体类
 */
@Data
public class OperationLog {
    private Long id;
    private Long userId;               // 操作用户ID
    private String username;          // 用户名
    private String userType;          // 用户类型
    private String operationModule;    // 操作模块
    private String operationType;      // 操作类型
    private String operationDesc;      // 操作描述
    private String operationResult;    // 操作结果
    private String ipAddress;         // IP地址
    private String requestParams;     // 请求参数
    private Date createTime;
    
    // 常量定义
    public static final String RESULT_SUCCESS = "SUCCESS";
    public static final String RESULT_FAIL = "FAIL";
}
