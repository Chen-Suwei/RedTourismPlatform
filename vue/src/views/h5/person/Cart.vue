<template>
  <div class="h5-cart">
    <div class="page-header">购物车</div>

    <!-- 空状态 -->
    <div v-if="data.tableData.length === 0" class="empty-state">
      <el-empty description="购物车是空的" />
    </div>

    <!-- 购物车列表 -->
    <div v-else class="cart-list">
      <div
        v-for="item in data.tableData"
        :key="item.id"
        :class="['cart-item', { selected: item._selected !== false }]"
      >
        <!-- 选择框 -->
        <div class="check-col" @click="toggleSelect(item)">
          <div :class="['check-circle', { checked: item._selected !== false }]">
            <span v-if="item._selected !== false">✓</span>
          </div>
        </div>

        <!-- 商品信息 -->
        <img :src="item.goodsImg" class="cart-img" />
        <div class="cart-info">
          <div class="cart-name line1">{{ item.goodsName }}</div>
          <div class="cart-price">￥{{ item.goodsPrice }}</div>
          <div class="cart-controls">
            <el-input-number
              @change="calTotal"
              v-model="item.num"
              :min="1"
              size="small"
              controls-position="right"
            />
            <el-button type="danger" link size="small" @click="handleDelete(item.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部结算栏 -->
    <div v-if="data.tableData.length > 0" class="cart-footer">
      <div class="footer-left" @click="toggleAll">
        <div :class="['check-circle', { checked: data.allSelected }]">
          <span v-if="data.allSelected">✓</span>
        </div>
        <span>全选</span>
      </div>
      <div class="footer-center">
        <span class="total-label">合计：</span>
        <span class="total-value">￥{{ data.total }}</span>
      </div>
      <el-button type="danger" round size="default" @click="addOrder" class="checkout-btn">
        结算
      </el-button>
    </div>

    <!-- 下单弹窗 -->
    <el-dialog v-model="data.formVisible" title="确认下单" width="85%" :close-on-click-modal="false" destroy-on-close>
      <div style="text-align: center; padding: 10px 0;">
        <div style="font-size: 16px; font-weight: 600; margin-bottom: 8px;">确认要下单吗？</div>
        <div style="font-size: 14px; color: #64748b;">共 {{ data.selectedRows.length }} 件商品</div>
        <div style="font-size: 22px; color: #f56c6c; font-weight: 700; margin-top: 8px;">￥{{ data.total }}</div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="data.formVisible = false" round>取消</el-button>
          <el-button type="danger" @click="save" round>确认下单</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, computed} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";
import { Delete } from "@element-plus/icons-vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  total: 0,
  formVisible: false,
  tableData: [],
  allSelected: true
})

// 计算选中的行
const getSelectedRows = () => {
  return data.tableData.filter(item => item._selected !== false)
}

const calTotal = () => {
  const rows = getSelectedRows()
  data.total = 0
  rows.forEach(item => {
    data.total += item.goodsPrice * item.num
  })
  if (data.total > 0) {
    data.total = Math.round(data.total * 100) / 100
  }
}

// 切换单项选择
const toggleSelect = (item) => {
  if (item._selected === false) {
    item._selected = true
  } else {
    item._selected = false
  }
  updateAllSelected()
  calTotal()
}

// 全选/取消全选
const toggleAll = () => {
  data.allSelected = !data.allSelected
  data.tableData.forEach(item => {
    item._selected = data.allSelected ? (true) : false
  })
  calTotal()
}

const updateAllSelected = () => {
  data.allSelected = data.tableData.every(item => item._selected !== false)
}

// 加载购物车
const load = () => {
  request.get('/cart/selectAll', {
    params: { userId: data.user.id }
  }).then(res => {
    data.tableData = (res.data || []).map(item => ({
      ...item,
      _selected: true
    }))
    calTotal()
  })
}
load()

// 下单
const addOrder = () => {
  data.selectedRows = getSelectedRows()
  if (data.selectedRows.length === 0) {
    ElMessage.warning('请至少选择一件商品')
    return
  }
  data.formVisible = true
}

// 确认下单
const save = () => {
  const rows = getSelectedRows()
  if (rows.length === 0) {
    ElMessage.warning('请选择商品')
    return
  }
  // 构建订单商品列表
  const goodsList = rows.map(item => ({
    goodsId: item.goodsId,
    goodsName: item.goodsName,
    goodsImg: item.goodsImg,
    goodsPrice: item.goodsPrice,
    num: item.num
  }))
  request.post('/orders/createOrder', {
    userId: data.user.id,
    goodsList
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('下单成功')
      data.formVisible = false
      // 删除已下单的购物车项
      const deletePromises = rows.map(item =>
        request.delete('/cart/delete/' + item.id)
      )
      Promise.all(deletePromises).then(() => load())
    } else {
      ElMessage.error(res.msg || '下单失败')
    }
  }).catch(() => {
    ElMessage.error('下单异常')
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除吗?', '删除确认', { type: 'warning' }).then(() => {
    request.delete('/cart/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('已删除')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}
</script>

<style scoped>
.h5-cart {
  background: #f8f9fc;
  min-height: 100vh;
  padding-bottom: 80px;
}
.page-header {
  font-size: 20px;
  font-weight: 600;
  color: #1e293b;
  padding: 12px 16px 8px;
}

.empty-state {
  background: white;
  border-radius: 16px;
  margin: 12px;
  padding: 40px 20px;
}

/* 购物车列表 */
.cart-list {
  padding: 0 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.cart-item {
  background: white;
  border-radius: 14px;
  padding: 12px;
  display: flex;
  gap: 10px;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  transition: all 0.2s;
}
.cart-item.selected {
  border: 1px solid #C62F2F;
}

/* 选择框 */
.check-col {
  flex-shrink: 0;
  cursor: pointer;
}
.check-circle {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  border: 2px solid #d1d5db;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: white;
  transition: all 0.2s;
}
.check-circle.checked {
  background: #C62F2F;
  border-color: #C62F2F;
}

.cart-img {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}
.cart-info {
  flex: 1;
  min-width: 0;
}
.cart-name {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
  margin-bottom: 2px;
}
.cart-price {
  font-size: 16px;
  font-weight: 700;
  color: #f56c6c;
  margin-bottom: 6px;
}
.cart-controls {
  display: flex;
  align-items: center;
  gap: 8px;
}
.cart-controls .el-input-number {
  width: 100px;
}

/* 底部结算栏 */
.cart-footer {
  position: fixed;
  bottom: 60px;
  left: 0;
  right: 0;
  max-width: 480px;
  margin: 0 auto;
  background: white;
  padding: 10px 16px;
  padding-bottom: calc(10px + env(safe-area-inset-bottom, 0px));
  display: flex;
  align-items: center;
  gap: 10px;
  box-shadow: 0 -2px 12px rgba(0,0,0,0.08);
  border-radius: 14px 14px 0 0;
  box-sizing: border-box;
  z-index: 50;
}
.footer-left {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #475569;
  cursor: pointer;
  flex-shrink: 0;
}
.footer-center {
  flex: 1;
  text-align: right;
}
.total-label {
  font-size: 14px;
  color: #64748b;
}
.total-value {
  font-size: 20px;
  font-weight: 700;
  color: #f56c6c;
}
.checkout-btn {
  flex-shrink: 0;
}

.dialog-footer {
  display: flex;
  gap: 12px;
}
.dialog-footer .el-button {
  flex: 1;
}
</style>