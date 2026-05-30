<template>
  <div class="my-articles-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span class="header-title">我的文章</span>
          <div class="header-actions">
            <el-button type="primary" @click="gotoArticleEdit">
              <el-icon><Plus /></el-icon>
              写文章
            </el-button>
            <el-button @click="refresh">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索和筛选 -->
      <div class="search-filter">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-input
                v-model="searchParams.title"
                placeholder="搜索文章标题"
                clearable
                @keyup.enter="handleSearch"
                @clear="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-select
                v-model="searchParams.status"
                placeholder="文章状态"
                clearable
                @change="handleSearch"
            >
              <el-option label="全部" value="" />
              <el-option label="待审核" value="待审核" />
              <el-option label="已发布" value="已发布" />
              <el-option label="草稿" value="草稿" />
              <el-option label="已下架" value="已下架" />
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-select
                v-model="searchParams.recommend"
                placeholder="推荐状态"
                clearable
                @change="handleSearch"
            >
              <el-option label="全部" value="" />
              <el-option label="推荐" value="是" />
              <el-option label="不推荐" value="否" />
            </el-select>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <div class="date-range">
              <el-date-picker
                  v-model="dateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  @change="handleDateChange"
              />
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 文章列表 -->
      <div class="article-list">
        <el-empty
            v-if="articleList.length === 0 && !loading"
            description="暂无文章"
            :image-size="200"
        >
          <template #description>
            <p>您还没有发表过文章</p>
            <el-button type="primary" @click="gotoArticleEdit">开始创作</el-button>
          </template>
        </el-empty>

        <div v-else class="articles-container">
          <el-row :gutter="20">
            <el-col
                v-for="article in articleList"
                :key="article.id"
                :xs="24"
                :sm="12"
                :md="8"
                :lg="6"
                class="article-col"
            >
              <el-card class="article-card" shadow="hover">
                <!-- 封面 -->
                <div class="article-cover" @click="viewArticle(article.id)">
                  <el-image
                      :src="article.cover || '/default-cover.jpg'"
                      class="cover-image"
                      fit="cover"
                      :preview-src-list="[article.cover]"
                  >
                    <template #error>
                      <div class="cover-error">
                        <el-icon><Picture /></el-icon>
                        <span>暂无封面</span>
                      </div>
                    </template>
                  </el-image>
                  <div class="article-status">
                    <el-tag
                        :type="getStatusType(article.status)"
                        size="small"
                        class="status-tag"
                    >
                      {{ article.status }}
                    </el-tag>
                    <el-tag
                        v-if="article.recommend === '是'"
                        type="warning"
                        size="small"
                        class="recommend-tag"
                    >
                      推荐
                    </el-tag>
                  </div>
                </div>

                <!-- 内容 -->
                <div class="article-content">
                  <h3 class="article-title" @click="viewArticle(article.id)">
                    {{ article.title }}
                  </h3>

                  <p class="article-desc">
                    {{ article.description || '暂无描述' }}
                  </p>

                  <div class="article-meta">
                    <div class="meta-item">
                      <el-icon><View /></el-icon>
                      <span>{{ article.readCount || 0 }} 阅读</span>
                    </div>
                    <div class="meta-item">
                      <el-icon><Clock /></el-icon>
                      <span>{{ formatTime(article.createTime) }}</span>
                    </div>
                  </div>

                  <!-- 操作按钮 -->
                  <div class="article-actions">
                    <el-button
                        type="primary"
                        size="small"
                        @click="viewArticle(article.id)"
                    >
                      <el-icon><View /></el-icon>
                      查看
                    </el-button>
                    <el-button
                        type="success"
                        size="small"
                        @click="editArticle(article.id)"
                        :disabled="article.status === '已下架'"
                    >
                      <el-icon><Edit /></el-icon>
                      编辑
                    </el-button>
                    <el-button
                        type="danger"
                        size="small"
                        @click="deleteArticle(article)"
                    >
                      <el-icon><Delete /></el-icon>
                      删除
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 分页 -->
          <div v-if="total > pageSize" class="pagination">
            <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[12, 24, 36, 48]"
                :total="total"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </div>

      <!-- 加载中 -->
      <div v-if="loading" class="loading">
        <el-skeleton :rows="6" animated />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Refresh,
  Search,
  View,
  Edit,
  Delete,
  Clock,
  Picture
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

// 当前用户信息
const currentUser = JSON.parse(localStorage.getItem('system-user') || '{}')

// 文章列表数据
const articleList = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)

// 搜索参数
const searchParams = reactive({
  userId: currentUser.id,
  title: '',
  status: '',
  recommend: '',
  startDate: '',
  endDate: ''
})

// 日期范围
const dateRange = ref([])

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

// 获取状态标签类型
const getStatusType = (status) => {
  const types = {
    '待审核': 'info',
    '已发布': 'success',
    '草稿': 'warning',
    '已下架': 'danger'
  }
  return types[status] || 'info'
}

// 加载文章列表
const loadArticles = async () => {
  loading.value = true

  try {
    const params = {
      ...searchParams,
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }

    // 清理空参数
    Object.keys(params).forEach(key => {
      if (params[key] === '' || params[key] === undefined) {
        delete params[key]
      }
    })

    const response = await request.get('/article/selectPage', { params })

    if (response.code === '200') {
      articleList.value = response.data?.list || []
      total.value = response.data?.total || 0
    } else {
      ElMessage.error(response.msg || '加载失败')
    }
  } catch (error) {
    console.error('加载文章失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadArticles()
}

// 日期范围变化
const handleDateChange = (dates) => {
  if (dates && dates.length === 2) {
    searchParams.startDate = formatTime(dates[0])
    searchParams.endDate = formatTime(dates[1])
  } else {
    searchParams.startDate = ''
    searchParams.endDate = ''
  }
  handleSearch()
}

// 分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
  loadArticles()
}

// 当前页变化
const handleCurrentChange = (page) => {
  currentPage.value = page
  loadArticles()
}

// 刷新
const refresh = () => {
  loadArticles()
}

// 查看文章
const viewArticle = (id) => {
  router.push(`/front/articleDetail?id=${id}`)
}

// 编辑文章
const editArticle = (id) => {
  router.push(`/front/articleEdit?id=${id}`)
}

// 删除文章
const deleteArticle = (article) => {
  ElMessageBox.confirm(
      `确定要删除文章《${article.title}》吗？删除后无法恢复！`,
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
        loadArticles()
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

// 跳转到编辑页面
const gotoArticleEdit = () => {
  router.push('/article-edit')
}

// 页面加载
onMounted(() => {
  loadArticles()
})
</script>

<style scoped>
.my-articles-container {
  padding: 20px;
  background: #F8F2EB;
  min-height: calc(100vh - 60px);
}

.box-card {
  min-height: calc(100vh - 100px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.search-filter {
  margin-bottom: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 6px;
}

.article-list {
  min-height: 400px;
}

.articles-container {
  padding: 10px 0;
}

.article-col {
  margin-bottom: 20px;
}

.article-card {
  height: 100%;
  transition: all 0.3s;
  border-radius: 8px;
  overflow: hidden;
}

.article-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.1);
}

.article-cover {
  position: relative;
  height: 180px;
  cursor: pointer;
  overflow: hidden;
  border-radius: 6px 6px 0 0;
}

.cover-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s;
}

.article-card:hover .cover-image {
  transform: scale(1.05);
}

.cover-error {
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.cover-error .el-icon {
  font-size: 48px;
  margin-bottom: 8px;
}

.article-status {
  position: absolute;
  top: 10px;
  right: 10px;
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.status-tag,
.recommend-tag {
  opacity: 0.9;
}

.article-content {
  padding: 15px;
}

.article-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 10px;
  line-height: 1.4;
  color: #303133;
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.article-title:hover {
  color: #c62f2f;
}

.article-desc {
  font-size: 14px;
  color: #606266;
  margin-bottom: 15px;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  min-height: 42px;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  font-size: 12px;
  color: #909399;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.article-actions {
  display: flex;
  justify-content: space-between;
  gap: 5px;
}

.article-actions .el-button {
  flex: 1;
}

.pagination {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

.loading {
  padding: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .my-articles-container {
    padding: 10px;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .header-actions {
    width: 100%;
    justify-content: space-between;
  }

  .search-filter {
    padding: 15px;
  }

  .article-cover {
    height: 150px;
  }

  .article-actions {
    flex-direction: column;
    gap: 8px;
  }

  .article-actions .el-button {
    width: 100%;
  }
}
</style>