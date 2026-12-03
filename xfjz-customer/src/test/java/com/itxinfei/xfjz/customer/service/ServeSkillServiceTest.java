package com.itxinfei.xfjz.customer.service;

import com.itxinfei.xfjz.common.constants.UserType;
import com.itxinfei.xfjz.common.model.CurrentUserInfo;
import com.itxinfei.xfjz.customer.model.dto.response.ServeSkillCategoryResDTO;
import com.itxinfei.xfjz.mvc.utils.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.annotation.Resource;
import java.util.List;

@SpringBootTest
@Slf4j
public class ServeSkillServiceTest {

    @Resource
    private IServeSkillService serveSkillService;

    @BeforeAll
    public static void setUp() {
        CurrentUserInfo currentUserInfo = new CurrentUserInfo(1694955099182362626L, null, null, UserType.INSTITUTION);
        UserContext.set(currentUserInfo);
    }

    @AfterAll
    public static void tearDown() throws Exception {
        UserContext.clear();
    }

    @Test
    public void testCategory() {
        List<ServeSkillCategoryResDTO> category = serveSkillService.category();
        log.info("category:{}", category);
    }
}
