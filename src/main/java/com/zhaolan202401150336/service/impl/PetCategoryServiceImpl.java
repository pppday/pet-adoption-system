package com.zhaolan202401150336.service.impl;

import com.zhaolan202401150336.entity.PetCategory;
import com.zhaolan202401150336.mapper.PetCategoryMapper;
import com.zhaolan202401150336.mapper.PetMapper;
import com.zhaolan202401150336.service.PetCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 宠物品类业务逻辑实现类
 *
 * @author 赵岚 (202401150336)
 */
@Service
public class PetCategoryServiceImpl implements PetCategoryService {

    @Autowired
    private PetCategoryMapper categoryMapper;

    @Autowired
    private PetMapper petMapper;

    @Override
    public List<PetCategory> listAll() {
        return categoryMapper.selectAll();
    }

    @Override
    public PetCategory getById(Integer id) {
        return categoryMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PetCategory create(PetCategory category) {
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("品类名称不能为空");
        }
        category.setName(category.getName().trim());
        categoryMapper.insert(category);
        return categoryMapper.selectById(category.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PetCategory update(PetCategory category) {
        if (category.getId() == null) {
            throw new IllegalArgumentException("品类编号不能为空");
        }
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("品类名称不能为空");
        }
        categoryMapper.update(category);
        return categoryMapper.selectById(category.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id) {
        int count = petMapper.countByCategoryId(id);
        if (count > 0) {
            throw new IllegalArgumentException("该品类下仍有 " + count + " 只宠物，请先调整或删除对应宠物后再删除品类");
        }
        categoryMapper.deleteById(id);
    }

    @Override
    public PetCategory getCategoryWithPets(Integer id) {
        return categoryMapper.selectCategoryWithPets(id);
    }

    @Override
    public List<PetCategory> listAllWithPets() {
        return categoryMapper.selectAllWithPets();
    }
}
