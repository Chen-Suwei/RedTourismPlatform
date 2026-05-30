<template>
  <div class="h5-pay">
    <!-- 步骤条 -->
    <div class="steps-bar">
      <div class="step" :class="{ active: data.step >= 0, done: data.step > 0 }">
        <div class="step-circle">{{ data.step > 0 ? '✓' : '1' }}</div>
        <span class="step-text">确认订单</span>
      </div>
      <div class="step-line" :class="{ active: data.step >= 1 }"></div>
      <div class="step" :class="{ active: data.step >= 1, done: data.step > 1 }">
        <div class="step-circle">{{ data.step > 1 ? '✓' : '2' }}</div>
        <span class="step-text">支付</span>
      </div>
      <div class="step-line" :class="{ active: data.step >= 2 }"></div>
      <div class="step" :class="{ active: data.step >= 2 }">
        <div class="step-circle">{{ data.step > 2 ? '✓' : '3' }}</div>
        <span class="step-text">完成</span>
      </div>
    </div>

    <!-- 步骤1：确认订单 -->
    <div v-if="data.step === 0" class="step-content">
      <div class="card">
        <div class="card-title">确认订单</div>
        <div v-if="data.orderId" class="order-info">
          <div class="order-info-row">
            <span class="label">订单编号</span>
            <span class="value">{{ data.orderNo }}</span>
          </div>
          <div class="order-info-row">
            <span class="label">订单金额</span>
            <span class="value price">￥{{ data.total }}</span>
          </div>
        </div>
        <div v-else class="empty-info">
          <el-empty description="订单信息不完整" />
        </div>
        <button
          class="submit-btn"
          :disabled="!data.orderId"
          @click="goPay"
        >
          去支付 ￥{{ data.total }}
        </button>
      </div>
    </div>

    <!-- 步骤2：选择支付方式 -->
    <div v-if="data.step === 1" class="step-content">
      <div class="card">
        <div class="card-title">选择支付方式</div>

        <div class="balance-info">
          <span>当前余额</span>
          <span class="balance-amount">￥{{ data.userAccount }}</span>
        </div>

        <div class="pay-methods">
          <div
            :class="['pay-method', { active: data.payType === 'alipay' }]"
            @click="data.payType = 'alipay'"
          >
            <div class="pay-icon" style="color: #1677FF;">💳</div>
            <div class="pay-method-info">
              <div class="pay-method-name">支付宝</div>
              <div class="pay-method-desc">推荐使用</div>
            </div>
            <div class="pay-check" v-if="data.payType === 'alipay'">✓</div>
          </div>

          <div
            :class="['pay-method', { active: data.payType === 'wechat' }]"
            @click="data.payType = 'wechat'"
          >
            <div class="pay-icon" style="color: #07C160;">💚</div>
            <div class="pay-method-info">
              <div class="pay-method-name">微信支付</div>
              <div class="pay-method-desc">安全快捷</div>
            </div>
            <div class="pay-check" v-if="data.payType === 'wechat'">✓</div>
          </div>

          <div
            :class="['pay-method', { active: data.payType === 'balance', disabled: !data.balanceEnough }]"
            @click="selectBalance"
          >
            <div class="pay-icon" style="color: #E6A23C;">💰</div>
            <div class="pay-method-info">
              <div class="pay-method-name">余额支付</div>
              <div class="pay-method-desc" v-if="data.balanceEnough">可用余额 ￥{{ data.userAccount }}</div>
              <div class="pay-method-desc error" v-else>余额不足</div>
            </div>
            <div class="pay-check" v-if="data.payType === 'balance'">✓</div>
          </div>
        </div>

        <button
          class="submit-btn danger"
          :disabled="data.payType === 'balance' && !data.balanceEnough"
          @click="mockPay"
        >
          {{ data.payType === 'balance' ? (data.balanceEnough ? '确认支付' : '余额不足') : '确认支付' }} ￥{{ data.total }}
        </button>

        <div class="back-step" @click="data.step = 0">返回上一步</div>
      </div>
    </div>

    <!-- 步骤3：支付成功 -->
    <div v-if="data.step === 2" class="step-content">
      <div class="card success-card">
        <div class="success-icon">🎉</div>
        <div class="success-title">支付成功</div>
        <div class="success-desc">订单已支付完成，感谢您的购买！</div>
        <div class="success-actions">
          <el-button type="primary" round @click="router.push('/h5/orders')">查看订单</el-button>
          <el-button round @click="router.push('/h5/goods')">继续购物</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import router from "@/router";
import request from "@/utils/request";
import { ElMessage } from "element-plus";

const data = reactive({
  orderId: router.currentRoute.value.query.orderId,
  total: router.currentRoute.value.query.total || '0.00',
  orderNo: router.currentRoute.value.query.orderNo || '',
  step: 0,
  payType: 'alipay',
  paying: false,
  userAccount: '0.00',
  balanceEnough: false
})

const checkBalance = () => {
  const account = parseFloat(data.userAccount)
  const total = parseFloat(data.total)
  data.balanceEnough = account >= total
}

const selectBalance = () => {
  if (!data.balanceEnough) {
    ElMessage.warning('余额不足，请先充值或选择其他支付方式')
    return
  }
  data.payType = 'balance'
}

const goPay = () => {
  if (!data.orderId) {
    ElMessage.error('订单信息不完整，无法支付')
    return
  }
  data.step = 1
}

const mockPay = () => {
  if (!data.orderId) {
    ElMessage.error('订单ID无效')
    return
  }
  if (data.payType === 'balance' && !data.balanceEnough) {
    ElMessage.warning('余额不足，请先充值')
    return
  }

  const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')
  if (!currentUser.id) {
    ElMessage.error('用户未登录，请重新登录')
    return
  }

  data.paying = true
  request.put('/orders/pay/' + data.orderId, {
    userId: currentUser.id,
    method: data.payType
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('支付成功')
      data.step = 2
    } else {
      ElMessage.error(res.msg || '支付失败')
    }
  }).catch(() => {
    ElMessage.error('支付请求异常')
  }).finally(() => {
    data.paying = false
  })
}

onMounted(() => {
  const orderId = data.orderId
  if (!orderId) {
    ElMessage.warning('订单参数缺失')
    return
  }
  request.get('/orders/selectById/' + orderId).then(res => {
    if (res.code === '200' && res.data) {
      data.total = res.data.total
      data.orderNo = res.data.orderNo
      checkBalance()
    } else {
      ElMessage.error('订单信息加载失败')
      data.orderId = null
    }
  }).catch(() => {
    ElMessage.error('订单信息加载异常')
  })

  const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')
  if (currentUser.id) {
    request.get('/user/selectById/' + currentUser.id).then(res => {
      if (res.code === '200') {
        data.userAccount = res.data.account || '0.00'
        checkBalance()
      }
    }).catch(() => {
      ElMessage.error('用户信息加载失败')
    })
  }
})
</script>

<style scoped>
.h5-pay {
  padding: 12px;
  padding-bottom: 24px;
  background: #f8f9fc;
  min-height: 100vh;
}

/* 步骤条 */
.steps-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
  padding: 12px 4px;
}
.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}
.step-circle {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #e2e8f0;
  color: #94a3b8;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
  transition: all 0.3s;
}
.step.active .step-circle {
  background: #C62F2F;
  color: white;
}
.step.done .step-circle {
  background: #67c23a;
  color: white;
}
.step-text {
  font-size: 12px;
  color: #94a3b8;
}
.step.active .step-text {
  color: #C62F2F;
  font-weight: 500;
}
.step-line {
  flex: 1;
  max-width: 40px;
  height: 2px;
  background: #e2e8f0;
  margin: 0 2px;
  margin-bottom: 20px;
}
.step-line.active {
  background: #67c23a;
}

/* 卡片通用 */
.card {
  background: white;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 16px;
}

/* 订单信息 */
.order-info-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #f1f5f9;
}
.order-info-row .label {
  color: #64748b;
  font-size: 14px;
}
.order-info-row .value {
  font-weight: 500;
  color: #1e293b;
}
.order-info-row .value.price {
  color: #f56c6c;
  font-size: 22px;
  font-weight: 700;
}

.empty-info {
  padding: 20px 0;
}

/* 提交按钮 */
.submit-btn {
  width: 100%;
  padding: 14px;
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, #C62F2F, #e05454);
  color: white;
  font-size: 17px;
  font-weight: 600;
  cursor: pointer;
  margin-top: 16px;
  transition: opacity 0.2s;
}
.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
.submit-btn.danger {
  background: linear-gradient(135deg, #f56c6c, #e05454);
}

/* 余额信息 */
.balance-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #f0f9ff;
  padding: 12px 16px;
  border-radius: 10px;
  margin-bottom: 16px;
  font-size: 14px;
  color: #475569;
}
.balance-amount {
  color: #409eff;
  font-size: 20px;
  font-weight: 700;
}

/* 支付方式 */
.pay-methods {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 8px;
}
.pay-method {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border: 1.5px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  min-height: 48px;
}
.pay-method.active {
  border-color: #C62F2F;
  background: #fef2f2;
}
.pay-method.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
.pay-icon {
  font-size: 28px;
}
.pay-method-info {
  flex: 1;
}
.pay-method-name {
  font-size: 15px;
  font-weight: 500;
  color: #1e293b;
}
.pay-method-desc {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 2px;
}
.pay-method-desc.error {
  color: #f56c6c;
}
.pay-check {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: #C62F2F;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: bold;
}

.back-step {
  text-align: center;
  margin-top: 12px;
  font-size: 14px;
  color: #409eff;
  cursor: pointer;
}

/* 成功页 */
.success-card {
  text-align: center;
  padding: 40px 20px;
}
.success-icon {
  font-size: 64px;
  margin-bottom: 16px;
}
.success-title {
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 8px;
}
.success-desc {
  font-size: 14px;
  color: #64748b;
  margin-bottom: 24px;
}
.success-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.success-actions .el-button {
  width: 100%;
}
</style>
