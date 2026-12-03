package com.zhaolan202401150336.controller;

import com.zhaolan202401150336.config.ApiResult;
import com.zhaolan202401150336.entity.Pet;
import com.zhaolan202401150336.service.PetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 宠物档案 REST 控制器（支持 CRUD、多条件检索与 一对一 健康档案关联查询）
 *
 * @author 赵岚 (202401150336)
 */
@RestController
@RequestMapping("/api/pets")
public class PetController {

    @Autowired
    private PetService petService;

    @GetMapping
    public ApiResult<List<Pet>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String status) {
        if ((name == null || name.trim().isEmpty()) && categoryId == null && (status == null || status.trim().isEmpty())) {
            return ApiResult.ok(petService.listAll());
        }
        return ApiResult.ok(petService.search(name, categoryId, status));
    }

    @GetMapping("/{id}")
    public ApiResult<Pet> get(@PathVariable Integer id) {
        return ApiResult.ok(petService.getById(id));
    }

    /** 一对一关联查询：全部宠物及其健康档案 */
    @GetMapping("/with-health")
    public ApiResult<List<Pet>> listWithHealth() {
        return ApiResult.ok(petService.listAllWithHealth());
    }

    /** 一对一关联查询：单个宠物及其健康档案 */
    @GetMapping("/{id}/with-health")
    public ApiResult<Pet> getWithHealth(@PathVariable Integer id) {
        return ApiResult.ok(petService.getPetWithHealth(id));
    }

    @PostMapping
    public ApiResult<Pet> create(@RequestBody Pet pet) {
        return ApiResult.ok("新增宠物成功", petService.create(pet));
    }

    @PutMapping("/{id}")
    public ApiResult<Pet> update(@PathVariable Integer id, @RequestBody Pet pet) {
        pet.setId(id);
        return ApiResult.ok("更新宠物信息成功", petService.update(pet));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Integer id) {
        petService.delete(id);
        return ApiResult.ok("删除宠物成功", null);
    }
}
