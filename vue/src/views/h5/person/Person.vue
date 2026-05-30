<template>
  <div class="mobile-person-container">
    <!-- 简洁的顶部标题 -->
    <div class="page-header">
      <el-button class="back-btn" text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <span>个人信息</span>
      <div class="right-placeholder"></div>
    </div>

    <!-- 主要内容卡片 -->
    <div class="profile-card">
      <!-- 头像区域：居中大图 + 上传提示 -->
      <div class="avatar-section">
        <el-upload
            class="avatar-uploader"
            :action="baseUrl + '/files/upload'"
            :show-file-list="false"
            :on-success="handleFileUpload"
        >
          <div class="avatar-wrapper">
            <img v-if="data.user.avatar" :src="data.user.avatar" class="avatar" />
            <div v-else class="avatar-placeholder">
              <el-icon><Plus /></el-icon>
            </div>
            <div class="upload-overlay">
              <el-icon><Camera /></el-icon>
              <span>点击更换</span>
            </div>
          </div>
        </el-upload>
        <p class="upload-hint">支持jpg、png，大小不超过10MB</p>
      </div>

      <!-- 表单信息 -->
      <el-form
          ref="formRef"
          :model="data.user"
          :rules="data.rules"
          label-position="top"
          class="mobile-form"
      >
        <el-form-item prop="username" label="账号">
          <el-input
              :disabled="data.user.id !== undefined"
              v-model="data.user.username"
              placeholder="请输入账号"
              autocomplete="off"
              size="large"
          />
        </el-form-item>

        <el-form-item prop="name" label="姓名">
          <el-input
              v-model="data.user.name"
              placeholder="请输入姓名"
              autocomplete="off"
              size="large"
          />
        </el-form-item>

        <el-form-item prop="account" label="账户余额">
          <div class="balance-display">
            <span class="currency">¥</span>
            <span class="amount">{{ data.user.account || '0.00' }}</span>
          </div>
        </el-form-item>

        <div class="form-actions">
          <el-button type="primary" size="large" @click="update" :loading="submitting">
            保存修改
          </el-button>
        </div>
      </el-form>
    </div>

    <!-- 提示信息卡片（可选） -->
    <div class="info-tip">
      <el-icon><InfoFilled /></el-icon>
      <span>修改姓名后需重新登录生效</span>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import { ArrowLeft, Camera, Plus, InfoFilled } from '@element-plus/icons-vue'

const router = useRouter();
const emit = defineEmits(['updateUser']);

const baseUrl = import.meta.env.VITE_BASE_URL;
const formRef = ref();
const submitting = ref(false);

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  rules: {
    username: [
      { required: true, message: '请输入账号', trigger: 'blur' }
    ]
  }
});

const loadUser = () => {
  request.get(`/user/selectById/` + data.user.id).then(res => {
    data.user = res.data;
    // 存储最新的用户信息
    localStorage.setItem('system-user', JSON.stringify(res.data));
    emit('updateUser');
  });
};
loadUser();

const handleFileUpload = (res) => {
  data.user.avatar = res.data;
  // 可以自动保存头像，或提示用户点击保存按钮
  ElMessage.success('头像上传成功，请点击保存完成修改');
};

const update = () => {
  submitting.value = true;
  request.put('/user/update', data.user).then(res => {
    if (res.code === '200') {
      ElMessage.success('更新成功');
      loadUser();
    } else {
      ElMessage.error(res.msg);
    }
  }).finally(() => {
    submitting.value = false;
  });
};
</script>

<style scoped>
.mobile-person-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 0 0 20px 0;
}

/* 顶部导航栏 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: white;
  border-bottom: 1px solid #edf2f7;
  position: sticky;
  top: 0;
  z-index: 10;
}

.page-header span {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.back-btn {
  padding: 8px;
  font-size: 20px;
  color: #334155;
}

.right-placeholder {
  width: 40px;
}

/* 主卡片 */
.profile-card {
  background: white;
  border-radius: 24px;
  margin: 16px;
  padding: 24px 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

/* 头像区域 */
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 32px;
}

.avatar-uploader {
  cursor: pointer;
}

.avatar-wrapper {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  background: #f1f5f9;
  border: 3px solid white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e2e8f0;
  color: #94a3b8;
  font-size: 32px;
}

.upload-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.5);
  color: white;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 8px 0;
  font-size: 12px;
  opacity: 0;
  transition: opacity 0.2s;
  pointer-events: none;
}

.avatar-wrapper:hover .upload-overlay {
  opacity: 1;
}

@media (max-width: 768px) {
  .upload-overlay {
    opacity: 1;
    background: rgba(0, 0, 0, 0.4);
    padding: 6px 0;
    font-size: 11px;
  }
}

.upload-hint {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 8px;
}

/* 移动端表单 */
.mobile-form {
  width: 100%;
}

:deep(.el-form-item) {
  margin-bottom: 24px;
}

:deep(.el-form-item__label) {
  font-weight: 600;
  color: #334155;
  padding-bottom: 6px;
  font-size: 15px;
}

:deep(.el-input__wrapper) {
  border-radius: 16px;
  padding: 4px 16px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #cbd5e1 inset;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #409eff inset;
}

:deep(.el-input__inner) {
  height: 44px;
  font-size: 15px;
}

.balance-display {
  background: #f1f5f9;
  border-radius: 16px;
  padding: 12px 20px;
  display: inline-flex;
  align-items: baseline;
  gap: 4px;
}

.currency {
  font-size: 18px;
  color: #ef4444;
  font-weight: 600;
}

.amount {
  font-size: 26px;
  color: #ef4444;
  font-weight: 700;
  line-height: 1.2;
}

.form-actions {
  margin-top: 32px;
  text-align: center;
}

.form-actions .el-button {
  width: 100%;
  height: 48px;
  border-radius: 30px;
  font-size: 16px;
  font-weight: 600;
  box-shadow: 0 8px 16px rgba(64, 158, 255, 0.2);
}

/* 提示卡片 */
.info-tip {
  background: #fef9e7;
  margin: 16px;
  padding: 12px 16px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #b45309;
  font-size: 13px;
  border: 1px solid #fde68a;
}

.info-tip .el-icon {
  font-size: 18px;
  flex-shrink: 0;
}

/* 隐藏原有的宽约束 */
.front-container {
  display: none;
}
</style>

<style>
/* 全局覆盖，确保移动端适配 */
@media (max-width: 768px) {
  body {
    background: #f5f7fa;
  }
}
</style>