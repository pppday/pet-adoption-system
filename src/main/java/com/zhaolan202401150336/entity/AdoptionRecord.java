package com.zhaolan202401150336.entity;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 领养记录实体类，对应 adoption_record 表（宠物与领养人之间的多对多中间表）
 *
 * @author 赵岚 (202401150336)
 */
public class AdoptionRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private Integer petId;
    private Integer adopterId;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date adoptDate;

    private String staffName;
    private String remark;

    /** 联表展示字段 */
    private String petName;
    private String petBreed;
    private String adopterName;
    private String adopterPhone;

    public AdoptionRecord() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPetId() {
        return petId;
    }

    public void setPetId(Integer petId) {
        this.petId = petId;
    }

    public Integer getAdopterId() {
        return adopterId;
    }

    public void setAdopterId(Integer adopterId) {
        this.adopterId = adopterId;
    }

    public Date getAdoptDate() {
        return adoptDate;
    }

    public void setAdoptDate(Date adoptDate) {
        this.adoptDate = adoptDate;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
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

    public String getAdopterName() {
        return adopterName;
    }

    public void setAdopterName(String adopterName) {
        this.adopterName = adopterName;
    }

    public String getAdopterPhone() {
        return adopterPhone;
    }

    public void setAdopterPhone(String adopterPhone) {
        this.adopterPhone = adopterPhone;
    }

    @Override
    public String toString() {
        return "AdoptionRecord{id=" + id + ", petId=" + petId + ", adopterId=" + adopterId
                + ", adoptDate=" + adoptDate + ", staffName='" + staffName + "', remark='" + remark + "'}";
    }
}
