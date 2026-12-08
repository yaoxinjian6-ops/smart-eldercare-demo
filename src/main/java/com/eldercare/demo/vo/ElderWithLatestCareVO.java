package com.eldercare.demo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ElderWithLatestCareVO {

    private Long id;
    private String elderName;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate birthDate;

    private Integer careLevel;
    private String emergencyPhone;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 最近一次护理记录信息（LEFT JOIN 关联查询，若暂无护理记录则为 null）
     */
    private String latestNurseName;
    private String latestServiceItem;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime latestServiceTime;

    private String latestRemark;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getElderName() {
        return elderName;
    }

    public void setElderName(String elderName) {
        this.elderName = elderName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public Integer getCareLevel() {
        return careLevel;
    }

    public void setCareLevel(Integer careLevel) {
        this.careLevel = careLevel;
    }

    public String getEmergencyPhone() {
        return emergencyPhone;
    }

    public void setEmergencyPhone(String emergencyPhone) {
        this.emergencyPhone = emergencyPhone;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getLatestNurseName() {
        return latestNurseName;
    }

    public void setLatestNurseName(String latestNurseName) {
        this.latestNurseName = latestNurseName;
    }

    public String getLatestServiceItem() {
        return latestServiceItem;
    }

    public void setLatestServiceItem(String latestServiceItem) {
        this.latestServiceItem = latestServiceItem;
    }

    public LocalDateTime getLatestServiceTime() {
        return latestServiceTime;
    }

    public void setLatestServiceTime(LocalDateTime latestServiceTime) {
        this.latestServiceTime = latestServiceTime;
    }

    public String getLatestRemark() {
        return latestRemark;
    }

    public void setLatestRemark(String latestRemark) {
        this.latestRemark = latestRemark;
    }
}
