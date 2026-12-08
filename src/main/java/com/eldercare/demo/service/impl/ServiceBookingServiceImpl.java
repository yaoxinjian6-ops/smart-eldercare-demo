package com.eldercare.demo.service.impl;

import com.eldercare.demo.dto.BookingConfirmRequest;
import com.eldercare.demo.entity.CareRecord;
import com.eldercare.demo.entity.ElderProfile;
import com.eldercare.demo.entity.ServiceBooking;
import com.eldercare.demo.mapper.CareRecordMapper;
import com.eldercare.demo.mapper.ElderProfileMapper;
import com.eldercare.demo.mapper.ServiceBookingMapper;
import com.eldercare.demo.service.ServiceBookingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ServiceBookingServiceImpl implements ServiceBookingService {

    private final ServiceBookingMapper serviceBookingMapper;
    private final ElderProfileMapper elderProfileMapper;
    private final CareRecordMapper careRecordMapper;

    public ServiceBookingServiceImpl(ServiceBookingMapper serviceBookingMapper,
                                     ElderProfileMapper elderProfileMapper,
                                     CareRecordMapper careRecordMapper) {
        this.serviceBookingMapper = serviceBookingMapper;
        this.elderProfileMapper = elderProfileMapper;
        this.careRecordMapper = careRecordMapper;
    }

    @Override
    public List<ServiceBooking> listAll() {
        return serviceBookingMapper.selectAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CareRecord confirmBooking(BookingConfirmRequest request) {
        // 1. 查询预约单是否存在
        ServiceBooking booking = serviceBookingMapper.selectById(request.getBookingId());
        if (booking == null) {
            throw new IllegalArgumentException("未找到 ID=" + request.getBookingId() + " 的服务预约单");
        }

        // 2. 拦截重复确认或已取消的预约单
        if (booking.getBookStatus() == null || booking.getBookStatus() != 0) {
            throw new IllegalStateException("该预约单已处理（当前状态=" + booking.getBookStatus() + "），请勿重复确认");
        }

        // 3. 校验关联老人是否存在且处于正常照护状态
        ElderProfile elder = elderProfileMapper.selectById(booking.getElderId());
        if (elder == null) {
            throw new IllegalArgumentException("关联老人档案不存在（elderId=" + booking.getElderId() + "）");
        }
        if (elder.getStatus() != null && elder.getStatus() == 0) {
            throw new IllegalStateException("该老人已退住，无法确认预约服务");
        }

        // 4. 数据库条件更新（乐观排他校验）：防止高并发下同一预约单被重复确认
        int updated = serviceBookingMapper.confirmIfPending(booking.getId());
        if (updated == 0) {
            throw new IllegalStateException("该预约单已被其他操作员确认，请勿重复提交");
        }

        // 5. 自动生成对应的护理服务记录（与上一步在同一事务中，若此步异常则预约状态自动回滚）
        CareRecord record = new CareRecord();
        record.setElderId(booking.getElderId());
        record.setNurseName(request.getNurseName().trim());
        record.setServiceItem(resolveServiceItem(booking.getBookType()));
        record.setServiceTime(LocalDateTime.now());
        String defaultRemark = "由预约单 #" + booking.getId() + "（" + booking.getBookDate() + " " + booking.getTimeSlot() + "）自动生成";
        record.setRemark(request.getRemark() == null || request.getRemark().trim().isEmpty()
                ? defaultRemark
                : request.getRemark().trim());

        careRecordMapper.insert(record);
        return record;
    }

    private String resolveServiceItem(Integer bookType) {
        if (bookType == null) {
            return "居家护理服务";
        }
        return switch (bookType) {
            case 1 -> "上门助医";
            case 2 -> "营养配餐";
            case 3 -> "康复理疗";
            default -> "居家护理服务";
        };
    }
}
