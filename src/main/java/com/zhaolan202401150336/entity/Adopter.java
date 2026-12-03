package com.zhaolan202401150336.entity;

import java.io.Serializable;
import java.util.List;

/**
 * 领养人实体类，对应 adopter 表
 * 多对多关联：领养人 <-> 宠物，通过 adoption_record 中间表建立多对多关系
 *
 * @author 赵岚 (202401150336)
 */
public class Adopter implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private String name;
    private String gender;
    private String phone;
    private String address;
    private String idCard;

    /** 该领养人名下领养的宠物集合（多对多关联查询） */
    private List<Pet> pets;

    public Adopter() {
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

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getIdCard() {
        return idCard;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    public List<Pet> getPets() {
        return pets;
    }

    public void setPets(List<Pet> pets) {
        this.pets = pets;
    }

    @Override
    public String toString() {
        return "Adopter{id=" + id + ", name='" + name + "', gender='" + gender
                + "', phone='" + phone + "', address='" + address + "'}";
    }
}
