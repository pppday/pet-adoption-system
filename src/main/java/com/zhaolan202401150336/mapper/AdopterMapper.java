package com.zhaolan202401150336.mapper;

import com.zhaolan202401150336.entity.Adopter;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 领养人 Mapper 接口（对应 adopter 表）
 *
 * @author 赵岚 (202401150336)
 */
public interface AdopterMapper {
    int insert(Adopter adopter);

    int deleteById(Integer id);

    int update(Adopter adopter);

    Adopter selectById(Integer id);

    List<Adopter> selectAll(@Param("keyword") String keyword);

    /** 多对多关联查询：查询指定领养人及其领养的宠物集合 */
    Adopter selectAdopterWithPets(Integer id);

    /** 多对多关联查询：查询全部领养人及其领养的宠物集合 */
    List<Adopter> selectAllWithPets();
}
