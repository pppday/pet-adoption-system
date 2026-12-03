package com.zhaolan202401150336.entity;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 宠物健康档案实体类，对应 pet_health 表
 * 与宠物表一对一：pet_id 既是主键又是外键
 *
 * @author 赵岚 (202401150336)
 */
public class PetHealth implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer petId;
    private Integer vaccineDone;
    private Integer sterilized;
    private String healthNote;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date checkDate;

    /** 联表展示字段：宠物名字、品种 */
    private String petName;
    private String petBreed;

    public PetHealth() {
    }

    public Integer getPetId() {
        return petId;
    }

    public void setPetId(Integer petId) {
        this.petId = petId;
    }

    public Integer getVaccineDone() {
        return vaccineDone;
    }

    public void setVaccineDone(Integer vaccineDone) {
        this.vaccineDone = vaccineDone;
    }

    public Integer getSterilized() {
        return sterilized;
    }

    public void setSterilized(Integer sterilized) {
        this.sterilized = sterilized;
    }

    public String getHealthNote() {
        return healthNote;
    }

    public void setHealthNote(String healthNote) {
        this.healthNote = healthNote;
    }

    public Date getCheckDate() {
        return checkDate;
    }

    public void setCheckDate(Date checkDate) {
        this.checkDate = checkDate;
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        this.petName = petName;
    }

    public String getPetBreed() {
        return petBreed;
    }

    public void setPetBreed(String petBreed) {
        this.petBreed = petBreed;
    }

    @Override
    public String toString() {
        return "PetHealth{petId=" + petId + ", vaccineDone=" + vaccineDone
                + ", sterilized=" + sterilized + ", healthNote='" + healthNote
                + "', checkDate=" + checkDate + "}";
    }
}
