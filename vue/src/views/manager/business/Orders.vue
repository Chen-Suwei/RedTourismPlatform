<template>
  <div>
    <!-- 搜索区域 -->
    <div class="card" style="margin-bottom: 5px; display: flex; flex-wrap: wrap; gap: 10px; align-items: center;">
      <el-input v-model="data.orderNo" placeholder="订单编号" style="width: 160px;" clearable />
      <el-input v-model="data.userName" placeholder="用户名" style="width: 130px;" clearable />
      <el-date-picker
          v-model="data.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 240px;"
          clearable
      />
      <el-select v-model="data.type" placeholder="订单类型" style="width: 130px;" clearable>
        <el-option label="全部" value="" />
        <el-option label="商品订单" value="goods" />
        <el-option label="门票订单" value="ticket" />
      </el-select>
      <el-select v-model="data.deliveryFilter" placeholder="配送状态" style="width: 130px;" clearable>
        <el-option label="全部" value="" />
        <el-option label="待发货" value="待发货" />
        <el-option label="已发货" value="已发货" />
        <el-option label="已签收" value="已签收" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" @click="reset">重置</el-button>
    </div>

    <!-- 数据表格 -->
    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" stripe @expand-change="handleExpand" row-key="id">
        <el-table-column type="expand">
          <template #default="props">
            <div style="padding: 20px;">
              <!-- 配送信息 -->
              <div v-if="props.row.deliveryName" style="margin-bottom: 15px; padding: 12px; background: #f9f9fc; border-radius: 6px;">
                <h4 style="margin-bottom: 8px; color: #606266;">📦 配送信息</h4>
                <div style="font-size: 14px; line-height: 1.8;">
                  <div><b>收货人：</b>{{ props.row.deliveryName }} {{ props.row.deliveryPhone }}</div>
                  <div><b>地址：</b>{{ props.row.deliveryAddress }}</div>
                  <div><b>配送状态：</b>
                    <el-tag :type="deliveryTag(props.row.deliveryStatus)" size="small">{{ props.row.deliveryStatus || '待发货' }}</el-tag>
                  </div>
                  <div v-if="props.row.deliveryTime"><b>发货时间：</b>{{ props.row.deliveryTime }}</div>
                  <div v-if="props.row.signTime"><b>签收时间：</b>{{ props.row.signTime }}</div>
                </div>
              </div>

              <!-- 商品明细 -->
              <div v-if="props.row.goodsDetails && props.row.goodsDetails.length > 0">
                <h4 style="margin-bottom: 10px;">商品明细</h4>
                <el-table :data="props.row.goodsDetails" size="small" border>
                  <el-table-column prop="goodsName" label="商品名称" />
                  <el-table-column prop="num" label="数量" width="80" />
                  <el-table-column prop="price" label="单价" width="100" />
                  <el-table-column prop="subtotal" label="小计" width="120" />
                </el-table>
              </div>
              <!-- 门票明细 -->
              <div v-if="props.row.ticketDetails && props.row.ticketDetails.length > 0" style="margin-top: 15px;">
                <h4 style="margin-bottom: 10px;">门票明细</h4>
                <el-table :data="props.row.ticketDetails" size="small" border>
                  <el-table-column prop="scenicName" label="景点" />
                  <el-table-column prop="ticketType" label="门票类型" />
                  <el-table-column prop="num" label="数量" width="80" />
                  <el-table-column prop="visitDate" label="参观日期" width="120" />
                </el-table>
              </div>
              <div v-if="(!props.row.goodsDetails || props.row.goodsDetails.length === 0) && (!props.row.ticketDetails || props.row.ticketDetails.length === 0)" style="color: #999;">
                暂无明细数据
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="orderNo" label="订单编号" width="170" />
        <el-table-column prop="total" label="总金额" width="90">
          <template #default="scope">
            <span style="color: red; font-weight: bold;">￥{{ scope.row.total }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="用户" width="100" />
        <el-table-column label="类型" width="80">
          <template #default="scope">
            <el-tag v-if="scope.row.goodsDetails && scope.row.goodsDetails.length > 0" type="primary" size="small">商品</el-tag>
            <el-tag v-if="scope.row.ticketDetails && scope.row.ticketDetails.length > 0" type="success" size="small">门票</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="statusTag(scope.row.status)" size="small">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="配送状态" width="90">
          <template #default="scope">
            <el-tag v-if="scope.row.deliveryName" :type="deliveryTag(scope.row.deliveryStatus)" size="small">
              {{ scope.row.deliveryStatus || '待发货' }}
            </el-tag>
            <span v-else style="color: #999; font-size: 12px;">无需配送</span>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="下单时间" width="160" />

        <el-table-column label="操作" width="160">
          <template #default="scope">
            <el-button v-if="scope.row.status === '已支付' && scope.row.deliveryName && scope.row.deliveryStatus === '待发货'"
                       type="success" size="small" @click="handleDeliver(scope.row)">发货</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="card">
      <el-pagination
          @current-change="load"
          background
          layout="total, prev, pager, next"
          v-model:page-size="data.pageSize"
          v-model:current-page="data.pageNum"
          :total="data.total"
      />
    </div>

    <!-- 发货确认弹窗 -->
    <el-dialog title="确认发货" v-model="data.deliverVisible" width="400px">
      <div v-if="data.currentOrder">
        <p>确定要对以下订单进行发货操作吗？</p>
        <div style="padding: 12px; background: #f9f9fc; border-radius: 6px; margin: 10px 0;">
          <div><b>订单号：</b>{{ data.currentOrder.orderNo }}</div>
          <div><b>收货人：</b>{{ data.currentOrder.deliveryName }} {{ data.currentOrder.deliveryPhone }}</div>
          <div><b>地址：</b>{{ data.currentOrder.deliveryAddress }}</div>
        </div>
      </div>
      <template #footer>
        <el-button @click="data.deliverVisible = false">取 消</el-button>
        <el-button type="success" @click="confirmDeliver" :loading="data.delivering">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request";
import { ElMessageBox, ElMessage } from "element-plus";

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  tableData: [],
  orderNo: '',
  userName: '',
  dateRange: [],
  type: '',
  deliveryFilter: '',
  deliverVisible: false,
  delivering: false,
  currentOrder: null
})

// 加载订单列表
const load = () => {
  const params = {
    pageNum: data.pageNum,
    pageSize: data.pageSize,
    orderNo: data.orderNo || null,
    userName: data.userName || null,
    startTime: data.dateRange ? data.dateRange[0] || null : null,
    endTime: data.dateRange ? data.dateRange[1] || null : null,
    type: data.type || null,
    deliveryStatus: data.deliveryFilter || null
  }
  request.get('/orders/selectPage', { params }).then(res => {
    if (res.code === '200') {
      data.tableData = (res.data?.list || []).map(item => ({
        ...item,
        goodsDetails: null,
        ticketDetails: null
      }))
      data.total = res.data?.total || 0
    } else {
      ElMessage.error(res.msg || '加载失败')
    }
  })
}

// 展开行时加载详情
const handleExpand = (row, expandedRows) => {
  if (expandedRows.includes(row)) {
    if (!row.goodsDetails && !row.ticketDetails) {
      request.get('/orders/detail/' + row.id).then(res => {
        if (res.code === '200') {
          row.goodsDetails = (res.data && res.data.goodsDetails) || []
          row.ticketDetails = (res.data && res.data.ticketDetails) || []
        }
      })
    }
  }
}

// 发货
const handleDeliver = (row) => {
  data.currentOrder = row
  data.deliverVisible = true
}

const confirmDeliver = () => {
  data.delivering = true
  // 获取管理员ID（存储在system-user中）
  const admin = JSON.parse(localStorage.getItem('system-user') || '{}')
  request.put('/orders/deliver/' + data.currentOrder.id, { userId: admin.id || 1 }).then(res => {
    if (res.code === '200') {
      ElMessage.success('发货成功')
      data.deliverVisible = false
      load()
    } else {
      ElMessage.error(res.msg || '发货失败')
    }
  }).catch(() => {
    ElMessage.error('发货异常')
  }).finally(() => {
    data.delivering = false
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该订单吗？', '提示', { type: 'warning' }).then(() => {
    request.delete('/orders/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

// 重置
const reset = () => {
  data.orderNo = ''
  data.userName = ''
  data.dateRange = []
  data.type = ''
  data.deliveryFilter = ''
  load()
}

const statusTag = (status) => {
  switch (status) {
    case '待支付': return 'warning'
    case '已支付': return 'success'
    case '已完成': return 'primary'
    case '已取消': return 'info'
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

// 初始化
load()
</script>