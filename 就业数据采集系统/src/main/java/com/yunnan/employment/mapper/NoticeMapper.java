package com.yunnan.employment.mapper;

import com.yunnan.employment.model.Notice;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 通知Mapper接口
 */
@Mapper
public interface NoticeMapper {
    
    /**
     * 根据ID查询
     */
    Notice findById(Long id);
    
    /**
     * 查询所有已发布通知
     */
    List<Notice> findAllPublished();
    
    /**
     * 根据发布人查询
     */
    List<Notice> findByPublishUserId(Long publishUserId);
    
    /**
     * 根据通知级别查询
     */
    List<Notice> findByLevel(String noticeLevel);
    
    /**
     * 根据地区查询(查看权限)
     */
    List<Notice> findByRegionForView(String regionCode);
    
    /**
     * 新增
     */
    @Insert("INSERT INTO notice(title, content, publish_user_id, publish_user_name, publish_user_type, " +
            "region_code, notice_level, status) " +
            "VALUES(#{title}, #{content}, #{publishUserId}, #{publishUserName}, #{publishUserType}, " +
            "#{regionCode}, #{noticeLevel}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Notice notice);
    
    /**
     * 更新
     */
    int update(Notice notice);
    
    /**
     * 删除
     */
    @Delete("DELETE FROM notice WHERE id = #{id}")
    void deleteById(Long id);
}
