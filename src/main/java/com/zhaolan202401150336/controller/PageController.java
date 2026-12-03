package com.zhaolan202401150336.controller;

import com.zhaolan202401150336.config.ApiResult;
import com.zhaolan202401150336.entity.Pet;
import com.zhaolan202401150336.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 视图入口与总览统计控制器
 * 演示 Spring MVC InternalResourceViewResolver 视图解析与 JSON 接口共存
 *
 * @author 赵岚 (202401150336)
 */
@Controller
public class PageController {

    @Autowired
    private PetCategoryService categoryService;
    @Autowired
    private PetService petService;
    @Autowired
    private AdopterService adopterService;
    @Autowired
    private AdoptionRecordService recordService;
    @Autowired
    private PetHealthService healthService;

    /** 系统首页：经视图解析器转发至 /WEB-INF/views/index.jsp */
    @GetMapping({"/", "/index"})
    public String index() {
        return "index";
    }

    /** 统计面板数据接口 */
    @GetMapping("/api/dashboard/stats")
    @ResponseBody
    public ApiResult<Map<String, Object>> stats() {
        List<Pet> pets = petService.listAll();
        long availableCount = pets.stream().filter(p -> "待领养".equals(p.getStatus())).count();
        long adoptedCount = pets.stream().filter(p -> "已领养".equals(p.getStatus())).count();

        Map<String, Object> data = new HashMap<>();
        data.put("categoryCount", categoryService.listAll().size());
        data.put("petCount", pets.size());
        data.put("availablePetCount", availableCount);
        data.put("adoptedPetCount", adoptedCount);
        data.put("adopterCount", adopterService.listAll(null).size());
        data.put("recordCount", recordService.listAll().size());
        data.put("healthCount", healthService.listAll().size());
        return ApiResult.ok(data);
    }
}
