package com.eldercare.demo.service.impl;

import com.eldercare.demo.common.PageResult;
import com.eldercare.demo.dto.ElderSaveRequest;
import com.eldercare.demo.entity.ElderProfile;
import com.eldercare.demo.mapper.ElderProfileMapper;
import com.eldercare.demo.service.ElderProfileService;
import com.eldercare.demo.vo.ElderWithLatestCareVO;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class ElderProfileServiceImpl implements ElderProfileService {

    private final ElderProfileMapper elderProfileMapper;

    public ElderProfileServiceImpl(ElderProfileMapper elderProfileMapper) {
        this.elderProfileMapper = elderProfileMapper;
    }

    @Override
    public ElderProfile saveOrUpdate(ElderSaveRequest request) {
        ElderProfile entity = new ElderProfile();
        entity.setId(request.getId());
        entity.setElderName(request.getElderName().trim());
        entity.setBirthDate(request.getBirthDate());
        entity.setCareLevel(request.getCareLevel());
        entity.setEmergencyPhone(request.getEmergencyPhone().trim());
        entity.setStatus(request.getStatus() == null ? 1 : request.getStatus());

        if (entity.getId() == null) {
            elderProfileMapper.insert(entity);
        } else {
            ElderProfile existing = elderProfileMapper.selectById(entity.getId());
            if (existing == null) {
                throw new IllegalArgumentException("未找到 ID=" + entity.getId() + " 的老人档案");
            }
            elderProfileMapper.updateById(entity);
        }
        return elderProfileMapper.selectById(entity.getId());
    }

    @Override
    public PageResult<ElderWithLatestCareVO> pageEldersWithLatestCare(String elderName,
                                                                      Integer careLevel,
                                                                      Integer status,
                                                                      int pageNum,
                                                                      int pageSize) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 100);
        String trimmedName = (elderName == null || elderName.trim().isEmpty()) ? null : elderName.trim();

        long total = elderProfileMapper.countByCondition(trimmedName, careLevel, status);
        if (total == 0) {
            return new PageResult<>(0, safePageNum, safePageSize, Collections.emptyList());
        }

        int offset = (safePageNum - 1) * safePageSize;
        List<ElderWithLatestCareVO> records = elderProfileMapper.selectPageWithLatestCare(
                trimmedName, careLevel, status, offset, safePageSize);
        return new PageResult<>(total, safePageNum, safePageSize, records);
    }
}
