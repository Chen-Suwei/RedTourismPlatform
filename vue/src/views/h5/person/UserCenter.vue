<template>
  <div class="user-center-container-mobile">
    <!-- 顶部：用户概要卡片 -->
    <div class="profile-card">
      <div class="profile-header">
        <div class="avatar-wrapper">
          <el-avatar :size="64" :src="userInfo.avatar || '/default-avatar.png'">
            {{ userInfo.name?.charAt(0) || 'U' }}
          </el-avatar>
          <div class="upload-tip">
            <el-upload
                :action="uploadUrl"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
                :before-upload="beforeAvatarUpload"
            >
              <el-button type="text" size="small">换</el-button>
            </el-upload>
          </div>
        </div>
        <div class="user-base">
          <h2 class="user-name">{{ userInfo.name || '用户' }}</h2>
          <p class="user-id">ID: {{ userInfo.id }}</p>
          <el-tag type="success" size="small" effect="light">普通用户</el-tag>
        </div>
      </div>

      <div class="stats-row">
        <div class="stat-cell">
          <span class="stat-num">¥{{ userInfo.account || '0.00' }}</span>
          <span class="stat-label">余额</span>
        </div>
        <div class="stat-cell">
          <span class="stat-num">{{ articleCount }}</span>
          <span class="stat-label">文章</span>
        </div>
        <div class="stat-cell">
          <span class="stat-num">15</span>
          <span class="stat-label">收藏</span>
        </div>
        <div class="stat-cell recharge-cell">
          <el-button type="primary" size="small" round @click="goToRecharge">
            <el-icon><Wallet /></el-icon>充值
          </el-button>
        </div>
      </div>
    </div>

    <!-- 功能网格：垂直列表形式（移动端最佳） -->
    <div class="functions-list">

      <!-- 账户管理区块 -->
      <div class="function-block">
        <div class="block-title">
          <el-icon class="title-icon" color="#667eea"><User /></el-icon>
          <span>账户管理</span>
        </div>
        <div class="block-items">
          <div class="list-item" @click="goToPerson">
            <div class="item-left"><el-icon><User /></el-icon><span>个人信息</span></div>
            <el-icon class="item-arrow"><ArrowRight /></el-icon>
          </div>
          <div class="list-item" @click="goToPassword">
            <div class="item-left"><el-icon><Lock /></el-icon><span>修改密码</span></div>
            <el-icon class="item-arrow"><ArrowRight /></el-icon>
          </div>
          <div class="list-item" @click="goToRecharge">
            <div class="item-left"><el-icon><Wallet /></el-icon><span>账户充值</span></div>
            <el-icon class="item-arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <!-- 我的内容区块 -->
      <div class="function-block">
        <div class="block-title">
          <el-icon class="title-icon" color="#f5576c"><Document /></el-icon>
          <span>我的内容</span>
        </div>
        <div class="block-items">
          <div class="list-item" @click="goToMyArticles">
            <div class="item-left"><el-icon><EditPen /></el-icon><span>我的文章</span></div>
            <el-icon class="item-arrow"><ArrowRight /></el-icon>
          </div>
          <div class="list-item" @click="goToCollect">
            <div class="item-left"><el-icon><Star /></el-icon><span>我的收藏</span></div>
            <el-icon class="item-arrow"><ArrowRight /></el-icon>
          </div>
          <div class="list-item" @click="goToDrafts">
            <div class="item-left"><el-icon><Folder /></el-icon><span>草稿箱</span></div>
            <el-icon class="item-arrow"><ArrowRight /></el-icon>
          </div>
          <div class="list-item" @click="goToMyRoutes">
            <div class="item-left"><el-icon><MapLocation /></el-icon><span>我的路线</span></div>
            <el-icon class="item-arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <!-- 交易管理区块 -->
      <div class="function-block">
        <div class="block-title">
          <el-icon class="title-icon" color="#4facfe"><ShoppingCart /></el-icon>
          <span>交易管理</span>
        </div>
        <div class="block-items">
          <div class="list-item" @click="goToOrders">
            <div class="item-left"><el-icon><List /></el-icon><span>我的订单</span></div>
            <el-icon class="item-arrow"><ArrowRight /></el-icon>
          </div>
          <div class="list-item" @click="goToRechargeRecords">
            <div class="item-left"><el-icon><Coin /></el-icon><span>充值记录</span></div>
            <el-icon class="item-arrow"><ArrowRight /></el-icon>
          </div>
          <div class="list-item" @click="goToBills">
            <div class="item-left"><el-icon><Money /></el-icon><span>账单明细</span></div>
            <el-icon class="item-arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <!-- 系统设置区块 -->
      <div class="function-block">
        <div class="block-title">
          <el-icon class="title-icon" color="#43e97b"><Setting /></el-icon>
          <span>系统设置</span>
        </div>
        <div class="block-items">
          <div class="list-item" @click="goToAddress">
            <div class="item-left"><el-icon><Location /></el-icon><span>收货地址</span></div>
            <el-icon class="item-arrow"><ArrowRight /></el-icon>
          </div>
          <div class="list-item" @click="goToMessage">
            <div class="item-left"><el-icon><Bell /></el-icon><span>消息通知</span></div>
            <el-icon class="item-arrow"><ArrowRight /></el-icon>
          </div>
          <div class="list-item" @click="goToFeedback">
            <div class="item-left"><el-icon><ChatDotRound /></el-icon><span>意见反馈</span></div>
            <el-icon class="item-arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <!-- 快捷入口区块 (按钮横向滚动) -->
      <div class="function-block quick-block">
        <div class="block-title">
          <el-icon class="title-icon" color="#fa709a"><MagicStick /></el-icon>
          <span>快捷入口</span>
        </div>
        <div class="quick-scroll">
          <el-button type="primary" plain round size="small" @click="gotoArticleEdit">
            <el-icon><EditPen /></el-icon>写文章
          </el-button>
          <el-button type="success" plain round size="small" @click="goToVip">
            <el-icon><Medal /></el-icon>升级VIP
          </el-button>
          <el-button type="warning" plain round size="small" @click="goToTask">
            <el-icon><Flag /></el-icon>每日任务
          </el-button>
          <el-button type="info" plain round size="small" @click="goToHelp">
            <el-icon><QuestionFilled /></el-icon>帮助
          </el-button>
        </div>
      </div>

      <!-- 最近活动区块 -->
      <div class="function-block">
        <div class="block-title">
          <el-icon class="title-icon" color="#a8edea"><Clock /></el-icon>
          <span>最近活动</span>
        </div>
        <div class="activity-item">
          <div class="activity-icon"><el-icon><EditPen /></el-icon></div>
          <div class="activity-content">
            <p>发布了文章《钢铁与荣耀的殿堂：军博一日穿越记》</p>
            <span class="activity-time">2小时前</span>
          </div>
        </div>
        <!-- 可增加更多活动条目 -->
      </div>

      <!-- 底部安全提醒卡片 -->
      <div class="security-block">
        <el-icon color="#e6a23c" size="20"><Warning /></el-icon>
        <div class="security-text">
          <span>安全提醒：请妥善保管您的账户信息，定期修改密码。</span>
          <div class="security-links">
            <el-link type="primary" @click="goToSecurity">安全设置</el-link>
            <el-divider direction="vertical" />
            <el-link type="primary" @click="goToPrivacy">隐私政策</el-link>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'

const userInfo = reactive({
  id: '',
  name: '',
  avatar: '',
  account: '0.00'
})

const articleCount = ref(0)

const loadUserInfo = () => {
  const storedUser = JSON.parse(localStorage.getItem('system-user') || '{}')
  Object.assign(userInfo, storedUser)
  loadArticleCount()
}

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

const handleAvatarSuccess = (response) => {
  if (response.code === 200) {
    userInfo.avatar = response.data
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

// 导航函数（与之前保持一致）
const goToPerson = () => router.push('/h5/person')
const goToPassword = () => router.push('/h5/password')
const goToRecharge = () => router.push('/h5/userRecharge')
const goToCollect = () => router.push('/h5/userCollect')
const goToMyArticles = () => router.push('/h5/myArticles')
const goToMyRoutes = () => router.push('/h5/myRoutes')
const goToOrders = () => router.push('/h5/orders')
const gotoArticleEdit = () => router.push('/h5/articleEdit')
const goToDrafts = () => ElMessage.info('草稿箱功能开发中...')
const goToRechargeRecords = () => router.push('/h5/userRecharge')
const goToBills = () => ElMessage.info('账单明细功能开发中...')
const goToAddress = () => ElMessage.info('收货地址功能开发中...')
const goToMessage = () => ElMessage.info('消息通知功能开发中...')
const goToFeedback = () => ElMessage.info('意见反馈功能开发中...')
const goToVip = () => ElMessage.info('VIP升级功能开发中...')
const goToTask = () => ElMessage.info('每日任务功能开发中...')
const goToHelp = () => ElMessage.info('帮助中心功能开发中...')
const goToSecurity = () => ElMessage.info('账户安全设置功能开发中...')
const goToPrivacy = () => ElMessage.info('隐私政策功能开发中...')

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
/* 移动端专属样式 */
.user-center-container-mobile {
  background: #f8f9fc;
  min-height: 100vh;
  padding: 12px 12px 24px;
  box-sizing: border-box;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
}

/* 顶部概要卡片 */
.profile-card {
  background: white;
  border-radius: 24px;
  padding: 20px 16px;
  margin-bottom: 16px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 18px;
}

.avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.upload-tip {
  position: absolute;
  bottom: -4px;
  right: -4px;
  background: white;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.upload-tip .el-button {
  padding: 4px 6px;
  font-size: 12px;
  color: #409eff;
  min-height: auto;
}

.user-base {
  flex: 1;
}

.user-name {
  margin: 0 0 4px;
  font-size: 20px;
  font-weight: 600;
  color: #1e293b;
}

.user-id {
  margin: 0 0 6px;
  font-size: 12px;
  color: #64748b;
}

.stats-row {
  display: flex;
  align-items: center;
  justify-content: space-around;
  background: #f1f5f9;
  border-radius: 40px;
  padding: 8px 4px;
}

.stat-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 60px;
}

.stat-num {
  font-weight: 700;
  font-size: 18px;
  color: #1e293b;
  line-height: 1.3;
}

.stat-label {
  font-size: 11px;
  color: #64748b;
  transform: scale(0.9);
}

.recharge-cell .el-button {
  padding: 6px 12px;
  font-size: 12px;
}

/* 功能区块 */
.functions-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.function-block {
  background: white;
  border-radius: 24px;
  padding: 16px 12px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.02);
}

.block-title {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-bottom: 12px;
  margin-bottom: 4px;
  border-bottom: 1px solid #f1f5f9;
  font-weight: 600;
  font-size: 16px;
  color: #1e293b;
}

.title-icon {
  font-size: 20px;
  background: #f1f5f9;
  padding: 6px;
  border-radius: 12px;
}

.block-items {
  display: flex;
  flex-direction: column;
}

.list-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 8px;
  border-radius: 16px;
  transition: background 0.2s;
  cursor: pointer;
}

.list-item:active {
  background: #f1f5f9;
}

.item-left {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: #334155;
}

.item-left .el-icon {
  font-size: 18px;
  color: #64748b;
}

.item-arrow {
  font-size: 14px;
  color: #94a3b8;
}

/* 快捷入口横向滚动 */
.quick-scroll {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding: 8px 4px 4px;
  scrollbar-width: none;
  -webkit-overflow-scrolling: touch;
}

.quick-scroll::-webkit-scrollbar {
  display: none;
}

.quick-scroll .el-button {
  flex-shrink: 0;
  padding: 8px 14px;
  font-size: 12px;
  border-radius: 40px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  color: #334155;
}

.quick-scroll .el-button i {
  margin-right: 4px;
}

/* 最近活动条目 */
.activity-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f1f5f9;
}

.activity-item:last-child {
  border-bottom: none;
}

.activity-icon {
  width: 40px;
  height: 40px;
  background: #f0f9ff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #409eff;
  flex-shrink: 0;
}

.activity-content {
  flex: 1;
}

.activity-content p {
  margin: 0 0 4px;
  font-size: 13px;
  color: #1e293b;
  line-height: 1.4;
}

.activity-time {
  font-size: 11px;
  color: #94a3b8;
}

/* 安全提醒卡片 */
.security-block {
  background: linear-gradient(135deg, #fff9db 0%, #fff3bf 100%);
  border-radius: 20px;
  padding: 16px;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-top: 8px;
}

.security-text {
  flex: 1;
  font-size: 13px;
  color: #3b3b3b;
  line-height: 1.5;
}

.security-links {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.security-links .el-link {
  font-size: 12px;
}

/* 隐藏原网格布局，完全使用移动端线性布局 */
.function-grid,
.user-profile,
.security-tips {
  display: none;
}

/* 调整上传按钮文本大小 */
.avatar-upload .el-button {
  font-size: 12px;
}
</style>