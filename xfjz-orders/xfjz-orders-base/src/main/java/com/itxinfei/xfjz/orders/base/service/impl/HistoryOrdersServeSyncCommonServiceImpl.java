package com.itxinfei.xfjz.orders.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.xfjz.api.customer.InstitutionStaffApi;
import com.itxinfei.xfjz.api.customer.ServeProviderApi;
import com.itxinfei.xfjz.api.orders.OrdersHistoryApi;
import com.itxinfei.xfjz.common.utils.CollUtils;
import com.itxinfei.xfjz.common.utils.DateUtils;
import com.itxinfei.xfjz.orders.base.mapper.HistoryOrdersServeSyncMapper;
import com.itxinfei.xfjz.orders.base.mapper.OrdersCanceledMapper;
import com.itxinfei.xfjz.orders.base.mapper.OrdersMapper;
import com.itxinfei.xfjz.orders.base.mapper.OrdersServeMapper;
import com.itxinfei.xfjz.orders.base.model.domain.HistoryOrdersServeSync;
import com.itxinfei.xfjz.orders.base.service.IHistoryOrdersServeSyncCommonService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务任务 服务实现类
 * </p>
 *
 * @author itxinfei
 * @since 2023-09-14
 */
@Service
public class HistoryOrdersServeSyncCommonServiceImpl extends ServiceImpl<HistoryOrdersServeSyncMapper, HistoryOrdersServeSync> implements IHistoryOrdersServeSyncCommonService {
}
