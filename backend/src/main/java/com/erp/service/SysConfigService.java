package com.erp.service;

import com.erp.entity.SysConfig;
import com.erp.mapper.SysConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysConfigService {

    @Autowired
    private SysConfigMapper sysConfigMapper;

    public List<SysConfig> list(String configKey) {
        return sysConfigMapper.selectAll(configKey);
    }

    public SysConfig getByKey(String key) {
        return sysConfigMapper.selectByKey(key);
    }

    public void save(SysConfig entity) {
        sysConfigMapper.insert(entity);
    }

    public void update(SysConfig entity) {
        sysConfigMapper.updateById(entity);
    }

    public void delete(Long id) {
        sysConfigMapper.deleteById(id);
    }
}
