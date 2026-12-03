package com.zhaolan202401150336.service.impl;

import com.zhaolan202401150336.entity.Pet;
import com.zhaolan202401150336.mapper.AdoptionRecordMapper;
import com.zhaolan202401150336.mapper.PetHealthMapper;
import com.zhaolan202401150336.mapper.PetMapper;
import com.zhaolan202401150336.service.PetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 宠物管理业务逻辑实现类
 *
 * @author 赵岚 (202401150336)
 */
@Service
public class PetServiceImpl implements PetService {

    @Autowired
    private PetMapper petMapper;

    @Autowired
    private PetHealthMapper petHealthMapper;

    @Autowired
    private AdoptionRecordMapper adoptionRecordMapper;

    @Override
    public List<Pet> listAll() {
        return petMapper.selectAll();
    }

    @Override
    public List<Pet> search(String name, Integer categoryId, String status) {
        Pet cond = new Pet();
        cond.setName(name);
        cond.setCategoryId(categoryId);
        cond.setStatus(status);
        return petMapper.selectByCondition(cond);
    }

    @Override
    public Pet getById(Integer id) {
        return petMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Pet create(Pet pet) {
        if (pet.getName() == null || pet.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("宠物名字不能为空");
        }
        if (pet.getCategoryId() == null) {
            throw new IllegalArgumentException("请选择所属品类");
        }
        if (pet.getStatus() == null || pet.getStatus().trim().isEmpty()) {
            pet.setStatus("待领养");
        }
        if (pet.getIntakeDate() == null) {
            pet.setIntakeDate(new Date());
        }
        petMapper.insert(pet);
        return petMapper.selectById(pet.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Pet update(Pet pet) {
        if (pet.getId() == null) {
            throw new IllegalArgumentException("宠物编号不能为空");
        }
        petMapper.update(pet);
        return petMapper.selectById(pet.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id) {
        int recordCount = adoptionRecordMapper.countByPetId(id);
        if (recordCount > 0) {
            throw new IllegalArgumentException("该宠物存在 " + recordCount + " 条领养记录，请先删除对应领养记录");
        }
        // 同步清理一对一健康档案后再删除宠物主表记录（处于同一事务内）
        petHealthMapper.deleteByPetId(id);
        petMapper.deleteById(id);
    }

    @Override
    public Pet getPetWithHealth(Integer id) {
        return petMapper.selectPetWithHealth(id);
    }

    @Override
    public List<Pet> listAllWithHealth() {
        return petMapper.selectAllWithHealth();
    }
}
