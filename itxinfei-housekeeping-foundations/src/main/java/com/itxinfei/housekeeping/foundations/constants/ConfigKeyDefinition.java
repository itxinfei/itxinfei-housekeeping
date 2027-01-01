package com.itxinfei.housekeeping.foundations.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 参数中心配置项清单（需求文档 13 §3，约 45 个 key）。
 * <p>同一 key 只允许在此处定义一个默认值（单一来源），启动时自动登记到 sys_config，
 * 业务代码统一通过 ISysConfigService 读取，禁止硬编码业务阈值。</p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-10
 */
@Getter
@AllArgsConstructor
public enum ConfigKeyDefinition {

    // ==================== 订单域 3.1 ====================
    ORDER_PAY_TIMEOUT_MINUTES("order.pay.timeoutMinutes", "INT", "15", "5", "60", "分钟",
            "待支付订单自动取消时长", "超时未支付订单自动取消并释放库存"),
    PAY_REAL_ENABLED("pay.realEnabled", "BOOL", "false", null, null, null,
            "真实收款开关", "false=测试/沙箱模式不发起真实支付；true=走微信/支付宝真实下单。上线收款前置 true"),
    PAY_SANDBOX_USER_IDS("pay.sandboxUserIds", "STRING", "", null, null, null,
            "沙箱直通白名单用户ID", "真实收款关闭时，白名单内用户免支付直通置已付款；逗号分隔；留空=测试环境全放行（日志会打 warn）。上线收款前必须先把 pay.realEnabled 置 true"),
    PAY_REAL_CHANNEL("pay.realChannel", "STRING", "ALL", null, null, null,
            "允许真实收款的渠道", "ALL 或逗号分隔枚举名（ALI_PAY,WECHAT_PAY）；用于只联调一个渠道时避免另一个渠道误触发真实下单。留空/ALL=由 pay.realEnabled 统一控制"),
    ORDER_PAY_SCAN_BATCH_SIZE("order.pay.scanBatchSize", "INT", "100", "10", "500", "条",
            "超时支付订单扫描批量", "定时任务每轮扫描条数"),
    ORDER_CANCEL_PROVIDER_DEADLINE_MINUTES("order.cancel.providerDeadlineMinutes", "INT", "120", "30", "1440", "分钟",
            "服务者/机构取消截止时间", "距服务开始不足该时长，服务者侧不可取消"),
    ORDER_CANCEL_USER_FREE_BEFORE_MINUTES("order.cancel.userFreeBeforeMinutes", "INT", "120", "30", "1440", "分钟",
            "用户免费取消截止时间", "距服务开始超过该时长，用户取消不收违约金"),
    ORDER_CANCEL_USER_FEE_RATE("order.cancel.userFeeRate", "DECIMAL", "30", "0", "100", "%",
            "用户取消违约金比例", "免费取消窗口内取消时，按实付金额比例收取违约金"),
    ORDER_REFUND_OPERATION_WINDOW_DAYS("order.refund.operationWindowDays", "INT", "15", "1", "90", "日",
            "运营退款操作窗口", "完成后该天数内运营可发起退款"),
    ORDER_DISPATCH_MAX_FAIL_TIMES("order.dispatch.maxFailTimes", "INT", "3", "1", "10", "次",
            "派单失败转人工阈值", "连续失败达阈值转异常订单池并告警"),
    ORDER_ARCHIVE_AFTER_DAYS("order.archive.afterDays", "INT", "90", "30", "365", "日",
            "订单归档天数", "完成后该天数归档到历史库"),
    ORDER_EVALUATION_AUTO_GOOD_DAYS("order.evaluation.autoGoodDays", "INT", "15", "1", "60", "日",
            "自动好评窗口（决策 1：完成后 15 日内可评）", "完成后该天数内可评价，逾期自动好评"),
    ORDER_EVALUATION_APPEND_DAYS("order.evaluation.appendDays", "INT", "7", "1", "30", "日",
            "追评窗口", "评价后该天数内可追加评价"),
    ORDER_EVALUATION_PUBLISH_AUDIT_ENABLED("order.evaluation.publishAuditEnabled", "BOOL", "true", null, null, null,
            "评价内容是否先审后显", "开启后评价需审核通过才展示"),

    // ==================== 派单与抢单域 3.2 ====================
    DISPATCH_RADIUS_STAFF_KM("dispatch.radius.staffKm", "INT", "50", "1", "100", "km",
            "个体服务者接单半径", "来自 config_region.staff_serve_radius"),
    DISPATCH_RADIUS_INSTITUTION_KM("dispatch.radius.institutionKm", "INT", "200", "1", "300", "km",
            "机构接单半径", "来自 config_region.institution_serve_radius"),
    DISPATCH_RADIUS_SEARCH_HARD_LIMIT_KM("dispatch.radius.searchHardLimitKm", "INT", "100", "10", "300", "km",
            "派单检索硬半径上限", "ES 候选检索的硬性距离上限（原硬编码 100km）"),
    DISPATCH_CANDIDATE_SIZE("dispatch.candidateSize", "INT", "30", "10", "100", "人",
            "每轮派单候选数量", "ES 检索候选条数（原硬编码 30）"),
    DISPATCH_PER_ROUND_COUNT("dispatch.perRoundCount", "INT", "1", "1", "10", "人",
            "每轮派单派发人数", "每轮从候选中派发的人数（原硬编码取第 1 人）"),
    DISPATCH_ROUND_INTERVAL_SECONDS("dispatch.roundIntervalSeconds", "INT", "180", "60", "1800", "秒",
            "派单轮间隔", "两轮派单之间的间隔秒数（统一单位为秒）"),
    DISPATCH_STRATEGY_MODE("dispatch.strategy.mode", "ENUM", "1", null, null, null,
            "派单策略：1距离优先 2评分优先 3接单量优先", "来自 config_region.dispatch_strategy"),
    DISPATCH_STRATEGY_WEIGHT_DISTANCE("dispatch.strategy.weight.distance", "DECIMAL", "1.0", "0", "10", null,
            "距离权重", "策略加权排序-距离项权重"),
    DISPATCH_STRATEGY_WEIGHT_SCORE("dispatch.strategy.weight.score", "DECIMAL", "1.0", "0", "10", null,
            "评分权重", "策略加权排序-评分项权重"),
    DISPATCH_STRATEGY_WEIGHT_LOAD("dispatch.strategy.weight.load", "DECIMAL", "1.0", "0", "10", null,
            "接单量权重", "策略加权排序-接单量项权重"),
    DISPATCH_AUTO_ENABLED("dispatch.autoEnabled", "BOOL", "true", null, null, null,
            "自动派单总开关", "关闭后订单只进人工/抢单处理"),
    DISPATCH_EXCLUDE_DISPATCHED("dispatch.excludeDispatched", "BOOL", "true", null, null, null,
            "派单名单是否排除已派过的人", "开启后同一人不被重复派单"),
    SEIZE_TIMEOUT_MINUTES("seize.timeoutMinutes", "INT", "60", "10", "720", "分钟",
            "抢单超时阈值", "距预约不足该值，抢单池订单转派单池"),
    SEIZE_DIVERT_INTERVAL_MINUTES("seize.divertIntervalMinutes", "INT", "120", "5", "1440", "分钟",
            "分流时间间隔", "下单时间与预约开始的分流阈值，必须 ≥ 抢单超时"),
    SEIZE_LOCK_SECONDS("seize.lockSeconds", "INT", "300", "30", "600", "秒",
            "抢单锁定时长", "抢单锁定 key 的过期秒数（原 @Lock time=300）"),
    SEIZE_MAX_ORDERS_STAFF("seize.maxOrdersStaff", "INT", "10", "1", "100", "单",
            "个体服务者接单上限", "来自 config_region.staff_receive_order_max"),
    SEIZE_MAX_ORDERS_INSTITUTION("seize.maxOrdersInstitution", "INT", "100", "1", "1000", "单",
            "机构接单上限", "来自 config_region.institution_receive_order_max"),
    SEIZE_MACHINE_ENABLED("seize.machineEnabled", "BOOL", "true", null, null, null,
            "机器派单开关", "关闭后不自动执行机器抢单脚本"),

    // ==================== 营销域 3.3 ====================
    MARKETING_COUPON_LIMIT_PER_USER("marketing.coupon.limitPerUser", "INT", "1", "1", "10", "张",
            "每人限领张数", "同一活动每人可领取张数"),
    MARKETING_COUPON_MAX_STOCK_PER_ACTIVITY("marketing.coupon.maxStockPerActivity", "INT", "100000", "1000", "1000000", "张",
            "单活动最大发放量", "创建活动时的库存上限校验"),
    MARKETING_COUPON_EXPIRE_SCAN_BATCH("marketing.coupon.expireScanBatch", "INT", "1000", "100", "5000", "条",
            "券过期分批处理量", "过期任务每批处理条数（避免大表锁）"),
    MARKETING_COUPON_MIN_PAY_AMOUNT("marketing.coupon.minPayAmount", "DECIMAL", "1.00", "0.01", "100", "元",
            "用券订单最低支付金额（21 P-09 冻结为 1 元）", "低于该金额不允许用券（防 0 元单与刷单）"),
    MARKETING_ACTIVITY_MAX_DISCOUNT_RATE("marketing.activity.maxDiscountRate", "INT", "100", "1", "100", "%",
            "活动折扣上限", "折扣比例上限校验"),

    // ==================== 评价与口碑 3.4 ====================
    EVALUATION_GOOD_SCORE_THRESHOLD("evaluation.goodScoreThreshold", "DECIMAL", "4.5", "3", "5", "分",
            "好评分数阈值", "大于等于该分数记为好评"),
    EVALUATION_SCORE_WINDOW_DAYS("evaluation.scoreWindowDays", "INT", "90", "30", "365", "日",
            "评分统计窗口", "近 N 天评分作为服务者评分口径"),
    EVALUATION_IMAGE_AUDIT_ENABLED("evaluation.imageAuditEnabled", "BOOL", "true", null, null, null,
            "评价图片是否机审", "开启后图片审核通过才展示"),
    EVALUATION_REPORT_AUTO_HIDE_COUNT("evaluation.reportAutoHideCount", "INT", "3", "1", "10", "次",
            "被举报自动隐藏阈值", "被举报达次数自动隐藏"),
    EVALUATION_SENSITIVE_WORD_ENABLED("evaluation.sensitiveWordEnabled", "BOOL", "true", null, null, null,
            "评价敏感词校验开关", "开启后评价内容命中 common_sensitive_word 将拒绝提交"),

    // ==================== 账号与安全 3.5 ====================
    AUTH_SMS_INTERVAL_SECONDS("auth.sms.intervalSeconds", "INT", "60", "30", "300", "秒",
            "短信发送间隔", "同号码两次短信的最小间隔"),
    AUTH_SMS_DAILY_LIMIT("auth.sms.dailyLimit", "INT", "10", "1", "50", "条",
            "短信单日上限", "同号码单日最大短信条数"),
    AUTH_LOGIN_FAIL_LOCK_TIMES("auth.login.failLockTimes", "INT", "5", "3", "10", "次",
            "登录失败锁定次数", "连续失败达次数锁定账号"),
    AUTH_LOGIN_LOCK_MINUTES("auth.login.lockMinutes", "INT", "30", "5", "120", "分钟",
            "登录锁定时长", "锁定持续时间"),
    AUTH_TOKEN_TTL_HOURS("auth.token.ttlHours", "INT", "72", "1", "720", "小时",
            "登录令牌有效期", "token 有效期"),

    // ==================== 通用与文件 3.6 ====================
    COMMON_PAGE_MAX_SIZE("common.page.maxSize", "INT", "100", "10", "500", "条",
            "分页最大条数", "分页接口 size 上限"),
    COMMON_PAGE_LIST_SIZE("common.page.listSize", "INT", "10", "5", "50", "条",
            "C 端滚动分页每页条数", "券/历史订单/历史服务单等游标滚动列表每页条数（原硬编码 limit 10）"),
    COMMON_UPLOAD_IMAGE_MAX_MB("common.upload.imageMaxMb", "INT", "2", "1", "20", "MB",
            "图片上传大小上限", "上传图片最大体积"),
    COMMON_UPLOAD_IMAGE_FORMATS("common.upload.imageFormats", "STRING", "jpg,jpeg,png,webp", null, null, null,
            "图片格式白名单", "逗号分隔"),
    COMMON_CACHE_SERVE_TTL_HOURS("common.cache.serveTtlHours", "INT", "24", "1", "168", "小时",
            "服务缓存时长", "首页服务缓存 TTL（原 CacheManager.ONE_DAY）"),
    COMMON_ES_SYNC_MAX_DELAY_SECONDS("common.es.sync.maxDelaySeconds", "INT", "5", "1", "60", "秒",
            "ES 同步最大延迟告警阈值", "超过该延迟触发告警"),

    // ==================== 订单与周期单 12.1 ====================
    ORDER_CYCLE_ENABLED("order.cycle.enabled", "BOOL", "true", null, null, null,
            "周期单总开关", "关闭后周期单入口隐藏，已建周期单继续运行"),
    ORDER_CYCLE_MIN_PERIODS("order.cycle.minPeriods", "INT", "4", "2", "12", "期",
            "周期单最少期数", "少于此期数不允许下单"),
    ORDER_CYCLE_MAX_PERIODS("order.cycle.maxPeriods", "INT", "24", "4", "52", "期",
            "周期单最多期数", "控制单合约最长跨度"),
    ORDER_CYCLE_AHEAD_GENERATE_HOURS("order.cycle.aheadGenerateHours", "INT", "24", "1", "72", "小时",
            "提前生成下一期子单时长", "提前多久生成下一期子单"),
    ORDER_CYCLE_PAY_WINDOW_HOURS("order.cycle.payWindowHours", "INT", "24", "1", "72", "小时",
            "子单支付窗口", "子单生成后支付窗口，超时该期取消（FZ-10）"),
    ORDER_CYCLE_RESCHEDULE_LIMIT("order.cycle.rescheduleLimit", "INT", "1", "0", "5", "次",
            "单期可改期次数", "单期可改期次数"),
    ORDER_CYCLE_RESCHEDULE_MIN_HOURS("order.cycle.rescheduleMinHours", "INT", "24", "2", "72", "小时",
            "改期最小时限", "距预约少于该值不可改期"),
    ORDER_CYCLE_MAX_FAIL_PERIODS("order.cycle.maxFailPeriods", "INT", "2", "1", "10", "期",
            "连续失败期数告警阈值", "连续失败多少期触发运营告警"),
    DISPATCH_CYCLE_PREFER_SAME_PROVIDER("dispatch.cycle.preferSameProvider", "BOOL", "true", null, null, null,
            "周期单优先上期服务者", "周期单是否优先派给上期服务者"),

    // ==================== 履约证据与 SOP 12.2 ====================
    PROOF_GEOFENCE_METERS("proof.geofenceMeters", "INT", "300", "50", "2000", "米",
            "打卡围栏半径", "打卡围栏半径；郊区/大园区可放宽"),
    PROOF_AUTO_CONFIRM_HOURS("proof.autoConfirmHours", "INT", "24", "1", "168", "小时",
            "客户未确认自动确认时限", "客户未确认时自动确认时限"),
    PROOF_MIN_AFTER_PHOTOS("proof.minAfterPhotos", "INT", "3", "1", "10", "张",
            "完工所需服务后照片数", "完工所需服务后照片数"),
    PROOF_REQUIRE_CUSTOMER_CONFIRM("proof.requireCustomerConfirm", "BOOL", "true", null, null, null,
            "是否需客户确认完工", "关闭则完工即完成（不建议）"),
    PROOF_AUDIT_RATE("proof.auditRate", "DECIMAL", "0.10", "0", "1", null,
            "照片抽审比例", "照片抽审比例（小数）"),
    SOP_REQUIRE_STEP_CHECK("sop.requireStepCheck", "BOOL", "true", null, null, null,
            "必做步骤未勾选是否阻止完工", "必做步骤未勾选是否阻止完工"),
    SOP_REQUIRE_APPROVAL("sop.requireApproval", "BOOL", "false", null, null, null,
            "SOP 变更是否需主管审批", "SOP 变更是否需主管审批"),

    // ==================== 质量分与取消配额 12.3 ====================
    QUALITY_FINE_PER_POINT("quality.finePerPoint", "INT", "50", "0", "500", "元",
            "每扣 1 分对应罚金", "每扣 1 分对应罚金（元）"),
    QUALITY_STOP_THRESHOLD("quality.stopThreshold", "INT", "60", "20", "80", "分",
            "停单线", "低于此分停单"),
    QUALITY_REVIEW_THRESHOLD("quality.reviewThreshold", "INT", "40", "10", "60", "分",
            "人工复审线", "低于此分进人工复审"),
    QUALITY_APPEAL_DAYS("quality.appealDays", "INT", "7", "1", "30", "日",
            "违规申诉期", "违规申诉期"),
    QUALITY_DEDUCT_WINDOW_DAYS("quality.deductWindowDays", "INT", "90", "30", "365", "日",
            "扣分累计窗口", "扣分累计窗口"),
    QUOTA_FREE_CANCEL_PER_MONTH("quota.freeCancelPerMonth", "INT", "3", "0", "20", "次",
            "个体每月免罚取消次数", "个体每月免罚取消次数"),
    QUOTA_FREE_CANCEL_INSTITUTION_PER_MONTH("quota.freeCancelInstitutionPerMonth", "INT", "5", "0", "30", "次",
            "机构每月免罚次数", "机构每月免罚次数"),
    QUOTA_FREE_CANCEL_CUSTOMER_PER_MONTH("quota.freeCancelCustomerPerMonth", "INT", "2", "0", "10", "次",
            "客户每月免罚次数", "客户每月免罚次数"),
    QUOTA_LATE_CANCEL_MINUTES("quota.lateCancelMinutes", "INT", "120", "30", "1440", "分钟",
            "临期取消阈值", "少于该值算临期取消，直接扣分"),

    // ==================== 分层供给池 12.4 ====================
    POOL_ENABLED("pool.enabled", "BOOL", "true", null, null, null,
            "分层供给池总开关", "关闭回落到原派单算法"),
    POOL_PREFERRED_SCORE_MIN("pool.preferredScoreMin", "INT", "85", "60", "100", "分",
            "优选池质量分门槛", "进优选池的质量分门槛"),
    POOL_PREFERRED_ORDERS_MIN("pool.preferredOrdersMin", "INT", "20", "1", "100", "单",
            "优选池近 30 天单量门槛", "进优选池的近 30 天单量门槛"),
    POOL_OBSERVE_SCORE_MAX("pool.observeScoreMax", "INT", "60", "20", "80", "分",
            "观察池分数上限", "低于此分进观察池"),
    POOL_RECALC_WEEKDAY("pool.recalcWeekday", "INT", "1", "1", "7", null,
            "周度重算星期几", "周度重算的星期几（1=周一）"),
    POOL_RECALC_HOUR("pool.recalcHour", "INT", "3", "0", "23", "时",
            "重算小时", "周度重算小时"),
    POOL_PREFER_SEIZE_ADVANCE_SECONDS("pool.preferSeizeAdvanceSeconds", "INT", "30", "0", "300", "秒",
            "优选池抢单提前秒数", "0=关闭"),
    POOL_DEMOTE_PENALTY_WEIGHT("pool.demotePenaltyWeight", "DECIMAL", "-0.5", "-5", "0", null,
            "取消超额降权值", "取消超额后的降权值"),
    POOL_PENALTY_DAYS("pool.penaltyDays", "INT", "7", "1", "30", "日",
            "降权持续天数", "降权持续天数"),

    // ==================== 权益包与阶梯折扣 12.5 ====================
    MARKETING_PASS_ENABLED("marketing.pass.enabled", "BOOL", "true", null, null, null,
            "权益包（次卡）总开关", "零预付形态（FZ-09）"),
    MARKETING_PASS_MAX_ACTIVE_PER_USER("marketing.pass.maxActivePassPerUser", "INT", "2", "1", "5", "个",
            "同时生效包上限", "同时生效包上限"),
    MARKETING_PASS_ALLOW_MULTI_PER_ORDER("marketing.pass.allowMultiPassPerOrder", "BOOL", "false", null, null, null,
            "一单可否叠加多个包", "一单是否可叠加多个包"),
    MARKETING_PASS_REMIND_THRESHOLD("marketing.pass.remindThreshold", "INT", "2", "0", "10", "次",
            "剩余额度提醒阈值", "剩余额度提醒阈值"),
    MARKETING_PASS_EXPIRE_REMIND_DAYS("marketing.pass.expireRemindDays", "INT", "15", "1", "60", "日",
            "到期前提醒天数", "到期前提醒天数"),
    MARKETING_PASS_TIER_ENABLED("marketing.pass.tier.enabled", "BOOL", "true", null, null, null,
            "阶梯折扣开关", "阶梯折扣开关"),
    MARKETING_PASS_TIER_WINDOW_MONTHS("marketing.pass.tier.windowMonths", "INT", "12", "3", "24", "月",
            "计算单量回看月数", "计算单量的回看月数"),
    MARKETING_PASS_TIER_THRESHOLD_T1("marketing.pass.tier.threshold.t1", "INT", "3", "1", "20", "单",
            "T1 单量门槛", "T1 单量门槛"),
    MARKETING_PASS_TIER_THRESHOLD_T2("marketing.pass.tier.threshold.t2", "INT", "8", "3", "40", "单",
            "T2 单量门槛", "T2 门槛"),
    MARKETING_PASS_TIER_THRESHOLD_T3("marketing.pass.tier.threshold.t3", "INT", "15", "5", "60", "单",
            "T3 单量门槛", "T3 门槛"),
    MARKETING_PASS_TIER_RATE_T1("marketing.pass.tier.rate.t1", "DECIMAL", "0.95", "0.5", "1", null,
            "T1 折扣率", "T1 折扣率（0.95=九五折）"),
    MARKETING_PASS_TIER_RATE_T2("marketing.pass.tier.rate.t2", "DECIMAL", "0.90", "0.5", "1", null,
            "T2 折扣率", "T2 折扣率"),
    MARKETING_PASS_TIER_RATE_T3("marketing.pass.tier.rate.t3", "DECIMAL", "0.85", "0.5", "1", null,
            "T3 折扣率", "T3 折扣率（建议先 0.90 跑三个月，见 21 P-05）"),

    // ==================== 结算与佣金 12.6（FZ-12：存小数，禁止 /100） ====================
    COMMISSION_STAFF_RATE("commission.staff.rate", "DECIMAL", "0.15", "0", "0.5", null,
            "个体佣金率（小数，0.15=15%）", "财务+产品双人会签；变更幅度>5pp 强制二次确认"),
    COMMISSION_INSTITUTION_RATE("commission.institution.rate", "DECIMAL", "0.10", "0", "0.5", null,
            "机构佣金率（小数，0.10=10%）", "财务+产品双人会签；变更幅度>5pp 强制二次确认"),
    COMMISSION_USE_NEW_SOURCE("commission.useNewSource", "BOOL", "true", null, null, null,
            "新旧佣金源切换（仅迁移期使用）", "需重启生效"),
    SETTLE_ENABLED("settle.enabled", "BOOL", "true", null, null, null,
            "结算功能总开关", "结算功能总开关"),
    SETTLE_CYCLE("settle.cycle", "ENUM", "HALF_MONTH", null, null, null,
            "结算周期", "WEEK/HALF_MONTH/MONTH"),
    SETTLE_AFTER_SALE_DAYS("settle.afterSaleDays", "INT", "3", "0", "30", "日",
            "完成后多久计入结算", "完成后多久才计入结算（避开售后期）"),
    SETTLE_MIN_AMOUNT("settle.minAmount", "DECIMAL", "1.00", "0", "100", "元",
            "结算最低金额", "低于此额累积到下期"),
    SETTLE_PAY_RETRY_TIMES("settle.payRetryTimes", "INT", "3", "1", "10", "次",
            "打款登记失败重试次数", "打款登记失败重试次数"),
    // 券分摊：按券发行方分两个比例，支付时快照进 biz_snapshot（20 4.3 红线）
    COMMISSION_COUPON_SHARE_PLATFORM("commission.couponShare.platformCouponRate", "DECIMAL", "0", "0", "1", null,
            "平台券中机构承担比例（0=平台全额承担）", "支付时快照；财务+产品会签"),
    COMMISSION_COUPON_SHARE_INSTITUTION("commission.couponShare.institutionCouponRate", "DECIMAL", "1.00", "0", "1", null,
            "机构券中机构承担比例（1.00=机构自担）", "支付时快照；财务+产品会签"),
    COMMISSION_COUPON_CAP_BY_COMMISSION("commission.couponShare.capByCommission", "BOOL", "true", null, null, null,
            "分摊额不超过本单佣金", "防机构倒贴；超出部分归平台"),
    COMMISSION_COUPON_CARRY_FORWARD("commission.couponShare.carryForward", "BOOL", "true", null, null, null,
            "应结为负时结转下期", "true=不即时扣款；false=当期扣"),

    // ==================== 准入与证照 12.7 ====================
    CERT_NEWBIE_ORDER_COUNT("cert.newbieOrderCount", "INT", "3", "0", "20", "单",
            "新手单数量（100% 抽检）", "出现差评或抽检驳回则延长（21 P-10）"),
    CERT_NEWBIE_EXTEND_COUNT("cert.newbieExtendCount", "INT", "3", "0", "20", "单",
            "单次复核驳回延长的新手期单数", "差评/抽检驳回转复核不过时延长（S4-B4）"),
    CERT_MAX_ATTEMPT_PER_DAY("cert.maxAttemptPerDay", "INT", "3", "1", "10", "次",
            "单日考试次数上限", "单日考试次数上限"),
    CERT_REQUIRE_EXAM("cert.requireExam", "BOOL", "true", null, null, null,
            "是否强制考试", "产品可改，需审批"),
    CERT_BLOCK_SEIZE_ON_EXPIRE("cert.blockSeizeOnExpire", "BOOL", "true", null, null, null,
            "证照过期是否停止接单", "产品可改，需审批"),
    CERT_EXPIRE_REMIND_DAYS("cert.expireRemindDays", "INT", "30", "1", "90", "日",
            "证照到期前提醒天数", "证照到期前提醒天数"),

    // ==================== 计价与合并规则 12.8 ====================
    ORDER_PRICING_TWO_STEP("order.pricing.twoStep", "BOOL", "true", null, null, null,
            "两步计价开关（先折扣后算券，FZ-07）", "技术灰度切换"),
    ORDER_PRICING_ROUND_MODE("order.pricing.roundMode", "ENUM", "HALF_UP", null, null, null,
            "金额舍入方式", "影响分账差额"),

    // ==================== 渠道与商户 3.7（敏感：掩码展示，仅超管可改） ====================
    CHANNEL_WECHAT_ENTERPRISE_ID("channel.wechat.enterpriseId", "STRING", "0", null, null, null,
            "微信商户号", "上线前填真实商户号（21 C-1）；掩码展示"),
    CHANNEL_ALIPAY_ENTERPRISE_ID("channel.alipay.enterpriseId", "STRING", "0", null, null, null,
            "支付宝商户号", "上线前填真实商户号；掩码展示"),
    CHANNEL_WECHAT_CERT_PATH("channel.wechat.certPath", "STRING", "", null, null, null,
            "微信支付证书路径", "后台只展示是否已配置，不展示内容"),
    CHANNEL_SMS_SIGN_NAME("channel.sms.signName", "STRING", "心飞家政", null, null, null,
            "短信签名", "短信通道签名"),
    CHANNEL_MAP_KEY("channel.map.key", "STRING", "", null, null, null,
            "地图服务 key", "掩码展示"),
ACCOUNT_CANCEL_GRACE_DAYS("account.cancel.graceDays", "INT", "30", "1", "90", "日",
            "账号注销冷静期", "申请注销后该天数内可撤销，到期自动注销账号"),

    // ==================== 售后工单 26 ====================
    AFTER_SALE_ENABLED("afterSale.enabled", "BOOL", "true", null, null, null,
            "售后工单总开关", "关闭后客户端隐藏入口，创建接口返回暂未开放"),
    AFTER_SALE_SLA_FIRST_RESPONSE_HOURS("afterSale.slaFirstResponseHours", "INT", "24", "1", "168", "小时",
            "工单首响 SLA", "超时后优先级自动 +1，不自动罚款"),
    AFTER_SALE_SLA_CLOSE_DAYS("afterSale.slaCloseDays", "INT", "15", "1", "30", "工作日",
            "工单结案 SLA", "超期进运营看板红标，仅提醒"),
    AFTER_SALE_SUPPLEMENT_EXPIRE_DAYS("afterSale.supplementExpireDays", "INT", "7", "1", "30", "日",
            "待补充超时关闭天数", "客户逾期不补充材料自动关闭工单"),
    AFTER_SALE_MAJOR_AMOUNT("afterSale.majorAmount", "DECIMAL", "500", "0", "100000", "元",
            "重大工单金额阈值", "物品损坏且实付金额超过该值，优先级置重大"),
    AFTER_SALE_AUTO_LATE_ENABLED("afterSale.autoLateEnabled", "BOOL", "true", null, null, null,
            "超时自动建单开关", "依赖承诺判定 OD-PRM-001，未上线时实际不触发"),
    AFTER_SALE_WORKER_REPORT_LIMIT("afterSale.workerReportLimitPerMonth", "INT", "5", "0", "30", "次",
            "服务者月上报上限", "超限转运营电话受理，防恶意上报"),

    // ==================== 服务承诺 26 ====================
    PROMISE_ENABLED("promise.enabled", "BOOL", "true", null, null, null,
            "服务承诺总开关", "关闭后不判定超时、不开放重做申请"),
    PROMISE_LATE_GRACE_MINUTES("promise.lateGraceMinutes", "INT", "15", "0", "120", "分钟",
            "迟到宽限", "预约时间 + 宽限仍未打卡才算迟到"),
    PROMISE_LATE_COMPENSATE_TYPE("promise.lateCompensateType", "ENUM", "1", null, null, null,
            "超时补偿方式", "1券 2退款 3免单"),
    PROMISE_LATE_COMPENSATE_VALUE("promise.lateCompensateValue", "DECIMAL", "20", "0", "200", "元",
            "超时补偿额度", "券面额或退款金额，按城市成本调整"),
    PROMISE_REDO_WINDOW_DAYS("promise.redoWindowDays", "INT", "2", "0", "7", "日",
            "不满意重做窗口", "完工后该天数内可申请重做"),
    PROMISE_REDO_LIMIT_PER_ORDER("promise.redoLimitPerOrder", "INT", "1", "1", "3", "次",
            "单订单重做次数上限", "防无限重做拖垮履约成本"),
    PROMISE_AUTO_TICKET("promise.autoTicket", "BOOL", "true", null, null, null,
            "承诺命中自动建单", "超时命中后自动建告知工单，便于申诉留痕"),
    PROMISE_REDO_AUTO_ASSIGN("promise.redoAutoAssign", "BOOL", "true", null, null, null,
            "重做单自动派原服务者", "关闭后只建工单，重做单由运营人工安排"),
    PROMISE_REDO_DELAY_DAYS("promise.redoDelayDays", "INT", "1", "0", "7", "日",
            "重做单预约延后天数", "重做单服务时间 = 申请日 + 该天数，给原服务者留排期余量"),

    // ==================== 保险随单 26 ====================
    INSURANCE_ENABLED("insurance.enabled", "BOOL", "false", null, null, null,
            "保险随单总开关", "默认关；测试支付模式下必须为 false，避免对沙箱订单出保障"),
    INSURANCE_PROVIDER("insurance.provider", "STRING", "none", null, null, null,
            "保障渠道", "none 不出保障 / internal 平台自保兜底 / 其它为保司编码"),
    INSURANCE_PREMIUM_PER_ORDER("insurance.premiumPerOrder", "DECIMAL", "0", "0", "100", "元",
            "每单保费", "0 表示计入平台成本，不向客户单列"),
    INSURANCE_COVERAGE_BEFORE_HOURS("insurance.coverageBeforeHours", "INT", "2", "0", "24", "小时",
            "服务开始前即生效", "保障期从服务开始前该小时数起算"),
    INSURANCE_COVERAGE_AFTER_DAYS("insurance.coverageAfterDays", "INT", "3", "0", "30", "日",
            "完工后保障天数", "完工后仍覆盖的时长，理赔窗口"),
    INSURANCE_RETRY_MAX("insurance.retryMax", "INT", "3", "1", "10", "次",
            "出单重试上限", "超过后置出单失败并转人工"),
    INSURANCE_PRODUCT_CODE("insurance.productCode", "STRING", "", null, null, null,
            "默认产品编码", "接保司后用于出单，服务项可覆盖");

    /** 配置键 */
    private final String key;
    /** 值类型：INT/DECIMAL/BOOL/ENUM/STRING/JSON */
    private final String valueType;
    /** 平台默认值 */
    private final String defaultValue;
    /** 最小值（数值类） */
    private final String minValue;
    /** 最大值（数值类） */
    private final String maxValue;
    /** 单位 */
    private final String unit;
    /** 中文名 */
    private final String nameCn;
    /** 说明 */
    private final String description;

    /** 渠道级敏感 Key：scope_type=CHANNEL、sensitive=1，仅超管可改且不回显明文（13 §3.7） */
    public static final java.util.Set<String> SENSITIVE_CHANNEL_KEYS = java.util.Set.of(
            "channel.wechat.enterpriseId", "channel.alipay.enterpriseId", "channel.wechat.certPath",
            "channel.sms.signName", "channel.map.key");

    /** 枚举类值类型 */
    public static final String VALUE_TYPE_ENUM = "ENUM";
    /** 枚举可选项，key 对应本枚举名 */
    public static final java.util.Map<String, java.util.List<String>> ENUM_OPTIONS = java.util.Map.of(
            "dispatch.strategy.mode", java.util.List.of("1", "2", "3"),
            "settle.cycle", java.util.List.of("WEEK", "HALF_MONTH", "MONTH"),
            "order.pricing.roundMode", java.util.List.of("HALF_UP", "HALF_DOWN"),
            "promise.lateCompensateType", java.util.List.of("1", "2", "3")
    );
}
