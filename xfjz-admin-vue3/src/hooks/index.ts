import { ref, Ref, onUnmounted } from 'vue'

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
