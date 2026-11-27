import { ref, Ref, onUnmounted, onMounted } from 'vue'
import * as echarts from 'echarts/core'

/**
 * eChart hook
 * @param domId
 * @param chart
 */
export const useChart = (domId: string): Ref<echarts.ECharts> => {
  let chartContainer: HTMLElement | null = null
  const selfChart = ref<echarts.ECharts | any>()
  const updateContainer = () => {
    // 实例或容器未就绪时跳过，避免挂载前/卸载后触发 resize 报错
    if (!selfChart.value || !chartContainer) return
    selfChart.value.resize()
  }

  onMounted(() => {
    if (!chartContainer) {
      chartContainer = document.getElementById(domId)
    }
    if (chartContainer) {
      selfChart.value = echarts.init(chartContainer)
    }
  })

  window.addEventListener('resize', updateContainer, false)

  onUnmounted(() => {
    window.removeEventListener('resize', updateContainer)
  })

  return selfChart
}

/**
 * counter utils
 * @param duration
 * @returns
 */
export const useCounter = (duration = 60): [Ref<number>, () => void] => {
  let intervalTimer: ReturnType<typeof setInterval> | undefined
  onUnmounted(() => {
    if (intervalTimer) clearInterval(intervalTimer)
  })
  const countDown = ref(0)

  return [
    countDown,
    () => {
      // 重复触发先清旧定时器，避免句柄覆盖导致旧 interval 泄漏
      if (intervalTimer) clearInterval(intervalTimer)
      countDown.value = duration
      intervalTimer = setInterval(() => {
        if (countDown.value > 0) {
          countDown.value -= 1
        } else {
          if (intervalTimer) clearInterval(intervalTimer)
          intervalTimer = undefined
          countDown.value = 0
        }
      }, 1000)
    }
  ]
}
