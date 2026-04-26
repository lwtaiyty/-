package com.yunnan.employment.mapper;

import com.yunnan.employment.model.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {
    
    /**
     * 根据用户名查询用户
     */
    User findByUsername(String username);
    
    /**
     * 根据ID查询用户
     */
    User findById(Long id);
    
    /**
     * 查询所有用户
     */
    List<User> findAll();
    
    /**
     * 根据用户类型查询用户
     */
    List<User> findByUserType(String userType);
    
    /**
     * 根据地区查询用户
     */
    List<User> findByRegionCode(String regionCode);
    
    /**
     * 新增用户
     */
    @Insert("INSERT INTO sys_user(username, password, real_name, user_type, region_code, enterprise_id, status) " +
            "VALUES(#{username}, #{password}, #{realName}, #{userType}, #{regionCode}, #{enterpriseId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
    
    /**
     * 更新用户
     */
    int update(User user);
    
    /**
     * 更新登录信息
     */
    @Update("UPDATE sys_user SET last_login_time = NOW(), error_count = 0 WHERE id = #{id}")
    void updateLoginInfo(Long id);
    
    /**
     * 增加错误次数
     */
    @Update("UPDATE sys_user SET error_count = error_count + 1 WHERE id = #{id}")
    void incrementErrorCount(Long id);
    
    /**
     * 锁定账号
     */
    @Update("UPDATE sys_user SET locked_until = DATE_ADD(NOW(), INTERVAL 30 MINUTE) WHERE id = #{id}")
    void lockAccount(Long id);
    
    /**
     * 解锁账号
     */
    @Update("UPDATE sys_user SET error_count = 0, locked_until = NULL WHERE id = #{id}")
    void unlockAccount(Long id);
    
    /**
     * 修改密码
     */
    @Update("UPDATE sys_user SET password = #{newPassword} WHERE id = #{id} AND password = #{oldPassword}")
    int changePassword(@Param("id") Long id, @Param("oldPassword") String oldPassword, @Param("newPassword") String newPassword);
}
