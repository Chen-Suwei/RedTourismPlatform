<template>
  <div>
    <!-- 概览卡片 -->
    <div style="display: flex; gap: 12px; margin-bottom: 12px;">
      <el-card shadow="hover" style="flex:1; text-align: center;">
        <div style="font-size: 24px; color: #409eff; font-weight: bold;">{{ overview.totalOrders }}</div>
        <div style="color: #666; margin-top: 6px;">总订单数</div>
      </el-card>
      <el-card shadow="hover" style="flex:1; text-align: center;">
        <div style="font-size: 24px; color: #f56c6c; font-weight: bold;">￥{{ overview.totalAmount }}</div>
        <div style="color: #666; margin-top: 6px;">总支付金额</div>
      </el-card>
      <el-card shadow="hover" style="flex:1; text-align: center;">
        <div style="font-size: 24px; color: #67c23a; font-weight: bold;">{{ overview.totalUsers }}</div>
        <div style="color: #666; margin-top: 6px;">总用户数</div>
      </el-card>
    </div>

    <!-- 图表区域 -->
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>每日订单趋势（最近{{ days }}天）</span>
            <el-select v-model="days" style="width: 100px; float: right;" size="small">
              <el-option label="7天" :value="7" />
              <el-option label="30天" :value="30" />
              <el-option label="90天" :value="90" />
              <el-option label="365天" :value="365" />
            </el-select>
          </template>
          <div ref="dailyChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>订单状态分布</template>
          <div ref="statusChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 12px;">
      <el-col :span="12">
        <el-card>
          <template #header>订单类型分布</template>
          <div ref="typeChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>每日付款金额趋势</template>
          <div ref="amountChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const overview = reactive({
  totalOrders: 0,
  totalAmount: '0.00',
  totalUsers: 0
})

const days = ref(7)
const dailyChartRef = ref(null)
const statusChartRef = ref(null)
const typeChartRef = ref(null)
const amountChartRef = ref(null)

let dailyChart = null
let statusChart = null
let typeChart = null
let amountChart = null

// 加载概览
const loadOverview = () => {
  request.get('/statistics/overview').then(res => {
    if (res.code === '200') {
      overview.totalOrders = res.data.totalOrders
      overview.totalAmount = res.data.totalAmount
      overview.totalUsers = res.data.totalUsers
    }
  })
}

// 加载每日订单趋势
const loadDailyStats = () => {
  request.get('/statistics/dailyOrderStats', { params: { days: days.value } }).then(res => {
    if (res.code === '200') {
      const data = res.data || []
      const dates = data.map(item => item.day)
      const orderCounts = data.map(item => item.orderCount)
      const amounts = data.map(item => item.amount)

      // 更新每日订单数图表
      if (dailyChart) {
        dailyChart.setOption({
          xAxis: { data: dates },
          series: [{ data: orderCounts }]
        })
      }
      // 更新金额趋势图表
      if (amountChart) {
        amountChart.setOption({
          xAxis: { data: dates },
          series: [{ data: amounts }]
        })
      }
    }
  })
}

// 加载状态分布
const loadStatusDistribution = () => {
  request.get('/statistics/orderStatusDistribution').then(res => {
    if (res.code === '200') {
      const data = res.data || []
      const statusMap = {
        '待支付': '#e6a23c',
        '已支付': '#67c23a',
        '已取消': '#909399',
        '已完成': '#409eff'
      }
      const seriesData = data.map(item => ({
        name: item.status,
        value: item.count,
        itemStyle: { color: statusMap[item.status] || '#909399' }
      }))
      if (statusChart) {
        statusChart.setOption({ series: [{ data: seriesData }] })
      }
    }
  })
}

// 加载类型分布
const loadTypeDistribution = () => {
  request.get('/statistics/orderTypeDistribution').then(res => {
    if (res.code === '200') {
      const data = res.data
      const seriesData = [
        { name: '商品订单', value: data.goodsOrderCount, itemStyle: { color: '#409eff' } },
        { name: '门票订单', value: data.ticketOrderCount, itemStyle: { color: '#67c23a' } }
      ]
      if (typeChart) {
        typeChart.setOption({ series: [{ data: seriesData }] })
      }
    }
  })
}

// 初始化图表
const initCharts = () => {
  // 每日订单数
  dailyChart = echarts.init(dailyChartRef.value)
  dailyChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: [] },
    yAxis: { type: 'value', name: '订单数' },
    series: [{ type: 'line', data: [], areaStyle: {} }]
  })

  // 订单状态饼图
  statusChart = echarts.init(statusChartRef.value)
  statusChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    series: [{ type: 'pie', radius: ['40%', '70%'], data: [] }]
  })

  // 订单类型饼图
  typeChart = echarts.init(typeChartRef.value)
  typeChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    series: [{ type: 'pie', radius: ['40%', '70%'], data: [] }]
  })

  // 每日金额趋势
  amountChart = echarts.init(amountChartRef.value)
  amountChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: [] },
    yAxis: { type: 'value', name: '金额(元)' },
    series: [{ type: 'line', data: [], areaStyle: {}, smooth: true }]
  })
}

// 窗口大小调整自适应
const resizeCharts = () => {
  dailyChart?.resize()
  statusChart?.resize()
  typeChart?.resize()
  amountChart?.resize()
}

watch(days, () => {
  loadDailyStats()
})

onMounted(() => {
  nextTick(() => {
    initCharts()
    loadOverview()
    loadDailyStats()
    loadStatusDistribution()
    loadTypeDistribution()
    window.addEventListener('resize', resizeCharts)
  })
})

// 清理
import { onBeforeUnmount } from 'vue'
onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  dailyChart?.dispose()
  statusChart?.dispose()
  typeChart?.dispose()
  amountChart?.dispose()
})
</script>