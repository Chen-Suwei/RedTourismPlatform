<template>
  <div>
    <!-- 搜索栏 -->
    <div class="card" style="margin-bottom: 5px">
      <el-input v-model="data.name" style="width: 200px" placeholder="路线名称" clearable />
      <el-select v-model="data.status" placeholder="状态" clearable style="width: 120px; margin: 0 10px">
        <el-option label="待审核" value="待审核" />
        <el-option label="通过" value="通过" />
        <el-option label="拒绝" value="拒绝" />
        <el-option label="已下架" value="已下架" />
      </el-select>
      <el-select v-model="data.recommend" placeholder="推荐" clearable style="width: 100px">
        <el-option label="是" value="是" />
        <el-option label="否" value="否" />
      </el-select>
      <el-button type="primary" style="margin-left: 10px" @click="load">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <!-- 表格 -->
    <div class="card">
      <div style="margin-bottom: 10px">
        <el-button type="primary" @click="handleAdd">新增</el-button>
      </div>
      <el-table :data="data.tableData" stripe border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="路线名称" min-width="200" />
        <el-table-column prop="userName" label="创建者" width="120" />
        <el-table-column prop="cover" label="封面">
          <template #default="scope">
            <el-image v-if="scope.row.cover" :src="scope.row.cover"
                      :preview-src-list="[scope.row.cover]" preview-teleported
                      style="width: 100px; height: 100px;"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="mode" label="出行方式" width="100">
          <template #default="{ row }">
            <el-tag :type="getModeType(row.mode)">{{ row.mode }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="hours" label="耗时(小时)" width="100" />
        <el-table-column prop="distance" label="距离(km)" width="100">
          <template #default="{ row }">
            {{ formatDistance(row.distance) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="recommend" label="推荐" width="80">
          <template #default="{ row }">
            <el-switch
                v-model="row.recommend"
                active-value="是"
                inactive-value="否"
                @change="updateRecommend(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="visitCount" label="浏览量" width="80" />
        <el-table-column prop="createdTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handleView(row)">查看</el-button>
            <el-dropdown @command="(cmd) => handleStatus(row, cmd)">
              <el-button type="primary" link>
                审核 <el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="通过">✅ 通过</el-dropdown-item>
                  <el-dropdown-item command="拒绝">❌ 拒绝</el-dropdown-item>
                  <el-dropdown-item command="已下架">⬇️ 下架</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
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

    <!-- 编辑弹窗 -->
    <el-dialog
        :title="data.form.id ? '编辑路线' : '新增路线'"
        v-model="data.formVisible"
        width="700px"
        @close="handleClose"
    >
      <el-form ref="formRef" :model="data.form" :rules="rules" label-width="100px">
        <el-form-item label="路线名称" prop="name">
          <el-input v-model="data.form.name" />
        </el-form-item>

        <el-form-item prop="cover" label="封面">
          <el-upload :action="uploadUrl" list-type="picture" :on-success="handleImgSuccess">
            <el-button type="primary">上传封面</el-button>
          </el-upload>
        </el-form-item>

        <el-form-item label="出行方式" prop="mode">
          <el-radio-group v-model="data.form.mode">
            <el-radio-button value="驾车">🚗 驾车</el-radio-button>
            <el-radio-button value="步行">🚶 步行</el-radio-button>
            <el-radio-button value="骑行">🚲 骑行</el-radio-button>
            <el-radio-button value="公交">🚌 公交</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="路线描述" prop="description">
          <el-input v-model="data.form.description" type="textarea" :rows="3" />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-select v-model="data.form.status">
            <el-option label="待审核" value="待审核" />
            <el-option label="通过" value="通过" />
            <el-option label="拒绝" value="拒绝" />
            <el-option label="已下架" value="已下架" />
          </el-select>
        </el-form-item>

        <el-divider>景点列表</el-divider>

        <el-form-item v-for="(item, index) in data.form.scenicList" :key="index" :label="`第${index+1}站`">
          <div style="display: flex; gap: 10px; width: 100%">
            <el-input v-model="item.scenicName" disabled style="flex: 2" />
            <el-input-number v-model="item.stay" :min="10" placeholder="停留(分钟)" style="width: 120px" />
            <el-input-number v-model="item.arrive" :min="1" :disabled="index===0" placeholder="到达(分钟)" style="width: 120px" />
            <el-button type="danger" :icon="Delete" circle @click="removeScenic(index)" />
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="selectScenic">选择景点</el-button>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="data.formVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <!-- 景点选择弹窗 -->
    <el-dialog v-model="scenicDialog.visible" title="选择景点" width="600px">
      <el-table :data="scenicDialog.list" @row-click="addScenicToForm">
        <el-table-column prop="name" label="景点名称" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button type="primary" link @click="addScenicToForm(row)">选择</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, ArrowDown } from '@element-plus/icons-vue'
import request from '@/utils/request'

const formRef = ref()
const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  name: '',
  status: '',
  recommend: '',
  tableData: [],
  formVisible: false,
  form: {
    scenicList: []
  }
})

const scenicDialog = reactive({
  visible: false,
  list: []
})

const rules = {
  name: [{ required: true, message: '请输入路线名称' }],
  mode: [{ required: true, message: '请选择出行方式' }],
  description: [{ required: true, message: '请输入路线描述' }],
  status: [{ required: true, message: '请选择状态' }]
}

// 加载数据
const load = () => {
  request.get('/route/admin/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      status: data.status,
      recommend: data.recommend
    }
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total || 0
  })
}
load()

// 重置
const reset = () => {
  data.name = ''
  data.status = ''
  data.recommend = ''
  data.pageNum = 1
  load()
}

// 新增
const handleAdd = () => {
  data.form = {
    scenicList: [],
    mode: '驾车',
    status: '待审核',
    recommend: '否'
  }
  data.formVisible = true
}

// 编辑
const handleEdit = (row) => {
  request.get(`/route/selectById/${row.id}`).then(res => {
    data.form = {
      ...res.data.route,
      scenicList: res.data.scenicList || []
    }
    data.formVisible = true
  })
}

// 查看
const handleView = (row) => {
  window.open(`/front/routeDetail?id=${row.id}`, '_blank')
}

const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'
const handleImgSuccess = (res) => {
  data.form.cover = res.data  // res.data就是文件上传返回的文件路径，获取到路径后赋值表单的属性
}

// 保存
const save = () => {
  formRef.value.validate(valid => {
    if (!valid) return

    const url = data.form.id ? '/route/update' : '/route/add'
    const method = data.form.id ? 'put' : 'post'

    request[method](url, data.form).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功')
        data.formVisible = false
        load()
      }
    })
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除吗？', '提示', {
    type: 'warning'
  }).then(() => {
    request.delete(`/route/delete/${id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
      }
    })
  })
}

// 更新状态
const handleStatus = (row, status) => {
  request.put('/route/updateStatus', null, {
    params: { id: row.id, status }
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('状态已更新')
      load()
    }
  })
}

// 更新推荐
const updateRecommend = (row) => {
  request.put('/route/updateRecommend', null, {
    params: { id: row.id, recommend: row.recommend }
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('推荐状态已更新')
    }
  })
}

// 选择景点
const selectScenic = () => {
  request.get('/scenic/selectAll').then(res => {
    scenicDialog.list = res.data || []
    scenicDialog.visible = true
  })
}

// 添加景点到表单
const addScenicToForm = (scenic) => {
  if (data.form.scenicList.some(item => item.scenicId === scenic.id)) {
    ElMessage.warning('景点已存在')
    return
  }

  data.form.scenicList.push({
    scenicId: scenic.id,
    scenicName: scenic.name,
    order: data.form.scenicList.length,
    stay: 30,
    arrive: data.form.scenicList.length > 0 ? 30 : null
  })

  scenicDialog.visible = false
}

// 移除景点
const removeScenic = (index) => {
  data.form.scenicList.splice(index, 1)
}

// 关闭弹窗
const handleClose = () => {
  data.form = { scenicList: [] }
}

// 获取出行方式标签类型
const getModeType = (mode) => {
  const types = {
    '驾车': 'danger',
    '步行': 'success',
    '骑行': 'warning',
    '公交': 'info'
  }
  return types[mode] || 'primary'
}

// 获取状态标签类型
const getStatusType = (status) => {
  const types = {
    '待审核': 'warning',
    '通过': 'success',
    '拒绝': 'danger',
    '已下架': 'info'
  }
  return types[status] || 'primary'
}

// 格式化距离
const formatDistance = (distance) => {
  if (!distance) return '0'
  return distance.toFixed(1)
}
</script>

<style scoped>
.pagination {
  margin-top: 20px;
  text-align: center;
}
</style>