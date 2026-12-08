package com.eldercare.demo.service;

import com.eldercare.demo.dto.BookingConfirmRequest;
import com.eldercare.demo.entity.CareRecord;
import com.eldercare.demo.entity.ServiceBooking;

import java.util.List;

public interface ServiceBookingService {

    List<ServiceBooking> listAll();

    /**
     * 确认预约并自动生成一条护理记录（同一事务内执行，任一步失败则整体回滚）
     */
    CareRecord confirmBooking(BookingConfirmRequest request);
}
