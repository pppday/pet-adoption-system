package com.zhaolan202401150336.mapper;

import com.zhaolan202401150336.entity.Pet;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 宠物信息 Mapper 接口（对应 pet 表）
 *
 * @author 赵岚 (202401150336)
 */
public interface PetMapper {
    int insert(Pet pet);

    int deleteById(Integer id);

    int update(Pet pet);

    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    Pet selectById(Integer id);

    List<Pet> selectAll();

    /** 动态多条件组合查询 */
    List<Pet> selectByCondition(Pet condition);

    /** 一对一关联查询：查询指定宠物及其健康档案 */
    Pet selectPetWithHealth(Integer id);

    /** 一对一关联查询：查询所有宠物及其健康档案 */
    List<Pet> selectAllWithHealth();

    /** 统计某品类下的宠物数量 */
    int countByCategoryId(Integer categoryId);
}
