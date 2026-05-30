<template>
  <div class="article-edit-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>{{ id ? '编辑文章' : '新增文章' }}</span>
          <div class="header-actions">
            <div v-if="form.status === '草稿'" class="draft-badge">
              <el-tag type="warning" size="small">草稿</el-tag>
            </div>
            <el-button-group>
              <el-button
                  type="info"
                  @click="saveAsDraft"
                  :loading="draftLoading"
                  :disabled="loading"
              >
                <el-icon><Folder /></el-icon>
                保存草稿
              </el-button>
              <el-button
                  type="success"
                  @click="saveAndPublish"
                  :loading="publishLoading"
                  :disabled="loading"
              >
                <el-icon><Check /></el-icon>
                保存并发布
              </el-button>
              <el-button @click="goBack">
                <el-icon><Close /></el-icon>
                取消
              </el-button>
              <el-button
                  v-if="id && isAuthor"
                  type="danger"
                  @click="handleDelete"
                  :loading="deleteLoading"
                  :disabled="loading"
              >
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </el-button-group>
          </div>
        </div>
      </template>

      <!-- 文章状态提示 -->
      <div v-if="form.status && form.status !== '草稿'" class="status-tips">
        <el-alert
            :title="getStatusTitle(form.status)"
            :type="getStatusType(form.status)"
            :closable="false"
            show-icon
        />
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="文章标题" prop="title">
          <el-input
              v-model="form.title"
              placeholder="请输入文章标题"
              maxlength="100"
              show-word-limit
          />
        </el-form-item>

        <el-form-item label="文章描述" prop="description">
          <el-input
              v-model="form.description"
              type="textarea"
              :rows="3"
              placeholder="请输入文章描述"
              maxlength="200"
              show-word-limit
          />
        </el-form-item>

        <el-form-item label="封面图片">
          <el-upload :action="uploadUrl" list-type="picture" :show-file-list="false"
              :on-success="handleCoverSuccess" :before-upload="beforeCoverUpload" :headers="{ Authorization: `Bearer ${token}` }">
            <img v-if="form.cover" :src="form.cover" class="cover-image" alt="封面图" style="height: 100px">
            <el-icon v-else class="cover-uploader-icon">
              <Plus />
            </el-icon>
            <template #tip>
              <div>建议尺寸：1200×630px，支持 JPG、PNG 格式，大小不超过 10MB</div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="文章内容" prop="content" required style="min-height: 500px; width: 1500px">
          <div class="editor-wrapper" style="height: 100%">
            <quill-editor v-model:content="form.content" :options="editorOptions" contentType="html"
                @blur="onEditorBlur" @focus="onEditorFocus" @ready="onEditorReady"/>
          </div>
        </el-form-item>

        <!-- 保存操作按钮组（底部） -->
        <el-form-item class="bottom-actions">
          <div class="action-buttons">
            <el-button
                type="info"
                @click="saveAsDraft"
                :loading="draftLoading"
                :disabled="loading"
                size="large"
                class="draft-btn"
            >
              <el-icon><Folder /></el-icon>
              保存草稿
            </el-button>
            <el-button
                type="success"
                @click="saveAndPublish"
                :loading="publishLoading"
                :disabled="loading"
                size="large"
                class="publish-btn"
            >
              <el-icon><Check /></el-icon>
              {{ form.status === '草稿' ? '更新并发布' : '保存并发布' }}
            </el-button>
            <el-button
                @click="goBack"
                size="large"
            >
              取消
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 自动保存提示 -->
    <div v-if="autoSaveEnabled && form.title" class="auto-save-notice">
      <el-alert
          v-if="lastAutoSave"
          :title="`自动保存于 ${formatTime(lastAutoSave)}`"
          type="info"
          :closable="false"
          show-icon
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'
import request from "@/utils/request";

const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'

const route = useRoute()
const router = useRouter()

// 获取用户信息和token
const userData = JSON.parse(localStorage.getItem('system-user') || '{}')
const token = localStorage.getItem('token')

const formRef = ref()
const loading = ref(false)
const id = route.query.id // 从路由参数获取文章ID
const draftLoading = ref(false)
const publishLoading = ref(false)
const deleteLoading = ref(false)
const isSaving = ref(false) // 新增：防止重复提交标志

// 判断是否是作者
const isAuthor = computed(() => {
  return userData.id && form.userId && userData.id === form.userId
})

// 自动保存相关
const autoSaveEnabled = ref(true)
const lastAutoSave = ref(null)
const autoSaveTimer = ref(null)

// 表单数据
const form = reactive({
  id: null,
  userId: userData.id,
  userName: userData.name,
  title: '',
  description: '',
  cover: '',
  content: '',
  readCount: 0,
  createTime: '',
  updateTime: '',
  status: '草稿',
  recommend: '否'
})

// 表单验证规则
const rules = reactive({
  title: [
    { required: true, message: '请输入文章标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在2到100个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入文章描述', trigger: 'blur' },
    { min: 10, max: 200, message: '描述长度在10到200个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入文章内容', trigger: 'blur' },
    { min: 50, message: '内容至少需要50个字符', trigger: 'blur' }
  ]
})

// 富文本编辑器配置
const editorOptions = reactive({
  modules: {
    toolbar: [
      ['bold', 'italic', 'underline', 'strike'],        // 加粗、斜体、下划线、删除线
      ['blockquote', 'code-block'],                     // 引用、代码块
      [{ 'header': 1 }, { 'header': 2 }],               // 标题1、标题2
      [{ 'list': 'ordered'}, { 'list': 'bullet' }],    // 有序列表、无序列表
      [{ 'script': 'sub'}, { 'script': 'super' }],     // 上标、下标
      [{ 'indent': '-1'}, { 'indent': '+1' }],         // 缩进
      [{ 'direction': 'rtl' }],                        // 文本方向
      [{ 'size': ['small', false, 'large', 'huge'] }], // 字体大小
      [{ 'header': [1, 2, 3, 4, 5, 6, false] }],       // 标题级别
      [{ 'color': [] }, { 'background': [] }],         // 字体颜色、背景色
      [{ 'font': [] }],                                // 字体
      [{ 'align': [] }],                               // 对齐方式
      ['clean'],                                       // 清除格式
      ['link', 'image', 'video']                       // 链接、图片、视频
    ]
  },
  placeholder: '请输入文章内容...',
  theme: 'snow'
})

// 编辑器事件
const onEditorBlur = () => {
  // console.log('编辑器失去焦点')
}

const onEditorFocus = () => {
  // console.log('编辑器获得焦点')
}

const onEditorReady = () => {
  // console.log('编辑器准备就绪')
}

// 封面上传处理
const handleCoverSuccess = (response) => {
  form.cover = response.data
}

const beforeCoverUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB！')
    return false
  }

  return true
}

// 获取状态标题
const getStatusTitle = (status) => {
  const titles = {
    '草稿': '当前文章为草稿状态',
    '待审核': '文章已提交，等待审核',
    '已发布': '文章已发布',
    '已下架': '文章已下架'
  }
  return titles[status] || '未知状态'
}

// 获取状态类型
const getStatusType = (status) => {
  const types = {
    '草稿': 'warning',
    '待审核': 'info',
    '已发布': 'success',
    '已下架': 'error'
  }
  return types[status] || 'info'
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 监听表单变化，重置保存标志
watch(() => [form.title, form.content, form.description], () => {
  // 当表单内容变化时，重置保存标志（允许再次保存）
  if (isSaving.value) {
    isSaving.value = false
  }
})

// 保存为草稿
const saveAsDraft = () => {
  // 防止重复提交
  if (isSaving.value) {
    ElMessage.warning('正在保存中，请稍候...')
    return
  }

  formRef.value.validate((valid) => {
    if (valid) {
      saveArticle('草稿')
    } else {
      // 即使验证失败，也允许保存草稿，但给出提示
      ElMessageBox.confirm(
          '表单验证未通过，确定要保存为草稿吗？',
          '提示',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
      ).then(() => {
        saveArticle('草稿')
      })
    }
  })
}

// 保存并发布
const saveAndPublish = () => {
  // 防止重复提交
  if (isSaving.value) {
    ElMessage.warning('正在保存中，请稍候...')
    return
  }

  formRef.value.validate((valid) => {
    if (valid) {
      saveArticle('待审核')
    } else {
      ElMessage.error('请填写完整表单信息')
    }
  })
}

// 保存文章（通用方法）- 修复后的版本
const saveArticle = async (status) => {
  // 设置保存标志
  isSaving.value = true

  const isDraft = status === '草稿'
  const loadingRef = isDraft ? draftLoading : publishLoading

  loadingRef.value = true

  try {
    const saveData = {
      ...form,
      status: status,
      updateTime: new Date().toISOString()
    }

    // 如果有ID，说明是更新操作；如果没有ID，说明是新增操作
    let url, method

    if (saveData.id) {
      // 更新文章
      url = '/article/update'
      method = 'put'
    } else {
      // 新增文章
      url = '/article/add'
      method = 'post'
      saveData.createTime = new Date().toISOString()
    }

    console.log('保存数据:', saveData)

    const response = await request[method](url, saveData)

    if (response.code === '200') {
      const message = isDraft ?
          (saveData.id ? '草稿更新成功' : '草稿保存成功') :
          (saveData.id ? '文章更新成功' : '文章发布成功')

      ElMessage.success(message)

      // 保存成功后，更新表单的ID（如果是新增）
      if (!saveData.id && response.data?.id) {
        form.id = response.data.id
      }

      // 保存成功后跳转
      setTimeout(() => {
        if (isDraft) {
          // 保存草稿后留在编辑页面
          ElMessage.info('草稿已保存，可以继续编辑')
        } else {
          // 发布成功后的处理
          handlePublishSuccess(response.data?.id || form.id)
        }
      }, 500)
    } else {
      ElMessage.error(response.msg || '保存失败')
      // 保存失败时重置标志
      isSaving.value = false
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
    // 保存失败时重置标志
    isSaving.value = false
  } finally {
    loadingRef.value = false
  }
}

// 处理发布成功后的逻辑
const handlePublishSuccess = (articleId) => {
  ElMessageBox.confirm(
      '文章已提交审核，下一步操作：',
      '发布成功',
      {
        distinguishCancelAndClose: true,
        confirmButtonText: '查看文章',
        cancelButtonText: '继续编辑',
        closeOnClickModal: false,
        type: 'success'
      }
  ).then(() => {
    // 点击"查看文章"
    router.push(`/h5/articleDetail?id=` + articleId)
  }).catch(action => {
    if (action === 'cancel') {
      // 点击"继续编辑"
      // 重置保存标志，允许再次编辑
      isSaving.value = false
      // 如果需要，可以将状态改回草稿以便继续编辑
      form.status = '草稿'
    }
  })
}



// 删除文章
const handleDelete = async () => {
  if (!form.id) {
    ElMessage.warning('文章尚未保存，无法删除')
    return
  }

  ElMessageBox.confirm(
      '确定要删除这篇文章吗？删除后无法恢复！',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
  ).then(async () => {
    deleteLoading.value = true
    try {
      const response = await request.delete(`/article/delete/${form.id}`)
      if (response.code === '200') {
        ElMessage.success('删除成功')
        router.push('/my-articles')
      } else {
        ElMessage.error(response.msg || '删除失败')
      }
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    } finally {
      deleteLoading.value = false
    }
  }).catch(() => {
    // 用户取消
  })
}

// 返回
const goBack = () => {
  // 检查是否有未保存的更改
  if (form.title || form.content) {
    ElMessageBox.confirm(
        '文章尚未保存，确定要离开吗？',
        '提示',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    ).then(() => {
      router.back()
    })
  } else {
    router.back()
  }
}

// 页面加载
onMounted(async () => {
  // 初始化自动保存
  if (autoSaveEnabled.value) {
    autoSaveTimer.value = setInterval(() => {
      autoSaveDraft()
    }, 30000) // 每30秒自动保存
  }

  if (id) {
    loading.value = true
    try {
      const response = await request.get(`/article/selectById/${id}`)
      if (response.code === '200' && response.data) {
        Object.assign(form, response.data)
      } else {
        ElMessage.error(response.msg || '文章加载失败')
      }
    } catch (error) {
      console.error('加载文章失败:', error)
      ElMessage.error('加载文章失败')
    } finally {
      loading.value = false
    }
  }
})

// 清理定时器
onUnmounted(() => {
  if (autoSaveTimer.value) {
    clearInterval(autoSaveTimer.value)
  }
})

</script>

<style scoped>
.article-edit-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.draft-badge {
  margin-right: 10px;
}

.status-tips {
  margin-bottom: 20px;
}

.bottom-actions {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  width: 100%;
}

.draft-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
}

.draft-btn:hover {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
}

.publish-btn {
  background: linear-gradient(135deg, #E87C4D 0%, #C62F2F 100%);
  border: none;
  color: white;
}

.publish-btn:hover {
  background: linear-gradient(135deg, #C62F2F 0%, #E87C4D 100%);
}

.cover-uploader {
  width: 200px;
}
</style>