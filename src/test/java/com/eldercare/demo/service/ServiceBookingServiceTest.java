package com.eldercare.demo.service;

import com.eldercare.demo.dto.BookingConfirmRequest;
import com.eldercare.demo.entity.CareRecord;
import com.eldercare.demo.entity.ElderProfile;
import com.eldercare.demo.entity.ServiceBooking;
import com.eldercare.demo.mapper.CareRecordMapper;
import com.eldercare.demo.mapper.ElderProfileMapper;
import com.eldercare.demo.mapper.ServiceBookingMapper;
import com.eldercare.demo.service.impl.ServiceBookingServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 预约确认核心业务单元测试（对应简历：人工制定单测规格 + AI 生成单测代码 + 边界断言兜底）
 */
@ExtendWith(MockitoExtension.class)
class ServiceBookingServiceTest {

    @Mock
    private ServiceBookingMapper serviceBookingMapper;

    @Mock
    private ElderProfileMapper elderProfileMapper;

    @Mock
    private CareRecordMapper careRecordMapper;

    @InjectMocks
    private ServiceBookingServiceImpl serviceBookingService;

    @Test
    @DisplayName("用例1（正常流）：待确认预约单 + 在院老人 -> 成功改状态并自动生成护理记录")
    void confirmBooking_success() {
        // 1. 准备模拟数据（Given）
        ServiceBooking pendingBooking = new ServiceBooking();
        pendingBooking.setId(1L);
        pendingBooking.setElderId(10L);
        pendingBooking.setBookType(1); // 1 -> 上门助医
        pendingBooking.setBookDate(LocalDate.of(2026, 12, 8));
        pendingBooking.setTimeSlot("09:00-10:00");
        pendingBooking.setBookStatus(0); // 0 -> 待确认

        ElderProfile activeElder = new ElderProfile();
        activeElder.setId(10L);
        activeElder.setElderName("张建国");
        activeElder.setStatus(1); // 1 -> 正常照护

        when(serviceBookingMapper.selectById(1L)).thenReturn(pendingBooking);
        when(elderProfileMapper.selectById(10L)).thenReturn(activeElder);
        when(serviceBookingMapper.confirmIfPending(1L)).thenReturn(1);
        when(careRecordMapper.insert(any(CareRecord.class))).thenReturn(1);

        BookingConfirmRequest request = new BookingConfirmRequest();
        request.setBookingId(1L);
        request.setNurseName("周医生");
        request.setRemark("血压正常");

        // 2. 执行被测方法（When）
        CareRecord result = serviceBookingService.confirmBooking(request);

        // 3. 断言核对结果（Then）
        assertNotNull(result);
        assertEquals(10L, result.getElderId());
        assertEquals("周医生", result.getNurseName());
        assertEquals("上门助医", result.getServiceItem());
        assertEquals("血压正常", result.getRemark());
        verify(serviceBookingMapper, times(1)).confirmIfPending(1L);
        verify(careRecordMapper, times(1)).insert(any(CareRecord.class));
    }

    @Test
    @DisplayName("用例2（防重拦截）：已确认过的预约单再次提交 -> 抛 IllegalStateException 且绝不重复写护理记录")
    void confirmBooking_duplicateRejected() {
        ServiceBooking confirmedBooking = new ServiceBooking();
        confirmedBooking.setId(1L);
        confirmedBooking.setElderId(10L);
        confirmedBooking.setBookStatus(1); // 1 -> 已完成

        when(serviceBookingMapper.selectById(1L)).thenReturn(confirmedBooking);

        BookingConfirmRequest request = new BookingConfirmRequest();
        request.setBookingId(1L);
        request.setNurseName("周医生");

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> serviceBookingService.confirmBooking(request)
        );
        assertTrue(ex.getMessage().contains("请勿重复确认"));
        // 关键断言：确保没有执行更新，更没有往护理记录表插入脏数据
        verify(serviceBookingMapper, never()).confirmIfPending(any());
        verify(careRecordMapper, never()).insert(any());
    }

    @Test
    @DisplayName("用例3（异常边界）：关联老人档案不存在 -> 抛 IllegalArgumentException 且不改预约状态")
    void confirmBooking_elderNotFound() {
        ServiceBooking pendingBooking = new ServiceBooking();
        pendingBooking.setId(2L);
        pendingBooking.setElderId(999L);
        pendingBooking.setBookStatus(0);

        when(serviceBookingMapper.selectById(2L)).thenReturn(pendingBooking);
        when(elderProfileMapper.selectById(999L)).thenReturn(null);

        BookingConfirmRequest request = new BookingConfirmRequest();
        request.setBookingId(2L);
        request.setNurseName("李护士");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> serviceBookingService.confirmBooking(request)
        );
        assertTrue(ex.getMessage().contains("关联老人档案不存在"));
        verify(serviceBookingMapper, never()).confirmIfPending(any());
        verify(careRecordMapper, never()).insert(any());
    }

    @Test
    @DisplayName("用例4（并发竞争边界）：两个管理员同时点确认，数据库条件更新返回 0 行 -> 立刻抛异常不生成重复记录")
    void confirmBooking_concurrentRaceRejected() {
        ServiceBooking pendingBooking = new ServiceBooking();
        pendingBooking.setId(3L);
        pendingBooking.setElderId(10L);
        pendingBooking.setBookStatus(0);

        ElderProfile activeElder = new ElderProfile();
        activeElder.setId(10L);
        activeElder.setStatus(1);

        when(serviceBookingMapper.selectById(3L)).thenReturn(pendingBooking);
        when(elderProfileMapper.selectById(10L)).thenReturn(activeElder);
        // 模拟另一线程刚抢先把 book_status 改成了 1，本次 WHERE book_status=0 受影响行数为 0
        when(serviceBookingMapper.confirmIfPending(3L)).thenReturn(0);

        BookingConfirmRequest request = new BookingConfirmRequest();
        request.setBookingId(3L);
        request.setNurseName("王护士");

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> serviceBookingService.confirmBooking(request)
        );
        assertTrue(ex.getMessage().contains("已被其他操作员确认"));
        verify(careRecordMapper, never()).insert(any());
    }
}
