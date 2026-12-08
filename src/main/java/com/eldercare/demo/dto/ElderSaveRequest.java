package com.eldercare.demo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public class ElderSaveRequest {

    /**
     * 传 id 为修改，不传 id 为新增
     */
    private Long id;

    @NotBlank(message = "老人姓名不能为空")
    private String elderName;

    @NotNull(message = "出生日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate birthDate;

    @NotNull(message = "护理等级不能为空")
    @Min(value = 1, message = "护理等级必须为 1(自理)、2(半失能) 或 3(全失能)")
    @Max(value = 3, message = "护理等级必须为 1(自理)、2(半失能) 或 3(全失能)")
    private Integer careLevel;

    @NotBlank(message = "家属紧急联系电话不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "家属紧急联系电话须为11位手机号")
    private String emergencyPhone;

    @Min(value = 0, message = "状态必须为 0(已退住) 或 1(正常照护)")
    @Max(value = 1, message = "状态必须为 0(已退住) 或 1(正常照护)")
    private Integer status;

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
}
