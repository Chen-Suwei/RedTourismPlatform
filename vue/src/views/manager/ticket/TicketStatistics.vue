<template>
  <div>
    <!-- 筛选区域 -->
    <div class="card" style="margin-bottom: 5px; display: flex; flex-wrap: wrap; gap: 10px; align-items: center;">
      <el-select v-model="filter.scenicId" placeholder="选择景点" style="width:180px;" clearable @change="loadData">
        <el-option v-for="item in data.scenicList" :key="item.id" :value="item.id" :label="item.name" />
      </el-select>
      <el-select v-model="filter.ticketTypeId" placeholder="选择门票类型" style="width:180px;" clearable @change="loadData">
        <el-option v-for="item in data.ticketTypeList" :key="item.id" :value="item.id" :label="item.typeName" />
      </el-select>
      <el-date-picker
          v-model="filter.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width:280px;"
          clearable
          @change="loadData"
      />
      <el-button type="primary" @click="loadData">查询</el-button>
    </div>

    <!-- 总览卡片 -->
    <div class="card" style="margin-bottom:5px; display: flex; gap: 20px;">
      <div style="flex:1; text-align: center; border-right:1px solid #eee;">
        <div style="font-size:14px; color:#666;">售票总数</div>
        <div style="font-size:28px; font-weight:bold; color:#C62F2F;">{{ data.totalTickets }}</div>
      </div>
      <div style="flex:1; text-align: center;">
        <div style="font-size:14px; color:#666;">销售总额（元）</div>
        <div style="font-size:28px; font-weight:bold; color:#C62F2F;">{{ data.totalRevenue }}</div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div style="display: flex; gap: 10px; flex-wrap: wrap;">
      <div class="card" style="flex: 1; min-width: 400px;">
        <div ref="dailyChart" style="width:100%; height:350px;"></div>
      </div>
      <div class="card" style="flex: 1; min-width: 300px;">
        <div ref="scenicChart" style="width:100%; height:350px;"></div>
      </div>
      <div class="card" style="flex: 1; min-width: 300px;">
        <div ref="typeChart" style="width:100%; height:350px;"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, nextTick } from 'vue'
import request from '@/utils/request'
import * as echarts from 'echarts'

const data = reactive({
  scenicList: [],
  ticketTypeList: [],
  totalTickets: 0,
  totalRevenue: 0,
  dailyData: [],
  scenicData: [],
  typeData: []
})

const filter = reactive({
  scenicId: null,
  ticketTypeId: null,
  dateRange: []
})

const dailyChart = ref(null)
const scenicChart = ref(null)
const typeChart = ref(null)

let dailyChartInstance = null
let scenicChartInstance = null
let typeChartInstance = null

// 加载景点列表
const loadScenicList = () => {
  request.get('/scenic/selectAll').then(res => {
    data.scenicList = (res.data || []).filter(item => item.ticket !== '免费')
  })
}

// 加载门票类型列表
const loadTicketTypeList = () => {
  request.get('/ticketType/selectAll').then(res => {
    data.ticketTypeList = res.data || []
  })
}

// 加载统计数据
const loadData = () => {
  const params = {
    scenicId: filter.scenicId || undefined,
    ticketTypeId: filter.ticketTypeId || undefined,
    dateStart: filter.dateRange && filter.dateRange.length === 2 ? filter.dateRange[0] : undefined,
    dateEnd: filter.dateRange && filter.dateRange.length === 2 ? filter.dateRange[1] : undefined
  }
  request.get('/ticketStatistics/ticketSummary', { params }).then(res => {
    if (res.code === '200') {
      const d = res.data
      data.totalTickets = d.totalTickets
      data.totalRevenue = d.totalRevenue
      data.dailyData = d.dailyData || []
      data.scenicData = d.scenicData || []
      data.typeData = d.typeData || []
      // 更新图表
      nextTick(() => {
        updateCharts()
      })
    } else {
      ElMessage.error(res.msg || '数据加载失败')
    }
  }).catch(() => ElMessage.error('请求失败'))
}

// 更新图表
const updateCharts = () => {
  // 每日趋势图（折线图）
  if (dailyChart.value) {
    if (!dailyChartInstance) {
      dailyChartInstance = echarts.init(dailyChart.value)
    }
    const dates = data.dailyData.map(item => item.date)
    const tickets = data.dailyData.map(item => item.tickets)
    const revenue = data.dailyData.map(item => item.revenue)
    dailyChartInstance.setOption({
      title: { text: '每日售票趋势', left: 'center' },
      tooltip: { trigger: 'axis' },
      legend: { data: ['售票数', '销售额'], bottom: 0 },
      xAxis: { type: 'category', data: dates, axisLabel: { rotate: 45 } },
      yAxis: [
        { type: 'value', name: '售票数' },
        { type: 'value', name: '销售额(元)' }
      ],
      series: [
        { name: '售票数', type: 'line', data: tickets, smooth: true, yAxisIndex: 0 },
        { name: '销售额', type: 'line', data: revenue, smooth: true, yAxisIndex: 1, lineStyle: { color: '#C62F2F' } }
      ],
      grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true }
    })
  }

  // 按景点分布（饼图）
  if (scenicChart.value) {
    if (!scenicChartInstance) {
      scenicChartInstance = echarts.init(scenicChart.value)
    }
    const scenicPie = data.scenicData.map(item => ({ name: item.scenicName, value: item.revenue }))
    scenicChartInstance.setOption({
      title: { text: '各景点销售额占比', left: 'center' },
      tooltip: { trigger: 'item', formatter: '{b}: {c}元 ({d}%)' },
      series: [
        { type: 'pie', radius: ['30%', '60%'], data: scenicPie, emphasis: { label: { show: true } } }
      ]
    })
  }

  // 按门票类型分布（饼图）
  if (typeChart.value) {
    if (!typeChartInstance) {
      typeChartInstance = echarts.init(typeChart.value)
    }
    const typePie = data.typeData.map(item => ({ name: item.typeName, value: item.revenue }))
    typeChartInstance.setOption({
      title: { text: '各门票类型销售额占比', left: 'center' },
      tooltip: { trigger: 'item', formatter: '{b}: {c}元 ({d}%)' },
      series: [
        { type: 'pie', radius: ['30%', '60%'], data: typePie, emphasis: { label: { show: true } } }
      ]
    })
  }
}

// 窗口大小变化自适应
window.addEventListener('resize', () => {
  dailyChartInstance?.resize()
  scenicChartInstance?.resize()
  typeChartInstance?.resize()
})

onMounted(() => {
  loadScenicList()
  loadTicketTypeList()
  loadData()
})
</script>