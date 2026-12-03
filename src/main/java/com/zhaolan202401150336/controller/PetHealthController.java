package com.zhaolan202401150336.controller;

import com.zhaolan202401150336.config.ApiResult;
import com.zhaolan202401150336.entity.PetHealth;
import com.zhaolan202401150336.service.PetHealthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 宠物健康档案 REST 控制器（与宠物表严格一对一）
 *
 * @author 赵岚 (202401150336)
 */
@RestController
@RequestMapping("/api/health")
public class PetHealthController {

    @Autowired
    private PetHealthService healthService;

    @GetMapping
    public ApiResult<List<PetHealth>> list() {
        return ApiResult.ok(healthService.listAll());
    }

    @GetMapping("/{petId}")
    public ApiResult<PetHealth> get(@PathVariable Integer petId) {
        return ApiResult.ok(healthService.getByPetId(petId));
    }

    @PostMapping
    public ApiResult<PetHealth> create(@RequestBody PetHealth health) {
        return ApiResult.ok("新建宠物健康档案成功", healthService.create(health));
    }

    @PutMapping("/{petId}")
    public ApiResult<PetHealth> update(@PathVariable Integer petId, @RequestBody PetHealth health) {
        health.setPetId(petId);
        return ApiResult.ok("更新宠物健康档案成功", healthService.update(health));
    }

    @DeleteMapping("/{petId}")
    public ApiResult<Void> delete(@PathVariable Integer petId) {
        healthService.delete(petId);
        return ApiResult.ok("删除宠物健康档案成功", null);
    }
}
