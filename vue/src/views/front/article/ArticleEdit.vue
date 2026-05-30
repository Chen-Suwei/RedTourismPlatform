<template>
  <div class="article-edit-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>{{ id ? '编辑文章' : '新增文章' }}</span>
          <div class="header-actions">
            <!-- 添加卡片插入按钮 -->
            <el-button
                type="warning"
                @click="showCardPanel"
                :disabled="!quillReady"
                size="small"
            >
              <el-icon><Grid /></el-icon>
              插入卡片
            </el-button>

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
          <div class="editor-wrapper" ref="editorWrapper" style="height: 100%">
            <!-- 添加工具栏按钮 -->
            <div class="editor-toolbar">
              <el-button-group>
                <el-button size="small" @click="showCardPanel">
                  <el-icon><Grid /></el-icon>
                  插入卡片
                </el-button>
              </el-button-group>
            </div>

            <!-- 修复：使用自定义事件处理内容更新 -->
            <QuillEditor
                ref="quillEditor"
                :content="form.content"
                :options="editorOptions"
                contentType="html"
                @ready="onEditorReady"
                @update:content="onContentUpdate"
                @focus="onEditorFocus"
                @blur="onEditorBlur"
            />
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

    <!-- 卡片插入面板 -->
    <CardInsertPanel v-model="cardPanelVisible" :editor="quillInstance" @insert="handleCardInserted"/>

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
import { ref, reactive, onMounted, onUnmounted, computed, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'
import CardInsertPanel from '@/components/CardInsertPanel.vue'
import request from "@/utils/request";

const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'

const route = useRoute()
const router = useRouter()

// 获取用户信息和token
const userData = JSON.parse(localStorage.getItem('system-user') || '{}')
const token = localStorage.getItem('token')

const id = route.query.id // 从路由参数获取文章ID

const formRef = ref()
const loading = ref(false)
const draftLoading = ref(false)
const publishLoading = ref(false)
const deleteLoading = ref(false)
const isSaving = ref(false) // 新增：防止重复提交标志
const isUpdatingContent = ref(false) // 防止内容更新循环

const quillEditor = ref(null)
const quillInstance = ref(null)
const quillReady = ref(false)
const cardPanelVisible = ref(false)
const editorWrapper = ref(null)

// 判断是否是作者
const isAuthor = computed(() => {
  return userData.id && form.userId && userData.id === form.userId
})

// 自动保存相关
const autoSaveEnabled = ref(true)
const lastAutoSave = ref(null)
const autoSaveTimer = ref(null)
const autoSaveTimeout = ref(null)

// 追踪文章是否已在服务器端存在
const articleExists = ref(!!id) // 如果有ID，说明已存在
const articleId = ref(id ? parseInt(id) : null) // 存储文章ID

// 表单数据
const form = reactive({
  id: articleId.value,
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
    ],
  },
  placeholder: '请输入文章内容...',
  theme: 'snow'
})

// 编辑器事件
const onEditorBlur = () => {}
const onEditorFocus = () => {}

const onEditorReady = () => {
  quillReady.value = true
  quillInstance.value = quillEditor.value?.getQuill()
}

// 处理内容更新
const onContentUpdate = (value) => {
  if (isUpdatingContent.value) return
  isUpdatingContent.value = true
  form.content = value
  nextTick(() => {
    isUpdatingContent.value = false
  })
}

// 显示卡片面板
const showCardPanel = () => {
  if (!quillReady.value) {
    ElMessage.warning('编辑器初始化中，请稍候...')
    return
  }
  cardPanelVisible.value = true
}

// 添加保存状态追踪
const hasInitialId = ref(!!id)  // 是否有初始ID
const lastSavedData = ref('')    // 最后保存的数据哈希

// 监听表单ID变化
watch(() => form.id, (newId) => {
  if (newId) {
    articleExists.value = true
    articleId.value = newId
    console.log('文章ID已更新:', newId)
  }
})

// 生成数据哈希用于比较
const getDataHash = () => {
  const data = {
    title: form.title || '',
    content: form.content || '',
    description: form.description || '',
    cover: form.cover || '',
  }
  return JSON.stringify(data)
}

// 最后保存的数据哈希
const lastSavedHash = ref(getDataHash())

// 检查数据是否有变化
const hasDataChanged = () => {
  const currentHash = getDataHash()
  const changed = currentHash !== lastSavedData.value
  if (changed) {
    console.log('数据已变化:', {
      old: lastSavedHash.value.substring(0, 50),
      new: currentHash.substring(0, 50)
    })
  }
  return changed
}

// 更新最后保存的哈希
const updateLastSavedHash = () => {
  lastSavedHash.value = getDataHash()
}

// 强制更新所有ID相关状态
const updateArticleId = (newId) => {
  if (newId) {
    console.log('更新文章ID:', newId, '旧ID:', form.id)

    // 更新所有相关状态
    form.id = newId
    articleExists.value = true
    articleId.value = newId

    // 强制触发响应式更新
    nextTick(() => {
      console.log('ID更新完成:', {
        formId: form.id,
        articleExists: articleExists.value,
        articleId: articleId.value
      })
    })
  }
}

// 自动保存草稿
const autoSaveDraft = async () => {
  // 如果没有标题和内容，不保存
  if (!form.title && !form.content) return
  // 如果正在保存，跳过
  if (isSaving.value) return
  // 检查数据是否有变化
  if (!hasDataChanged()) return

  isSaving.value = true

  try {
    const draftData = {
      ...form,
      status: '草稿',
      updateTime: new Date().toISOString()
    }

    let response
    let newId = null

    // 判断是新增还是更新
    if (articleExists.value && form.id) {
      // 文章已存在，执行更新操作
      response = await request.put('/article/update', draftData)
      newId = form.id // 更新操作ID不变
    } else {
      // 文章不存在，执行新增操作
      draftData.createTime = new Date().toISOString()
      response = await request.post('/article/add', draftData)

      // 从响应中获取新ID
      if (response.code === '200' && response.data?.id) {
        newId = response.data.id
      }
    }

    if (response.code === '200') {
      // 如果有新ID，更新所有状态
      if (newId) {
        updateArticleId(newId)
      }

      // 更新最后保存的哈希
      updateLastSavedHash()
      lastAutoSave.value = new Date()
    }
  } catch (error) {
    console.error('自动保存失败:', error)
  } finally {
    isSaving.value = false
  }
}

// 卡片插入后的处理
const handleCardInserted = (card) => {
  // 可以添加额外的处理逻辑
  console.log('卡片已插入:', card.name)

  setTimeout(() => {
    if (!isSaving.value) {
      autoSaveDraft()
    }
  }, 1000)
}

// 封面上传处理
const handleCoverSuccess = (response) => {
  form.cover = response.data
}

// 自定义上传
const customUpload = async (options) => {
  const formData = new FormData()
  formData.append('file', options.file)

  try {
    const response = await request.post('/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    if (response.code === 200 || response.code === '200') {
      form.cover = response.data
      ElMessage.success('封面上传成功')
    } else {
      ElMessage.error(response.msg || '上传失败')
    }
  } catch (error) {
    console.error('上传失败:', error)
    ElMessage.error('上传失败')
  }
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

// 手动保存文章
const saveArticle = async (status) => {
  // 清除自动保存定时器
  if (autoSaveTimeout.value) {
    clearTimeout(autoSaveTimeout.value)
    autoSaveTimeout.value = null
  }

  if (isSaving.value) {
    ElMessage.warning('正在保存中，请稍候...')
    return
  }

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

    let response
    let newId = null

    // 判断是新增还是更新
    if (articleExists.value && form.id) {
      console.log('手动保存 - 更新文章 ID:', form.id)
      response = await request.put('/article/update', saveData)
      newId = form.id
    } else {
      console.log('手动保存 - 新增文章')
      saveData.createTime = new Date().toISOString()
      response = await request.post('/article/add', saveData)

      console.log('手动保存响应:', response)

      // 从响应中获取新ID
      if (response.code === '200') {
        if (response.data && response.data.id) {
          newId = response.data.id
          console.log('手动保存 - 从 data.id 获取到新ID:', newId)
        } else if (response.data && typeof response.data === 'number') {
          newId = response.data
          console.log('手动保存 - 从 data (数字) 获取到新ID:', newId)
        }
      }
    }

    if (response.code === '200') {
      // 如果有新ID，更新所有状态
      if (newId) {
        updateArticleId(newId)
      } else if (response.data && response.data.id) {
        // 如果上面没获取到但 response.data.id 存在
        updateArticleId(response.data.id)
      }

      const message = isDraft ?
          (newId && !articleExists.value ? '草稿保存成功' : '草稿更新成功') :
          (newId && !articleExists.value ? '文章发布成功' : '文章更新成功')

      ElMessage.success(message)

      // 更新最后保存的哈希
      updateLastSavedHash()

      // 保存成功后处理
      setTimeout(() => {
        isSaving.value = false

        if (isDraft) {
          ElMessage.info('草稿已保存，可以继续编辑')
        } else {
          handlePublishSuccess(newId || form.id)
        }
      }, 500)
    } else {
      ElMessage.error(response.msg || '保存失败')
      isSaving.value = false
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
    isSaving.value = false
  } finally {
    loadingRef.value = false
  }
}

// 初始化自动保存
const initAutoSave = () => {
  if (autoSaveEnabled.value) {
    // 清除之前的定时器
    if (autoSaveTimer.value) {
      clearInterval(autoSaveTimer.value)
    }

    console.log('初始化自动保存，当前状态:', {
      articleExists: articleExists.value,
      formId: form.id,
      articleId: articleId.value
    })

    // 设置新的定时器
    autoSaveTimer.value = setInterval(() => {
      autoSaveDraft()
    }, 30000) // 30秒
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
    router.push(`/front/articleDetail?id=${articleId}`)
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
  if (hasDataChanged() && !form.id) {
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
  console.log('页面加载, URL ID:', id, '解析后ID:', articleId.value)

  if (id) {
    loading.value = true
    try {
      const response = await request.get(`/article/selectById/${id}`)
      console.log('加载文章响应:', response)

      if (response.code === '200') {
        let articleData = response.data

        // 如果data是数组，取第一个
        if (Array.isArray(articleData)) {
          articleData = articleData[0]
        }

        if (articleData) {
          Object.assign(form, articleData)
          updateArticleId(parseInt(id))
          updateLastSavedHash()
          console.log('文章加载成功:', {
            formId: form.id,
            articleExists: articleExists.value,
            articleId: articleId.value
          })
        } else {
          ElMessage.error('文章不存在')
        }
      } else {
        ElMessage.error(response.msg || response.message || '文章加载失败')
      }
    } catch (error) {
      console.error('加载文章失败:', error)
      ElMessage.error('加载文章失败')
    } finally {
      loading.value = false
    }
  } else {
    // 新文章，初始化空数据
    articleExists.value = false
    articleId.value = null
    form.id = null
    updateLastSavedHash()
    console.log('新建文章，存在状态:', articleExists.value, 'ID:', form.id)
  }

  // 延迟初始化自动保存
  setTimeout(() => {
    initAutoSave()
  }, 2000)
})

// 监控form.id的变化
watch(() => form.id, (newId, oldId) => {
  if (newId && newId !== oldId) {
    console.log('form.id已更新:', newId)
    articleExists.value = true
    articleId.value = newId
  }
}, { immediate: true })

// 监控articleExists的变化
watch(articleExists, (newVal) => {
  console.log('articleExists已更新:', newVal)
})

// 清理定时器
onUnmounted(() => {
  if (autoSaveTimer.value) {
    clearInterval(autoSaveTimer.value)
  }
  if (autoSaveTimeout.value) {
    clearTimeout(autoSaveTimeout.value)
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

/* 添加编辑器工具栏样式 */
.editor-toolbar {
  margin-bottom: 10px;
  padding: 8px;
  background: #f8f9fa;
  border-radius: 4px;
  display: flex;
  gap: 8px;
}

.editor-wrapper {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.ql-container {
  min-height: 400px;
  font-size: 16px;
}

.ql-editor {
  min-height: 400px;
  max-height: 600px;
  overflow-y: auto;
}

/* 卡片样式（确保在文章中正确显示） */
.custom-card {
  margin: 20px 0;
  page-break-inside: avoid;
  break-inside: avoid;
}

.info-card {
  background: linear-gradient(135deg, #e6f3ff 0%, #cce7ff 100%);
  border-left: 4px solid #409eff;
  padding: 16px;
  border-radius: 8px;
}

.warning-card {
  background: linear-gradient(135deg, #fff3e6 0%, #ffe7cc 100%);
  border-left: 4px solid #e6a23c;
  padding: 16px;
  border-radius: 8px;
}

.success-card {
  background: linear-gradient(135deg, #e6ffe6 0%, #ccffcc 100%);
  border-left: 4px solid #67c23a;
  padding: 16px;
  border-radius: 8px;
}

.quote-card {
  background: #f9f9f9;
  padding: 16px 16px 16px 40px;
  border-radius: 8px;
  position: relative;
  font-style: italic;
}

.quote-card::before {
  content: '"';
  position: absolute;
  left: 10px;
  top: 10px;
  font-size: 40px;
  color: #ccc;
  font-family: serif;
}

.code-card {
  background: #1e1e1e;
  color: #d4d4d4;
  border-radius: 8px;
  overflow: hidden;
}

.code-header {
  background: #2d2d2d;
  padding: 8px 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #3d3d3d;
}

.code-content {
  padding: 12px;
  margin: 0;
  overflow-x: auto;
  font-family: 'Courier New', monospace;
  font-size: 14px;
  line-height: 1.5;
}

.image-card {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.image-card img {
  width: 100%;
  max-height: 300px;
  object-fit: cover;
}

.profile-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 12px;
}

.profile-avatar img {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  border: 3px solid white;
}

.link-card {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  text-decoration: none;
  color: inherit;
  transition: all 0.3s;
}

.link-card:hover {
  background: #e6e9f0;
  transform: translateY(-2px);
}

.stats-card {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  padding: 20px;
  border-radius: 12px;
  color: white;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin-top: 15px;
}

.stat-item {
  text-align: center;
}

.stat-label {
  font-size: 12px;
  opacity: 0.8;
  display: block;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 20px;
  font-weight: bold;
}
</style>