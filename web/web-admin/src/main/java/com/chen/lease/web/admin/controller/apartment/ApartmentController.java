package com.chen.lease.web.admin.controller.apartment;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chen.lease.common.result.Result;
import com.chen.lease.model.entity.ApartmentInfo;
import com.chen.lease.model.enums.ReleaseStatus;
import com.chen.lease.web.admin.service.ApartmentInfoService;
import com.chen.lease.web.admin.vo.apartment.ApartmentDetailVo;
import com.chen.lease.web.admin.vo.apartment.ApartmentItemVo;
import com.chen.lease.web.admin.vo.apartment.ApartmentQueryVo;
import com.chen.lease.web.admin.vo.apartment.ApartmentSubmitVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(name = "公寓信息管理")
@RestController
@RequestMapping("/admin/apartment")
public class ApartmentController {


    @Autowired
    private ApartmentInfoService apartmentInfoService;

    /**
     * 保存或更新公寓信息
     * @param apartmentSubmitVo 公寓基本信息和公寓配套、公寓标签、公寓杂费值、公寓图片的组合实体
     * @return
     */
    @Operation(summary = "保存或更新公寓信息")
    @PostMapping("saveOrUpdate")
    public Result saveOrUpdate(@RequestBody ApartmentSubmitVo apartmentSubmitVo) {
        apartmentInfoService.saveOrUpdateApartment(apartmentSubmitVo);
        return Result.ok();
    }

    /**
     * 根据条件分页查询公寓列表（使用mybatis-plus提供的分页插件IPage）
     * @param current 第几页
     * @param size 每页的条数
     * @param queryVo 查询条件实体
     * @return Result<IPage<ApartmentItemVo>>
     */
    @Operation(summary = "根据条件分页查询公寓列表")
    @GetMapping("pageItem")
    public Result<IPage<ApartmentItemVo>> pageItem(@RequestParam long current, @RequestParam long size, ApartmentQueryVo queryVo) {

        //创建分页对象
        Page<ApartmentItemVo> page = new Page<>(current,size);

        //调用service层方法分页查询
        IPage<ApartmentItemVo> result = apartmentInfoService.pageItem(page, queryVo);

        return Result.ok(result);
    }

    @Operation(summary = "根据ID获取公寓详细信息")
    @GetMapping("getDetailById")
    public Result<ApartmentDetailVo> getDetailById(@RequestParam Long id){

        ApartmentDetailVo apartmentDetailVo = apartmentInfoService.getDetailById(id);

        return Result.ok(apartmentDetailVo);
    }

    @Operation(summary = "根据id删除公寓信息")
    @DeleteMapping("removeById")
    public Result removeById(@RequestParam Long id) {

        apartmentInfoService.removeApartmentById(id);

        return Result.ok();
    }

    @Operation(summary = "根据id修改公寓发布状态")
    @PostMapping("updateReleaseStatusById")
    public Result updateReleaseStatusById(@RequestParam Long id, @RequestParam ReleaseStatus status) {

        LambdaUpdateWrapper<ApartmentInfo> apartmentInfoUpdateWrapper = new LambdaUpdateWrapper<>();

        apartmentInfoUpdateWrapper.eq(ApartmentInfo::getId,id);

        apartmentInfoUpdateWrapper.set(ApartmentInfo::getIsRelease,status);

        apartmentInfoService.update(apartmentInfoUpdateWrapper);

        return Result.ok();
    }

    @Operation(summary = "根据区县id查询公寓信息列表")
    @GetMapping("listInfoByDistrictId")
    public Result<List<ApartmentInfo>> listInfoByDistrictId(@RequestParam Long id) {

        LambdaQueryWrapper<ApartmentInfo> apartmentInfoQueryWrapper = new LambdaQueryWrapper<>();

        apartmentInfoQueryWrapper.eq(ApartmentInfo::getDistrictId,id);

        List<ApartmentInfo> list = apartmentInfoService.list(apartmentInfoQueryWrapper);

        return Result.ok(list);
    }
}














