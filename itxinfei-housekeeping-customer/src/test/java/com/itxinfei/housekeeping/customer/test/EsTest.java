package com.itxinfei.housekeeping.customer.test;

import com.itxinfei.housekeeping.common.model.Location;
import com.itxinfei.housekeeping.common.utils.BeanUtils;
import com.itxinfei.housekeeping.customer.model.domain.ServeProviderInfo;
import com.itxinfei.housekeeping.customer.model.domain.ServeProviderSync;
import com.itxinfei.housekeeping.customer.service.IServeProviderSyncService;
import com.itxinfei.housekeeping.es.core.ElasticSearchTemplate;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@Slf4j
public class EsTest {

    @Resource
    private ElasticSearchTemplate elasticSearchTemplate;

    @Resource
    private IServeProviderSyncService serveProviderSyncService;

    public EsTest() {
    }

    @Test
    public void testBatchInsert() {

        List<ServeProviderSync> data = serveProviderSyncService.list();
        List<ServeProviderInfo> serveProviderInfos = BeanUtils.copyToList(data, ServeProviderInfo.class, (sync, info) -> {
            info.setLocation(new Location(sync.getLon(), sync.getLat()));
        });


        Boolean batchInsertResult = elasticSearchTemplate.opsForDoc().batchInsert("serve_provider_info_1", serveProviderInfos);
        log.info("batchInsertResult:{}", batchInsertResult);
    }
}
