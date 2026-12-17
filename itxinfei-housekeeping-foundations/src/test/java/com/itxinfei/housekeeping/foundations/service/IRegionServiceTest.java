package com.itxinfei.housekeeping.foundations.service;

import com.itxinfei.housekeeping.api.foundations.dto.response.RegionSimpleResDTO;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.annotation.Resource;
import java.util.List;

@SpringBootTest
class IRegionServiceTest {
private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(IRegionServiceTest.class);
    @Resource
    private IRegionService regionService;

    @Test
    void listSimple() {
        List<RegionSimpleResDTO> regionSimpleResDTOS = regionService.queryActiveRegionList();
        log.info("{}", regionSimpleResDTOS);
    }

//    @Test
//    void active() {
//        regionService.changeActiveStatus(1686303222843662337L, 1);
//    }
}