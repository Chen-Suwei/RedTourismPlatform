<template>
  <div class="h5-orders">
    <div class="page-header">我的订单</div>

    <!-- 加载中 -->
    <div v-if="data.loading" class="loading-state">
      <el-skeleton :rows="5" animated />
    </div>

    <!-- 空状态 -->
    <div v-else-if="data.orderList.length === 0" class="empty-state">
      <el-empty description="暂无订单" />
      <el-button type="primary" round @click="router.push('/h5/goods')" class="empty-btn">去购物</el-button>
    </div>

    <!-- 订单列表 -->
    <div v-else class="order-list">
      <div
        v-for="item in data.orderList"
        :key="item.id"
        class="order-card"
        @click="toggleDetail(item)"
      >
        <!-- 订单头部 -->
        <div class="order-header">
          <div class="order-no">订单号：{{ item.orderNo }}</div>
          <el-tag :type="statusTag(item.status)" size="small" effect="light">{{ item.status }}</el-tag>
        </div>

        <!-- 订单金额 -->
        <div class="order-amount">
          <span class="amount-label">合计：</span>
          <span class="amount-value">￥{{ item.total }}</span>
          <span class="expand-icon">{{ item.expanded ? '▲' : '▼' }}</span>
        </div>

        <!-- 展开详情 -->
        <div v-if="item.expanded" class="order-detail">
          <!-- 商品订单明细 -->
          <div v-if="item.goodsDetails && item.goodsDetails.length > 0">
            <div class="detail-title">商品明细</div>
            <div v-for="d in item.goodsDetails" :key="d.id" class="detail-item">
              <img :src="d.goodsImg" class="detail-img" />
              <div class="detail-info">
                <div class="detail-name">{{ d.goodsName }}</div>
                <div class="detail-meta">数量：{{ d.num }} | 单价：￥{{ d.price || '-' }}</div>
              </div>
              <div class="detail-price">￥{{ d.subtotal || (d.price * d.num) }}</div>
            </div>
          </div>

          <!-- 门票订单明细 -->
          <div v-if="item.ticketDetails && item.ticketDetails.length > 0">
            <div class="detail-title">门票明细</div>
            <div v-for="d in item.ticketDetails" :key="d.id" class="detail-item">
              <img :src="d.scenicCover" class="detail-img" />
              <div class="detail-info">
                <div class="detail-name">{{ d.scenicName }} - {{ d.ticketType }}</div>
                <div class="detail-meta">参观日期：{{ d.visitDate }} | 数量：{{ d.num }}</div>
              </div>
            </div>
          </div>

          <!-- 无明细 -->
          <div v-if="(!item.goodsDetails || item.goodsDetails.length === 0) && (!item.ticketDetails || item.ticketDetails.length === 0)" class="no-detail">
            暂无明细
          </div>

          <!-- 操作按钮 -->
          <div v-if="item.status === '待支付'" class="order-actions">
            <el-button type="danger" size="small" round @click.stop="goPay(item)">去支付</el-button>
            <el-button size="small" round @click.stop="cancelOrder(item)">取消订单</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 取消确认弹窗 -->
    <el-dialog v-model="data.cancelVisible" title="取消订单" width="85%">
      <div style="text-align: center; padding: 10px 0;">
        确定要取消订单 <b>{{ data.currentOrder?.orderNo }}</b> 吗？
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="data.cancelVisible = false" round>取 消</el-button>
          <el-button type="danger" @click="confirmCancel" round>确定取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import router from "@/router";
import request from "@/utils/request";
import { ElMessage } from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  orderList: [],
  loading: true,
  cancelVisible: false,
  currentOrder: null
})

const loadOrders = () => {
  const userId = data.user?.id
  if (!userId) {
    ElMessage.warning('用户未登录')
    router.push('/login')
    return
  }
  data.loading = true
  request.get('/orders/selectByUserId/' + userId).then(res => {
    if (res.code === '200') {
      const list = res.data || []
      data.orderList = list.map(item => ({
        ...item,
        expanded: false,
        goodsDetails: null,
        ticketDetails: null
      }))
    } else {
      ElMessage.error(res.msg || '订单加载失败')
    }
  }).catch(() => {
    ElMessage.error('订单加载异常')
  }).finally(() => {
    data.loading = false
  })
}

const toggleDetail = (order) => {
  order.expanded = !order.expanded
  if (order.expanded && (!order.goodsDetails || !order.ticketDetails)) {
    loadOrderDetail(order)
  }
}

const loadOrderDetail = (order) => {
  const orderId = order.id
  if (!orderId) return
  request.get('/orders/detail/' + orderId).then(res => {
    if (res.code === '200') {
      order.goodsDetails = (res.data && res.data.goodsDetails) || []
      order.ticketDetails = (res.data && res.data.ticketDetails) || []
    } else {
      ElMessage.error(res.msg || '订单详情加载失败')
    }
  }).catch(() => {
    ElMessage.error('订单详情加载异常')
  })
}

const goPay = (order) => {
  if (!order || !order.id) {
    ElMessage.error('订单数据异常')
    return
  }
  router.push(`/h5/pay?orderId=${order.id}&total=${order.total}&orderNo=${order.orderNo}`)
}

const cancelOrder = (order) => {
  data.currentOrder = order
  data.cancelVisible = true
}

const confirmCancel = () => {
  const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')
  if (!currentUser.id || !data.currentOrder) {
    ElMessage.error('用户信息异常')
    return
  }
  request.put('/orders/cancel/' + data.currentOrder.id, { userId: currentUser.id }).then(res => {
    if (res.code === '200') {
      ElMessage.success('订单已取消')
      data.cancelVisible = false
      loadOrders()
    } else {
      ElMessage.error(res.msg || '取消失败')
    }
  }).catch(() => {
    ElMessage.error('取消失败')
  })
}

const statusColor = (status) => {
  switch (status) {
    case '待支付': return '#E6A23C'
    case '已支付': return '#67C23A'
    case '已取消': return '#909399'
    case '已退款': return '#F56C6C'
    default: return '#909399'
  }
}

const statusTag = (status) => {
  switch (status) {
    case '待支付': return 'warning'
    case '已支付': return 'success'
    case '已取消': return 'info'
    case '已退款': return 'danger'
    default: return 'info'
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.h5-orders {
  padding: 12px;
  padding-bottom: 24px;
  background: #f8f9fc;
  min-height: 100vh;
}

.page-header {
  font-size: 20px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 12px;
  padding: 0 4px;
}

.loading-state {
  background: white;
  border-radius: 16px;
  padding: 20px;
}

.empty-state {
  background: white;
  border-radius: 16px;
  padding: 40px 20px;
  text-align: center;
}
.empty-btn {
  margin-top: 16px;
}

/* 订单卡片 */
.order-card {
  background: white;
  border-radius: 14px;
  padding: 16px;
  margin-bottom: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  cursor: pointer;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.order-no {
  font-size: 13px;
  color: #64748b;
}

.order-amount {
  display: flex;
  align-items: center;
  gap: 4px;
}
.amount-label {
  font-size: 14px;
  color: #64748b;
}
.amount-value {
  font-size: 18px;
  font-weight: 700;
  color: #f56c6c;
  flex: 1;
}
.expand-icon {
  font-size: 12px;
  color: #94a3b8;
}

/* 订单详情 */
.order-detail {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f1f5f9;
}
.detail-title {
  font-size: 14px;
  font-weight: 600;
  color: #475569;
  margin-bottom: 8px;
}
.detail-item {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-bottom: 8px;
  padding: 8px;
  background: #f8fafc;
  border-radius: 8px;
}
.detail-img {
  width: 48px;
  height: 48px;
  border-radius: 6px;
  object-fit: cover;
  flex-shrink: 0;
}
.detail-info {
  flex: 1;
  min-width: 0;
}
.detail-name {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.detail-meta {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 2px;
}
.detail-price {
  font-size: 15px;
  font-weight: 600;
  color: #f56c6c;
  flex-shrink: 0;
}

.no-detail {
  color: #94a3b8;
  font-size: 13px;
  padding: 10px 0;
  text-align: center;
}

.order-actions {
  display: flex;
  gap: 10px;
  margin-top: 12px;
  justify-content: flex-end;
}

.dialog-footer {
  display: flex;
  gap: 12px;
}
.dialog-footer .el-button {
  flex: 1;
}
</style>
