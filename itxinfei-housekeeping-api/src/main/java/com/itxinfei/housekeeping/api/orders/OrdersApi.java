package com.itxinfei.housekeeping.api.orders;

import com.itxinfei.housekeeping.api.orders.dto.response.DiscountMyResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderCouponShareResDTO;
import com.itxinfei.housekeeping.api.orders.dto.response.OrderResDTO;
import com.itxinfei.housekeeping.utils.MyQueryMapEncoder;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 内部接口 - 订单相关接口
 *
 * @author itxinfei（心飞为你飞）
 */
@FeignClient(contextId = "itxinfei-housekeeping-orders-manager", value = "itxinfei-housekeeping-orders-manager", path = "/orders-manager/inner/orders", configuration = MyQueryMapEncoder.class)
public interface OrdersApi {


    /**
     * 根据id查询订单详情
     *
     * @param id 订单id
     * @return 订单详情
     */
    @GetMapping("/{id}")
    OrderResDTO queryById(@PathVariable("id") Long id);

    /**
     * 根据订单id列表批量查询
     *
     * @param ids 订单id列表
     * @return 订单列表
     */
    @GetMapping("queryByIds")
    List<OrderResDTO> queryByIds(@RequestParam("ids") List<Long> ids);

    /**
     * 根据订单id评价
     *
     * @param id 订单id
     */
    @PutMapping("evaluate/{id}")
    void evaluate(@PathVariable("id") Long id);

    /**
     * 统计用户进行中订单数量（状态：0 待支付、100 派单中、200 待服务、300 服务中）
     *
     * @param userId 用户id
     * @return 进行中订单数量
     */
    @GetMapping("/countInProgressByUserId")
    Integer countInProgressByUserId(@RequestParam("userId") Long userId);

    /**
     * 查询我的阶梯折扣（S3-A2）：下单锁价与 C 端展示共用，含还差几单升档
     *
     * @param userId 用户id
     * @return 阶梯折扣视图
     */
    @GetMapping("/discount/my")
    DiscountMyResDTO getMyDiscount(@RequestParam("userId") Long userId);

    /**
     * 批量查询订单券分摊快照三字段（结算生成读取，Sprint4 S4-A3）
     *
     * @param ids 订单id列表
     * @return 券分摊快照列表（无快照/归档历史单返回三字段为 null 的对象）
     */
    @GetMapping("/coupon-share/batch")
    List<OrderCouponShareResDTO> queryCouponShareByIds(@RequestParam("ids") List<Long> ids);

    /**
     * 查询单个订单券分摊快照（联调/排障用）
     *
     * @param id 订单id
     * @return 券分摊快照
     */
    @GetMapping("/coupon-share/{id}")
    OrderCouponShareResDTO queryCouponShareById(@PathVariable("id") Long id);
}
