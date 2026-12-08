package com.eldercare.demo.entity;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public class ServiceBooking {

    private Long id;
    private Long elderId;

    /**
     * 预约类型：1-上门助医，2-营养配餐，3-康复理疗
     */
    private Integer bookType;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate bookDate;

    private String timeSlot;

    /**
     * 状态：0-待确认，1-已完成，2-已取消
     */
    private Integer bookStatus;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getElderId() {
        return elderId;
    }

    public void setElderId(Long elderId) {
        this.elderId = elderId;
    }

    public Integer getBookType() {
        return bookType;
    }

    public void setBookType(Integer bookType) {
        this.bookType = bookType;
    }

    public LocalDate getBookDate() {
        return bookDate;
    }

    public void setBookDate(LocalDate bookDate) {
        this.bookDate = bookDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public Integer getBookStatus() {
        return bookStatus;
    }

    public void setBookStatus(Integer bookStatus) {
        this.bookStatus = bookStatus;
    }
}
