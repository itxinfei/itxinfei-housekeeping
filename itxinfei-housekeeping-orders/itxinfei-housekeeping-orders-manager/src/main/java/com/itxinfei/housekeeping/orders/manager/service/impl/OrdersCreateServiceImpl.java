package com.itxinfei.housekeeping.orders.manager.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.db.DbRuntimeException;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.api.customer.AddressBookApi;
import com.itxinfei.housekeeping.api.customer.CommonUserApi;
import com.itxinfei.housekeeping.api.customer.InstitutionStaffApi;
import com.itxinfei.housekeeping.api.customer.ServeProviderApi;
import com.itxinfei.housekeeping.api.customer.dto.response.CommonUserResDTO;
import com.itxinfei.housekeeping.api.customer.dto.response.AddressBookResDTO;
import com.itxinfei.housekeeping.api.customer.dto.response.InstitutionStaffResDTO;
import com.itxinfei.housekeeping.api.customer.dto.response.ServeProviderResDTO;
import com.itxinfei.housekeeping.api.foundations.ServeApi;
import com.itxinfei.housekeeping.api.foundations.dto.response.ServeAggregationResDTO;
import com.itxinfei.housekeeping.api.market.CouponApi;
import com.itxinfei.housekeeping.api.market.dto.response.CouponShareSnapshotDTO;
import com.itxinfei.housekeeping.api.market.PassApi;
import com.itxinfei.housekeeping.api.market.dto.response.PassApplyResDTO;
import com.itxinfei.housekeeping.api.market.dto.request.CouponUseBackReqDTO;
import com.itxinfei.housekeeping.api.market.dto.request.CouponUseReqDTO;
import com.itxinfei.housekeeping.api.market.dto.request.PassApplyReqDTO;
import com.itxinfei.housekeeping.api.market.dto.response.AvailableCouponsResDTO;
import com.itxinfei.housekeeping.api.market.dto.response.CouponUseResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderSimpleResDTO;
import com.itxinfei.housekeeping.api.trade.NativePayApi;
import com.itxinfei.housekeeping.api.trade.TradingApi;
import com.itxinfei.housekeeping.api.trade.JsapiPayApi;
import com.itxinfei.housekeeping.api.trade.dto.request.JsapiPayReqDTO;
import com.itxinfei.housekeeping.api.trade.dto.request.NativePayReqDTO;
import com.itxinfei.housekeeping.api.trade.dto.response.JsapiPayResDTO;
import com.itxinfei.housekeeping.api.trade.dto.response.NativePayResDTO;
import com.itxinfei.housekeeping.api.trade.dto.response.TradingResDTO;
import com.itxinfei.housekeeping.api.trade.enums.PayChannelEnum;
import com.itxinfei.housekeeping.api.trade.enums.TradingStateEnum;import com.itxinfei.housekeeping.common.constants.UserType;
import com.itxinfei.housekeeping.common.enums.EnableStatusEnum;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.common.expcetions.ForbiddenOperationException;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.model.msg.TradeStatusMsg;
import com.itxinfei.housekeeping.common.utils.*;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersCreateService;
import com.itxinfei.housekeeping.mysql.utils.PageUtils;
import com.itxinfei.housekeeping.orders.base.config.OrderStateMachine;
import com.itxinfei.housekeeping.orders.base.config.OrdersBaseConfigReader;
import com.itxinfei.housekeeping.orders.base.enums.OrderPayStatusEnum;
import com.itxinfei.housekeeping.orders.base.enums.OrderRefundStatusEnum;
import com.itxinfei.housekeeping.orders.base.enums.OrderStatusChangeEventEnum;
import com.itxinfei.housekeeping.orders.base.enums.OrderStatusEnum;
import com.itxinfei.housekeeping.orders.base.mapper.OrdersMapper;
import com.itxinfei.housekeeping.orders.base.model.domain.Orders;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersRefund;
import com.itxinfei.housekeeping.orders.base.model.domain.OrdersServe;
import com.itxinfei.housekeeping.orders.base.model.dto.OrderSnapshotDTO;
import com.itxinfei.housekeeping.orders.base.model.dto.RegionConfigSnapshotDTO;
import com.itxinfei.housekeeping.orders.base.service.IOrdersDiversionCommonService;
import com.itxinfei.housekeeping.orders.manager.model.dto.OrderCancelDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.OrderPageQueryReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.OrdersPayReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.request.PlaceOrderReqDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.OperationOrdersDetailResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.OrdersPayResDTO;
import com.itxinfei.housekeeping.orders.manager.model.dto.response.PlaceOrderResDTO;
import com.itxinfei.housekeeping.orders.manager.porperties.TradeProperties;
import com.itxinfei.housekeeping.orders.manager.service.IDiscountTierService;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersCreateService;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersManagerService;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersRefundService;
import com.itxinfei.housekeeping.orders.manager.service.IOrdersServeManagerService;
import com.itxinfei.housekeeping.orders.manager.strategy.OrderCancelStrategyManager;
import com.itxinfei.housekeeping.redis.helper.CacheHelper;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import static com.itxinfei.housekeeping.common.constants.ErrorInfo.Code.TRADE_FAILED;
import static com.itxinfei.housekeeping.orders.base.constants.FieldConstants.SORT_BY;
import static com.itxinfei.housekeeping.orders.base.constants.OrderConstants.PRODUCT_APP_ID;
import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.Lock.ORDERS_CODE_SEQ;
import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.Lock.ORDERS_SHARD_KEY_ID_GENERATOR;
import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.RedisKey.ORDERS;
import static com.itxinfei.housekeeping.orders.base.constants.RedisConstants.Ttl.ORDERS_PAGE_TTL;

/**
 * <p>
 * 下单服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-07-10
 */
@Slf4j
@Service
public class OrdersCreateServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements IOrdersCreateService {
    @Resource
    private IOrdersServeManagerService ordersServeManagerService;

    @Resource
    private ServeApi serveApi;

    @Resource
    private TradingApi tradingApi;

    @Resource
    private AddressBookApi addressBookApi;

    @Resource
    private IOrdersCreateService owner;

    @Resource
    private RedisTemplate<String, Long> redisTemplate;

    @Resource
    private ServeProviderApi serveProviderApi;
    @Resource
    private InstitutionStaffApi institutionStaffApi;
    @Resource
    private OrderCancelStrategyManager orderCancelStrategyManager;

    @Resource
    private IOrdersDiversionCommonService ordersDiversionService;
    @Resource
    private OrderStateMachine orderStateMachine;
    @Resource
    private TradeProperties tradeProperties;
    @Resource
    private NativePayApi nativePayApi;
    @Resource
    private JsapiPayApi jsapiPayApi;
    @Resource
    private CommonUserApi commonUserApi;
    @Resource
    private OrdersBaseConfigReader configReader;
    @Resource
    private CacheHelper cacheHelper;

    @Resource
    private CouponApi couponApi;

    @Resource
    private com.itxinfei.housekeeping.orders.base.config.CouponShareRateResolver couponShareRateResolver;

    @Resource
    private PassApi passApi;

    @Resource
    private com.itxinfei.housekeeping.api.foundations.SysConfigApi sysConfigApi;

    @Resource
    private com.itxinfei.housekeeping.api.foundations.RegionApi regionApi;

    @Resource
    private com.itxinfei.housekeeping.statemachine.snapshot.BizSnapshotService bizSnapshotService;

    @Resource
    private IOrdersRefundService ordersRefundService;

    @Resource
    private IDiscountTierService discountTierService;

    /**
     * 折扣率归一：空值或越界（<0 / >1）回落无折扣 1.0000（S3-A2）
     */
    private BigDecimal normalizeRate(BigDecimal rate) {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) < 0 || rate.compareTo(BigDecimal.ONE) > 0) {
            return BigDecimal.ONE;
        }
        return rate;
    }

    /**
     * 阶梯折后小计 = 服务费原价 × 阶梯率 + 上门费（S3-A2，只作用于服务费）
     */
    private BigDecimal tierDiscounted(BigDecimal originServiceFee, BigDecimal visitFee, Long userId) {
        BigDecimal rate = normalizeRate(discountTierService.resolveRate(userId));
        return originServiceFee.multiply(rate).add(visitFee);
    }

    /**
     * 订单服务费原价 = 单价 × 购买数量
     */
    private BigDecimal originServiceFeeOf(Orders orders) {
        return orders.getPrice().multiply(new BigDecimal(orders.getPurNum()));
    }

    /**
     * 生成订单id 格式：{yyMMdd}{13位id}
     *
     * @return
     */
    private Long generatorOrderId() {
        //通过Redis自增序列得到序号
        Long id = redisTemplate.opsForValue().increment(ORDERS_SHARD_KEY_ID_GENERATOR, 1);
        long orderId = DateUtils.getFormatDate(LocalDateTime.now(), "yyMMdd") * 10000000000000L + id;
        return orderId;
    }

    @Override
    public Long nextOrdersId() {
        return generatorOrderId();
    }

    /**
     * 生成订单号：yyyyMMddHHmmss + 6 位零填充序列。
     * 独立于订单 id 的自增序列，两者互不影响；规则只用于对外展示与客服检索。
     */
    private String generatorOrdersCode() {
        Long seq = redisTemplate.opsForValue().increment(ORDERS_CODE_SEQ, 1);
        return DateUtils.getFormatDate(LocalDateTime.now(), "yyyyMMddHHmmss")
                + String.format("%06d", seq % 1_000_000);
    }

    @Override
    public List<AvailableCouponsResDTO> getAvailableCoupons(Long serveId, Integer purNum) {
        // 1.获取服务
        ServeAggregationResDTO serveResDTO = serveApi.findById(serveId);
        if (serveResDTO == null || serveResDTO.getSaleStatus() != 2) {
            throw new BadRequestException("服务不可用");
        }
        // 2.计算折后小计（S3-A2/A4：券门槛按阶梯折后判断，不按原价）
        BigDecimal originServiceFee = serveResDTO.getPrice().multiply(new BigDecimal(purNum));
        BigDecimal visitFee = serveResDTO.getVisitFee() == null ? BigDecimal.ZERO : serveResDTO.getVisitFee();
        BigDecimal totalAmount = tierDiscounted(originServiceFee, visitFee, UserContext.currentUserId());
        // 3.获取可用优惠券,并返回优惠券列表；带上城市/服务项用于活动适用范围过滤（GAP-MK-006）
        return couponApi.getAvailable(totalAmount, serveResDTO.getCityCode(), serveResDTO.getServeItemId());
        //return null;
    }

    @Override
    public PlaceOrderResDTO placeOrder(PlaceOrderReqDTO placeOrderReqDTO) {
        // 0. 待支付订单上限 5 笔（CU-ORD-003）
        // 运营代客下单时由调用方显式指定客户 id；C 端接口会在进入本方法前清空该字段，避免越权替他人下单
        Long userId = ObjectUtils.isNotNull(placeOrderReqDTO.getConsumerUserId())
                ? placeOrderReqDTO.getConsumerUserId()
                : UserContext.currentUserId();
        Long unpaid = baseMapper.selectCount(Wrappers.<Orders>lambdaQuery()
                .eq(Orders::getUserId, userId)
                .eq(Orders::getOrdersStatus, OrderStatusEnum.NO_PAY.getStatus()));
        if (unpaid != null && unpaid >= 5) {
            throw new BadRequestException("请先支付或取消已有订单");
        }
        // 0.1 防连点幂等：3 秒内同 serveId+预约时间+地址 只生成 1 单
        String idemKey = "order:idem:" + userId + ":" + placeOrderReqDTO.getServeId()
                + ":" + placeOrderReqDTO.getServeStartTime() + ":" + placeOrderReqDTO.getAddressBookId();
        Boolean first = redisTemplate.opsForValue().setIfAbsent(idemKey, 1L, 3, java.util.concurrent.TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(first)) {
            throw new BadRequestException("订单处理中，请勿重复提交");
        }
        // 1.数据校验
        // 校验服务地址
        AddressBookResDTO detail = addressBookApi.detail(placeOrderReqDTO.getAddressBookId());
        if (detail == null) {
            throw new BadRequestException("预约地址异常，无法下单");
        }
        // 服务
        ServeAggregationResDTO serveResDTO = serveApi.findById(placeOrderReqDTO.getServeId());
        //服务下架不可下单
        if (serveResDTO == null || serveResDTO.getSaleStatus() != 2) {
            throw new BadRequestException("服务不可用");
        }

        // 2.下单前数据准备
        Orders orders = new Orders();
        // id 订单id
        orders.setId(generatorOrderId());
        // 订单号（对外展示用，此前一直为空）
        orders.setOrdersCode(generatorOrdersCode());
        // userId
        orders.setUserId(userId);
        // 订单状态
        orders.setOrdersStatus(OrderStatusEnum.NO_PAY.getStatus());
        // 支付状态，暂不支持，初始化一个空状态
        orders.setPayStatus(OrderPayStatusEnum.NO_PAY.getStatus());
        // 服务时间
        orders.setServeStartTime(placeOrderReqDTO.getServeStartTime());
        // 购买数量
        orders.setPurNum(NumberUtils.null2Default(placeOrderReqDTO.getPurNum(), 1));
        // 地理位置
        orders.setLon(detail.getLon());
        orders.setLat(detail.getLat());

        String serveAddress = new StringBuffer(detail.getProvince())
                .append(detail.getCity())
                .append(detail.getCounty())
                .append(detail.getAddress())
                .toString();
        orders.setServeAddress(serveAddress);
        // 联系人
        orders.setContactsName(detail.getName());
        orders.setContactsPhone(detail.getPhone());

        //服务类型信息
        orders.setServeTypeId(serveResDTO.getServeTypeId());
        orders.setServeTypeName(serveResDTO.getServeTypeName());
        // 服务id
        orders.setServeId(placeOrderReqDTO.getServeId());
        // 服务项id
        orders.setServeItemId(serveResDTO.getServeItemId());
        orders.setServeItemName(serveResDTO.getServeItemName());
        orders.setServeItemImg(serveResDTO.getServeItemImg());
        orders.setUnit(serveResDTO.getUnit());
        // 价格
        orders.setPrice(serveResDTO.getPrice());
        // 城市编码
        orders.setCityCode(serveResDTO.getCityCode());
        // 计算（07 方案：订单总额 = 服务费 + 每单上门费；折扣只作用于服务费）
        BigDecimal visitFee = serveResDTO.getVisitFee() == null ? BigDecimal.ZERO : serveResDTO.getVisitFee();
        if (visitFee.compareTo(BigDecimal.ZERO) < 0) {
            visitFee = BigDecimal.ZERO;
        }
        orders.setVisitFee(visitFee);
        // 补贴拆分先置 0，次卡核销后由 addWithPass 回填
        orders.setPassDiscountAmount(BigDecimal.ZERO);
        orders.setFreeVisitFeeAmount(BigDecimal.ZERO);
        // S3-A2 阶梯折扣锁价：只作用于服务费原价，与权益包取优不叠加
        BigDecimal originServiceFee = orders.getPrice().multiply(new BigDecimal(orders.getPurNum()));
        BigDecimal tierRate = normalizeRate(discountTierService.resolveRate(userId));
        BigDecimal serviceFeeAfter = originServiceFee.multiply(tierRate).setScale(2, RoundingMode.HALF_UP);
        orders.setTierRate(tierRate);
        orders.setPassRate(BigDecimal.ONE);
        orders.setAppliedRate(tierRate);
        orders.setServiceFeeAfter(serviceFeeAfter);
        // 订单总金额 服务费（价格 * 购买数量）+ 上门费（原价口径，结算/对账基准）
        orders.setTotalAmount(originServiceFee.add(visitFee));
        //排序字段
        long sortBy = DateUtils.toEpochMilli(orders.getServeStartTime()) + orders.getId() % 100000;
        orders.setSortBy(sortBy);

        // 次卡与优惠券互斥（MK-CARD-001）
        if (ObjectUtils.isNotNull(placeOrderReqDTO.getPassId())
                && ObjectUtils.isNotNull(placeOrderReqDTO.getCouponId())) {
            throw new BadRequestException("次卡与优惠券不可同时使用");
        }

        // 使用优惠券下单（S3-A4：券门槛按阶梯折后小计判断）
        if (ObjectUtils.isNotNull(placeOrderReqDTO.getCouponId())) {
            // 使用优惠券，走全局事务
            owner.addWithCoupon(orders, placeOrderReqDTO.getCouponId());
        } else if (ObjectUtils.isNotNull(placeOrderReqDTO.getPassId())) {
            // 使用次卡，走全局事务（阶梯与权益包取优在 market 内完成并回传快照）
            owner.addWithPass(orders, placeOrderReqDTO.getPassId());
        } else {
            // 无券无卡：阶梯折让直接落优惠
            BigDecimal serviceDiscount = originServiceFee.subtract(serviceFeeAfter);
            orders.setDiscountAmount(serviceDiscount);
            orders.setRealPayAmount(orders.getTotalAmount().subtract(serviceDiscount));
            // 无优惠券下单，走本地事务
            owner.add(orders);
        }
        log.info(orders.toString());
        return new PlaceOrderResDTO(orders.getId());
    }


    /**
     * 更新支付状态
     *
     * @param id        订单id
     * @param payStatus 支付状态
     */
    @Override
    public Boolean updatePayStatus(Long id, Integer payStatus) {
        LambdaUpdateWrapper<Orders> updateWrapper = Wrappers.<Orders>lambdaUpdate()
                .eq(Orders::getId, id)
                .ne(Orders::getPayStatus, payStatus)
                .set(Orders::getPayStatus, payStatus);
        return super.update(updateWrapper);
    }

    /**
     * 更新退款状态
     *
     * @param id           订单id
     * @param refundStatus 退款状态
     * @param refundId     第三方支付的退款单号
     * @param refundNo     支付服务退款单号
     */
    @Override
    public Boolean updateRefundStatus(Long id, Integer refundStatus, String refundId, Long refundNo) {
        LambdaUpdateWrapper<Orders> updateWrapper = Wrappers.<Orders>lambdaUpdate()
                .eq(Orders::getId, id)
                .ne(Orders::getRefundStatus, refundStatus)
                .set(Orders::getRefundStatus, refundStatus)
                .set(ObjectUtil.isNotEmpty(refundId), Orders::getRefundId, refundId)
                .set(ObjectUtil.isNotEmpty(refundNo), Orders::getRefundNo, refundNo);
        return super.update(updateWrapper);
    }
    /**
     * 查询超时订单id列表
     *
     * @param count 数量
     * @return 订单id列表
     */
    @Override
    public List<Orders> queryOverTimePayOrdersListByCount(Integer count) {
        // 待支付超时时长读参数中心 order.pay.timeoutMinutes（GAP-CFG-001，默认 15 分钟）
        int payTimeoutMinutes = 15;
        try {
            String value = sysConfigApi.get("order.pay.timeoutMinutes", null);
            if (value != null) {
                payTimeoutMinutes = Integer.parseInt(value.trim());
            }
        } catch (Exception ignored) {
            // 读配置失败按默认 15 分钟兜底
        }
        LambdaQueryWrapper<Orders> queryWrapper = Wrappers.<Orders>lambdaQuery()
                .eq(Orders::getOrdersStatus, OrderStatusEnum.NO_PAY.getStatus())
                .lt(Orders::getCreateTime, LocalDateTime.now().minusMinutes(payTimeoutMinutes))
                .gt(Orders::getId, 0)
                .gt(Orders::getUserId, 0)
                .orderByAsc(Orders::getCreateTime);
        // 不用 last("LIMIT N")：与全局分页拦截器叠加成非法 SQL（见 05 清单 P1-3）；条数限制改由内存截断
        int maxRows = count == null ? 0 : Math.max(1, count);
        List<Orders> ordersList = baseMapper.selectList(queryWrapper).stream().limit(maxRows).toList();
        if (ObjectUtil.isEmpty(ordersList)) {
            return Collections.emptyList();
        }

        return ordersList;
    }
    /**
     * 支付成功， 其他信息暂且不填
     *
     * @param tradeStatusMsg 交易状态消息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void paySuccess(TradeStatusMsg tradeStatusMsg) {
        //查询订单
        Orders orders = baseMapper.selectById(tradeStatusMsg.getProductOrderNo());
        if (orders == null) {
            log.warn("支付成功通知订单不存在：productOrderNo={}", tradeStatusMsg.getProductOrderNo());
            return;
        }

        //第三方支付单号校验
        if (ObjectUtil.isEmpty(tradeStatusMsg.getTransactionId())) {
            throw new CommonException("支付成功通知缺少第三方支付单号");
        }

        // GAP-PAY-005：订单已取消/已关闭后才收到支付成功回调（超时关单与到款竞态），
        // 不再进入履约链路；按实付金额登记退款单，交由现有退款 Job 兜底原路退回，退款终态由回调回写。
        if (ObjectUtil.equal(OrderStatusEnum.CANCELED.getStatus(), orders.getOrdersStatus())
                || ObjectUtil.equal(OrderStatusEnum.CLOSED.getStatus(), orders.getOrdersStatus())) {
            refundClosedOrder(orders, tradeStatusMsg);
            return;
        }

        if (ObjectUtil.notEqual(OrderStatusEnum.NO_PAY.getStatus(), orders.getOrdersStatus())) {
            log.info("当前订单：{}，不是待支付状态，忽略支付成功通知", orders.getId());
            return;
        }

        // 修改订单状态和支付状态
        LocalDateTime payTime = LocalDateTime.now();
        OrderSnapshotDTO orderSnapshotDTO = OrderSnapshotDTO.builder()
                .payTime(payTime)
                .tradingOrderNo(tradeStatusMsg.getTradingOrderNo())
                .tradingChannel(tradeStatusMsg.getTradingChannel())
                .thirdOrderId(tradeStatusMsg.getTransactionId())
                .payStatus(OrderPayStatusEnum.PAY_SUCCESS.getStatus())
                .build();
        // 券分摊快照（20-Sprint4 §4.3/§4.4）：支付时点固化券实抵/发行方/基线比例，结算只读快照
        fillCouponShareSnapshot(orders, orderSnapshotDTO);
        orderStateMachine.changeStatus(orders.getUserId(), String.valueOf(orders.getId()), OrderStatusChangeEventEnum.PAYED, orderSnapshotDTO);
        // 状态机只改库不刷新当前实例，此处按落库值回填，否则分流写 orders_seize 时 pay_time 仍是 null
        orders.setPayTime(payTime);
        orders.setPayStatus(OrderPayStatusEnum.PAY_SUCCESS.getStatus());
        // 区域调度参数快照（GAP-DISP-001，决策 3）：支付成功即固化 config_region 与 serve.price，
        // 派单/退款/评价只读快照，在途订单不受后续配置变更影响
        saveRegionConfigSnapshot(orders);
        // 订单分流
        ordersDiversionService.diversion(orders);
    }

    /**
     * 填充券分摊快照三字段：市场域权威值优先，缺失/异常按平台券+订单优惠额兜底并告警。
     * 无券订单不写（结算侧视为无券分摊）。
     *
     * @param orders   订单
     * @param snapshot 待写入状态机的订单快照
     */
    private void fillCouponShareSnapshot(Orders orders, OrderSnapshotDTO snapshot) {
        if (ObjectUtil.isEmpty(orders.getCouponId())) {
            return;
        }
        Integer issuer = null;
        BigDecimal paid = null;
        try {
            CouponShareSnapshotDTO cs = couponApi.getByOrdersId(orders.getId());
            if (cs != null && cs.getCouponId() != null) {
                issuer = cs.getIssuerType();
                paid = cs.getUsedAmount();
            } else {
                log.error("[券分摊] 支付成功但市场域未查到已核销券，按平台券兜底 orderId={}, couponId={}",
                        orders.getId(), orders.getCouponId());
            }
        } catch (Exception e) {
            log.error("[券分摊] 查询市场域券分摊信息失败，按平台券+订单优惠额兜底 orderId={}, err={}",
                    orders.getId(), e.getMessage(), e);
        }
        // 红线5：发行方缺失=平台券处理并告警；实抵额缺失用订单优惠额兜底
        if (issuer == null) {
            issuer = 1;
        }
        if (paid == null) {
            paid = orders.getDiscountAmount();
        }
        snapshot.setCouponIssuer(issuer);
        snapshot.setCouponPaid(paid);
        snapshot.setCouponShareRate(couponShareRateResolver.resolveBaseline(issuer, orders.getCityCode()));
    }

    /**
     * 已取消/已关闭订单收到支付成功后的退款登记（GAP-PAY-005）。
     * 幂等：已有待处理退款单则不重复登记；金额为 0 或无交易单号时仅告警，不发起退款。
     *
     * @param orders          订单
     * @param tradeStatusMsg  支付成功消息
     */
    private void refundClosedOrder(Orders orders, TradeStatusMsg tradeStatusMsg) {
        Long tradingOrderNo = tradeStatusMsg.getTradingOrderNo() == null
                ? orders.getTradingOrderNo() : tradeStatusMsg.getTradingOrderNo();
        BigDecimal realPayAmount = orders.getRealPayAmount();

        if (tradingOrderNo == null || realPayAmount == null
                || realPayAmount.compareTo(BigDecimal.ZERO) <= 0) {
            log.error("已取消/关闭订单到款但缺少交易单号或金额，需人工退款：orderId={}, tradingOrderNo={}, amount={}",
                    orders.getId(), tradingOrderNo, realPayAmount);
            return;
        }

        // 幂等：按订单号（退款单主键即订单号）判断是否已登记退款
        Long existRefund = ordersRefundService.lambdaQuery()
                .eq(OrdersRefund::getId, orders.getId())
                .count();
        if (existRefund != null && existRefund > 0) {
            log.info("订单 {} 退款已登记，不重复处理重复支付成功回调", orders.getId());
            return;
        }

        OrdersRefund ordersRefund = new OrdersRefund();
        ordersRefund.setId(orders.getId());
        ordersRefund.setTradingOrderNo(tradingOrderNo);
        ordersRefund.setRealPayAmount(realPayAmount);
        ordersRefundService.save(ordersRefund);

        // 订单退款状态置为退款中；退款终态由 TradeRefundStatusListener 回写
        updateRefundStatus(orders.getId(), OrderRefundStatusEnum.REFUNDING.getStatus(), null, null);
        log.warn("已取消/关闭订单 {} 收到支付成功，已登记全额退款 {}，交易单号={}",
                orders.getId(), realPayAmount, tradingOrderNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payCancel(TradeStatusMsg tradeStatusMsg) {
        Orders orders = baseMapper.selectById(tradeStatusMsg.getProductOrderNo());
        if (orders == null) {
            log.warn("支付取消通知订单不存在：productOrderNo={}", tradeStatusMsg.getProductOrderNo());
            return;
        }
        // 仅待支付订单可按取消处理；已进入履约链路的订单不走本分支
        if (!ObjectUtil.equal(OrderStatusEnum.NO_PAY.getStatus(), orders.getOrdersStatus())) {
            log.info("订单 {} 非待支付状态（{}），忽略支付取消通知", orders.getId(), orders.getOrdersStatus());
            return;
        }
        OrderSnapshotDTO orderSnapshotDTO = OrderSnapshotDTO.builder()
                .tradingOrderNo(tradeStatusMsg.getTradingOrderNo())
                .tradingChannel(tradeStatusMsg.getTradingChannel())
                .thirdOrderId(tradeStatusMsg.getTransactionId())
                .payStatus(OrderPayStatusEnum.NO_PAY.getStatus())
                .build();
        orderStateMachine.changeStatus(orders.getUserId(), String.valueOf(orders.getId()),
                OrderStatusChangeEventEnum.CANCEL, orderSnapshotDTO);
        log.info("订单 {} 支付取消/失败，已置为已取消，交易状态={}", orders.getId(), tradeStatusMsg.getStatusCode());
    }

    /**
     * 支付成功时把区域调度参数与价格快照进 biz_snapshot（stateMachineName=orders_region_config）
     */
    private void saveRegionConfigSnapshot(Orders orders) {
        try {
            com.itxinfei.housekeeping.api.foundations.dto.response.ConfigRegionInnerResDTO configRegion =
                    regionApi.findConfigRegionByCityCode(orders.getCityCode());
            RegionConfigSnapshotDTO snapshotDTO = RegionConfigSnapshotDTO.builder()
                    .cityCode(orders.getCityCode())
                    .staffReceiveOrderMax(configRegion == null ? null : configRegion.getStaffReceiveOrderMax())
                    .institutionReceiveOrderMax(configRegion == null ? null : configRegion.getInstitutionReceiveOrderMax())
                    .staffServeRadius(configRegion == null ? null : configRegion.getStaffServeRadius())
                    .institutionServeRadius(configRegion == null ? null : configRegion.getInstitutionServeRadius())
                    .diversionInterval(configRegion == null ? null : configRegion.getDiversionInterval())
                    .seizeTimeoutInterval(configRegion == null ? null : configRegion.getSeizeTimeoutInterval())
                    .dispatchStrategy(configRegion == null ? null : configRegion.getDispatchStrategy())
                    .dispatchRoundIntervalSeconds(configRegion == null ? null : configRegion.getDispatchPerRoundInterval())
                    .serveId(orders.getServeId())
                    .servePrice(orders.getPrice())
                    .build();
            bizSnapshotService.save(null, "orders_region_config", String.valueOf(orders.getId()),
                    OrderStatusEnum.DISPATCHING, JsonUtils.toJsonStr(snapshotDTO));
        } catch (Exception e) {
            // 快照失败不阻断支付主流程，派单侧会回退到实时读配置
            log.warn("订单 {} 区域配置快照失败，派单将回退实时读配置", orders.getId(), e);
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Orders orders) {
        boolean save = this.save(orders);
        if (!save) {
            throw new DbRuntimeException("下单失败");
        }

        //状态机启动
        OrderSnapshotDTO orderSnapshotDTO = BeanUtil.toBean(baseMapper.selectById(orders.getId()), OrderSnapshotDTO.class);
        orderSnapshotDTO.setPayStatus(OrderPayStatusEnum.NO_PAY.getStatus());
        orderStateMachine.start(orders.getUserId(), orders.getId().toString(), orderSnapshotDTO);
    }

    @Override
    public int getPayResultFromTradServer(Long id) {
        //查询订单表
        Orders orders = baseMapper.selectById(id);
        if (ObjectUtil.isNull(orders)) {
            throw new CommonException(TRADE_FAILED, "订单不存在");
        }
        //支付结果
        Integer payStatus = orders.getPayStatus();
        //未支付且已存在支付服务的交易单号此时远程调用支付服务查询支付结果
        if (OrderPayStatusEnum.NO_PAY.getStatus() == payStatus
                && ObjectUtil.isNotEmpty(orders.getTradingOrderNo())) {
            //远程调用支付服务查询支付结果：trade 未启动/网络异常时不能拖垮订单详情与列表
            TradingResDTO tradingResDTO;
            try {
                tradingResDTO = tradingApi.findTradResultByTradingOrderNo(orders.getTradingOrderNo());
            } catch (Exception e) {
                log.warn("订单 {} 支付结果查询失败（trade 不可用），本次按未知处理，不自动取消", id, e);
                return IOrdersCreateService.PAY_QUERY_FAILED;
            }
            //如果支付成功这里更新订单状态
            if (ObjectUtil.isNotNull(tradingResDTO)
                    && ObjectUtil.equals(tradingResDTO.getTradingState(), TradingStateEnum.YJS)) {
                //设置订单的支付状态成功
                TradeStatusMsg msg = TradeStatusMsg.builder()
                        .productOrderNo(orders.getId())
                        .tradingChannel(tradingResDTO.getTradingChannel())
                        .statusCode(TradingStateEnum.YJS.getCode())
                        .tradingOrderNo(tradingResDTO.getTradingOrderNo())
                        .transactionId(tradingResDTO.getTransactionId())
                        .build();
                paySuccess(msg);
                return OrderPayStatusEnum.PAY_SUCCESS.getStatus();
            }
        }
        return payStatus;
    }

    /**
     * 订单支付
     *
     * @param id              订单id
     * @param ordersPayReqDTO 订单支付请求体
     * @return 订单支付响应体
     */
    @Override
    public OrdersPayResDTO pay(Long id, OrdersPayReqDTO ordersPayReqDTO) {
        Orders orders =  baseMapper.selectById(id);
        if (ObjectUtil.isNull(orders)) {
            throw new CommonException(TRADE_FAILED, "订单不存在");
        }
        //订单的支付状态为成功直接返回
        if (OrderPayStatusEnum.PAY_SUCCESS.getStatus() == orders.getPayStatus()
                && ObjectUtil.isNotEmpty(orders.getTradingOrderNo())) {
            OrdersPayResDTO ordersPayResDTO = new OrdersPayResDTO();
            BeanUtil.copyProperties(orders, ordersPayResDTO);
            ordersPayResDTO.setProductOrderNo(orders.getId());
            return ordersPayResDTO;
        }

        PayChannelEnum channel = ordersPayReqDTO.getTradingChannel();

        // 线下收款（现金/对公转账）：不调用第三方，也不受 pay.realEnabled 限制。
        // 直接生成线下交易单（付款中），等运营在后台确认到账后置为已付款。
        if (ObjectUtil.equal(PayChannelEnum.OFFLINE, channel)) {
            NativePayResDTO offlineTrading = generatQrCode(orders, channel);
            OrdersPayResDTO offlineResDTO = BeanUtil.toBean(offlineTrading, OrdersPayResDTO.class);
            offlineResDTO.setProductOrderNo(orders.getId());
            offlineResDTO.setPayStatus(OrderPayStatusEnum.NO_PAY.getStatus());
            return offlineResDTO;
        }

        // 模拟支付：自建收银台，不调三方，不受 pay.realEnabled 限制；二维码指向本服务收银台页面
        if (ObjectUtil.equal(PayChannelEnum.MOCK, channel)) {
            NativePayResDTO mockTrading = generatQrCode(orders, channel);
            OrdersPayResDTO mockResDTO = BeanUtil.toBean(mockTrading, OrdersPayResDTO.class);
            mockResDTO.setProductOrderNo(orders.getId());
            mockResDTO.setPayStatus(OrderPayStatusEnum.NO_PAY.getStatus());
            return mockResDTO;
        }

        // GAP-PAY-001/GAP-PAY-006 支付开关：总开关关闭或该渠道未开放真实收款时，不发起真实支付
        if (!realPayEnabled(orders.getCityCode()) || !realChannelAllowed(orders.getCityCode(), channel)) {
            String whitelist = sandboxWhitelist(orders.getCityCode());
            // 白名单留空视为测试环境全放行：否则每新增一个测试账号都得先配进 pay.sandboxUserIds 才能下单付款
            if (ObjectUtil.isEmpty(whitelist)) {
                log.warn("pay.realEnabled=false 且 pay.sandboxUserIds 为空，订单 {} 走沙箱直通；上线收款前必须把 pay.realEnabled 置 true",
                        orders.getId());
                return sandboxPaySuccess(orders);
            }
            if (matchedSandboxUser(orders.getUserId(), whitelist)) {
                return sandboxPaySuccess(orders);
            }
            throw new CommonException(TRADE_FAILED, "当前为测试模式，未开放真实支付");
        }

        // 微信小程序/公众号场景走 JSAPI 预创建，返回调起支付参数；其余（含支付宝、扫码）走 Native 二维码
        if (ObjectUtil.equal(PayChannelEnum.WECHAT_PAY, channel) && isJsapiScene(ordersPayReqDTO)) {
            return createJsapiPay(orders, channel, ordersPayReqDTO.getOpenId());
        }
        //生成二维码
        NativePayResDTO nativePayResDTO = generatQrCode(orders, channel);
        return BeanUtil.toBean(nativePayResDTO, OrdersPayResDTO.class);
    }

    @Override
    public Boolean confirmOfflinePay(Long id, BigDecimal actualAmount, String memo, String operator) {
        Orders orders = baseMapper.selectById(id);
        if (ObjectUtil.isNull(orders)) {
            throw new CommonException(TRADE_FAILED, "订单不存在");
        }
        if (!ObjectUtil.equal(PayChannelEnum.OFFLINE.name(), orders.getTradingChannel())) {
            throw new CommonException(TRADE_FAILED, "该订单不是线下收款订单");
        }
        // 已支付直接返回，避免重复确认
        if (ObjectUtil.equal(OrderPayStatusEnum.PAY_SUCCESS.getStatus(), orders.getPayStatus())) {
            return true;
        }
        // 整单全额：实收必须等于订单实付，差额需走改价流程，不允许"少收当全收"
        if (ObjectUtil.isNull(actualAmount) || ObjectUtil.isNull(orders.getRealPayAmount())
                || actualAmount.compareTo(orders.getRealPayAmount()) != 0) {
            throw new CommonException(TRADE_FAILED, "实收金额与订单实付金额不一致");
        }
        Boolean result = tradingApi.confirmOfflinePay(id, actualAmount, operator, memo);
        // 交易域已确认但 MQ 丢失时兜底：主动查一次交易结果推进订单
        if (Boolean.TRUE.equals(result)) {
            this.getPayResultFromTradServer(id);
        }
        return result;
    }

    /**
     * 真实收款是否开启（参数中心 `pay.realEnabled`，默认 false 测试模式）。
     */
    private boolean realPayEnabled(String cityCode) {
        return configReader.getBool("pay.realEnabled", cityCode, false);
    }

    /**
     * 该渠道是否允许真实收款（参数中心 `pay.realChannel`）。
     * <p>
     * 留空或 ALL 时保持原行为（只由 pay.realEnabled 控制）；配置成 ALI_PAY 之类时，
     * 未列出的渠道即使在真实模式下也走测试通道，用于单渠道联调不误触发另一个渠道下单。
     */
    private boolean realChannelAllowed(String cityCode, PayChannelEnum channel) {
        String allowed = sysConfigApi.get("pay.realChannel", cityCode);
        if (ObjectUtil.isEmpty(allowed) || "ALL".equalsIgnoreCase(allowed.trim())) {
            return true;
        }
        for (String item : allowed.split(",")) {
            if (item.trim().equalsIgnoreCase(channel.name())) {
                return true;
            }
        }
        log.info("渠道 {} 未开放真实收款（pay.realChannel={}），订单走测试通道", channel, allowed);
        return false;
    }

    /**
     * 沙箱直通白名单（`pay.sandboxUserIds`，逗号分隔用户 ID）。留空返回空串。
     */
    private String sandboxWhitelist(String cityCode) {
        return sysConfigApi.get("pay.sandboxUserIds", cityCode);
    }

    /**
     * 用户是否命中沙箱白名单。
     */
    private boolean matchedSandboxUser(Long userId, String whitelist) {
        if (userId == null || ObjectUtil.isEmpty(whitelist)) {
            return false;
        }
        for (String item : whitelist.split(",")) {
            if (String.valueOf(userId).trim().equals(item.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 沙箱直通：测试模式下白名单用户免支付直接置已付款，复用支付成功后的快照与分流逻辑。
     * 标记交易渠道为 SANDBOX，无第三方交易号。
     */
    private OrdersPayResDTO sandboxPaySuccess(Orders orders) {
        TradeStatusMsg sandboxMsg = TradeStatusMsg.builder()
                .productOrderNo(orders.getId())
                .tradingOrderNo(orders.getTradingOrderNo())
                .tradingChannel("SANDBOX")
                .statusCode(TradingStateEnum.YJS.getCode())
                .transactionId("sandbox-" + orders.getId())
                .build();
        paySuccess(sandboxMsg);

        OrdersPayResDTO resDTO = new OrdersPayResDTO();
        resDTO.setProductOrderNo(orders.getId());
        resDTO.setTradingOrderNo(orders.getTradingOrderNo());
        resDTO.setTradingChannel("SANDBOX");
        resDTO.setPayStatus(OrderPayStatusEnum.PAY_SUCCESS.getStatus());
        return resDTO;
    }

    /**
     * 是否 JSAPI 支付场景：小程序/公众号（微信内）。
     * <p>
     * 优先用请求里声明的 {@code payScene}（C 端显式声明 JSAPI），否则按是否带 openId 判断——
     * 后台运营在 PC 上代客支付不带 openId，走 Native 二维码；小程序端不带 openId 也能被识别为 JSAPI，
     * 不会再把 PC 端误判成小程序而调起不存在的支付参数。
     */
    private boolean isJsapiScene(OrdersPayReqDTO ordersPayReqDTO) {
        if (ObjectUtil.isNotEmpty(ordersPayReqDTO.getPayScene())) {
            return "JSAPI".equalsIgnoreCase(ordersPayReqDTO.getPayScene().trim());
        }
        return ObjectUtil.isNotEmpty(ordersPayReqDTO.getOpenId());
    }

    /**
     * JSAPI 预创建：取当前用户 openId，调 trade 侧 jsapi 下单，返回小程序调起支付参数。
     *
     * @param orders       订单
     * @param channel      支付渠道
     * @param reqOpenId    请求透传 openId（可空，为空时从用户信息取）
     */
    private OrdersPayResDTO createJsapiPay(Orders orders, PayChannelEnum channel, String reqOpenId) {
        String openId = ObjectUtil.isNotEmpty(reqOpenId) ? reqOpenId : loadOpenId(orders.getUserId());
        if (ObjectUtil.isEmpty(openId)) {
            throw new CommonException(TRADE_FAILED, "当前微信环境缺少 openId，请重新进入小程序发起支付");
        }

        Long enterpriseId = tradeProperties.getWechatEnterpriseId();
        JsapiPayReqDTO jsapiReqDTO = new JsapiPayReqDTO();
        jsapiReqDTO.setProductOrderNo(orders.getId());
        jsapiReqDTO.setProductAppId(PRODUCT_APP_ID);
        jsapiReqDTO.setTradingChannel(channel);
        jsapiReqDTO.setTradingAmount(orders.getRealPayAmount());
        jsapiReqDTO.setEnterpriseId(enterpriseId);
        jsapiReqDTO.setOpenId(openId);
        jsapiReqDTO.setMemo("心飞家政订单 " + orders.getId());

        JsapiPayResDTO jsapiResDTO = jsapiPayApi.createJsapiTrading(jsapiReqDTO);

        //回写交易单号与渠道
        LambdaUpdateWrapper<Orders> updateWrapper = Wrappers.<Orders>lambdaUpdate()
                .eq(Orders::getId, orders.getId())
                .gt(Orders::getUserId, 0)
                .set(Orders::getTradingOrderNo, jsapiResDTO.getTradingOrderNo())
                .set(Orders::getTradingChannel, jsapiResDTO.getTradingChannel());
        super.update(updateWrapper);

        OrdersPayResDTO resDTO = BeanUtil.toBean(jsapiResDTO, OrdersPayResDTO.class);
        resDTO.setProductOrderNo(orders.getId());
        return resDTO;
    }

    /**
     * 按订单所属用户查询其微信 openId。
     */
    private String loadOpenId(Long userId) {
        if (userId == null) {
            return null;
        }
        CommonUserResDTO user = commonUserApi.findById(userId);
        return user == null ? null : user.getOpenId();
    }


    /**
     * 按支付渠道取商户标识：支付宝走阿里商户号，线下收款走平台内部占位商户号，其余按微信。
     */
    private Long enterpriseIdOf(PayChannelEnum tradingChannel) {
        if (ObjectUtil.equal(PayChannelEnum.ALI_PAY, tradingChannel)) {
            return tradeProperties.getAliEnterpriseId();
        }
        if (ObjectUtil.equal(PayChannelEnum.OFFLINE, tradingChannel)) {
            return tradeProperties.getOfflineEnterpriseId();
        }
        if (ObjectUtil.equal(PayChannelEnum.MOCK, tradingChannel)) {
            return tradeProperties.getMockEnterpriseId();
        }
        if (ObjectUtil.equal(PayChannelEnum.ANTOM, tradingChannel)) {
            return tradeProperties.getAntomEnterpriseId();
        }
        return tradeProperties.getWechatEnterpriseId();
    }

    //生成二维码
    private NativePayResDTO generatQrCode(Orders orders, PayChannelEnum tradingChannel) {

        //判断支付渠道：支付宝 / 线下收款 / 微信各取各的商户标识
        Long enterpriseId = enterpriseIdOf(tradingChannel);

        //构建支付请求参数
        NativePayReqDTO nativePayReqDTO = new NativePayReqDTO();
        nativePayReqDTO.setProductOrderNo(orders.getId());
        nativePayReqDTO.setTradingChannel(tradingChannel);
        nativePayReqDTO.setTradingAmount(orders.getRealPayAmount());
        nativePayReqDTO.setEnterpriseId(enterpriseId);
        nativePayReqDTO.setProductAppId(PRODUCT_APP_ID);//指定支付来源是上门维修订单
        //判断是否切换支付渠道
        if (ObjectUtil.isNotEmpty(orders.getTradingChannel())
                && ObjectUtil.notEqual(orders.getTradingChannel(), tradingChannel.toString())) {
            nativePayReqDTO.setChangeChannel(true);
        }
        //生成支付二维码
        NativePayResDTO downLineTrading = nativePayApi.createDownLineTrading(nativePayReqDTO);
        //将交易单信息更新到订单中
        LambdaUpdateWrapper<Orders> updateWrapper = Wrappers.<Orders>lambdaUpdate()
                .eq(Orders::getId, orders.getId())
                .gt(Orders::getUserId, 0)
                .set(Orders::getTradingOrderNo, downLineTrading.getTradingOrderNo())
                .set(Orders::getTradingChannel, downLineTrading.getTradingChannel().toString());
        super.update(updateWrapper);
        return downLineTrading;
    }

    @GlobalTransactional
    @Override
    public void addWithPass(Orders orders, Long passId) {
        PassApplyReqDTO passApplyReqDTO = new PassApplyReqDTO();
        passApplyReqDTO.setUserId(orders.getUserId());
        passApplyReqDTO.setPassId(passId);
        passApplyReqDTO.setOrdersId(orders.getId());
        passApplyReqDTO.setTotalAmount(orders.getTotalAmount());
        // 07 方案：带上本单上门费，由 market 拆分折扣/免上门
        passApplyReqDTO.setVisitFee(orders.getVisitFee());
        // S3-A2：带阶梯率，market 内取优并回传生效快照
        passApplyReqDTO.setTierRate(orders.getTierRate());
        // 次卡核销（失败随全局事务回滚）
        PassApplyResDTO passApplyResDTO = passApi.apply(passApplyReqDTO);
        if (passApplyResDTO == null || passApplyResDTO.getDiscountAmount() == null) {
            throw new CommonException("次卡核销失败，请重试");
        }
        BigDecimal freeVisit = passApplyResDTO.getFreeVisitFeeAmount() == null
                ? BigDecimal.ZERO : passApplyResDTO.getFreeVisitFeeAmount();
        orders.setDiscountAmount(passApplyResDTO.getDiscountAmount());
        // 拆分快照：结算 item_type=5 取这两项（平台承担部分）
        orders.setPassDiscountAmount(passApplyResDTO.getDiscountAmount().subtract(freeVisit));
        orders.setFreeVisitFeeAmount(freeVisit);
        // 记录次卡快照（MK-CARD-001），供结算/对账按单分摊
        orders.setPassId(passId);
        // S3-A2：以 market 回传为准覆盖快照（阶梯/权益包取优结果）
        if (passApplyResDTO.getPassRate() != null) {
            orders.setPassRate(passApplyResDTO.getPassRate());
        }
        if (passApplyResDTO.getAppliedRate() != null) {
            orders.setAppliedRate(passApplyResDTO.getAppliedRate());
        }
        if (passApplyResDTO.getServiceFeeAfter() != null) {
            orders.setServiceFeeAfter(passApplyResDTO.getServiceFeeAfter());
        }
        orders.setRealPayAmount(NumberUtils.sub(orders.getTotalAmount(), orders.getDiscountAmount()));
        add(orders);
    }

    @GlobalTransactional
    @Override
    public void addWithCoupon(Orders orders, Long couponId) {
        CouponUseReqDTO couponUseReqDTO = new CouponUseReqDTO();
        couponUseReqDTO.setOrdersId(orders.getId());
        couponUseReqDTO.setId(couponId);
        // S3-A4：券门槛与券基数按阶梯折后小计（服务费折后 + 上门费），不按原价
        couponUseReqDTO.setTotalAmount(orders.getServiceFeeAfter().add(orders.getVisitFee()));
        // 带上城市/服务项，供活动适用范围兜底校验（GAP-MK-006）
        couponUseReqDTO.setCityCode(orders.getCityCode());
        couponUseReqDTO.setServeItemId(orders.getServeItemId());
        //优惠券核销（GAP-MK-001：恢复 Feign 核销，失败随全局事务回滚）
        CouponUseResDTO couponUseResDTO = couponApi.use(couponUseReqDTO);
        if (couponUseResDTO == null || couponUseResDTO.getDiscountAmount() == null) {
            throw new CommonException("优惠券核销失败，请重试");
        }
        // 优惠金额 = 阶梯折让 + 券抵扣（两者不重叠：阶梯只动服务费）
        BigDecimal tierDiscount = originServiceFeeOf(orders).subtract(orders.getServiceFeeAfter());
        orders.setDiscountAmount(tierDiscount.add(couponUseResDTO.getDiscountAmount()));
        // 记录使用券快照（GAP-SET-001），供结算/对账按单分摊
        orders.setCouponId(couponId);
        // 计算实付金额
        BigDecimal realPayAmount = orders.getTotalAmount().subtract(orders.getDiscountAmount());
        orders.setRealPayAmount(realPayAmount);
        //保存订单
        add(orders);
    }



}
