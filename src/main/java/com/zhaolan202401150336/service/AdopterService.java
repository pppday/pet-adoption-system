package com.zhaolan202401150336.service;

import com.zhaolan202401150336.entity.Adopter;

import java.util.List;

/**
 * 领养人管理业务逻辑接口
 *
 * @author 赵岚 (202401150336)
 */
public interface AdopterService {
    List<Adopter> listAll(String keyword);

    Adopter getById(Integer id);

    Adopter create(Adopter adopter);

    Adopter update(Adopter adopter);

    void delete(Integer id);

    /** 多对多关联查询：指定领养人及其领养的所有宠物 */
    Adopter getAdopterWithPets(Integer id);

    /** 多对多关联查询：全部领养人及其领养的所有宠物 */
    List<Adopter> listAllWithPets();
}
