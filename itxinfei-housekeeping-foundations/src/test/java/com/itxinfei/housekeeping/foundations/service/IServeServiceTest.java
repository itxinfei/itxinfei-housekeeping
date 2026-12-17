package com.itxinfei.housekeeping.foundations.service;

import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.foundations.model.dto.request.ServePageQueryReqDTO;
import com.itxinfei.housekeeping.foundations.model.dto.response.*;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@SpringBootTest
@Slf4j
class IServeServiceTest {
private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(IServeServiceTest.class);
    @Resource
    private IServeService serveService;

    @Test
    void listServeItemByCityCode() {
        List<Long> longs = serveService.queryServeItemIdListByCityCode("010");
        log.info("{}", longs);
    }

//    @Test
//    void findHotServeListByCityCode() {
//        List<ServeAggregationSimpleResDTO> list = serveService.findHotServeListByCityCode("010");
//        System.out.println(list);
//    }
//
//    @Test
//    void findServeTypeListByCityCode() {
//        List<ServeAggregationTypeSimpleResDTO> list = serveService.findServeTypeListByCityCode("010");
//        System.out.println(list);
//    }
//
//    @Test
//    void findServeIconCategoryByCityCode() {
//        List<ServeCategoryResDTO> list = serveService.findServeIconCategoryByCityCode("010");
//        System.out.println(list.toString());
//    }

    @Test
    void findDetailById() {
        ServeAggregationSimpleResDTO detail = serveService.findDetailById(1693815624114970626L);
        log.info("{}", detail);
    }


    @Test
    void update() {
        serveService.update(1693815624114970626L, BigDecimal.valueOf(38.3));
    }

    @Test
    void changeHotStatus() {
        serveService.changeHotStatus(1693815624114970626L, 1);
    }


    //分页测试
    @Test
    public void test_page(){
        ServePageQueryReqDTO servePageQueryReqDTO = new ServePageQueryReqDTO();
        servePageQueryReqDTO.setRegionId(1677152267410149378L);
        servePageQueryReqDTO.setPageNo(1L);
        servePageQueryReqDTO.setPageSize(3L);
        PageResult<ServeResDTO> page = serveService.page(servePageQueryReqDTO);
        log.info("page : {}", page);
        Assert.notEmpty(page.getList(),"列表为空");
    }
}