package com.yunnan.employment.mapper;

import com.yunnan.employment.model.OperationLog;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 操作日志Mapper接口
 */
@Mapper
public interface OperationLogMapper {
    
    /**
     * 查询所有
     */
    List<OperationLog> findAll();
    
    /**
     * 根据用户ID查询
     */
    List<OperationLog> findByUserId(Long userId);
    
    /**
     * 新增
     */
    @Insert("INSERT INTO operation_log(user_id, username, user_type, operation_module, operation_type, " +
            "operation_desc, operation_result, ip_address, request_params) " +
            "VALUES(#{userId}, #{username}, #{userType}, #{operationModule}, #{operationType}, " +
            "#{operationDesc}, #{operationResult}, #{ipAddress}, #{requestParams})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OperationLog log);
}
