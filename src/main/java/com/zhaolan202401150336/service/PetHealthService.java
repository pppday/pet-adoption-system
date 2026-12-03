package com.zhaolan202401150336.service;

import com.zhaolan202401150336.entity.PetHealth;

import java.util.List;

/**
 * 宠物健康档案业务逻辑接口
 *
 * @author 赵岚 (202401150336)
 */
public interface PetHealthService {
    List<PetHealth> listAll();

    PetHealth getByPetId(Integer petId);

    PetHealth create(PetHealth health);

    PetHealth update(PetHealth health);

    void delete(Integer petId);
}
