package com.eldercare.demo.service;

import com.eldercare.demo.common.PageResult;
import com.eldercare.demo.dto.ElderSaveRequest;
import com.eldercare.demo.entity.ElderProfile;
import com.eldercare.demo.vo.ElderWithLatestCareVO;

public interface ElderProfileService {

    ElderProfile saveOrUpdate(ElderSaveRequest request);

    PageResult<ElderWithLatestCareVO> pageEldersWithLatestCare(String elderName,
                                                               Integer careLevel,
                                                               Integer status,
                                                               int pageNum,
                                                               int pageSize);
}
