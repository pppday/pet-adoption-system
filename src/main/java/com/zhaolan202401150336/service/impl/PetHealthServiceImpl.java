package com.zhaolan202401150336.service.impl;

import com.zhaolan202401150336.entity.PetHealth;
import com.zhaolan202401150336.mapper.PetHealthMapper;
import com.zhaolan202401150336.service.PetHealthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 宠物健康档案业务逻辑实现类
 *
 * @author 赵岚 (202401150336)
 */
@Service
public class PetHealthServiceImpl implements PetHealthService {

    @Autowired
    private PetHealthMapper healthMapper;

    @Override
    public List<PetHealth> listAll() {
        return healthMapper.selectAll();
    }

    @Override
    public PetHealth getByPetId(Integer petId) {
        return healthMapper.selectByPetId(petId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PetHealth create(PetHealth health) {
        if (health.getPetId() == null) {
            throw new IllegalArgumentException("请选择对应宠物");
        }
        if (healthMapper.selectByPetId(health.getPetId()) != null) {
            throw new IllegalArgumentException("该宠物已存在健康档案（一对一关系），请直接修改原档案");
        }
        if (health.getVaccineDone() == null) {
            health.setVaccineDone(0);
        }
        if (health.getSterilized() == null) {
            health.setSterilized(0);
        }
        if (health.getCheckDate() == null) {
            health.setCheckDate(new Date());
        }
        healthMapper.insert(health);
        return healthMapper.selectByPetId(health.getPetId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PetHealth update(PetHealth health) {
        if (health.getPetId() == null) {
            throw new IllegalArgumentException("宠物编号不能为空");
        }
        healthMapper.update(health);
        return healthMapper.selectByPetId(health.getPetId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer petId) {
        healthMapper.deleteByPetId(petId);
    }
}
