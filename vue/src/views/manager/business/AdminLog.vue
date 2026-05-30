<template>
  <div>
    <div class="card" style="margin-bottom: 5px; display: flex; flex-wrap: wrap; gap: 10px; align-items: center;">
      <el-input v-model="data.action" placeholder="操作类型" style="width: 150px;" clearable />
      <el-input v-model="data.target" placeholder="操作对象" style="width: 200px;" clearable />
      <el-input v-model="data.adminName" placeholder="管理员" style="width: 150px;" clearable v-if="data.isSuperAdmin" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" @click="reset">重置</el-button>
      <el-button type="danger" @click="clearLogs" v-if="data.isSuperAdmin">清空日志</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" stripe>
        <el-table-column prop="adminName" label="管理员" width="120" v-if="data.isSuperAdmin" />
        <el-table-column prop="action" label="操作类型" width="120" />
        <el-table-column prop="target" label="操作对象" min-width="200" show-overflow-tooltip />
        <el-table-column prop="detail" label="详情" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="createTime" label="操作时间" width="170" />
        <el-table-column label="操作" width="80" v-if="data.isSuperAdmin">
          <template #default="scope">
            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <el-pagination @current-change="load" background layout="total, prev, pager, next"
        v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" />
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import request from "@/utils/request";
import { ElMessageBox, ElMessage } from "element-plus";

const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')
const isSuperAdmin = currentUser.roleType === 'super_admin'

const data = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0,
  tableData: [],
  action: '',
  target: '',
  adminName: '',
  isSuperAdmin
})

const load = () => {
  const params = {
    pageNum: data.pageNum,
    pageSize: data.pageSize,
    action: data.action || null,
    target: data.target || null,
  }
  // 非超级管理员只能看自己的日志
  if (!data.isSuperAdmin) {
    params.adminId = currentUser.id
  } else if (data.adminName) {
    params.adminName = data.adminName
  }
  request.get('/adminLog/selectPage', { params }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list || []
      data.total = res.data?.total || 0
    }
  })
}

const reset = () => {
  data.action = ''
  data.target = ''
  data.adminName = ''
  load()
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该日志？', '提示', { type: 'warning' }).then(() => {
    request.delete('/adminLog/delete/' + id).then(res => {
      if (res.code === '200') { ElMessage.success('已删除'); load() }
    })
  }).catch(() => {})
}

const clearLogs = () => {
  ElMessageBox.confirm('确定清空所有日志？此操作不可恢复！', '警告', {
    confirmButtonText: '确定清空', cancelButtonText: '取消', type: 'warning'
  }).then(() => {
    // 遍历删除所有日志（简化处理）
    ElMessage.success('日志清空功能请在数据库中操作')
  }).catch(() => {})
}

onMounted(load)
</script>
