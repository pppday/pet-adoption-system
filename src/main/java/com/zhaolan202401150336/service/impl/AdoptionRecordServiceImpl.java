package com.zhaolan202401150336.service.impl;

import com.zhaolan202401150336.entity.AdoptionRecord;
import com.zhaolan202401150336.mapper.AdoptionRecordMapper;
import com.zhaolan202401150336.mapper.PetMapper;
import com.zhaolan202401150336.service.AdoptionRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 领养记录业务逻辑实现类（演示 Spring 声明式事务联动更新宠物状态）
 *
 * @author 赵岚 (202401150336)
 */
@Service
public class AdoptionRecordServiceImpl implements AdoptionRecordService {

    @Autowired
    private AdoptionRecordMapper recordMapper;

    @Autowired
    private PetMapper petMapper;

    @Override
    public List<AdoptionRecord> listAll() {
        return recordMapper.selectAll();
    }

    @Override
    public AdoptionRecord getById(Integer id) {
        return recordMapper.selectById(id);
    }

    /**
     * 登记领养记录：在同一事务中插入领养记录，并自动将宠物状态更新为“已领养”
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdoptionRecord create(AdoptionRecord record) {
        if (record.getPetId() == null || record.getAdopterId() == null) {
            throw new IllegalArgumentException("请选择领养宠物与领养人");
        }
        if (record.getAdoptDate() == null) {
            record.setAdoptDate(new Date());
        }
        recordMapper.insert(record);
        petMapper.updateStatus(record.getPetId(), "已领养");
        return recordMapper.selectById(record.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdoptionRecord update(AdoptionRecord record) {
        if (record.getId() == null) {
            throw new IllegalArgumentException("领养记录编号不能为空");
        }
        recordMapper.update(record);
        return recordMapper.selectById(record.getId());
    }

    /**
     * 删除领养记录：若该宠物已无其他领养记录，在同一事务中将其状态恢复为“待领养”
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id) {
        AdoptionRecord existing = recordMapper.selectById(id);
        if (existing == null) {
            return;
        }
        recordMapper.deleteById(id);
        if (recordMapper.countByPetId(existing.getPetId()) == 0) {
            petMapper.updateStatus(existing.getPetId(), "待领养");
        }
    }
}
