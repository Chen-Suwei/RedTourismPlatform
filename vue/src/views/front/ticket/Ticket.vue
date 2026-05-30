<template>
  <div class="front-container" style="max-width: 800px; margin: 0 auto;">
    <div class="card" style="padding: 20px; margin-bottom: 20px;">
      <div style="font-size: 20px; font-weight: bold; margin-bottom: 20px;">门票预订</div>

      <!-- 景点信息 -->
      <div v-if="data.scenic" class="scenic-info">
        <img :src="data.scenic.cover" alt="" class="scenic-img" />
        <div class="scenic-detail">
          <div class="scenic-name">{{ data.scenic.name }}</div>
          <div class="scenic-address">{{ data.scenic.address }}</div>
          <el-tag v-if="data.scenic.ticket === '免费'" type="success">免费参观</el-tag>
          <el-tag v-else type="primary">收费景点</el-tag>
        </div>
      </div>

      <!-- 加载中 -->
      <div v-if="data.loading" style="text-align: center; padding: 30px;">
        <el-skeleton :rows="3" animated />
      </div>

      <!-- 免费景点 -->
      <div v-else-if="data.scenic?.ticket === '免费'" style="text-align: center; padding: 50px;">
        <el-result
            icon="success"
            title="免费景点"
            sub-title="此景点免费参观，无需购票，直接前往游玩即可！"
        >
          <template #extra>
            <el-button type="primary" @click="router.push('/front/scenicDetail?id=' + data.scenicId)">查看景点详情</el-button>
          </template>
        </el-result>
      </div>

      <!-- 门票列表 -->
      <div v-else-if="data.ticketList.length > 0">
        <div v-for="ticket in data.ticketList" :key="ticket.id" class="ticket-card">
          <div class="ticket-left">
            <div class="ticket-title">{{ ticket.name }}</div>
            <div class="ticket-desc">{{ ticket.description }}</div>
            <div class="ticket-tags">
              <el-tag v-if="ticket.refundPolicy" size="small" type="info">{{ ticket.refundPolicy }}</el-tag>
              <el-tag v-if="ticket.advanceDays != null" size="small" type="warning">需提前 {{ ticket.advanceDays }} 天预订</el-tag>
            </div>
          </div>
          <div class="ticket-right">
            <div class="ticket-price">￥{{ ticket.price }}</div>
            <el-button type="danger" size="small" @click="openBuyDialog(ticket)">立即购买</el-button>
          </div>
        </div>
      </div>

      <div v-else style="text-align: center; padding: 50px;">
        <el-empty description="暂无门票信息" />
      </div>
    </div>

    <!-- 购买弹窗 -->
    <el-dialog title="门票购买" width="450px" v-model="data.buyVisible" :close-on-click-modal="false" destroy-on-close>
      <div style="padding: 10px 0;">
        <div class="buy-header">
          <img :src="data.scenic?.cover" alt="" class="buy-head-img" />
          <div>
            <div class="buy-title">{{ data.currentTicket?.name }}</div>
            <div class="buy-scenic">{{ data.scenic?.name }}</div>
            <div class="buy-price">基础价格：￥{{ data.currentTicket?.price }}</div>
          </div>
        </div>

        <el-form :model="data.buyForm" label-width="80px">
          <el-form-item label="参观日期" required>
            <!-- 可视化日历选择器 -->
            <el-date-picker
                v-model="data.buyForm.visitDate"
                type="date"
                placeholder="选择参观日期"
                style="width: 100%"
                :disabled-date="disabledDate"
                value-format="YYYY-MM-DD"
                @change="onDateChange"
            />
          </el-form-item>
          <el-form-item label="价格" v-if="selectedCalendar">
            <span style="color: red; font-size: 16px;">￥{{ selectedCalendar.price || data.currentTicket?.price }}</span>
          </el-form-item>
          <el-form-item label="剩余库存" v-if="selectedCalendar">
        <span :style="{ color: selectedCalendar.availableCount <= 0 ? 'red' : 'green' }">
          {{ selectedCalendar.availableCount }} 张
        </span>
          </el-form-item>
          <el-form-item label="购买数量">
            <el-input-number v-model="data.buyForm.num" :min="1" :max="maxBuy" style="width: 100%;" />
          </el-form-item>
          <el-form-item label="合计金额">
        <span style="color: red; font-size: 20px; font-weight: bold;">
          ￥{{ (selectedPrice * data.buyForm.num).toFixed(2) }}
        </span>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="data.buyVisible = false">取消</el-button>
        <el-button
            type="danger"
            :loading="data.submitting"
            :disabled="!data.buyForm.visitDate || !selectedCalendar || selectedCalendar.availableCount <= 0"
            @click="submitTicketOrder"
        >
          确认购买
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, computed, onMounted } from "vue";
import router from "@/router";
import request from "@/utils/request";
import { ElMessage } from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  scenicId: router.currentRoute.value.query.scenicId,
  scenic: null,
  ticketList: [],
  calendarList: [],       // 当前选中门票的日历列表
  loading: false,
  buyVisible: false,
  currentTicket: null,
  buyForm: {
    visitDate: null,
    num: 1
  },
  submitting: false
})

// 计算属性：选定日历记录
const selectedCalendar = computed(() => {
  if (!data.buyForm.visitDate || data.calendarList.length === 0) return null
  return data.calendarList.find(c => c.date === data.buyForm.visitDate && c.status === '上架') || null
})

// 计算价格
const selectedPrice = computed(() => {
  if (!selectedCalendar.value) return data.currentTicket?.price || 0
  return selectedCalendar.value.price || data.currentTicket?.price || 0
})

// 最大可购买数量
const maxBuy = computed(() => {
  if (!selectedCalendar.value) return data.currentTicket?.dailyLimit || 99
  const calendarLimit = selectedCalendar.value.availableCount
  const ticketLimit = data.currentTicket?.dailyLimit || 99
  return Math.min(calendarLimit, ticketLimit)
})

// 禁用日期函数（返回 true 表示禁用）
const disabledDate = (time) => {
  if (!data.calendarList || data.calendarList.length === 0) return true
  const dateStr = time.getFullYear() + '-' + String(time.getMonth()+1).padStart(2,'0') + '-' + String(time.getDate()).padStart(2,'0')
  const cal = data.calendarList.find(c => c.date === dateStr)
  // 如果日历不存在、下架、或库存为0，则禁用
  if (!cal || cal.status !== '上架' || cal.availableCount <= 0) return true
  return false
}

// 日期选择变更
const onDateChange = () => {
  // 重置数量为1
  data.buyForm.num = 1
}

// 加载景点信息和门票列表
const loadData = () => {
  if (!data.scenicId) { ElMessage.warning('景点ID缺失'); return }
  data.loading = true

  Promise.all([
    request.get('/scenic/selectById/' + data.scenicId),
    request.get('/ticket/selectAll', { params: { scenicId: data.scenicId, status: '上架' } })
  ]).then(([scenicRes, ticketRes]) => {
    if (scenicRes.code === '200') data.scenic = scenicRes.data
    if (ticketRes.code === '200') data.ticketList = ticketRes.data || []
  }).catch(() => {
    ElMessage.error('数据加载失败')
  }).finally(() => {
    data.loading = false
  })
}

// 打开购买弹窗
const openBuyDialog = (ticket) => {
  if (!data.user?.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  data.currentTicket = ticket
  data.buyForm = { visitDate: null, num: 1 }
  // 加载该门票的日历数据
  request.get('/ticketCalendar/selectByTicketId/' + ticket.id).then(res => {
    if (res.code === '200') {
      data.calendarList = (res.data || []).filter(c => c.status === '上架')
    } else {
      data.calendarList = []
    }
  })
  data.buyVisible = true
}

// 日历选择变化
const onCalendarChange = () => {
  // num 可能超过新日历的库存，需要限制
  if (data.buyForm.num > maxBuy.value) {
    data.buyForm.num = maxBuy.value
  }
}

// 提交订单
const submitTicketOrder = () => {
  if (!selectedCalendar.value) {
    ElMessage.warning('请选择有效的参观日期')
    return
  }
  data.submitting = true

  request.post('/orders/createTicketOrder', {
    userId: data.user.id,
    ticketId: data.currentTicket.id,
    num: data.buyForm.num,
    ticketName: data.currentTicket.name,
    ticketPrice: selectedCalendar.value.price || data.currentTicket.price,
    scenicId: data.scenic.id,
    scenicName: data.scenic.name,
    scenicCover: data.scenic.cover,
    visitDate: data.buyForm.visitDate
    // 不再传递 calendarId
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('订单创建成功')
      data.buyVisible = false
      router.push(`/front/pay?orderId=${res.data.id}&total=${res.data.total}&orderNo=${res.data.orderNo}`)
    } else {
      ElMessage.error(res.msg || '下单失败')
    }
  }).catch(() => {
    ElMessage.error('下单异常')
  }).finally(() => {
    data.submitting = false
  })
}

onMounted(() => {
  if (!data.scenicId) { ElMessage.warning('参数异常'); return }
  loadData()
})
</script>

<style scoped>
.scenic-info { display: flex; gap: 20px; margin-bottom: 20px; padding: 15px; background: #f9f9fc; border-radius: 8px; }
.scenic-img { width: 120px; height: 90px; border-radius: 5px; object-fit: cover; }
.scenic-detail { flex: 1; }
.scenic-name { font-size: 18px; font-weight: bold; }
.scenic-address { color: #666; margin-top: 5px; }
.ticket-card { border: 1px solid #e4e7ed; border-radius: 8px; padding: 20px; margin-bottom: 15px; display: flex; justify-content: space-between; align-items: center; }
.ticket-left { flex: 1; }
.ticket-title { font-size: 18px; font-weight: bold; }
.ticket-desc { color: #666; margin-top: 5px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.ticket-tags { margin-top: 8px; display: flex; gap: 10px; }
.ticket-right { text-align: right; margin-left: 20px; }
.ticket-price { color: red; font-size: 24px; font-weight: bold; margin-bottom: 10px; }
.buy-header { display: flex; gap: 15px; margin-bottom: 20px; }
.buy-head-img { width: 80px; height: 60px; border-radius: 5px; object-fit: cover; }
.buy-title { font-weight: bold; }
.buy-scenic { color: #666; font-size: 13px; }
.buy-price { color: red; font-weight: bold; }
</style>