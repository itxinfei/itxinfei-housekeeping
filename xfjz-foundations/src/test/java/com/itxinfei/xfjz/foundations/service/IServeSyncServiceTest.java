package com.itxinfei.xfjz.foundations.service;

import com.itxinfei.xfjz.es.core.ElasticSearchTemplate;
import com.itxinfei.xfjz.foundations.constants.IndexConstants;
import com.itxinfei.xfjz.foundations.model.domain.ServeSync;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.annotation.Resource;
import java.util.List;

@SpringBootTest
class IServeSyncServiceTest {
    @Resource
    private ElasticSearchTemplate elasticSearchTemplate;
    @Resource
    private IServeSyncService serveSyncService;

    @Test
    void syncEs() {
        List<ServeSync> list = serveSyncService.list();
        elasticSearchTemplate.opsForDoc().batchInsert(IndexConstants.SERVE, list);
    }
}