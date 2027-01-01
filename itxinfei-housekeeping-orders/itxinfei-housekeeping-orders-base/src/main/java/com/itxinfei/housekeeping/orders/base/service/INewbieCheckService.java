package com.itxinfei.housekeeping.orders.base.service;

import com.itxinfei.housekeeping.orders.base.model.domain.OrdersServe;

/**
 * 新手期抽检判定（S4-B4）：服务者前 N 单（含延长单数）100% 抽检证据链。
 *
 * <p>判定口径：已完成单数 &lt; 新手基数（{@code cert.newbieOrderCount}）+ 累计延长单数（{@code newbie_extend_count}），
 * 则当前单标记为新手单（{@code is_newbie_order=1}）；标记落库、不实时算并发单量。</p>
 *
 * @author itxinfei（心飞为你飞）
 */
public interface INewbieCheckService {

    /**
     * 判定并填充服务单的新手单标记与延长单数（落库前调用）。
     *
     * @param serve       待落库服务单（需含 serveProviderId/serveProviderType/cityCode）
     * @param alreadySaved 当前服务单是否已入库（已入库则不重复累计延长单数）
     */
    void markNewbieOrder(OrdersServe serve, boolean alreadySaved);

    /**
     * 统计某服务者已完成（服务完成）单数。
     *
     * @param serveProviderId 服务者id
     * @return 已完成单数
     */
    long countFinished(Long serveProviderId);

    /**
     * 累计新手期延长单数（差评/抽检驳回转复核不过时延长）。
     *
     * @param serveProviderId 服务者id
     * @param cityCode        城市码，可为空
     */
    void extendNewbieStage(Long serveProviderId, String cityCode);
}
