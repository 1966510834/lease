package com.chen.lease.web.admin.service.impl;

import com.chen.lease.web.admin.service.ApartmentInfoService;
import com.chen.lease.web.admin.vo.apartment.ApartmentDetailVo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ApartmentInfoServiceImplTest {

    @Autowired
    private ApartmentInfoService apartmentInfoService;

    @Test
    void test(){
        ApartmentDetailVo apartmentDetailVo = apartmentInfoService.getDetailById(9L);
        System.out.println(apartmentDetailVo);
    }

}