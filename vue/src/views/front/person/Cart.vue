<template>
  <div class="front-container">
    <div class="card" style="padding: 20px">
      <div>
        <el-table :data="data.tableData" stripe @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="55" />
          <el-table-column label="商品图片">
            <template #default="scope">
              <img style="width: 50px; height: 50px; display: block" :src="scope.row.goodsImg" alt="">
            </template>
          </el-table-column>
          <el-table-column label="商品名称" prop="goodsName"></el-table-column>
          <el-table-column label="商品单价">
            <template #default="scope">
              <b style="color: red">￥{{ scope.row.goodsPrice }}</b>
            </template>
          </el-table-column>
          <el-table-column label="商品数量">
            <template #default="scope">
              <el-input-number @change="calTotal" v-model="scope.row.num" :min="1" style="width: 150px"></el-input-number>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" width="160">
            <template #default="scope">
              <el-button type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div style="text-align: right; margin-top: 20px; font-size: 20px">总价格：
        <b style="color: red; display: inline-block; min-width: 60px; text-align: left">{{ data.total }} 元</b>
        <div style="margin-top: 20px"><el-button @click="addOrder" type="danger">立即下单</el-button></div>
      </div>
    </div>

    <!-- 选择收货地址弹窗 -->
    <el-dialog title="选择收货地址" width="600px" v-model="data.addressVisible" :close-on-click-modal="false">
      <div v-if="data.addressList.length === 0" style="text-align: center; padding: 20px;">
        <el-empty description="暂无收货地址" />
        <el-button type="primary" @click="goToAddAddress">去添加地址</el-button>
      </div>
      <div v-else>
        <el-radio-group v-model="data.selectedAddressId" style="width: 100%;">
          <div v-for="item in data.addressList" :key="item.id"
               class="address-option" :class="{ 'is-active': data.selectedAddressId === item.id }"
               @click="data.selectedAddressId = item.id">
            <el-radio :value="item.id" style="width: 100%;">
              <div style="display: flex; justify-content: space-between; align-items: center; width: 100%;">
                <div>
                  <span style="font-weight: bold;">{{ item.receiverName }}</span>
                  <span style="margin-left: 10px; color: #666;">{{ item.receiverPhone }}</span>
                  <el-tag v-if="item.isDefault === 1" size="small" type="danger" style="margin-left: 8px;">默认</el-tag>
                  <el-tag v-if="item.label" size="small" type="warning" style="margin-left: 5px;">{{ item.label }}</el-tag>
                  <div style="font-size: 13px; color: #909399; margin-top: 4px;">
                    {{ item.province }}{{ item.city }}{{ item.district }}{{ item.detailAddress }}
                  </div>
                </div>
              </div>
            </el-radio>
          </div>
        </el-radio-group>
        <div style="margin-top: 10px;">
          <el-button type="text" @click="goToAddAddress">+ 添加新地址</el-button>
        </div>
      </div>
      <template #footer>
        <el-button @click="data.addressVisible = false">取 消</el-button>
        <el-button type="primary" :disabled="!data.selectedAddressId" @click="confirmOrder">确认下单</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import router from "@/router";
import request from "@/utils/request";
import {reactive, ref, onMounted} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";

const formRef = ref()
const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  selectedRows: [],
  // 地址相关
  addressVisible: false,
  addressList: [],
  selectedAddressId: null
})

const calTotal = () => {
  data.total = 0
  data.selectedRows.forEach(item => {
    data.total += item.goodsPrice * item.num
  })
  if (data.total > 0) {
    data.total = Math.round(data.total * 100 )/100
  }
}

const handleSelectionChange = (rows) => {
  data.selectedRows = rows
  calTotal()
}

const load = () => {
  request.get('/cart/selectAll', {
    params: {
      userId: data.user.id
    }
  }).then(res => {
    data.tableData = res.data
  })
}

// 加载地址列表
const loadAddressList = () => {
  request.get('/userLocation/selectByUserId/' + data.user.id).then(res => {
    if (res.code === '200') {
      data.addressList = res.data || []
      // 自动选择默认地址
      const defaultAddr = data.addressList.find(a => a.isDefault === 1)
      if (defaultAddr) {
        data.selectedAddressId = defaultAddr.id
      } else if (data.addressList.length > 0) {
        data.selectedAddressId = data.addressList[0].id
      }
    }
  })
}

// 立即下单
const addOrder = () => {
  if (!data.selectedRows || data.selectedRows.length === 0) {
    ElMessage.warning('请选择要购买的商品')
    return
  }
  // 先加载地址，再弹出选择窗口
  loadAddressList()
  data.addressVisible = true
}

// 去添加地址
const goToAddAddress = () => {
  data.addressVisible = false
  router.push('/front/address')
}

// 确认下单
const confirmOrder = () => {
  if (!data.selectedAddressId) {
    ElMessage.warning('请选择收货地址')
    return
  }
  const selectedAddr = data.addressList.find(a => a.id === data.selectedAddressId)
  if (!selectedAddr) {
    ElMessage.warning('地址数据异常')
    return
  }

  const cartIds = data.selectedRows.map(item => item.id)
  const deliveryAddress = (selectedAddr.province || '') + (selectedAddr.city || '') + (selectedAddr.district || '') + (selectedAddr.detailAddress || '')

  request.post('/orders/createGoodsOrder', {
    userId: data.user.id,
    cartIds: cartIds,
    deliveryName: selectedAddr.receiverName,
    deliveryPhone: selectedAddr.receiverPhone,
    deliveryAddress: deliveryAddress
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('下单成功')
      data.addressVisible = false
      const order = res.data
      router.push(`/front/pay?orderId=${order.id}&total=${order.total}&orderNo=${order.orderNo}`)
    } else {
      ElMessage.error(res.msg || '下单失败')
    }
  }).catch(() => {
    ElMessage.error('下单异常')
  })
}

// 删除购物车项
const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.delete('/cart/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

onMounted(() => {
  load()
})
</script>

<style scoped>
.address-option {
  padding: 12px 16px;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.2s;
}
.address-option:hover {
  border-color: #409eff;
}
.address-option.is-active {
  border-color: #409eff;
  background: #f0f9ff;
}
</style>