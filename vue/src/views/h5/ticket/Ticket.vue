<template>
  <div class="h5-ticket">
    <!-- 加载状态 -->
    <div v-if="data.loading" class="loading-state">
      <el-skeleton :rows="5" animated />
    </div>

    <template v-else>
      <!-- 景点信息卡片 -->
      <div v-if="data.scenic" class="scenic-card">
        <img :src="data.scenic.cover" class="scenic-img" />
        <div class="scenic-info">
          <div class="scenic-name">{{ data.scenic.name }}</div>
          <div class="scenic-address">
            <el-icon><Location /></el-icon>
            {{ data.scenic.address }}
          </div>
          <el-tag v-if="data.scenic.ticket === '免费'" type="success" size="small" effect="light">免费参观</el-tag>
          <el-tag v-else type="primary" size="small" effect="light">收费景点</el-tag>
        </div>
      </div>

      <!-- 免费景点提示 -->
      <div v-if="data.scenic?.ticket === '免费'" class="free-tip">
        <el-result
          icon="success"
          title="免费景点"
          sub-title="此景点免费参观，无需购票，直接前往游玩即可！"
        >
          <template #extra>
            <el-button type="primary" round @click="router.push('/h5/scenicDetail?id=' + data.scenicId)">
              查看景点详情
            </el-button>
          </template>
        </el-result>
      </div>

      <!-- 门票列表 -->
      <div v-else-if="data.ticketList.length > 0" class="ticket-section">
        <div class="section-title">选择门票</div>
        <div
          v-for="ticket in data.ticketList"
          :key="ticket.id"
          class="ticket-card"
          @click="openBuyDialog(ticket)"
        >
          <div class="ticket-top">
            <div class="ticket-name">{{ ticket.name }}</div>
            <div class="ticket-price">￥{{ ticket.price }}</div>
          </div>
          <div class="ticket-desc line2">{{ ticket.description }}</div>
          <div class="ticket-tags">
            <el-tag v-if="ticket.refundPolicy" size="small" type="info">{{ ticket.refundPolicy }}</el-tag>
            <el-tag v-if="ticket.advanceDays != null" size="small" type="warning">需提前 {{ ticket.advanceDays }} 天</el-tag>
          </div>
          <div class="ticket-buy-btn">
            <el-button type="danger" size="small" round>立即购买</el-button>
          </div>
        </div>
      </div>

      <!-- 无门票 -->
      <div v-else class="empty-state">
        <el-empty description="暂无门票信息" />
      </div>
    </template>

    <!-- 购买弹窗 -->
    <el-dialog
      v-model="data.buyVisible"
      title="门票购买"
      width="92%"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="buy-content">
        <div class="buy-header">
          <img :src="data.scenic?.cover" class="buy-head-img" />
          <div class="buy-header-info">
            <div class="buy-title">{{ data.currentTicket?.name }}</div>
            <div class="buy-scenic">{{ data.scenic?.name }}</div>
            <div class="buy-price">基础价格：￥{{ data.currentTicket?.price }}</div>
          </div>
        </div>

        <div class="buy-form">
          <div class="buy-form-item">
            <label>参观日期</label>
            <el-date-picker
              v-model="data.buyForm.visitDate"
              type="date"
              placeholder="选择参观日期"
              style="width: 100%"
              :disabled-date="disabledDate"
              value-format="YYYY-MM-DD"
              @change="onDateChange"
            />
          </div>
          <div class="buy-form-item" v-if="selectedCalendar">
            <label>价格</label>
            <span class="price-value">￥{{ selectedCalendar.price || data.currentTicket?.price }}</span>
          </div>
          <div class="buy-form-item" v-if="selectedCalendar">
            <label>剩余库存</label>
            <span :style="{ color: selectedCalendar.availableCount <= 0 ? 'red' : 'green' }">
              {{ selectedCalendar.availableCount }} 张
            </span>
          </div>
          <div class="buy-form-item">
            <label>购买数量</label>
            <el-input-number v-model="data.buyForm.num" :min="1" :max="maxBuy" style="width: 100%;" />
          </div>
          <div class="buy-form-item">
            <label>合计金额</label>
            <span class="total-price">￥{{ (selectedPrice * data.buyForm.num).toFixed(2) }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="buy-footer">
          <el-button @click="data.buyVisible = false" round>取消</el-button>
          <el-button
            type="danger"
            round
            :loading="data.submitting"
            :disabled="!data.buyForm.visitDate || !selectedCalendar || selectedCalendar.availableCount <= 0"
            @click="submitTicketOrder"
          >
            确认购买
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, computed, onMounted } from "vue";
import router from "@/router";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import { Location } from "@element-plus/icons-vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  scenicId: router.currentRoute.value.query.scenicId,
  scenic: null,
  ticketList: [],
  calendarList: [],
  loading: false,
  buyVisible: false,
  currentTicket: null,
  buyForm: {
    visitDate: null,
    num: 1
  },
  submitting: false
})

const selectedCalendar = computed(() => {
  if (!data.buyForm.visitDate || data.calendarList.length === 0) return null
  return data.calendarList.find(c => c.date === data.buyForm.visitDate && c.status === '上架') || null
})

const selectedPrice = computed(() => {
  if (!selectedCalendar.value) return data.currentTicket?.price || 0
  return selectedCalendar.value.price || data.currentTicket?.price || 0
})

const maxBuy = computed(() => {
  if (!selectedCalendar.value) return data.currentTicket?.dailyLimit || 99
  const calendarLimit = selectedCalendar.value.availableCount
  const ticketLimit = data.currentTicket?.dailyLimit || 99
  return Math.min(calendarLimit, ticketLimit)
})

const disabledDate = (time) => {
  if (!data.calendarList || data.calendarList.length === 0) return true
  const dateStr = time.getFullYear() + '-' + String(time.getMonth()+1).padStart(2,'0') + '-' + String(time.getDate()).padStart(2,'0')
  const cal = data.calendarList.find(c => c.date === dateStr)
  if (!cal || cal.status !== '上架' || cal.availableCount <= 0) return true
  return false
}

const onDateChange = () => {
  data.buyForm.num = 1
}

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

const openBuyDialog = (ticket) => {
  if (!data.user?.id) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  data.currentTicket = ticket
  data.buyForm = { visitDate: null, num: 1 }
  request.get('/ticketCalendar/selectByTicketId/' + ticket.id).then(res => {
    if (res.code === '200') {
      data.calendarList = (res.data || []).filter(c => c.status === '上架')
    } else {
      data.calendarList = []
    }
  })
  data.buyVisible = true
}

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
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('订单创建成功')
      data.buyVisible = false
      router.push(`/h5/pay?orderId=${res.data.id}&total=${res.data.total}&orderNo=${res.data.orderNo}`)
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
.h5-ticket {
  padding: 12px;
  padding-bottom: 24px;
  background: #f8f9fc;
  min-height: 100vh;
}

.loading-state {
  background: white;
  border-radius: 16px;
  padding: 20px;
}

/* 景点信息卡片 */
.scenic-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.scenic-img {
  width: 100%;
  aspect-ratio: 16/9;
  object-fit: cover;
  display: block;
}
.scenic-info {
  padding: 14px;
}
.scenic-name {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 6px;
}
.scenic-address {
  font-size: 13px;
  color: #64748b;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 8px;
}

/* 免费提示 */
.free-tip {
  background: white;
  border-radius: 16px;
  padding: 20px;
}

/* 门票列表 */
.ticket-section {
  margin-top: 4px;
}
.ticket-section .section-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 12px;
  padding-left: 4px;
}
.ticket-card {
  background: white;
  border-radius: 14px;
  padding: 16px;
  margin-bottom: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  cursor: pointer;
}
.ticket-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}
.ticket-name {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}
.ticket-price {
  font-size: 22px;
  font-weight: 700;
  color: #f56c6c;
}
.ticket-desc {
  font-size: 13px;
  color: #64748b;
  margin-bottom: 8px;
}
.ticket-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
}
.ticket-buy-btn {
  text-align: right;
}

.empty-state {
  background: white;
  border-radius: 16px;
  padding: 40px 20px;
}

/* 购买弹窗 */
.buy-content {
  padding: 4px 0;
}
.buy-header {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}
.buy-head-img {
  width: 70px;
  height: 52px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}
.buy-header-info {
  flex: 1;
}
.buy-title {
  font-weight: 600;
  font-size: 15px;
}
.buy-scenic {
  color: #64748b;
  font-size: 12px;
  margin-top: 2px;
}
.buy-price {
  color: #f56c6c;
  font-weight: 600;
  font-size: 14px;
  margin-top: 4px;
}

.buy-form-item {
  margin-bottom: 16px;
}
.buy-form-item label {
  display: block;
  font-size: 14px;
  color: #475569;
  margin-bottom: 6px;
  font-weight: 500;
}
.price-value {
  color: #f56c6c;
  font-size: 18px;
  font-weight: 700;
}
.total-price {
  color: #f56c6c;
  font-size: 22px;
  font-weight: 700;
}

.buy-footer {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}
.buy-footer .el-button {
  flex: 1;
}
</style>