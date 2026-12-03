package com.zhaolan202401150336.entity;

import java.io.Serializable;
import java.util.List;

/**
 * 宠物品类实体类，对应 pet_category 表
 * 一对多关联：一个宠物品类下对应多只宠物
 *
 * @author 赵岚 (202401150336)
 */
public class PetCategory implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private String name;
    private String description;

    /** 该品类下的宠物集合（一对多关联查询） */
    private List<Pet> pets;
    /** 该品类下宠物数量（统计展示字段） */
    private Integer petCount;

    public PetCategory() {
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Pet> getPets() {
        return pets;
    }

    public void setPets(List<Pet> pets) {
        this.pets = pets;
    }

    public Integer getPetCount() {
        return petCount;
    }

    public void setPetCount(Integer petCount) {
        this.petCount = petCount;
    }

    @Override
    public String toString() {
        return "PetCategory{id=" + id + ", name='" + name + "', description='" + description + "'}";
    }
}
