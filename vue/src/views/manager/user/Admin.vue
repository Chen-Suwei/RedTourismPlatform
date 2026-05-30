<template>
  <div>

    <div class="card" style="margin-bottom: 5px; display: flex; flex-wrap: wrap; gap: 10px; align-items: center;">
      <el-input v-model="data.name" style="width: 180px;" placeholder="名称查询" clearable />
      <el-select v-model="data.filterRole" placeholder="权限类型" style="width: 160px;" clearable>
        <el-option label="全部" value="" />
        <el-option label="系统管理员" value="super_admin" />
        <el-option label="景点管理员" value="scenic_admin" />
        <el-option label="内容审核员" value="content_reviewer" />
        <el-option label="景点模块管理员" value="scenic_module_admin" />
        <el-option label="商品模块管理员" value="goods_module_admin" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <div style="margin-bottom: 10px">
        <el-button type="primary" @click="handleAdd">新增</el-button>
      </div>
      <el-table :data="data.tableData" stripe>
        <el-table-column label="用户名" prop="username"></el-table-column>
        <el-table-column label="名称" prop="name"></el-table-column>
        <el-table-column label="头像">
          <template #default="scope">
            <el-image v-if="scope.row.avatar" :src="scope.row.avatar" :preview-src-list="[scope.row.avatar]" preview-teleported style="width: 40px; height: 40px; border-radius: 50%"></el-image>
          </template>
        </el-table-column>
        <el-table-column label="角色" prop="role"></el-table-column>
        <el-table-column label="权限类型" width="160">
          <template #default="scope">
            <el-tag v-if="scope.row.roleType === 'super_admin'" type="danger">系统管理员</el-tag>
            <el-tag v-else-if="scope.row.roleType === 'scenic_admin'" type="warning">景点管理员</el-tag>
            <el-tag v-else-if="scope.row.roleType === 'content_reviewer'" type="success">内容审核员</el-tag>
            <el-tag v-else type="info">{{ scope.row.roleType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="管理景点" prop="scenicName" v-if="data.tableData.some(r => r.roleType === 'scenic_admin')"></el-table-column>
        <el-table-column label="余额" prop="account" width="100">
          <template #default="scope">
            <span v-if="scope.row.account != null">￥{{ scope.row.account }}</span>
            <span v-else style="color:#999">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="warning" size="small" @click="handleResetPwd(scope.row)">改密</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <el-pagination @current-change="load" background layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>

    <el-dialog title="信息" width="40%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="data.form" label-width="100px" style="padding-right: 30px">
        <el-form-item label="头像" prop="avatar">
          <el-upload :action="uploadUrl" list-type="picture" :on-success="handleImgSuccess">
            <el-button type="primary">上传图片</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="账号" prop="username">
          <el-input :disabled="data.form.id" v-model="data.form.username" autocomplete="off" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!data.form.id">
          <el-input v-model="data.form.password" type="password" placeholder="留空则默认 123" show-password />
          <div style="font-size:12px;color:#999;margin-top:3px">留空自动设为 123</div>
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="data.form.name" autocomplete="off" />
        </el-form-item>
        <el-form-item label="权限角色" prop="roleType">
          <el-select v-model="data.form.roleType" placeholder="选择角色" style="width: 100%;">
            <el-option label="系统管理员（拥有全部权限）" value="super_admin" />
            <el-option label="系统景点模块管理员（管理全部景点）" value="scenic_module_admin" />
            <el-option label="系统商品模块管理员（管理全部商品订单）" value="goods_module_admin" />
            <el-option label="景点管理员（管理指定景点）" value="scenic_admin" />
            <el-option label="内容审核员（文章和评论审核）" value="content_reviewer" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联景点" prop="scenicId" v-if="data.form.roleType === 'scenic_admin'">
          <el-select v-model="data.form.scenicId" placeholder="选择管理的景点" style="width: 100%;" filterable>
            <el-option v-for="s in data.scenicList" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">保 存</el-button>
      </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";

// 文件上传的接口地址
const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  name: null,
  filterRole: '',
  scenicList: []
})

// 加载景点列表（供景点管理员选择）
const loadScenicList = () => {
  request.get('/scenic/selectAll').then(res => {
    if (res.code === '200') data.scenicList = res.data || []
  })
}

// 分页查询
const load = () => {
  request.get('/admin/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name || null,
      roleType: data.filterRole || null
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}

// 新增
const handleAdd = () => {
  data.form = { roleType: 'super_admin', password: '' }
  data.formVisible = true
}

// 编辑
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.form.password = ''
  data.formVisible = true
}

// 修改密码（弹窗输入新密码）
const handleResetPwd = (row) => {
  ElMessageBox.prompt('请输入新密码', '修改密码 - ' + row.username, {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /^.{1,50}$/,
    inputErrorMessage: '密码长度1-50位',
    inputType: 'password'
  }).then(({ value }) => {
    request.put('/admin/update', { id: row.id, password: value }).then(res => {
      if (res.code === '200') { ElMessage.success('密码修改成功') }
      else { ElMessage.error(res.msg) }
    })
  }).catch(() => {})
}

// 新增保存
const add = () => {
  request.post('/admin/add', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 编辑保存
const update = () => {
  request.put('/admin/update', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 弹窗保存
const save = () => {
  // data.form有id就是更新，没有就是新增
  data.form.id ? update() : add()
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/admin/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

// 重置
const reset = () => {
  data.name = null
  data.filterRole = ''
  load()
}

// 处理文件上传的钩子
const handleImgSuccess = (res) => {
  data.form.avatar = res.data
}

load()
loadScenicList()
</script>