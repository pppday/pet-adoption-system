package com.zhaolan202401150336.mapper;

import com.zhaolan202401150336.entity.AdoptionRecord;

import java.util.List;

/**
 * 领养记录 Mapper 接口（对应 adoption_record 表）
 *
 * @author 赵岚 (202401150336)
 */
public interface AdoptionRecordMapper {
    int insert(AdoptionRecord record);

    int deleteById(Integer id);

    int update(AdoptionRecord record);

    AdoptionRecord selectById(Integer id);

    List<AdoptionRecord> selectAll();

    List<AdoptionRecord> selectByAdopterId(Integer adopterId);

    List<AdoptionRecord> selectByPetId(Integer petId);

    int countByPetId(Integer petId);

    int countByAdopterId(Integer adopterId);
}
