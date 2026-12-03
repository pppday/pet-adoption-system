package com.zhaolan202401150336.entity;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 宠物实体类，对应 pet 表
 * 一对一关联：一只宠物对应一份健康档案（PetHealth）
 * 多对多关联：通过 adoption_record 中间表与领养人（Adopter）关联
 *
 * @author 赵岚 (202401150336)
 */
public class Pet implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private String name;
    private Integer categoryId;
    private String breed;
    private Integer age;
    private String gender;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date intakeDate;

    /** 联表展示字段：所属品类名称 */
    private String categoryName;
    /** 健康档案（一对一关联） */
    private PetHealth health;
    /** 历史领养人列表（多对多反向关联） */
    private List<Adopter> adopters;

    public Pet() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getIntakeDate() {
        return intakeDate;
    }

    public void setIntakeDate(Date intakeDate) {
        this.intakeDate = intakeDate;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public PetHealth getHealth() {
        return health;
    }

    public void setHealth(PetHealth health) {
        this.health = health;
    }

    public List<Adopter> getAdopters() {
        return adopters;
    }

    public void setAdopters(List<Adopter> adopters) {
        this.adopters = adopters;
    }

    @Override
    public String toString() {
        return "Pet{id=" + id + ", name='" + name + "', categoryId=" + categoryId
                + ", breed='" + breed + "', age=" + age + ", gender='" + gender
                + "', status='" + status + "', intakeDate=" + intakeDate + "}";
    }
}
