package com.zhaolan202401150336.mapper;

import com.zhaolan202401150336.entity.PetHealth;

import java.util.List;

/**
 * 宠物健康档案 Mapper 接口（对应 pet_health 表）
 *
 * @author 赵岚 (202401150336)
 */
public interface PetHealthMapper {
    int insert(PetHealth health);

    int deleteByPetId(Integer petId);

    int update(PetHealth health);

    PetHealth selectByPetId(Integer petId);

    List<PetHealth> selectAll();
}
