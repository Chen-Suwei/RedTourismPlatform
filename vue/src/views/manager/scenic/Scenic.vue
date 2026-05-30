<template>
  <div>

    <div class="card" style="margin-bottom: 5px;">
      <el-input v-model="data.name" style="width: 300px; margin-right: 10px" placeholder="请输入名称查询"></el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <div style="margin-bottom: 10px">
        <el-button type="primary" @click="handleAdd">新增</el-button>
      </div>
      <el-table tooltip-effect="dark myEff" :data="data.tableData" stripe>
        <el-table-column prop="name" label="名称" width="200" show-overflow-tooltip></el-table-column>
        <el-table-column label="图片" width="120">
          <template #default="scope">
            <el-image v-if="scope.row.cover" :src="scope.row.cover"
                      :preview-src-list="[scope.row.cover]" preview-teleported
                      style="width: 100px; height: 100px;"></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="简介" width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="content" label="详情" align="center" width="160">
          <template #default="scope">
            <el-button type="primary" @click="view(scope.row.content)">查看详情</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" width="120"></el-table-column>
        <el-table-column prop="themeName" label="主题类型" width="120"></el-table-column>
        <el-table-column prop="opentime" label="开放时间" width="150"></el-table-column>
        <el-table-column prop="ticket" label="门票信息" width="120" show-overflow-tooltip></el-table-column>
        <el-table-column label="推荐" width="120" style="flex-direction: row">
          <template #default="scope">
            <el-switch @change="updateRecommend(scope.row)" style="--el-switch-on-color: #13ce66;" v-model="scope.row.recommendActive"
                       active-text="是" inactive-text="否"></el-switch>
          </template>
        </el-table-column>
        <el-table-column prop="vrUrl" label="VR全景"></el-table-column>
        <el-table-column prop="videoUrl" label="介绍视频"></el-table-column>
        <el-table-column prop="rating" label="评分"></el-table-column>
        <el-table-column prop="visitCount" label="访问量"></el-table-column>

        <el-table-column label="操作" align="center" width="160" fixed="right">
          <template #default="scope">
            <el-button type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <el-pagination @current-change="load" background layout="total, prev, pager, next"
                     v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>

    <el-dialog title="景点信息" width="50%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-right: 30px; padding-top: 20px">
        <el-form-item prop="name" label="名称">
          <el-input v-model="data.form.name" placeholder="请输入名称"></el-input>
        </el-form-item>
        <el-form-item prop="cover" label="封面">
          <el-upload :action="uploadUrl" list-type="picture" :on-success="handleImgSuccess">
            <el-button type="primary">上传封面</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item prop="description" label="简介">
          <el-input type="textarea" :rows="5" v-model="data.form.description" placeholder="请输入简介"></el-input>
        </el-form-item>
        <el-form-item prop="address" label="地址">
          <el-input v-model="data.form.address" placeholder="请输入地址"></el-input>
        </el-form-item>
        <el-form-item prop="themeId" label="主题类型">
          <el-select style="width: 100%" v-model="data.form.themeId">
            <el-option v-for="item in data.themeList" :key="item.id" :value="item.id" :label="item.name"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item prop="opentime" label="开放时间">
          <el-input v-model="data.form.opentime" placeholder="请输入开放时间"></el-input>
        </el-form-item>
        <el-form-item prop="ticket" label="门票信息">
          <el-input v-model="data.form.ticket" placeholder="请输入门票信息"></el-input>
        </el-form-item>
        <el-form-item prop="recommend" label="推荐">
          <el-radio-group v-model="data.form.recommend">
            <el-radio-button label="否" value="否"></el-radio-button>
            <el-radio-button label="是" value="是"></el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item prop="content" label="详情">
          <div style="border: 1px solid #ccc; width: 100%">
            <Toolbar
                style="border-bottom: 1px solid #ccc"
                :editor="editorRef"
                :mode="mode"
            />
            <Editor
                style="height: 500px; overflow-y: hidden;"
                v-model="data.form.content"
                :mode="mode"
                :defaultConfig="editorConfig"
                @onCreated="handleCreated"
            />
          </div>
        </el-form-item>

        <el-form-item prop="vrUrl" label="VR全景">
          <el-input v-model="data.form.vrUrl" placeholder="请输入VR全景链接"></el-input>
        </el-form-item>
        <el-form-item prop="videoUrl" label="介绍视频">
          <el-input v-model="data.form.videoUrl" placeholder="请输入介绍视频链接"></el-input>
        </el-form-item>

      </el-form>
      <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">保 存</el-button>
      </span>
      </template>
    </el-dialog>

    <el-dialog title="景点详情" v-model="data.viewVisible" width="50%" :close-on-click-modal="false" destroy-on-close>
      <div class="editor-content-view" style="padding: 20px" v-html="data.content"></div>
      <template #footer>
    <span class="dialog-footer">
      <el-button @click="data.viewVisible = false">关 闭</el-button>
    </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";
import '@wangeditor/editor/dist/css/style.css' // 引入 css
import {onBeforeUnmount, shallowRef} from "vue";
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'

const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'
const formRef = ref()
const data = reactive({
  pageNum: 1,
  pageSize: 5,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  themeList: [],
  name: null,
  themeId: null,
  viewVisible: false,
  content: null,
  rules: {
    name: [
      { required: true, message: '请输入名称', trigger: 'blur' }
    ],
    cover: [
      { required: true, message: '请输入封面', trigger: 'blur' }
    ],
  }
})

/* wangEditor5 初始化开始 */
const baseUrl = import.meta.env.VITE_BASE_URL
const editorRef = shallowRef()  // 编辑器实例，必须用 shallowRef
const mode = 'default'
const editorConfig = { MENU_CONF: {} }
// 图片上传配置
editorConfig.MENU_CONF['uploadImage'] = {
  server: baseUrl + '/files/wang/upload',  // 服务端图片上传接口
  fieldName: 'file'  // 服务端图片上传接口参数
}
// 组件销毁时，也及时销毁编辑器，否则可能会造成内存泄漏
onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor == null) return
  editor.destroy()
})
// 记录 editor 实例，重要！
const handleCreated = (editor) => {
  editorRef.value = editor
}
/* wangEditor5 初始化结束 */

const view = (content) => {
  data.content = content
  data.viewVisible = true
}

// 分页查询
const load = () => {
  request.get('/scenic/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      themeId: data.themeId,
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.tableData.forEach(value => {
      value.recommendActive = value.recommend === '是'
    })
    data.total = res.data?.total
  })
}
load()

// 新增
const handleAdd = () => {
  data.form = { recommend: '否' }
  data.formVisible = true
}

// 编辑
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

// 新增保存
const add = () => {
  request.post('/scenic/add', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const updateRecommend = (row) => {
  data.form.id = row.id
  data.form.recommend = row.recommendActive ? '是' : '否'
  update()
}

// 编辑保存
const update = () => {
  request.put('/scenic/update', data.form).then(res => {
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
  formRef.value.validate(valid => {
    if (valid) {
      // data.form有id就是更新，没有就是新增
      data.form.id ? update() : add()
    }
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/scenic/delete/' + id).then(res => {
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
  data.themeId = null
  load()
}

// 处理文件上传的钩子
const handleImgSuccess = (res) => {
  data.form.cover = res.data  // res.data就是文件上传返回的文件路径，获取到路径后赋值表单的属性
}

request.get('/theme/selectAll').then(res => {
  data.themeList = res.data
})

</script>