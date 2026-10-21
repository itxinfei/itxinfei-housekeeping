package com.xinfei.orders.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinfei.api.customer.InstitutionStaffApi;
import com.xinfei.api.customer.ServeProviderApi;
import com.xinfei.api.orders.OrdersHistoryApi;
import com.xinfei.common.utils.CollUtils;
import com.xinfei.common.utils.DateUtils;
import com.xinfei.orders.base.mapper.HistoryOrdersServeSyncMapper;
import com.xinfei.orders.base.mapper.OrdersCanceledMapper;
import com.xinfei.orders.base.mapper.OrdersMapper;
import com.xinfei.orders.base.mapper.OrdersServeMapper;
import com.xinfei.orders.base.model.domain.HistoryOrdersServeSync;
import com.xinfei.orders.base.service.IHistoryOrdersServeSyncCommonService;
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
 * @author itcast
 * @since 2023-09-14
 */
@Service
public class HistoryOrdersServeSyncCommonServiceImpl extends ServiceImpl<HistoryOrdersServeSyncMapper, HistoryOrdersServeSync> implements IHistoryOrdersServeSyncCommonService {
}
