package com.zhaolan202401150336.controller;

import com.zhaolan202401150336.config.ApiResult;
import com.zhaolan202401150336.entity.PetCategory;
import com.zhaolan202401150336.service.PetCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 宠物品类 REST 控制器（支持 CRUD 与 一对多 关联查询）
 *
 * @author 赵岚 (202401150336)
 */
@RestController
@RequestMapping("/api/categories")
public class PetCategoryController {

    @Autowired
    private PetCategoryService categoryService;

    @GetMapping
    public ApiResult<List<PetCategory>> list() {
        return ApiResult.ok(categoryService.listAll());
    }

    @GetMapping("/{id}")
    public ApiResult<PetCategory> get(@PathVariable Integer id) {
        return ApiResult.ok(categoryService.getById(id));
    }

    /** 一对多关联查询：全部品类及其宠物列表 */
    @GetMapping("/with-pets")
    public ApiResult<List<PetCategory>> listWithPets() {
        return ApiResult.ok(categoryService.listAllWithPets());
    }

    /** 一对多关联查询：单个品类及其宠物列表 */
    @GetMapping("/{id}/with-pets")
    public ApiResult<PetCategory> getWithPets(@PathVariable Integer id) {
        return ApiResult.ok(categoryService.getCategoryWithPets(id));
    }

    @PostMapping
    public ApiResult<PetCategory> create(@RequestBody PetCategory category) {
        return ApiResult.ok("新增品类成功", categoryService.create(category));
    }

    @PutMapping("/{id}")
    public ApiResult<PetCategory> update(@PathVariable Integer id, @RequestBody PetCategory category) {
        category.setId(id);
        return ApiResult.ok("更新品类成功", categoryService.update(category));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Integer id) {
        categoryService.delete(id);
        return ApiResult.ok("删除品类成功", null);
    }
}
