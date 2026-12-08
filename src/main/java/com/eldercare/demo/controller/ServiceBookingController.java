package com.eldercare.demo.controller;

import com.eldercare.demo.common.ApiResponse;
import com.eldercare.demo.dto.BookingConfirmRequest;
import com.eldercare.demo.entity.CareRecord;
import com.eldercare.demo.entity.ServiceBooking;
import com.eldercare.demo.service.ServiceBookingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class ServiceBookingController {

    private final ServiceBookingService serviceBookingService;

    public ServiceBookingController(ServiceBookingService serviceBookingService) {
        this.serviceBookingService = serviceBookingService;
    }

    @GetMapping
    public ApiResponse<List<ServiceBooking>> listAll() {
        return ApiResponse.ok(serviceBookingService.listAll());
    }

    /**
     * 接口 3：确认预约并自动生成一条护理记录
     * 考点：@Transactional(rollbackFor = Exception.class) 保证两张表要么同成、要么同回滚
     */
    @PostMapping("/confirm")
    public ApiResponse<CareRecord> confirm(@Valid @RequestBody BookingConfirmRequest request) {
        CareRecord record = serviceBookingService.confirmBooking(request);
        return ApiResponse.ok("预约已确认，并已自动生成护理记录", record);
    }
}
