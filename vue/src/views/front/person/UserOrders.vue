<template>
  <div class="front-container">
    <div class="card" style="padding: 20px">
      <div style="font-size: 20px; font-weight: bold; margin-bottom: 20px; border-bottom: 2px solid #C62F2F; padding-bottom: 10px;">
        我的订单
      </div>

      <!-- 筛选区域 -->
      <div style="margin-bottom: 20px; padding: 15px; background: #f9f9fc; border-radius: 8px; display: flex; flex-wrap: wrap; gap: 10px; align-items: center;">
        <el-select v-model="data.filterStatus" placeholder="订单状态" clearable style="width: 130px;" @change="loadOrders">
          <el-option label="全部" value="" />
          <el-option label="待支付" value="待支付" />
          <el-option label="已支付" value="已支付" />
          <el-option label="已完成" value="已完成" />
          <el-option label="已取消" value="已取消" />
        </el-select>
        <el-date-picker
          v-model="data.filterDateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 260px;"
          @change="loadOrders"
        />
        <el-button type="primary" @click="loadOrders">查询</el-button>
        <el-button @click="resetFilter">重置</el-button>
      </div>

      <div v-if="data.loading" style="text-align: center; padding: 50px;">
        <el-skeleton :rows="5" animated />
      </div>

      <div v-else-if="data.orderList.length === 0" style="padding: 50px; text-align: center; color: #666;">
        <el-empty description="暂无订单" />
        <el-button type="primary" @click="router.push('/front/goods')" style="margin-top: 20px;">去购物</el-button>
      </div>

      <div v-else>
        <el-timeline>
          <el-timeline-item
              v-for="item in data.orderList" :key="item.id"
              :timestamp="item.time"
              :color="statusColor(item.status)">
            <el-card shadow="hover" style="margin-bottom: 10px; cursor: pointer;" @click="toggleDetail(item)">
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <div>
                  <span style="font-weight: bold;">订单号：{{ item.orderNo }}</span>
                  <el-tag :type="statusTag(item.status)" style="margin-left: 10px;">{{ item.status }}</el-tag>
                  <el-tag v-if="item.deliveryStatus && item.goodsDetails && item.goodsDetails.length > 0"
                          :type="deliveryTag(item.deliveryStatus)" size="small" style="margin-left: 5px;">
                    {{ item.deliveryStatus }}
                  </el-tag>
                </div>
                <div>
                  <span style="color: red; font-size: 20px; font-weight: bold;">￥{{ item.total }}</span>
                  <el-icon style="margin-left: 5px;"><ArrowDown v-if="!item.expanded" /><ArrowUp v-else /></el-icon>
                </div>
              </div>

              <!-- 展开详情 -->
              <div v-if="item.expanded" style="margin-top: 15px; border-top: 1px solid #eee; padding-top: 15px;">
                <!-- 配送信息 -->
                <div v-if="item.deliveryName" style="margin-bottom: 12px; padding: 10px; background: #f9f9fc; border-radius: 6px;">
                  <div style="font-weight: bold; margin-bottom: 5px; color: #606266;">
                    <el-icon><Location /></el-icon> 配送信息
                  </div>
                  <div style="font-size: 14px; color: #606266;">
                    收货人：{{ item.deliveryName }} {{ item.deliveryPhone }}
                  </div>
                  <div style="font-size: 14px; color: #606266;">
                    地址：{{ item.deliveryAddress }}
                  </div>
                  <div v-if="item.deliveryTime" style="font-size: 13px; color: #999; margin-top: 3px;">
                    发货时间：{{ item.deliveryTime }}
                  </div>
                  <div v-if="item.signTime" style="font-size: 13px; color: #999;">
                    签收时间：{{ item.signTime }}
                  </div>
                </div>

                <!-- 商品订单明细 -->
                <div v-if="item.goodsDetails && item.goodsDetails.length > 0">
                  <div style="font-weight: bold; margin-bottom: 10px;">商品明细：</div>
                  <div v-for="d in item.goodsDetails" :key="d.id" style="display: flex; align-items: center; gap: 15px; margin-bottom: 8px;">
                    <el-image :src="d.goodsImg" alt="" style="width: 40px; height: 40px; border-radius: 4px; object-fit: cover;" :preview-src-list="[d.goodsImg]">
                      <template #error>
                        <div style="width: 40px; height: 40px; background: #f0f0f0; border-radius: 4px; display: flex; align-items: center; justify-content: center; font-size: 10px; color: #999;">无图</div>
                      </template>
                    </el-image>
                    <div style="flex: 1;">
                      <div>{{ d.goodsName }}</div>
                      <div style="font-size: 13px; color: #666;">数量：{{ d.num }} | 单价：￥{{ d.price || '-' }}</div>
                    </div>
                    <div style="color: red;">￥{{ d.subtotal || (d.price * d.num) }}</div>
                    <!-- 评价按钮 - 已完成订单显示"去评价"或"已评价" -->
                    <el-button v-if="item.status === '已完成' && d.goodsId"
                               :type="data.reviewedMap[item.id + '-' + d.goodsId] ? 'info' : 'primary'"
                               size="small"
                               @click.stop="showGoodsReview(item, d)">
                      {{ (data.reviewedMap[item.id + '-' + d.goodsId]) ? '已评价' : '去评价' }}
                    </el-button>
                  </div>
                </div>
                <!-- 门票订单明细 -->
                <div v-if="item.ticketDetails && item.ticketDetails.length > 0">
                  <div style="font-weight: bold; margin-bottom: 10px;">门票明细：</div>
                  <div v-for="d in item.ticketDetails" :key="d.id" style="display: flex; align-items: center; gap: 15px; margin-bottom: 8px;">
                    <el-image :src="d.scenicCover" alt="" style="width: 40px; height: 40px; border-radius: 4px; object-fit: cover;" :preview-src-list="[d.scenicCover]">
                      <template #error>
                        <div style="width: 40px; height: 40px; background: #f0f0f0; border-radius: 4px; display: flex; align-items: center; justify-content: center; font-size: 10px; color: #999;">无图</div>
                      </template>
                    </el-image>
                    <div style="flex: 1;">
                      <div>{{ d.scenicName }} - {{ d.ticketType }}</div>
                      <div style="font-size: 13px; color: #666;">参观日期：{{ d.visitDate }} | 数量：{{ d.num }}</div>
                    </div>
                    <!-- 景点评价按钮 -->
                    <el-button v-if="item.status === '已完成' && d.scenicId"
                               type="success" size="small"
                               @click.stop="showScenicReview(item, d)">
                      去评价
                    </el-button>
                  </div>
                </div>
                <!-- 无明细提示 -->
                <div v-if="(!item.goodsDetails || item.goodsDetails.length === 0) && (!item.ticketDetails || item.ticketDetails.length === 0)"
                     style="color: #999; padding: 10px 0;">
                  暂无明细
                </div>
              </div>

              <!-- 操作按钮 -->
              <div style="margin-top: 10px; display: flex; gap: 10px; flex-wrap: wrap;">
                <el-button v-if="item.status === '待支付'" type="danger" size="small" @click.stop="goPay(item)">去支付</el-button>
                <el-button v-if="item.status === '待支付'" type="warning" size="small" @click.stop="cancelOrder(item)">取消订单</el-button>
                <el-button v-if="item.status === '已支付' && item.deliveryStatus === '已发货'" type="success" size="small" @click.stop="signOrder(item)">确认收货</el-button>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </div>

    <!-- 取消确认弹窗 -->
    <el-dialog title="取消订单" v-model="data.cancelVisible" width="30%">
      <div>确定要取消订单 <b>{{ data.currentOrder?.orderNo }}</b> 吗？</div>
      <template #footer>
        <el-button @click="data.cancelVisible = false">取 消</el-button>
        <el-button type="danger" @click="confirmCancel">确定取消</el-button>
      </template>
    </el-dialog>

    <!-- 商品评价弹窗 -->
    <el-dialog title="评价商品" v-model="data.reviewVisible" width="500px">
      <div v-if="data.reviewTarget" style="margin-bottom: 15px; display: flex; align-items: center; gap: 10px;">
        <el-image :src="data.reviewTarget.goodsImg" alt="" style="width: 50px; height: 50px; border-radius: 4px; object-fit: cover;">
          <template #error><div style="width:50px;height:50px;background:#f0f0f0;border-radius:4px;"></div></template>
        </el-image>
        <div>
          <div style="font-weight: bold;">{{ data.reviewTarget.goodsName }}</div>
          <div style="font-size: 13px; color: #666;">订单号：{{ data.reviewOrder?.orderNo }}</div>
        </div>
      </div>
      <el-form label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="data.reviewForm.score" :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="data.reviewForm.content" type="textarea" :rows="4" placeholder="说说您对商品的感受..." maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.reviewVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitGoodsReview" :loading="data.submitting">提交评价</el-button>
      </template>
    </el-dialog>

    <!-- 景点评价弹窗 -->
    <el-dialog title="评价景点" v-model="data.scenicReviewVisible" width="500px">
      <div v-if="data.scenicReviewTarget" style="margin-bottom: 15px; display: flex; align-items: center; gap: 10px;">
        <el-image :src="data.scenicReviewTarget.scenicCover" alt="" style="width: 50px; height: 50px; border-radius: 4px; object-fit: cover;">
          <template #error><div style="width:50px;height:50px;background:#f0f0f0;border-radius:4px;"></div></template>
        </el-image>
        <div>
          <div style="font-weight: bold;">{{ data.scenicReviewTarget.scenicName }}</div>
          <div style="font-size: 13px; color: #666;">{{ data.scenicReviewTarget.ticketType }} | 参观日期：{{ data.scenicReviewTarget.visitDate }}</div>
        </div>
      </div>
      <el-form label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="data.scenicReviewForm.score" :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="data.scenicReviewForm.content" type="textarea" :rows="4" placeholder="分享您的游玩体验..." maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.scenicReviewVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitScenicReview" :loading="data.submitting">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import router from "@/router";
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";
import { ArrowDown, ArrowUp, Location } from "@element-plus/icons-vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  orderList: [],
  loading: true,
  cancelVisible: false,
  currentOrder: null,
  // 筛选条件
  filterStatus: '',
  filterDateRange: null,
  // 商品评价
  reviewVisible: false,
  reviewOrder: null,
  reviewTarget: null,
  reviewForm: { score: 5, content: '' },
  // 景点评价
  scenicReviewVisible: false,
  scenicReviewTarget: null,
  scenicReviewForm: { score: 5, content: '' },
  submitting: false,
  // 已评价状态缓存
  reviewedMap: {}
})

// 加载订单列表（支持筛选）
const loadOrders = () => {
  const userId = data.user?.id
  if (!userId) {
    ElMessage.warning('用户未登录')
    router.push('/login')
    return
  }

  data.loading = true
  const params = {}
  if (data.filterStatus) params.status = data.filterStatus
  if (data.filterDateRange && data.filterDateRange.length === 2) {
    params.startTime = data.filterDateRange[0]
    params.endTime = data.filterDateRange[1]
  }

  request.get('/orders/selectByUserId/' + userId, { params }).then(res => {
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

// 重置筛选
const resetFilter = () => {
  data.filterStatus = ''
  data.filterDateRange = null
  loadOrders()
}

// 展开/收起订单详情
const toggleDetail = (order) => {
  order.expanded = !order.expanded
  if (order.expanded && (!order.goodsDetails || order.goodsDetails === null || !order.ticketDetails || order.ticketDetails === null)) {
    loadOrderDetail(order)
  }
}

// 加载单个订单的详情
const loadOrderDetail = (order) => {
  const orderId = order.id
  if (!orderId) {
    console.error('订单ID为空')
    return
  }
  request.get('/orders/detail/' + orderId).then(res => {
    if (res.code === '200') {
      order.goodsDetails = (res.data && res.data.goodsDetails) || []
      order.ticketDetails = (res.data && res.data.ticketDetails) || []
      // 检查已评价状态
      if (order.goodsDetails && order.goodsDetails.length > 0) {
        order.goodsDetails.forEach(d => {
          if (d.goodsId) checkReviewed(order.id, d.goodsId)
        })
      }
    } else {
      ElMessage.error(res.msg || '订单详情加载失败')
    }
  }).catch(err => {
    console.error('请求订单详情异常:', err)
    ElMessage.error('订单详情加载异常')
  })
}

// 检查某个商品是否已评价
const checkReviewed = (orderId, goodsId) => {
  request.get('/goodsComment/selectByUserAndGoods', {
    params: { userId: data.user.id, goodsId, orderId }
  }).then(res => {
    if (res.code === '200' && res.data && res.data.length > 0) {
      data.reviewedMap[orderId + '-' + goodsId] = true
    }
  })
}

// 去支付
const goPay = (order) => {
  if (!order || !order.id) { ElMessage.error('订单数据异常'); return }
  router.push(`/front/pay?orderId=${order.id}&total=${order.total}&orderNo=${order.orderNo}`)
}

// 取消订单
const cancelOrder = (order) => {
  data.currentOrder = order
  data.cancelVisible = true
}

const confirmCancel = () => {
  const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')
  if (!currentUser.id || !data.currentOrder) { ElMessage.error('用户信息异常'); return }
  request.put('/orders/cancel/' + data.currentOrder.id, { userId: currentUser.id }).then(res => {
    if (res.code === '200') {
      ElMessage.success('订单已取消')
      data.cancelVisible = false
      loadOrders()
    } else { ElMessage.error(res.msg || '取消失败') }
  }).catch(() => { ElMessage.error('取消失败') })
}

// 确认收货
const signOrder = (order) => {
  ElMessageBox.confirm('确定已收到商品并确认收货吗？', '确认收货', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'info'
  }).then(() => {
    request.put('/orders/sign/' + order.id, { userId: data.user.id }).then(res => {
      if (res.code === '200') { ElMessage.success('已确认收货'); loadOrders() }
      else { ElMessage.error(res.msg || '操作失败') }
    })
  }).catch(() => {})
}

// 显示商品评价弹窗
const showGoodsReview = (order, detail) => {
  if (data.reviewedMap[order.id + '-' + detail.goodsId]) {
    ElMessage.info('您已评价过该商品')
    return
  }
  data.reviewOrder = order
  data.reviewTarget = detail
  data.reviewForm = { score: 5, content: '' }
  data.reviewVisible = true
}

// 提交商品评价
const submitGoodsReview = () => {
  if (!data.reviewForm.content.trim()) { ElMessage.warning('请输入评价内容'); return }
  data.submitting = true
  request.post('/goodsComment/add', {
    goodsId: data.reviewTarget.goodsId,
    orderId: data.reviewOrder.id,
    userId: data.user.id,
    score: data.reviewForm.score,
    content: data.reviewForm.content
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('评价成功')
      data.reviewVisible = false
      data.reviewedMap[data.reviewOrder.id + '-' + data.reviewTarget.goodsId] = true
    } else { ElMessage.error(res.msg || '评价失败') }
  }).catch(() => { ElMessage.error('评价异常') }).finally(() => { data.submitting = false })
}

// 显示景点评价弹窗
const showScenicReview = (order, detail) => {
  data.scenicReviewTarget = detail
  data.scenicReviewForm = { score: 5, content: '' }
  data.scenicReviewVisible = true
}

// 提交景点评价
const submitScenicReview = () => {
  if (!data.scenicReviewForm.content.trim()) { ElMessage.warning('请输入评价内容'); return }
  data.submitting = true
  request.post('/scenicComment/add', {
    scenicId: data.scenicReviewTarget.scenicId,
    userId: data.user.id,
    score: data.scenicReviewForm.score,
    content: data.scenicReviewForm.content
  }).then(res => {
    if (res.code === '200') { ElMessage.success('评价成功'); data.scenicReviewVisible = false }
    else { ElMessage.error(res.msg || '评价失败') }
  }).catch(() => { ElMessage.error('评价异常') }).finally(() => { data.submitting = false })
}

const statusColor = (status) => {
  switch (status) {
    case '待支付': return '#E6A23C'
    case '已支付': return '#67C23A'
    case '已完成': return '#409EFF'
    case '已取消': return '#909399'
    case '已退款': return '#F56C6C'
    default: return '#909399'
  }
}

const statusTag = (status) => {
  switch (status) {
    case '待支付': return 'warning'
    case '已支付': return 'success'
    case '已完成': return 'primary'
    case '已取消': return 'info'
    case '已退款': return 'danger'
    default: return 'info'
  }
}

const deliveryTag = (status) => {
  switch (status) {
    case '待发货': return 'warning'
    case '已发货': return 'primary'
    case '已签收': return 'success'
    default: return 'info'
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
</style>