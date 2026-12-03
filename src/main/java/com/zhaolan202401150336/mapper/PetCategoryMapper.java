package com.zhaolan202401150336.mapper;

import com.zhaolan202401150336.entity.PetCategory;

import java.util.List;

/**
 * 宠物品类 Mapper 接口（对应 pet_category 表）
 *
 * @author 赵岚 (202401150336)
 */
public interface PetCategoryMapper {
    int insert(PetCategory category);

    int deleteById(Integer id);

    int update(PetCategory category);

    PetCategory selectById(Integer id);

    List<PetCategory> selectAll();

    /** 一对多关联查询：查询指定品类及其名下全部宠物 */
    PetCategory selectCategoryWithPets(Integer id);

    /** 一对多关联查询：查询所有品类及其名下全部宠物 */
    List<PetCategory> selectAllWithPets();
}
