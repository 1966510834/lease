package com.chen.lease.web.app.controller.region;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chen.lease.common.result.Result;
import com.chen.lease.model.entity.CityInfo;
import com.chen.lease.model.entity.DistrictInfo;
import com.chen.lease.model.entity.ProvinceInfo;
import com.chen.lease.web.app.service.CityInfoService;
import com.chen.lease.web.app.service.DistrictInfoService;
import com.chen.lease.web.app.service.ProvinceInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "地区信息")
@RestController
@RequestMapping("/app/region")
public class RegionController {

    @Autowired
    private ProvinceInfoService provinceInfoService;

    @Autowired
    private CityInfoService cityInfoService;

    @Autowired
    private DistrictInfoService districtInfoService;

    @Operation(summary = "查询省份信息列表")
    @GetMapping("province/list")
    public Result<List<ProvinceInfo>> listProvince() {

        List<ProvinceInfo> result = provinceInfoService.list();

        return Result.ok(result);
    }

    @Operation(summary = "根据省份id查询城市信息列表")
    @GetMapping("city/listByProvinceId")
    public Result<List<CityInfo>> listCityInfoByProvinceId(@RequestParam Long id) {

        LambdaQueryWrapper<CityInfo> cityInfoQueryWrapper = new LambdaQueryWrapper<>();
        cityInfoQueryWrapper.eq(CityInfo::getProvinceId,id);

        List<CityInfo> result = cityInfoService.list(cityInfoQueryWrapper);

        return Result.ok(result);
    }

    @GetMapping("district/listByCityId")
    @Operation(summary = "根据城市id查询区县信息")
    public Result<List<DistrictInfo>> listDistrictInfoByCityId(@RequestParam Long id) {

        LambdaQueryWrapper<DistrictInfo> districtInfoQueryWrapper = new LambdaQueryWrapper<>();
        districtInfoQueryWrapper.eq(DistrictInfo::getCityId,id);

        List<DistrictInfo> result = districtInfoService.list(districtInfoQueryWrapper);

        return Result.ok(result);
    }
}
