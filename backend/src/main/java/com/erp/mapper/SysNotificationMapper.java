package com.erp.mapper;

import com.erp.entity.SysNotification;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysNotificationMapper {
    int insert(SysNotification entity);
    int updateById(SysNotification entity);
    List<SysNotification> selectByUserId(@Param("userId") Long userId, @Param("isRead") Integer isRead);
    int countUnread(Long userId);
}
