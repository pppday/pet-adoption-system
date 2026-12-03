package com.zhaolan202401150336;

import com.zhaolan202401150336.entity.*;
import com.zhaolan202401150336.service.*;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.Date;
import java.util.List;

/**
 * SSM（Spring + MyBatis + Druid + 事务）整合单元测试
 *
 * @author 赵岚 (202401150336)
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:applicationContext.xml")
public class SsmIntegrationTest {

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

    @Test
    public void testFiveTablesCrudAndTransaction() {
        // 1. 新增品类 -> 更新品类
        PetCategory cat = new PetCategory();
        cat.setName("测试爬宠类");
        cat.setDescription("JUnit 集成测试品类");
        PetCategory savedCat = categoryService.create(cat);
        Assert.assertNotNull(savedCat.getId());
        savedCat.setDescription("更新后的品类描述");
        categoryService.update(savedCat);

        // 2. 新增宠物 -> 条件查询 -> 更新宠物
        Pet pet = new Pet();
        pet.setName("测试小龟");
        pet.setCategoryId(savedCat.getId());
        pet.setBreed("巴西红耳龟");
        pet.setAge(1);
        pet.setGender("公");
        pet.setStatus("待领养");
        pet.setIntakeDate(new Date());
        Pet savedPet = petService.create(pet);
        Assert.assertNotNull(savedPet.getId());
        Assert.assertFalse(petService.search("测试小龟", savedCat.getId(), "待领养").isEmpty());

        // 3. 新增一对一健康档案 -> 更新健康档案
        PetHealth health = new PetHealth();
        health.setPetId(savedPet.getId());
        health.setVaccineDone(1);
        health.setSterilized(0);
        health.setHealthNote("JUnit 体检正常");
        health.setCheckDate(new Date());
        healthService.create(health);
        Pet petWithHealth = petService.getPetWithHealth(savedPet.getId());
        Assert.assertNotNull(petWithHealth.getHealth());
        Assert.assertEquals("JUnit 体检正常", petWithHealth.getHealth().getHealthNote());

        // 4. 新增领养人
        Adopter adopter = new Adopter();
        adopter.setName("测试领养人");
        adopter.setGender("男");
        adopter.setPhone("13899990000");
        adopter.setAddress("长沙市岳麓区测试路1号");
        adopter.setIdCard("430100200001010001");
        Adopter savedAdopter = adopterService.create(adopter);
        Assert.assertNotNull(savedAdopter.getId());

        // 5. 新增领养记录（验证声明式事务自动将宠物状态更新为“已领养”）
        AdoptionRecord rec = new AdoptionRecord();
        rec.setPetId(savedPet.getId());
        rec.setAdopterId(savedAdopter.getId());
        rec.setAdoptDate(new Date());
        rec.setStaffName("测试经办人");
        rec.setRemark("JUnit 事务联动测试");
        AdoptionRecord savedRec = recordService.create(rec);
        Assert.assertNotNull(savedRec.getId());
        Assert.assertEquals("已领养", petService.getById(savedPet.getId()).getStatus());

        // 6. 按外键安全顺序清理演示数据（验证删除记录后宠物状态自动恢复为“待领养”）
        recordService.delete(savedRec.getId());
        Assert.assertEquals("待领养", petService.getById(savedPet.getId()).getStatus());
        adopterService.delete(savedAdopter.getId());
        petService.delete(savedPet.getId()); // 事务同步清理 pet_health
        Assert.assertNull(healthService.getByPetId(savedPet.getId()));
        categoryService.delete(savedCat.getId());
    }

    @Test
    public void testThreeAssociationQueries() {
        // 一对多：pet_category -> pet
        List<PetCategory> categories = categoryService.listAllWithPets();
        Assert.assertFalse(categories.isEmpty());
        PetCategory dogCategory = categoryService.getCategoryWithPets(1);
        Assert.assertNotNull(dogCategory);
        Assert.assertNotNull(dogCategory.getPets());
        Assert.assertFalse(dogCategory.getPets().isEmpty());

        // 一对一：pet -> pet_health
        Pet petWithHealth = petService.getPetWithHealth(1);
        Assert.assertNotNull(petWithHealth);
        Assert.assertNotNull(petWithHealth.getHealth());

        // 多对多：adopter <-> pet (via adoption_record)
        Adopter adopterWithPets = adopterService.getAdopterWithPets(1);
        Assert.assertNotNull(adopterWithPets);
        Assert.assertNotNull(adopterWithPets.getPets());
        Assert.assertFalse(adopterWithPets.getPets().isEmpty());
    }
}
