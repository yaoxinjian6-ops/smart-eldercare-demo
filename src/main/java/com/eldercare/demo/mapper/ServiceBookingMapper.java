package com.eldercare.demo.mapper;

import com.eldercare.demo.entity.ServiceBooking;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ServiceBookingMapper {

    ServiceBooking selectById(@Param("id") Long id);

    List<ServiceBooking> selectAll();

    /**
     * 条件更新（乐观状态流转）：仅当当前状态为 0（待确认）时才更新为 1（已完成），防止并发重复确认
     */
    int confirmIfPending(@Param("id") Long id);
}
