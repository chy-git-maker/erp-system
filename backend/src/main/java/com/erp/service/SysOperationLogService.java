package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.SysOperationLog;
import com.erp.mapper.SysOperationLogMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysOperationLogService {

    @Autowired
    private SysOperationLogMapper sysOperationLogMapper;

    public PageResult<SysOperationLog> page(int pageNum, int pageSize, String username, String module) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysOperationLog> list = sysOperationLogMapper.selectPage(username, module);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }
}
