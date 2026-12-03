package com.itxinfei.xfjz.orders.seize.service.impl;

import cn.hutool.db.DbRuntimeException;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.xfjz.common.expcetions.BadRequestException;
import com.itxinfei.xfjz.common.utils.CollUtils;
import com.itxinfei.xfjz.common.utils.DateUtils;
import com.itxinfei.xfjz.orders.base.mapper.OrdersServeMapper;
import com.itxinfei.xfjz.orders.base.model.domain.OrdersServe;
import com.itxinfei.xfjz.orders.seize.service.IOrdersServeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.itxinfei.xfjz.orders.base.enums.ServeStatusEnum.*;

/**
 * <p>
 * 服务任务 服务实现类
 * </p>
 *
 * @author itxinfei
 * @since 2023-08-02
 */
@Service
public class OrdersServeServiceImpl extends ServiceImpl<OrdersServeMapper, OrdersServe> implements IOrdersServeService {


    @Override
    public List<Integer> countServeTimes(Long serveProviderId) {

        List<OrdersServe> list = lambdaQuery()
                .ge(OrdersServe::getId, 0)
                .eq(OrdersServe::getServeProviderId, serveProviderId)
                .in(OrdersServe::getServeStatus, Arrays.asList(NO_ALLOCATION.getStatus(), NO_SERVED.getStatus(), SERVING.getStatus()))
                .select(OrdersServe::getServeStartTime)
                .list();
        if(CollUtils.isEmpty(list)) {
            return null;
        }
        // 将预约时间转换成指定格式
        return list.stream()
                .map(ordersServe -> DateUtils.getFormatDate(ordersServe.getServeStartTime(), "yyyMMddHH").intValue())
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public Integer countNoServedNum(Long serveProviderId) {
        return lambdaQuery()
                .ge(OrdersServe::getId, 0)
                .eq(OrdersServe::getServeProviderId, serveProviderId)
                .in(OrdersServe::getServeStatus, Arrays.asList(NO_ALLOCATION.getStatus(), NO_SERVED.getStatus(), SERVING.getStatus()))
                .count().intValue();
    }

    @Override
    public OrdersServe findById(Long id) {
        return lambdaQuery()
                .eq(OrdersServe::getId, id)
                .ge(OrdersServe::getServeProviderId,0)
                .one();
    }


}
