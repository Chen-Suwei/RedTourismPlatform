<template>
  <div class="user-center-container">
    <!-- 用户信息概览 -->
    <el-card class="user-profile" shadow="hover">
      <div class="profile-content">
        <div class="avatar-section">
          <el-avatar :size="80" :src="userInfo.avatar || '/default-avatar.png'">
            {{ userInfo.name?.charAt(0) || 'U' }}
          </el-avatar>
          <div class="avatar-upload">
            <el-upload
                :action="uploadUrl"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
                :before-upload="beforeAvatarUpload"
            >
              <el-button type="text" size="small">更换头像</el-button>
            </el-upload>
          </div>
        </div>

        <div class="user-info">
          <h2 class="username">{{ userInfo.name || '用户' }}</h2>
          <p class="user-id">ID: {{ userInfo.id }}</p>
          <div class="user-tags">
            <el-tag type="success" size="small">普通用户</el-tag>
          </div>
        </div>

        <div class="user-stats">
          <div class="stat-item">
            <span class="stat-value">¥{{ userInfo.account || '0.00' }}</span>
            <span class="stat-label">余额</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ articleCount }}</span>
            <span class="stat-label">文章</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">15</span>
            <span class="stat-label">收藏</span>
          </div>
        </div>

        <div class="quick-actions">
          <el-button type="primary" @click="goToRecharge">
            <el-icon><Wallet /></el-icon>
            立即充值
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 功能卡片网格 -->
    <div class="function-grid">
      <!-- 账户相关 -->
      <el-card class="function-card" shadow="hover">
        <template #header>
          <div class="function-header">
            <el-icon class="function-icon account"><User /></el-icon>
            <span>账户管理</span>
          </div>
        </template>
        <div class="function-items">
          <div class="function-item" @click="goToPerson">
            <el-icon><User /></el-icon>
            <span>个人信息</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="function-item" @click="goToPassword">
            <el-icon><Lock /></el-icon>
            <span>修改密码</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="function-item" @click="goToRecharge">
            <el-icon><Wallet /></el-icon>
            <span>账户充值</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </el-card>

      <!-- 内容相关 -->
      <el-card class="function-card" shadow="hover">
        <template #header>
          <div class="function-header">
            <el-icon class="function-icon content"><Document /></el-icon>
            <span>我的内容</span>
          </div>
        </template>
        <div class="function-items">
          <div class="function-item" @click="goToMyArticles">
            <el-icon><EditPen /></el-icon>
            <span>我的文章</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="function-item" @click="goToCollect">
            <el-icon><Star /></el-icon>
            <span>我的收藏</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="function-item" @click="goToDrafts">
            <el-icon><Folder /></el-icon>
            <span>草稿箱</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="function-item" @click="goToMyRoutes">
            <el-icon><MapLocation /></el-icon>
            <span>我的路线</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </el-card>

      <!-- 交易相关 -->
      <el-card class="function-card" shadow="hover">
        <template #header>
          <div class="function-header">
            <el-icon class="function-icon transaction"><ShoppingCart /></el-icon>
            <span>交易管理</span>
          </div>
        </template>
        <div class="function-items">
          <div class="function-item" @click="goToOrders">
            <el-icon><List /></el-icon>
            <span>我的订单</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="function-item" @click="goToRechargeRecords">
            <el-icon><Coin /></el-icon>
            <span>充值记录</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="function-item" @click="goToBills">
            <el-icon><Money /></el-icon>
            <span>账单明细</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </el-card>

      <!-- 系统相关 -->
      <el-card class="function-card" shadow="hover">
        <template #header>
          <div class="function-header">
            <el-icon class="function-icon system"><Setting /></el-icon>
            <span>系统设置</span>
          </div>
        </template>
        <div class="function-items">
          <div class="function-item" @click="goToAddress">
            <el-icon><Location /></el-icon>
            <span>收货地址</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="function-item" @click="goToMessage">
            <el-icon><Bell /></el-icon>
            <span>消息通知</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="function-item" @click="goToFeedback">
            <el-icon><ChatDotRound /></el-icon>
            <span>意见反馈</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </el-card>

      <!-- 快捷入口 -->
      <el-card class="function-card quick-entrance" shadow="hover">
        <template #header>
          <div class="function-header">
            <el-icon class="function-icon quick" ><MagicStick /></el-icon>
            <span>快捷入口</span>
          </div>
        </template>
        <div class="quick-buttons">
          <el-button type="primary" @click="gotoArticleEdit">
            <el-icon><EditPen /></el-icon>
            写文章
          </el-button>
          <el-button type="success" @click="goToVip">
            <el-icon><Medal /></el-icon>
            升级VIP
          </el-button>
          <el-button type="warning" @click="goToTask">
            <el-icon><Flag /></el-icon>
            每日任务
          </el-button>
          <el-button type="info" @click="goToHelp">
            <el-icon><QuestionFilled /></el-icon>
            帮助中心
          </el-button>
        </div>
      </el-card>

      <!-- 最近活动 -->
      <el-card class="function-card activity" shadow="hover">
        <template #header>
          <div class="function-header">
            <el-icon class="function-icon activity"><Clock /></el-icon>
            <span>最近活动</span>
          </div>
        </template>
        <div class="activity-list">
          <div class="activity-item">
            <div class="activity-icon">
              <el-icon><EditPen /></el-icon>
            </div>
            <div class="activity-content">
              <p>发布了文章《钢铁与荣耀的殿堂：军博一日穿越记》</p>
              <span class="activity-time">2小时前</span>
            </div>
          </div>

        </div>
      </el-card>
    </div>

    <!-- 底部安全提醒 -->
    <el-card class="security-tips" shadow="hover">
      <div class="tips-content">
        <el-icon color="#e6a23c"><Warning /></el-icon>
        <div class="tips-text">
          <p>安全提醒：请妥善保管您的账户信息，定期修改密码，不要将密码透露给他人。</p>
          <p class="tips-links">
            <el-link type="primary" @click="goToSecurity">账户安全设置</el-link>
            <el-divider direction="vertical" />
            <el-link type="primary" @click="goToPrivacy">隐私政策</el-link>
          </p>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import request from '@/utils/request'

const router = useRouter()
const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'

// 用户信息
const userInfo = reactive({
  id: '',
  name: '',
  avatar: '',
  account: '0.00'
})

// 文章数量
const articleCount = ref(0)

// 加载用户信息
const loadUserInfo = () => {
  const storedUser = JSON.parse(localStorage.getItem('system-user') || '{}')
  Object.assign(userInfo, storedUser)

  // 加载文章数量
  loadArticleCount()
}

// 加载文章数量
const loadArticleCount = async () => {
  try {
    const response = await request.get('/article/selectPage', {
      params: {
        userId: userInfo.id,
        pageSize: 1
      }
    })
    if (response.code === '200') {
      articleCount.value = response.data?.total || 0
    }
  } catch (error) {
    console.error('加载文章数量失败:', error)
  }
}

// 头像上传
const handleAvatarSuccess = (response) => {
  if (response.code === 200) {
    userInfo.avatar = response.data
    // 更新本地存储的用户信息
    const storedUser = JSON.parse(localStorage.getItem('system-user') || '{}')
    storedUser.avatar = response.data
    localStorage.setItem('system-user', JSON.stringify(storedUser))
    ElMessage.success('头像上传成功')
  }
}

const beforeAvatarUpload = (file) => {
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

// 导航函数
const goToPerson = () => {
  router.push('/front/person')
}

const goToPassword = () => {
  router.push('/front/password')
}

const goToRecharge = () => {
  router.push('/front/userRecharge')
}

const goToCollect = () => {
  router.push('/front/userCollect')
}

const goToMyArticles = () => {
  router.push('/front/myArticles')
}

const goToMyRoutes = () => {
  router.push('/front/myRoutes')
}

const goToOrders = () => {
  router.push('/front/orders')
}

const gotoArticleEdit = () => {
  router.push('/front/articleEdit')
}

// 其他页面（示例）
const goToDrafts = () => {
  ElMessage.info('草稿箱功能开发中...')
}

const goToRechargeRecords = () => {
  router.push('/front/userRecharge')
}

const goToBills = () => {
  ElMessage.info('账单明细功能开发中...')
}

const goToAddress = () => {
  router.push('/front/address')
}

const goToMessage = () => {
  ElMessage.info('消息通知功能开发中...')
}

const goToFeedback = () => {
  ElMessage.info('意见反馈功能开发中...')
}

const goToVip = () => {
  ElMessage.info('VIP升级功能开发中...')
}

const goToTask = () => {
  ElMessage.info('每日任务功能开发中...')
}

const goToHelp = () => {
  ElMessage.info('帮助中心功能开发中...')
}

const goToSecurity = () => {
  ElMessage.info('账户安全设置功能开发中...')
}

const goToPrivacy = () => {
  ElMessage.info('隐私政策功能开发中...')
}

// 页面加载
onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.user-center-container {
  padding: 20px;
  background: #FFFBF7;
  min-height: calc(100vh - 60px);
}

.user-profile {
  margin-bottom: 20px;
  border-radius: 12px;
}

.profile-content {
  display: flex;
  align-items: center;
  gap: 30px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.avatar-upload .el-button {
  color: #409eff;
}

.user-info {
  flex: 1;
}

.username {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.user-id {
  margin: 0 0 15px 0;
  font-size: 14px;
  color: #909399;
}

.user-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.user-stats {
  display: flex;
  gap: 30px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 10px 15px;
  background: #f8f9fa;
  border-radius: 8px;
  min-width: 80px;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #409eff;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 13px;
  color: #606266;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.function-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.function-card {
  border-radius: 12px;
  transition: all 0.3s;
  cursor: pointer;
}

.function-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.function-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.function-icon {
  font-size: 20px;
  padding: 8px;
  border-radius: 8px;
}

.function-icon.account {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.function-icon.content {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.function-icon.transaction {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.function-icon.system {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: white;
}

.function-icon.quick {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
  color: white;
}

.function-icon.activity {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  color: #666;
}

.function-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.function-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  transition: all 0.2s;
  cursor: pointer;
}

.function-item:hover {
  background: #f5f7fa;
}

.function-item .el-icon:first-child {
  font-size: 18px;
  color: #409eff;
  width: 24px;
}

.function-item span {
  flex: 1;
  font-size: 14px;
  color: #606266;
}

.function-item .arrow {
  color: #c0c4cc;
  font-size: 14px;
}

.function-item .badge {
  margin-left: auto;
}

.quick-entrance .quick-buttons {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.quick-entrance .el-button {
  justify-content: flex-start;
  padding-left: 20px;
}

.quick-entrance .el-button .el-icon {
  margin-right: 10px;
  font-size: 16px;
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.activity-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 10px;
  border-radius: 8px;
  transition: all 0.2s;
}

.activity-item:hover {
  background: #f5f7fa;
}

.activity-icon {
  width: 36px;
  height: 36px;
  background: #f0f9ff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #409eff;
}

.activity-content {
  flex: 1;
}

.activity-content p {
  margin: 0 0 5px 0;
  font-size: 14px;
  color: #303133;
}

.activity-time {
  font-size: 12px;
  color: #909399;
}

.security-tips {
  margin-top: 20px;
  border-radius: 12px;
  background: linear-gradient(135deg, #fff9c4 0%, #ffeaa7 100%);
  border: none;
}

.tips-content {
  display: flex;
  align-items: flex-start;
  gap: 15px;
}

.tips-content .el-icon {
  font-size: 24px;
  flex-shrink: 0;
  margin-top: 2px;
}

.tips-text p {
  margin: 0 0 10px 0;
  color: #666;
  font-size: 14px;
}

.tips-links {
  display: flex;
  align-items: center;
  gap: 5px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .user-center-container {
    padding: 10px;
  }

  .profile-content {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }

  .user-stats {
    justify-content: center;
    flex-wrap: wrap;
  }

  .function-grid {
    grid-template-columns: 1fr;
  }

  .function-card {
    min-width: auto;
  }

  .quick-buttons .el-button {
    width: 100%;
  }
}

@media (min-width: 769px) and (max-width: 1200px) {
  .function-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>