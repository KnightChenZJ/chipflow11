<template>
  <div class="chart-wrap">
    <div ref="element" class="chart"></div>
    <div v-if="!empty && $slots.center" class="chart-center"><slot name="center" /></div>
    <div v-if="empty" class="empty">暂无统计数据</div>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts/core'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([BarChart, LineChart, PieChart, GridComponent, LegendComponent, TooltipComponent, CanvasRenderer])
const props = defineProps({ options: { type: Object, required: true }, empty: Boolean })
const element = ref(null)
let chart
let observer
onMounted(() => {
  chart = echarts.init(element.value)
  chart.setOption(props.options)
  observer = new ResizeObserver(() => chart?.resize())
  observer.observe(element.value)
})
watch(() => props.options, options => chart?.setOption(options, true), { deep: true })
onBeforeUnmount(() => {
  observer?.disconnect()
  chart?.dispose()
})
</script>

<style scoped>
.chart-wrap { position: relative; }
.chart { width: 100%; height: 265px; }
.chart-center { position: absolute; inset: 0; display: flex; align-items: center; justify-content: center; pointer-events: none; }
.empty { position: absolute; inset: 0; display: grid; place-items: center; color: #8491a3; background: rgba(255,255,255,.85); font-size: 13px; }
</style>
