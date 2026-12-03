package com.zhaolan202401150336.service;

import com.zhaolan202401150336.entity.PetCategory;

import java.util.List;

/**
 * 宠物品类业务逻辑接口
 *
 * @author 赵岚 (202401150336)
 */
public interface PetCategoryService {
    List<PetCategory> listAll();

    PetCategory getById(Integer id);

    PetCategory create(PetCategory category);

    PetCategory update(PetCategory category);

    void delete(Integer id);

    /** 一对多关联查询：单品类及其宠物列表 */
    PetCategory getCategoryWithPets(Integer id);

    /** 一对多关联查询：全部品类及其宠物列表 */
    List<PetCategory> listAllWithPets();
}
