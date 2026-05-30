<template>
  <div class="article-detail-container">
    <!-- 文章头部 -->
    <div class="article-header">
      <h1 class="article-title">{{ article.title }}</h1>
      <div class="article-meta">
        <div class="author-info">
          <el-avatar :size="60" :src="article.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'">
            {{ article.userName?.charAt(0) }}
          </el-avatar>
          <div class="author-details">
            <span class="author-name">{{ article.userName || '匿名用户' }}</span>
            <div class="publish-info">
              <span class="publish-time">发布于 {{ formatTime(article.createTime) }}</span>
              <span v-if="article.updateTime && article.updateTime !== article.createTime" class="update-time">
                更新于 {{ formatTime(article.updateTime) }}
              </span>
            </div>
          </div>
        </div>
        <div class="article-stats">
          <span class="read-count">
            <el-icon><View /></el-icon>
            {{ article.readCount || 0 }} 阅读
          </span>
          <span v-if="isAuthor" class="author-actions">
            <el-button type="primary" size="small" @click="handleEdit">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete">删除</el-button>
          </span>
        </div>
      </div>
    </div>

    <!-- 封面图 -->
    <div v-if="article.cover" class="article-cover">
      <el-image
          :src="article.cover"
          :preview-src-list="[article.cover]"
          fit="cover"
          class="cover-image"
      />
    </div>

    <!-- 文章描述 -->
    <div v-if="article.description" class="article-description">
      {{ article.description }}
    </div>

    <!-- 文章内容 -->
    <div class="article-content">
      <div class="content-wrapper" v-html="article.content"></div>
    </div>

    <!-- 文章标签和操作区域 -->
    <div class="article-footer">
      <div class="article-tags" v-if="article.tags && article.tags.length">
        <el-tag
            v-for="tag in article.tags"
            :key="tag"
            size="small"
            class="article-tag"
        >
          {{ tag }}
        </el-tag>
      </div>

      <div class="article-actions">
        <el-button v-if="isAuthor" type="primary" icon="Edit" @click="handleEdit">
          编辑文章
        </el-button>
        <el-button v-if="isAuthor" type="danger" icon="Delete" @click="handleDelete">
          删除文章
        </el-button>
        <el-button type="info" icon="Back" @click="goBack">
          返回
        </el-button>
      </div>
    </div>

    <!-- 评论区 -->
    <div style="min-height: 700px; padding-top: 20px">
      <!-- 发表评论区域 -->
      <div class="comment-input-area">
        <div class="comment-user-info">
          <img :src="currentUser?.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="" class="comment-user-avatar">
          <span class="comment-user-name">{{ currentUser?.name || '游客' }}</span>
        </div>
        <div class="comment-input-wrapper">
          <el-input
              v-model="comment.newComment.content"
              type="textarea"
              :rows="3"
              placeholder="分享您的游玩体验，帮助更多人了解这个景点..."
              maxlength="500"
              show-word-limit
          />
          <div class="comment-input-footer">
            <div class="comment-rating">
              <span class="rating-label">评分：</span>
              <el-rate v-model="comment.newComment.score" :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
            </div>
            <el-button type="primary" @click="submitComment" :loading="comment.submitting">
              发表评论
            </el-button>
          </div>
        </div>
      </div>
      <!-- 评论列表 -->
      <div v-if="comment.commentList.length === 0" style="padding: 50px; text-align: center; color: #666">暂无评论...</div>
      <div v-if="comment.commentList.length > 0" style="padding: 20px; text-align: center">

        <div v-for="item in comment.commentList" :key="item.id">
          <div style="display: flex; grid-gap: 10px; margin: 20px 0; border-bottom: 1px solid #ddd; padding-bottom: 10px">
            <img :src="item.userAvatar" alt="" style="display: block; width: 50px; height: 50px; border-radius: 50%">
            <div style="flex: 1; text-align: left">
              <div style="flex: 1; text-align: left">
                <div style="display: flex; align-items: center;">
                  <span style="margin-right: 10px; font-weight: bold">{{ item.userName }}</span>
                  <el-rate v-model="item.score" disabled allow-half show-score></el-rate>
                </div>
                <!-- 如果是当前用户的评论，显示删除按钮 -->
                <el-button
                    v-if="item.userId === currentUser?.id"
                    type="danger"
                    link
                    size="small"
                    @click="deleteComment(item.id)"
                >
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </div>
              <div style="font-size: 13px; color: #666; margin-bottom: 5px">{{ item.time }}</div>
              <div>{{ item.content }}</div>
            </div>
          </div>
        </div>
        <div style="margin-top: 20px" v-if="comment.total">
          <el-pagination @current-change="loadComment" layout="total, prev, pager, next" :page-size="comment.pageSize" v-model:current-page="comment.pageNum" :total="comment.total" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()

// 当前用户信息
const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')

// 文章数据
const article = reactive({
  id: null,
  userId: null,
  userName: '',
  userAvatar: '',
  title: '',
  description: '',
  cover: '',
  content: '',
  readCount: 0,
  createTime: '',
  updateTime: '',
  status: '',
  recommend: '',
})

//评论数据
const comment = reactive({
  commentList: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  submitting: false,
  newComment: {
    content: '',
    score: 5, // 默认5星
    userId: null,
    scenicId: null
  }
})

// 相关文章
const loading = ref(false)

// 计算属性：是否是作者
const isAuthor = computed(() => {
  return currentUser.id && article.userId && currentUser.id === article.userId
})

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 加载文章详情
const loadArticleDetail = async () => {
  const articleId = router.currentRoute.value.query.id
  if (!articleId) {
    ElMessage.error('文章ID不存在')
    router.back()
    return
  }

  loading.value = true
  try {
    // 加载文章详情
    const response = await request.get(`/article/selectById/${articleId}`)
    if (response.code === '200' && response.data) {
      Object.assign(article, response.data)

      // 增加阅读量
      increaseReadCount()

      // 加载评论
      loadComment()
    } else {
      ElMessage.error(response.msg || '文章不存在')
      router.back()
    }
  } catch (error) {
    console.error('加载文章失败:', error)
    ElMessage.error('加载文章失败')
    router.back()
  } finally {
    loading.value = false
  }
}

// 增加阅读量
const increaseReadCount = async () => {
  try {
    await request.put(`/article/increaseReadCount/${article.id}`)
  } catch (error) {
    console.error('更新阅读量失败:', error)
  }
}

// 加载评论
const loadComment = () => {
  request.get('/articleComment/selectPage', {
    params: {
      pageNum: comment.pageNum,
      pageSize: comment.pageSize,
      articleId: article.id
    }
  }).then(res => {
    if (res.code === '200') {
      comment.commentList = res.data?.list || []
      comment.total = res.data?.total
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 提交评论
const submitComment = async () => {
  // 检查用户是否登录
  if (!currentUser || !currentUser.id) {
    ElMessage.warning('请先登录后再发表评论')
    router.push('/login')
    return
  }

  // 验证评论内容
  if (!comment.newComment.content || comment.newComment.content.trim() === '') {
    ElMessage.warning('评论内容不能为空')
    return
  }

  // 验证评分
  if (!comment.newComment.score || comment.newComment.score < 0.5) {
    ElMessage.warning('请给景点评分')
    return
  }

  comment.submitting = true

  try {
    // 构建评论对象
    const commentData = {
      content: comment.newComment.content.trim(),
      score: comment.newComment.score,
      userId: currentUser.id,
      userName: currentUser.name,
      userAvatar: currentUser.avatar,
      articleId: parseInt(article.id),
      articleTitle: article.title,
      articleCover: article.cover,
      time: new Date().toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
        hour12: false
      }).replace(/\//g, '-')
    }

    console.log('提交评论数据:', commentData)

    // 调用新增接口
    const res = await request.post('/articleComment/add', commentData)

    if (res.code === '200') {
      ElMessage.success('评论发表成功')

      // 清空评论输入框
      comment.newComment.content = ''
      comment.newComment.score = 5

      // 重新加载第一页评论
      comment.pageNum = 1
      await loadComment()
    } else {
      ElMessage.error(res.msg || '评论发表失败')
    }
  } catch (error) {
    console.error('提交评论失败:', error)
    ElMessage.error('评论发表失败，请稍后重试')
  } finally {
    comment.submitting = false
  }
}

// 删除评论
const deleteComment = (id) => {
  ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.delete(`/articleComment/delete/${id}`)

      if (res.code === '200') {
        ElMessage.success('删除成功')
        loadComment()
      } else {
        ElMessage.error(res.msg || '删除失败')
        console.error('删除失败详细:', res)
      }
    } catch (error) {
      console.error('删除评论异常:', error)

      if (error.response) {
        // 服务器返回了错误响应
        console.error('错误状态码:', error.response.status)
        console.error('错误响应头:', error.response.headers)
        console.error('错误响应数据:', error.response.data)
        ElMessage.error(`删除失败: ${error.response.data?.msg || error.response.statusText}`)
      } else if (error.request) {
        // 请求发送了但没有收到响应
        console.error('没有收到响应:', error.request)
        ElMessage.error('服务器无响应，请稍后重试')
      } else {
        // 请求配置出错
        console.error('请求配置错误:', error.message)
        ElMessage.error('请求配置错误: ' + error.message)
      }
    }
  }).catch(() => {
    console.log('用户取消了删除操作')
  })
}

// 编辑文章
const handleEdit = () => {
  router.push(`/h5/articleEdit?id=${article.id}`)
}

// 删除文章
const handleDelete = () => {
  ElMessageBox.confirm(
      '确定要删除这篇文章吗？删除后无法恢复！',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
  ).then(async () => {
    try {
      const response = await request.delete(`/article/delete/${article.id}`)
      if (response.code === '200') {
        ElMessage.success('删除成功')
        router.push('/article-list')
      } else {
        ElMessage.error(response.msg || '删除失败')
      }
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 用户取消
  })
}

// 返回
const goBack = () => {
  router.back()
}

// 页面加载
onMounted(() => {
  loadArticleDetail()
})
</script>

<style scoped>
.article-detail-container {
  max-width: 100%;
  margin: 0 auto;
  padding: 12px;
  padding-bottom: 20px;
  background: #f8f9fc;
  min-height: calc(100vh - 60px);
}

.article-header {
  background: white;
  border-radius: 16px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.article-title {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.4;
  margin-bottom: 16px;
  color: #1e293b;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.author-details {
  display: flex;
  flex-direction: column;
}

.author-name {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 2px;
}

.publish-info {
  font-size: 12px;
  color: #94a3b8;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.article-stats {
  display: flex;
  align-items: center;
  gap: 20px;
}

.read-count {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #666;
  font-size: 14px;
}

.author-actions {
  display: flex;
  gap: 10px;
}

.article-cover {
  margin: 16px 0;
  border-radius: 12px;
  overflow: hidden;
  background: white;
  padding: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.cover-image {
  width: 100%;
  aspect-ratio: 16/9;
  object-fit: cover;
  border-radius: 12px;
}

.article-description {
  font-size: 14px;
  line-height: 1.7;
  color: #475569;
  margin: 16px 0;
  padding: 12px 14px;
  background: #f8f9fa;
  border-radius: 10px;
  border-left: 4px solid #c62f2f;
}

.article-content {
  margin: 20px 0;
  line-height: 1.8;
  font-size: 15px;
  padding: 0 4px;
}

.content-wrapper {
  min-height: 300px;
}

.article-footer {
  margin-top: 50px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}

.article-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.article-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.article-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.article-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

/* 评论输入区域样式 */
.comment-input-area {
  background-color: #f9f9fc;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 30px;
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.02);
}

.comment-user-info {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.comment-user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  margin-right: 10px;
  object-fit: cover;
  border: 2px solid #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.comment-user-name {
  font-weight: 500;
  color: #303133;
}

.comment-input-wrapper {
  background-color: #ffffff;
  border-radius: 8px;
  padding: 15px;
  border: 1px solid #e4e7ed;
}

.comment-input-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px dashed #e4e7ed;
}

.comment-rating {
  display: flex;
  align-items: center;
}

.rating-label {
  margin-right: 10px;
  color: #606266;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .article-detail-container {
    padding: 15px;
  }

  .article-title {
    font-size: 24px;
  }

  .article-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }

  .article-stats {
    width: 100%;
    justify-content: space-between;
  }

  .article-footer {
    flex-direction: column;
    align-items: flex-start;
  }

  .article-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .comment-input-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .comment-rating {
    margin-bottom: 10px;
  }
}
</style>