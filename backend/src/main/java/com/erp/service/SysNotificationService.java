package com.erp.service;

import com.erp.entity.SysNotification;
import com.erp.mapper.SysNotificationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysNotificationService {

    @Autowired
    private SysNotificationMapper sysNotificationMapper;

    public List<SysNotification> listByUser(Long userId, Integer isRead) {
        return sysNotificationMapper.selectByUserId(userId, isRead);
    }

    public int countUnread(Long userId) {
        return sysNotificationMapper.countUnread(userId);
    }

    public void read(Long id) {
        sysNotificationMapper.updateById(new SysNotification() {{ setId(id); }});
    }
}
