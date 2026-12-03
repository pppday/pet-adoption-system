package com.zhaolan202401150336.service.impl;

import com.zhaolan202401150336.entity.Adopter;
import com.zhaolan202401150336.mapper.AdopterMapper;
import com.zhaolan202401150336.mapper.AdoptionRecordMapper;
import com.zhaolan202401150336.service.AdopterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 领养人管理业务逻辑实现类
 *
 * @author 赵岚 (202401150336)
 */
@Service
public class AdopterServiceImpl implements AdopterService {

    @Autowired
    private AdopterMapper adopterMapper;

    @Autowired
    private AdoptionRecordMapper adoptionRecordMapper;

    @Override
    public List<Adopter> listAll(String keyword) {
        return adopterMapper.selectAll(keyword);
    }

    @Override
    public Adopter getById(Integer id) {
        return adopterMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Adopter create(Adopter adopter) {
        if (adopter.getName() == null || adopter.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("领养人姓名不能为空");
        }
        adopterMapper.insert(adopter);
        return adopterMapper.selectById(adopter.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Adopter update(Adopter adopter) {
        if (adopter.getId() == null) {
            throw new IllegalArgumentException("领养人编号不能为空");
        }
        adopterMapper.update(adopter);
        return adopterMapper.selectById(adopter.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id) {
        int count = adoptionRecordMapper.countByAdopterId(id);
        if (count > 0) {
            throw new IllegalArgumentException("该领养人名下存在 " + count + " 条领养记录，请先删除对应领养记录");
        }
        adopterMapper.deleteById(id);
    }

    @Override
    public Adopter getAdopterWithPets(Integer id) {
        return adopterMapper.selectAdopterWithPets(id);
    }

    @Override
    public List<Adopter> listAllWithPets() {
        return adopterMapper.selectAllWithPets();
    }
}
