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
        System.out.println("========== [赵岚 202401150336] 5张表 CRUD 与声明式事务测试 ==========");

        // 1. 新增品类 -> 更新品类
        PetCategory cat = new PetCategory();
        cat.setName("测试爬宠类");
        cat.setDescription("JUnit 集成测试品类");
        PetCategory savedCat = categoryService.create(cat);
        Assert.assertNotNull(savedCat.getId());
        System.out.println("[1-品类新增] 成功，生成主键 id=" + savedCat.getId() + ", name=" + savedCat.getName());
        savedCat.setDescription("更新后的品类描述");
        categoryService.update(savedCat);
        System.out.println("[1-品类更新] 成功，description=" + categoryService.getById(savedCat.getId()).getDescription());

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
        List<Pet> matched = petService.search("测试小龟", savedCat.getId(), "待领养");
        Assert.assertFalse(matched.isEmpty());
        System.out.println("[2-宠物新增与动态查询] 成功，petId=" + savedPet.getId() + ", 命中条数=" + matched.size());

        // 3. 新增一对一健康档案 -> 联查验证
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
        System.out.println("[3-健康档案新增] 成功，petId=" + savedPet.getId() + ", note=" + petWithHealth.getHealth().getHealthNote());

        // 4. 新增领养人
        Adopter adopter = new Adopter();
        adopter.setName("测试领养人");
        adopter.setGender("男");
        adopter.setPhone("13899990000");
        adopter.setAddress("长沙市岳麓区测试路1号");
        adopter.setIdCard("430100200001010001");
        Adopter savedAdopter = adopterService.create(adopter);
        Assert.assertNotNull(savedAdopter.getId());
        System.out.println("[4-领养人新增] 成功，adopterId=" + savedAdopter.getId() + ", name=" + savedAdopter.getName());

        // 5. 新增领养记录（验证声明式事务自动将宠物状态更新为“已领养”）
        AdoptionRecord rec = new AdoptionRecord();
        rec.setPetId(savedPet.getId());
        rec.setAdopterId(savedAdopter.getId());
        rec.setAdoptDate(new Date());
        rec.setStaffName("测试经办人");
        rec.setRemark("JUnit 事务联动测试");
        AdoptionRecord savedRec = recordService.create(rec);
        Assert.assertNotNull(savedRec.getId());
        String statusAfterAdopt = petService.getById(savedPet.getId()).getStatus();
        Assert.assertEquals("已领养", statusAfterAdopt);
        System.out.println("[5-领养记录与事务同步] recordId=" + savedRec.getId() + " -> 宠物状态自动同步为: " + statusAfterAdopt);

        // 6. 按外键安全顺序删除清理演示数据（验证删除记录后宠物状态自动恢复为“待领养”）
        recordService.delete(savedRec.getId());
        String statusAfterDelete = petService.getById(savedPet.getId()).getStatus();
        Assert.assertEquals("待领养", statusAfterDelete);
        System.out.println("[6-删除领养记录回滚状态] 宠物状态自动恢复为: " + statusAfterDelete);

        adopterService.delete(savedAdopter.getId());
        petService.delete(savedPet.getId());
        Assert.assertNull(healthService.getByPetId(savedPet.getId()));
        categoryService.delete(savedCat.getId());
        System.out.println("[7-清理测试数据] 5张表测试数据全部删除验证通过！");
    }

    @Test
    public void testThreeAssociationQueries() {
        System.out.println("========== [赵岚 202401150336] MyBatis 三种多表关联查询测试 ==========");

        // 1. 一对多：pet_category -> pet
        List<PetCategory> categories = categoryService.listAllWithPets();
        Assert.assertFalse(categories.isEmpty());
        PetCategory dogCategory = categoryService.getCategoryWithPets(1);
        Assert.assertNotNull(dogCategory);
        Assert.assertNotNull(dogCategory.getPets());
        Assert.assertFalse(dogCategory.getPets().isEmpty());
        System.out.println("[一对多 pet_category -> pet] 品类=" + dogCategory.getName()
                + "，下属宠物数=" + dogCategory.getPets().size());
        for (Pet p : dogCategory.getPets()) {
            System.out.println("    └─ #" + p.getId() + " " + p.getName() + " (" + p.getBreed() + ", " + p.getStatus() + ")");
        }

        // 2. 一对一：pet -> pet_health
        Pet petWithHealth = petService.getPetWithHealth(1);
        Assert.assertNotNull(petWithHealth);
        Assert.assertNotNull(petWithHealth.getHealth());
        System.out.println("[一对一 pet -> pet_health] 宠物=" + petWithHealth.getName()
                + " -> 疫苗=" + (petWithHealth.getHealth().getVaccineDone() == 1 ? "已完成" : "未完成")
                + "，备注=" + petWithHealth.getHealth().getHealthNote());

        // 3. 多对多：adopter <-> pet (via adoption_record)
        Adopter adopterWithPets = adopterService.getAdopterWithPets(1);
        Assert.assertNotNull(adopterWithPets);
        Assert.assertNotNull(adopterWithPets.getPets());
        Assert.assertFalse(adopterWithPets.getPets().isEmpty());
        System.out.println("[多对多 adopter <-> pet] 领养人=" + adopterWithPets.getName()
                + "，经 adoption_record 关联领养宠物数=" + adopterWithPets.getPets().size());
        for (Pet p : adopterWithPets.getPets()) {
            System.out.println("    └─ #" + p.getId() + " " + p.getName() + " (" + p.getBreed() + ")");
        }
    }
}
