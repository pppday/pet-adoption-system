package com.zhaolan202401150336.service;

import com.zhaolan202401150336.entity.Pet;

import java.util.List;

/**
 * 宠物管理业务逻辑接口
 *
 * @author 赵岚 (202401150336)
 */
public interface PetService {
    List<Pet> listAll();

    List<Pet> search(String name, Integer categoryId, String status);

    Pet getById(Integer id);

    Pet create(Pet pet);

    Pet update(Pet pet);

    void delete(Integer id);

    /** 一对一关联查询：指定宠物及其健康档案 */
    Pet getPetWithHealth(Integer id);

    /** 一对一关联查询：全部宠物及其健康档案 */
    List<Pet> listAllWithHealth();
}
