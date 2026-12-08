package com.eldercare.demo.mapper;

import com.eldercare.demo.entity.ElderProfile;
import com.eldercare.demo.vo.ElderWithLatestCareVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ElderProfileMapper {

    int insert(ElderProfile elder);

    int updateById(ElderProfile elder);

    ElderProfile selectById(@Param("id") Long id);

    long countByCondition(@Param("elderName") String elderName,
                          @Param("careLevel") Integer careLevel,
                          @Param("status") Integer status);

    List<ElderWithLatestCareVO> selectPageWithLatestCare(@Param("elderName") String elderName,
                                                         @Param("careLevel") Integer careLevel,
                                                         @Param("status") Integer status,
                                                         @Param("offset") int offset,
                                                         @Param("limit") int limit);
}
