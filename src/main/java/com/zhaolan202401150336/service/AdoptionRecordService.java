package com.zhaolan202401150336.service;

import com.zhaolan202401150336.entity.AdoptionRecord;

import java.util.List;

/**
 * 领养记录业务逻辑接口
 *
 * @author 赵岚 (202401150336)
 */
public interface AdoptionRecordService {
    List<AdoptionRecord> listAll();

    AdoptionRecord getById(Integer id);

    AdoptionRecord create(AdoptionRecord record);

    AdoptionRecord update(AdoptionRecord record);

    void delete(Integer id);
}
