package com.erp.service;

import com.erp.entity.SysDictData;
import com.erp.entity.SysDictType;
import com.erp.mapper.SysDictDataMapper;
import com.erp.mapper.SysDictTypeMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysDictService {

    @Autowired
    private SysDictTypeMapper dictTypeMapper;
    @Autowired
    private SysDictDataMapper dictDataMapper;

    public List<SysDictType> listTypes(String dictType, String dictName, Integer status) {
        return dictTypeMapper.selectAll(dictType, dictName, status);
    }

    public List<SysDictData> listByType(String dictType) {
        return dictDataMapper.selectByDictType(dictType);
    }

    public List<SysDictData> listData(String dictType, Integer status) {
        return dictDataMapper.selectAll(dictType, status);
    }

    public void saveType(SysDictType entity) {
        dictTypeMapper.insert(entity);
    }

    public void updateType(SysDictType entity) {
        dictTypeMapper.updateById(entity);
    }

    public void saveData(SysDictData entity) {
        dictDataMapper.insert(entity);
    }

    public void updateData(SysDictData entity) {
        dictDataMapper.updateById(entity);
    }

    public void deleteType(Long id) {
        dictTypeMapper.deleteById(id);
    }

    public void deleteData(Long id) {
        dictDataMapper.deleteById(id);
    }
}
