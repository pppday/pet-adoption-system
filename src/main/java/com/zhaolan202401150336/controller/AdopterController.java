package com.zhaolan202401150336.controller;

import com.zhaolan202401150336.config.ApiResult;
import com.zhaolan202401150336.entity.Adopter;
import com.zhaolan202401150336.service.AdopterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 领养人 REST 控制器（支持 CRUD 与 多对多 关联查询）
 *
 * @author 赵岚 (202401150336)
 */
@RestController
@RequestMapping("/api/adopters")
public class AdopterController {

    @Autowired
    private AdopterService adopterService;

    @GetMapping
    public ApiResult<List<Adopter>> list(@RequestParam(required = false) String keyword) {
        return ApiResult.ok(adopterService.listAll(keyword));
    }

    @GetMapping("/{id}")
    public ApiResult<Adopter> get(@PathVariable Integer id) {
        return ApiResult.ok(adopterService.getById(id));
    }

    /** 多对多关联查询：全部领养人及其领养的宠物集合 */
    @GetMapping("/with-pets")
    public ApiResult<List<Adopter>> listWithPets() {
        return ApiResult.ok(adopterService.listAllWithPets());
    }

    /** 多对多关联查询：指定领养人及其领养的宠物集合 */
    @GetMapping("/{id}/with-pets")
    public ApiResult<Adopter> getWithPets(@PathVariable Integer id) {
        return ApiResult.ok(adopterService.getAdopterWithPets(id));
    }

    @PostMapping
    public ApiResult<Adopter> create(@RequestBody Adopter adopter) {
        return ApiResult.ok("新增领养人成功", adopterService.create(adopter));
    }

    @PutMapping("/{id}")
    public ApiResult<Adopter> update(@PathVariable Integer id, @RequestBody Adopter adopter) {
        adopter.setId(id);
        return ApiResult.ok("更新领养人信息成功", adopterService.update(adopter));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Integer id) {
        adopterService.delete(id);
        return ApiResult.ok("删除领养人成功", null);
    }
}
