<!-- 首页 -->
<template>
  <div class="container home-wrapper">
    <!-- 顶部 card  -->
    <top-panel :top-panel-data="topPanelData" />
    <!-- 今日概览指标（OP-DASH-001） -->
    <div class="overview-cards row-container">
      <div v-for="item in overviewCards" :key="item.key" class="ov-card">
        <div class="ov-title">{{ item.title }}</div>
        <div class="ov-num">
          {{ item.display }}<span>{{ item.unit }}</span>
        </div>
      </div>
    </div>
    <!-- 经营分析 -->
    <Operate
      @fetchData="fetchData"
      @exportStatistics="exportStatistics"
    ></Operate>
    <!-- end -->
    <!-- 分析 -->
    <div class="analysis">
      <div class="leftCard">
        <div class="title">订单分析</div>
        <div class="cardBox">
          <div class="card">
            <div class="body">
              <div class="title">
                有效订单
                <div class="description">
                  <span class="beizhu"></span>
                  <span class="hover"
                    >在统计时间内，订单状态为已完成的订单数。（订单被取消、退款、关闭状态均不属于有效订单）</span
                  >
                </div>
              </div>
              <div class="num">
                {{ data?.effectiveOrderNum }}<span>笔</span>
              </div>
            </div>
            <div class="line"></div>
          </div>
          <div class="card">
            <div class="body">
              <div class="title">取消订单数</div>
              <div class="num">
                {{ data?.cancelOrderNum || 0 }}<span>笔</span>
              </div>
            </div>
            <div class="line"></div>
          </div>
          <div class="card">
            <div class="body">
              <div class="title">关闭订单数</div>
              <div class="num">{{ data?.closeOrderNum }}<span>笔</span></div>
            </div>
            <div class="line"></div>
          </div>
        </div>
      </div>
      <div class="rightCard">
        <div class="title">营业分析</div>
        <div class="cardBox">
          <div class="card">
            <div class="body">
              <div class="title">
                实付单均价
                <div class="description">
                  <span class="beizhu"></span>
                  <span class="hover"
                    >在统计时间内，平均每单实际支付额（不包含失效订单）</span
                  >
                </div>
              </div>
              <div class="num">
                {{ data?.realPayAveragePrice }}<span>元</span>
              </div>
            </div>
            <div class="line"></div>
          </div>
          <div class="card">
            <div class="body">
              <div class="title">
                有效订单总额
                <div class="description">
                  <span class="beizhu"></span>
                  <span class="hover"
                    >在统计时间内，有效订单的总订单交易额</span
                  >
                </div>
              </div>
              <div class="num">
                {{ data?.effectiveOrderTotalAmount }}<span>元</span>
              </div>
            </div>
            <div class="line"></div>
          </div>
        </div>
      </div>
    </div>
    <!-- 中部图表  -->
    <middle-chart
      class="row-container"
      :middle-chart-data="data?.ordersTrend"
    />
    <!-- 用户分析 -->
    <div class="operate">
      用户分析<span>{{ nowMonthTime[0] }} - {{ nowMonthTime[1] }}</span>
    </div>
    <!-- 用户分析-->
    <output-overview
      class="row-container"
      :output-overview-data="outputOverviewData"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch, computed } from 'vue'
import { useRoute } from 'vue-router'
import dayjs from 'dayjs'
import { MessagePlugin } from 'tdesign-vue-next'
import { getDashBoardData, exportStatisticsData } from '@/api/detail'
import { getDashboardSummary } from '@/api/order'
import TopPanel from './components/TopPanel.vue'
import MiddleChart from './components/MiddleChart.vue'
import OutputOverview from './components/OutputOverview.vue'
import Operate from './components/operate.vue'

const route = useRoute()
// 当月时间1号到最后一天
const nowMonthTime = ref([
  dayjs().startOf('month').format('YYYY-MM-DD'),
  dayjs().subtract(1, 'day').format('YYYY-MM-DD')
])
const data = ref() // 日期
const dateRange = ref([
  `${dayjs().subtract(1, 'month').format('YYYY-MM-DD')} 00:00:00`,

  `${dayjs().subtract(0, 'day').format('YYYY-MM-DD')} 23:59:59`
])

const topPanelData = ref({
  evaluationCount: 0,
  yesterdayEvaluationCount: 0,
  replyCount: 0,
  goodLevelRate: '',
  yesterdayReplyCount: 0,
  auditPendingCount: 0
}) // 顶部card数据
const outputOverviewData = ref([]) // 综合评分详情概览数据

const summary = ref<Record<string, any>>({}) // 看板全量指标（OP-DASH-001）

function fmtCount(v: any) {
  return v === null || v === undefined ? '—' : Number(v)
}

function fmtMoney(v: any) {
  return v === null || v === undefined ? '—' : Number(v).toFixed(2)
}

const overviewCards = computed(() => {
  const s = summary.value || {}
  const ot = s.overTimeCount || {}
  return [
    {
      key: 'todayOrderCount',
      title: '今日订单量',
      display: fmtCount(s.todayOrderCount),
      unit: '笔'
    },
    {
      key: 'todayGmv',
      title: '今日成交额',
      display: fmtMoney(s.todayGmv),
      unit: '元'
    },
    {
      key: 'pendingAcceptCount',
      title: '待接单',
      display: fmtCount(s.pendingAcceptCount),
      unit: '笔'
    },
    {
      key: 'overTimeCount',
      title: '超时订单',
      display: fmtCount(ot.total),
      unit: '笔'
    },
    {
      key: 'pendingCertCount',
      title: '待审核认证',
      display: fmtCount(s.pendingCertCount),
      unit: '个'
    },
    {
      key: 'refundFailCount',
      title: '退款失败',
      display: fmtCount(s.refundFailCount),
      unit: '笔'
    },
    {
      key: 'activeProviderCount',
      title: '活跃服务者',
      display: fmtCount(s.activeProviderCount),
      unit: '人'
    },
    {
      key: 'badReviewPendingCount',
      title: '差评待处理',
      display: fmtCount(s.badReviewPendingCount),
      unit: '条'
    }
  ]
})

async function fetchSummary() {
  try {
    const res = await getDashboardSummary()
    if ((res?.code ?? res?.data?.code) === 200) {
      summary.value = res.data || {}
    }
  } catch (e) {
    console.error(e)
  }
}

// 获取tab栏切换数据

// 生命周期
onMounted(() => {
  fetchData(dateRange.value)
  fetchSummary()
})
// 刷新
watch(
  () => route.query,
  () => {
    fetchData(dateRange.value)
  }
)
// 获取数据
const fetchData = async (val) => {
  if (val[0].length <= 10) {
    val[0] += ' 00:00:00'
    val[1] += ' 23:59:59'
  }
  await getDashBoardData({
    maxTime: val[1],
    minTime: val[0]
  })
    .then((res) => {
      if (res.code === 200) {
        data.value = res.data
      } else {
        MessagePlugin.error(res.msg)
      }
    })
    .catch((err) => {
      console.error(err)
      MessagePlugin.error('操作失败')
    })
}
// 导出统计数据
const exportStatistics = async (val) => {
  if (val[0].length <= 10) {
    val[0] += ' 00:00:00'
    val[1] += ' 23:59:59'
  }
  await exportStatisticsData({
    maxTime: val[1],
    minTime: val[0]
  }).then((res) => {
    const text = decodeURIComponent(res.headers['content-disposition'])
    const parts = text.split("utf-8''")
    const blob = new Blob([res.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const objectUrl = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = objectUrl
    const [, fileName] = parts
    link.download = fileName // 设置文件名
    link.click()
    URL.revokeObjectURL(objectUrl)
  })
}
</script>
<style lang="less" scoped src="./index.less"></style>
