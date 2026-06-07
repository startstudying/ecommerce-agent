import { ref, shallowRef, onBeforeUnmount, watch, type Ref, nextTick } from 'vue'
import * as echarts from 'echarts/core'
import { BarChart, LineChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  GridComponent,
  LegendComponent,
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([
  BarChart,
  LineChart,
  TitleComponent,
  TooltipComponent,
  GridComponent,
  LegendComponent,
  CanvasRenderer,
])

export interface UseEChartsReturn {
  chartInstance: Readonly<Ref<echarts.ECharts | null>>
  setOption: (option: echarts.EChartsCoreOption, notMerge?: boolean) => void
  showLoading: (type?: string, opts?: object) => void
  hideLoading: () => void
  resize: () => void
  dispose: () => void
}

export function useECharts(
  containerRef: Ref<HTMLElement | null>,
): UseEChartsReturn {
  const chartInstance = shallowRef<echarts.ECharts | null>(null)
  let resizeObserver: ResizeObserver | null = null

  function init() {
    if (!containerRef.value) return
    if (chartInstance.value) return

    chartInstance.value = echarts.init(containerRef.value)

    resizeObserver = new ResizeObserver(() => {
      chartInstance.value?.resize()
    })
    resizeObserver.observe(containerRef.value)
  }

  function setOption(option: echarts.EChartsCoreOption, notMerge = false) {
    if (!chartInstance.value) {
      init()
    }
    chartInstance.value?.setOption(option, notMerge)
  }

  function showLoading(type = 'default', opts?: object) {
    chartInstance.value?.showLoading(type, opts)
  }

  function hideLoading() {
    chartInstance.value?.hideLoading()
  }

  function resize() {
    chartInstance.value?.resize()
  }

  function dispose() {
    resizeObserver?.disconnect()
    resizeObserver = null
    chartInstance.value?.dispose()
    chartInstance.value = null
  }

  // Auto-init when container is available
  watch(containerRef, (el) => {
    if (el) {
      nextTick(() => init())
    }
  }, { immediate: true })

  onBeforeUnmount(() => {
    dispose()
  })

  return {
    chartInstance: chartInstance as Readonly<Ref<echarts.ECharts | null>>,
    setOption,
    showLoading,
    hideLoading,
    resize,
    dispose,
  }
}
