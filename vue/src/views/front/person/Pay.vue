<template>
  <div class="front-container" style="max-width: 600px; margin: 20px auto;">
    <div class="card" style="padding: 30px; text-align: center;">
      <el-steps :active="data.step" finish-status="success" align-center style="margin-bottom: 40px;">
        <el-step title="确认订单" />
        <el-step title="模拟支付" />
        <el-step title="支付完成" />
      </el-steps>

      <!-- 步骤1：确认订单 -->
      <div v-if="data.step === 0">
        <div style="font-size: 24px; font-weight: bold; margin-bottom: 20px;">确认订单</div>
        <div v-if="data.orderId" style="background: #f9f9fc; padding: 20px; border-radius: 8px; margin-bottom: 20px; text-align: left;">
          <div style="margin-bottom: 10px;">
            <span style="color: #666;">订单编号：</span>
            <span style="font-weight: bold;">{{ data.orderNo }}</span>
          </div>
          <div style="margin-bottom: 10px;">
            <span style="color: #666;">订单金额：</span>
            <span style="color: red; font-size: 24px; font-weight: bold;">￥{{ data.total }}</span>
          </div>
        </div>
        <div v-else style="color: #999; padding: 20px;">
          <el-empty description="订单信息不完整" />
        </div>
        <el-button type="primary" size="large" @click="goPay" style="width: 200px;" :disabled="!data.orderId">
          去支付 ￥{{ data.total }}
        </el-button>
      </div>

      <!-- 步骤2：选择支付方式 -->
      <div v-if="data.step === 1">
        <div style="font-size: 24px; font-weight: bold; margin-bottom: 20px;">选择支付方式</div>
        <!-- 当前余额显示 -->
        <div style="background: #f0f9ff; padding: 10px 20px; border-radius: 8px; margin-bottom: 20px; text-align: left; display: flex; justify-content: space-between; align-items: center;">
          <span>当前余额：</span>
          <span style="color: #409eff; font-size: 22px; font-weight: bold;">￥{{ data.userAccount }}</span>
        </div>

        <div style="display: flex; justify-content: center; gap: 30px; margin-bottom: 30px; flex-wrap: wrap;">
          <div :class="{'pay-method-card': true, 'active': data.payType === 'alipay'}" @click="data.payType = 'alipay'">
            <el-icon style="font-size: 48px; color: #1677FF;"><Wallet /></el-icon>
            <div>支付宝</div>
          </div>
          <div :class="{'pay-method-card': true, 'active': data.payType === 'wechat'}" @click="data.payType = 'wechat'">
            <el-icon style="font-size: 48px; color: #07C160;"><Wallet /></el-icon>
            <div>微信支付</div>
          </div>
          <div :class="{'pay-method-card': true, 'active': data.payType === 'balance', 'disabled': !data.balanceEnough}" @click="selectBalance">
            <el-icon style="font-size: 48px; color: #E6A23C;"><Coin /></el-icon>
            <div>余额支付</div>
            <div v-if="!data.balanceEnough" style="font-size: 12px; color: #f56c6c; margin-top: 5px;">余额不足</div>
          </div>
        </div>

        <el-button
            type="danger"
            size="large"
            :loading="data.paying"
            :disabled="data.payType === 'balance' && !data.balanceEnough"
            @click="mockPay"
            style="width: 200px;">
          {{ data.payType === 'balance' ? (data.balanceEnough ? '确认支付' : '余额不足') : '确认支付' }} ￥{{ data.total }}
        </el-button>
        <div style="margin-top: 10px;">
          <el-button text @click="data.step = 0">返回上一步</el-button>
        </div>
      </div>

      <!-- 步骤3：支付成功 -->
      <div v-if="data.step === 2">
        <el-result icon="success" title="支付成功" sub-title="订单已支付完成，感谢您的购买！">
          <template #extra>
            <el-button type="primary" @click="router.push('/front/orders')">查看订单</el-button>
            <el-button @click="router.push('/front/goods')">继续购物</el-button>
          </template>
        </el-result>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import router from "@/router";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import { Wallet, Coin } from "@element-plus/icons-vue";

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
  // 校验订单ID
  if (!data.orderId) {
    ElMessage.error('订单ID无效')
    return
  }
  // 余额支付时再次检查余额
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

const loadUserAccount = () => {
  const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')
  if (currentUser.id) {
    request.get('/user/selectById/' + currentUser.id).then(res => {
      if (res.code === '200') {
        data.userAccount = res.data.account || '0.00'
        checkBalance()
      }
    })
  }
}

onMounted(() => {
  const orderId = data.orderId
  if (!data.orderId) {
    ElMessage.warning('订单参数缺失')
    return
  }
  // 从后端查询订单真实信息（防止篡改）
  request.get('/orders/selectById/' + orderId).then(res => {
    if (res.code === '200' && res.data) {
      data.total = res.data.total
      data.orderNo = res.data.orderNo
      checkBalance()
    } else {
      ElMessage.error('订单信息加载失败')
      data.orderId = null // 标记无效
    }
  }).catch(() => {
    ElMessage.error('订单信息加载异常')
  })

  // 加载用户余额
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
.pay-method-card {
  width: 140px;
  padding: 20px;
  border: 2px solid #e4e7ed;
  border-radius: 12px;
  cursor: pointer;
  text-align: center;
  transition: all 0.3s;
}
.pay-method-card:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}
.pay-method-card.active {
  border-color: #409eff;
  background: #ecf5ff;
}
.pay-method-card.disabled {
  border-color: #e4e7ed;
  background: #f5f5f5;
  cursor: not-allowed;
  opacity: 0.6;
}
</style>