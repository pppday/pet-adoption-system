package com.zhaolan202401150336.controller;

import com.zhaolan202401150336.config.ApiResult;
import com.zhaolan202401150336.entity.AdoptionRecord;
import com.zhaolan202401150336.service.AdoptionRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 领养记录 REST 控制器（增删操作联动事务同步宠物状态）
 *
 * @author 赵岚 (202401150336)
 */
@RestController
@RequestMapping("/api/records")
public class AdoptionRecordController {

    @Autowired
    private AdoptionRecordService recordService;

    @GetMapping
    public ApiResult<List<AdoptionRecord>> list() {
        return ApiResult.ok(recordService.listAll());
    }

    @GetMapping("/{id}")
    public ApiResult<AdoptionRecord> get(@PathVariable Integer id) {
        return ApiResult.ok(recordService.getById(id));
    }

    @PostMapping
    public ApiResult<AdoptionRecord> create(@RequestBody AdoptionRecord record) {
        return ApiResult.ok("登记领养成功，宠物状态已自动同步为「已领养」", recordService.create(record));
    }

    @PutMapping("/{id}")
    public ApiResult<AdoptionRecord> update(@PathVariable Integer id, @RequestBody AdoptionRecord record) {
        record.setId(id);
        return ApiResult.ok("更新领养记录成功", recordService.update(record));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Integer id) {
        recordService.delete(id);
        return ApiResult.ok("删除领养记录成功", null);
    }
}
