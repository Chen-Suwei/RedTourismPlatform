<template>
  <div style="display: flex; gap: 10px;">
    <!-- 左侧：表格区域 -->
    <div style="flex: 5;">
      <!-- 查询过滤区域 -->
      <div class="card" style="margin-bottom: 5px; display: flex; flex-wrap: wrap; gap: 10px; align-items: center;">
        <el-select v-model="filter.scenicId" placeholder="选择景点" style="width:180px;" clearable @change="loadTickets">
          <el-option v-for="item in data.scenicList" :key="item.id" :value="item.id" :label="item.name" />
        </el-select>
        <el-select v-model="filter.ticketTypeId" placeholder="选择门票类型" style="width:180px;" clearable @change="loadTickets">
          <el-option v-for="item in data.ticketTypeList" :key="item.id" :value="item.id" :label="item.typeName" />
        </el-select>
        <el-select v-model="selectedTicketId" placeholder="选择门票" style="width:250px;" clearable @change="loadCalendar">
          <el-option v-for="item in data.ticketList" :key="item.id" :value="item.id" :label="item.name + ' - ' + item.scenicName" />
        </el-select>
        <el-date-picker v-model="dateFilter" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width:160px;" clearable @change="loadCalendar" />
        <el-checkbox-group v-model="weekFilter" @change="loadCalendar" style="display: inline-flex;">
          <el-checkbox v-for="(d, i) in ['周日','周一','周二','周三','周四','周五','周六']" :key="i" :value="i+1">{{ d }}</el-checkbox>
        </el-checkbox-group>
        <el-button type="primary" @click="loadCalendar">查询</el-button>
      </div>

      <!-- 批量操作区域 -->
      <div class="card" style="margin-bottom: 5px; display: flex; align-items: center; gap: 10px; flex-wrap: wrap;">
        <span style="font-weight: bold;">批量设置（选择星期几）：</span>
        <el-checkbox-group v-model="batchDayOfWeek">
          <el-checkbox v-for="(d,i) in ['周日','周一','周二','周三','周四','周五','周六']" :key="i" :value="i">{{ d }}</el-checkbox>
        </el-checkbox-group>
        <el-input-number v-model="batchPrice" :min="0.01" :precision="2" placeholder="统一价格" style="width: 140px;" />
        <el-input-number v-model="batchAvailable" :min="0" placeholder="统一库存" style="width: 140px;" />
        <el-button type="success" @click="applyBatch">应用批量设置</el-button>
      </div>

      <!-- 表格 + 分页 -->
      <div class="card">
        <div style="margin-bottom: 10px;">
          <el-button type="primary" @click="showAddDialog">新增日期</el-button>
          <el-button type="danger" @click="deleteSelected">删除选中</el-button>
        </div>
        <el-table :data="data.calendarList" stripe border @selection-change="handleSelectionChange" max-height="500">
          <el-table-column type="selection" width="55" />
          <el-table-column prop="date" label="日期" width="150" />
          <el-table-column prop="price" label="价格(元)" width="150">
            <template #default="scope">
              <el-input-number v-model="scope.row.price" :min="0.01" :precision="2" size="small" style="width:120px;" />
            </template>
          </el-table-column>
          <el-table-column prop="availableCount" label="可售库存" width="150">
            <template #default="scope">
              <el-input-number v-model="scope.row.availableCount" :min="0" size="small" style="width:120px;" />
            </template>
          </el-table-column>
          <el-table-column prop="usedCount" label="已售" width="80" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="scope">
              <el-switch v-model="scope.row.status" active-value="上架" inactive-value="下架" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <el-button type="primary" size="small" @click="saveRow(scope.row)">保存</el-button>
              <el-button type="danger" size="small" @click="deleteRow(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="card" style="margin-top: 10px; text-align: center;">
          <el-pagination
              @current-change="handlePageChange"
              background
              layout="total, prev, pager, next"
              v-model:page-size="data.calendarPageSize"
              v-model:current-page="data.calendarPageNum"
              :total="data.calendarTotal"
          />
        </div>
      </div>
    </div>

    <!-- 右侧：日历视图 -->
    <div style="flex: 4; min-width: 350px;">
      <div class="card">
        <div style="font-weight: bold; margin-bottom: 10px;">日期范围筛选</div>
        <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            @change="onDateRangeChange"
            style="width: 100%;"
        />
        <div style="margin-top: 15px;">
          <el-button type="primary" @click="clearDateRange" size="small">清除范围</el-button>
        </div>
        <div style="margin-top: 10px; font-size: 13px; color: #666;">
          当前筛选：
          <span v-if="dateRange && dateRange.length === 2">
        {{ dateRange[0] }} 至 {{ dateRange[1] }}
      </span>
          <span v-else>未选择</span>
        </div>
      </div>
    </div>

    <!-- 新增日历弹窗 -->
    <el-dialog title="新增日期" v-model="dialogVisible" width="30%">
      <el-form :model="newForm" label-width="100px">
        <el-form-item label="日期范围">
          <el-date-picker v-model="newForm.dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="newForm.price" :min="0.01" :precision="2" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="每日库存">
          <el-input-number v-model="newForm.availableCount" :min="0" style="width: 100%"></el-input-number>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="addCalendar">生成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, computed } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const data = reactive({
  scenicList: [],
  ticketTypeList: [],
  ticketList: [],
  calendarList: [],
  calendarTotal: 0,
  calendarPageNum: 1,
  calendarPageSize: 8
})

const filter = reactive({
  scenicId: null,
  ticketTypeId: null
})

const dateRange = ref([])          // 日期范围筛选
const selectedTicketId = ref(null)
//const dateFilter = ref(null)           // 日期筛选
const weekFilter = ref([])             // 星期筛选（1~7）
//const calendarDate = ref(new Date())   // 日历绑定值

const multipleSelection = ref([])
const dialogVisible = ref(false)
const newForm = reactive({
  dateRange: [],
  price: null,
  availableCount: 100
})
const batchDayOfWeek = ref([])
const batchPrice = ref(null)
const batchAvailable = ref(null)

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

// 根据筛选条件加载门票列表
const loadTickets = () => {
  const params = {
    scenicId: filter.scenicId,
    ticketTypeId: filter.ticketTypeId
  }
  request.get('/ticket/selectAll', { params }).then(res => {
    data.ticketList = res.data || []
  })
  data.calendarPageNum = 1
}

// 加载所选门票的日历
const loadCalendar = () => {
  if (!selectedTicketId.value) {
    data.calendarList = []
    data.calendarTotal = 0
    return
  }
  const dayOfWeekStr = weekFilter.value.length > 0 ? weekFilter.value.join(',') : null
  const dateStart = dateRange.value && dateRange.value.length === 2 ? dateRange.value[0] : null
  const dateEnd = dateRange.value && dateRange.value.length === 2 ? dateRange.value[1] : null

  request.get('/ticketCalendar/selectPage', {
    params: {
      ticketId: selectedTicketId.value,
      dateStart: dateStart,
      dateEnd: dateEnd,
      dayOfWeek: dayOfWeekStr,
      pageNum: data.calendarPageNum,
      pageSize: data.calendarPageSize
    }
  }).then(res => {
    if (res.code === '200') {
      data.calendarList = res.data?.list || []
      data.calendarTotal = res.data?.total || 0
    } else {
      ElMessage.error(res.msg || '加载日历数据失败')
    }
  }).catch(() => ElMessage.error('请求日历数据异常'))
}

const onDateRangeChange = () => {
  data.calendarPageNum = 1
  loadCalendar()
}

const clearDateRange = () => {
  dateRange.value = []
  loadCalendar()
}

// 日历点击事件
//const onCalendarDateChange = (val) => {
  // val 为 Date 对象，转为 YYYY-MM-DD 格式
//  const yyyy = val.getFullYear()
//  const mm = String(val.getMonth() + 1).padStart(2, '0')
//  const dd = String(val.getDate()).padStart(2, '0')
//  dateFilter.value = `${yyyy}-${mm}-${dd}`
  // 清空星期筛选
//  weekFilter.value = []
//  data.calendarPageNum = 1
//  loadCalendar()
//}

//分页切换事件
const handlePageChange = () => {
  loadCalendar()
}

// 保存单行（更新）
const saveRow = (row) => {
  request.put('/ticketCalendar/update', row).then(res => {
    if (res.code === '200') {
      ElMessage.success('保存成功')
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 删除单行
const deleteRow = (id) => {
  ElMessageBox.confirm('确定删除该日期记录？', '提示').then(() => {
    request.delete('/ticketCalendar/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        loadCalendar()
      }
    })
  }).catch(() => {})
}

// 删除选中
const deleteSelected = () => {
  if (multipleSelection.value.length === 0) {
    ElMessage.warning('请先选择要删除的日期')
    return
  }
  const ids = multipleSelection.value.map(item => item.id)
  ElMessageBox.confirm('确认删除选中的 ' + ids.length + ' 条记录？', '提示').then(() => {
    // 依次删除（可改为批量删除接口）
    const promises = ids.map(id => request.delete('/ticketCalendar/delete/' + id))
    Promise.all(promises).then(() => {
      ElMessage.success('删除成功')
      loadCalendar()
    })
  }).catch(() => {})
}

loadCalendar()

// 多选事件
const handleSelectionChange = (val) => {
  multipleSelection.value = val
}

// 显示新增弹窗
const showAddDialog = () => {
  if (!selectedTicketId.value) {
    ElMessage.warning('请先选择一个门票')
    return
  }
  dialogVisible.value = true
}

// 生成日历（批量新增）
const addCalendar = () => {
  if (!newForm.dateRange || newForm.dateRange.length < 2) {
    ElMessage.warning('请选择日期范围')
    return
  }
  const start = newForm.dateRange[0]
  const end = newForm.dateRange[1]
  // 生成日期列表
  const dates = []
  let current = new Date(start)
  const endDate = new Date(end)
  while (current <= endDate) {
    const dateStr = current.toISOString().slice(0, 10)
    dates.push({
      ticketId: selectedTicketId.value,
      date: dateStr,
      price: newForm.price,
      availableCount: newForm.availableCount,
      usedCount: 0,
      status: '上架'
    })
    current.setDate(current.getDate() + 1)
  }
  // 批量保存
  request.post('/ticketCalendar/batchSave', dates).then(res => {
    if (res.code === '200') {
      ElMessage.success('新增成功')
      dialogVisible.value = false
      loadCalendar()
    }
  })
}

// 批量按星期设置
const applyBatch = () => {
  if (!selectedTicketId.value || batchDayOfWeek.value.length === 0) {
    ElMessage.warning('请选择门票和要设置的星期')
    return
  }
  if (batchPrice.value === null && batchAvailable.value === null) {
    ElMessage.warning('请设置价格或库存中的至少一项')
    return
  }
  // 获取当前日历列表，根据星期几过滤
  const weekDays = batchDayOfWeek.value.map(i => parseInt(i))
  const updatedRows = data.calendarList.filter(row => {
    const date = new Date(row.date)
    return weekDays.includes(date.getDay())  // 0=周日,1=周一...
  })
  if (updatedRows.length === 0) {
    ElMessage.warning('当前日历中没有匹配星期几的记录')
    return
  }
  // 更新内存数据并保存
  updatedRows.forEach(row => {
    if (batchPrice.value !== null) row.price = batchPrice.value
    if (batchAvailable.value !== null) row.availableCount = batchAvailable.value
    saveRow(row) // 逐条保存（也可改为批量接口）
  })
  ElMessage.success('批量设置完成')
}

onMounted(() => {
  loadScenicList()
  loadTicketTypeList()
})
</script>