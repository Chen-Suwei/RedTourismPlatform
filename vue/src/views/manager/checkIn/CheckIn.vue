<template>
  <div>
    <!-- 搜索栏 -->
    <div class="card" style="margin-bottom: 5px">
      <el-input
          v-model="data.userName"
          style="width: 200px"
          placeholder="用户名"
          clearable
      />
      <el-input
          v-model="data.scenicName"
          style="width: 200px; margin: 0 10px"
          placeholder="景点名称"
          clearable
      />
      <el-date-picker
          v-model="data.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 300px"
          value-format="YYYY-MM-DD"
      />
      <el-button type="primary" style="margin-left: 10px" @click="load">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <!-- 表格 -->
    <div class="card">
      <el-table :data="data.tableData" stripe border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="userName" label="用户名" width="120" />
        <el-table-column prop="scenicName" label="景点名称" min-width="180" />
        <el-table-column label="打卡照片" width="200">
          <template #default="{ row }">
            <el-image
                v-for="(img, index) in row.imgList"
                :key="index"
                :src="img"
                :preview-src-list="row.imgList"
                fit="cover"
                style="width: 50px; height: 50px; margin-right: 5px; border-radius: 4px; cursor: pointer"
            />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="打卡内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="time" label="打卡时间" width="160" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewScenic(row.scenicId)">
              查看景点
            </el-button>
            <el-button type="danger" link @click="handleDelete(row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
            @current-change="load"
            background
            layout="total, prev, pager, next"
            v-model:page-size="data.pageSize"
            v-model:current-page="data.pageNum"
            :total="data.total"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  userName: '',
  scenicName: '',
  dateRange: [],
  tableData: []
})

// 加载数据
const load = () => {
  const params = {
    pageNum: data.pageNum,
    pageSize: data.pageSize
  }

  if (data.userName) params.userName = data.userName
  if (data.scenicName) params.scenicName = data.scenicName
  if (data.dateRange && data.dateRange.length === 2) {
    params.startDate = data.dateRange[0]
    params.endDate = data.dateRange[1]
  }

  request.get('/checkIn/selectPage', { params }).then(res => {
    if (res.code === '200') {
      // 处理图片列表
      const list = res.data?.list || []
      list.forEach(item => {
        item.imgList = item.img ? item.img.split(',').filter(Boolean) : []
      })
      data.tableData = list
      data.total = res.data?.total || 0
    }
  })
}
load()

// 重置
const reset = () => {
  data.userName = ''
  data.scenicName = ''
  data.dateRange = []
  data.pageNum = 1
  load()
}

// 查看景点
const viewScenic = (scenicId) => {
  window.open(`/front/scenicDetail?id=${scenicId}`, '_blank')
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除这条打卡记录吗？', '提示', {
    type: 'warning'
  }).then(() => {
    request.delete(`/checkIn/delete/${id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
      }
    })
  }).catch(() => {})
}
</script>

<style scoped>
.pagination {
  margin-top: 20px;
  text-align: center;
}
</style>