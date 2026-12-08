package com.eldercare.demo.controller;

import com.eldercare.demo.common.ApiResponse;
import com.eldercare.demo.common.PageResult;
import com.eldercare.demo.dto.ElderSaveRequest;
import com.eldercare.demo.entity.ElderProfile;
import com.eldercare.demo.service.ElderProfileService;
import com.eldercare.demo.vo.ElderWithLatestCareVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/elders")
public class ElderProfileController {

    private final ElderProfileService elderProfileService;

    public ElderProfileController(ElderProfileService elderProfileService) {
        this.elderProfileService = elderProfileService;
    }

    /**
     * 接口 1：新增/修改老人档案（传 id 为修改，不传 id 为新增）
     * 考点：@JsonFormat 东八区日期处理 + @Valid 非空与格式校验
     */
    @PostMapping
    public ApiResponse<ElderProfile> saveOrUpdate(@Valid @RequestBody ElderSaveRequest request) {
        ElderProfile saved = elderProfileService.saveOrUpdate(request);
        return ApiResponse.ok(saved);
    }

    /**
     * 接口 2：多条件分页联查老人及最新护理记录
     * 考点：MyBatis 动态 SQL + LEFT JOIN 联查 + 联合索引 idx_elder_name_care_level
     */
    @GetMapping("/page")
    public ApiResponse<PageResult<ElderWithLatestCareVO>> page(
            @RequestParam(required = false) String elderName,
            @RequestParam(required = false) Integer careLevel,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<ElderWithLatestCareVO> result = elderProfileService.pageEldersWithLatestCare(
                elderName, careLevel, status, pageNum, pageSize);
        return ApiResponse.ok(result);
    }
}
