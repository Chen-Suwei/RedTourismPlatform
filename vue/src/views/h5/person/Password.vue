<template>
  <div class="mobile-password-container">
    <!-- 顶部导航栏 -->
    <div class="page-header">
      <el-button class="back-btn" text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <span>修改密码</span>
      <div class="right-placeholder"></div>
    </div>

    <!-- 密码修改卡片 -->
    <div class="password-card">
      <!-- 提示信息 -->
      <div class="security-tip">
        <el-icon><Lock /></el-icon>
        <span>为了账户安全，请设置强度较高的密码</span>
      </div>

      <!-- 密码表单 -->
      <el-form
          ref="formRef"
          :model="data.user"
          :rules="data.rules"
          label-position="top"
          class="mobile-form"
      >
        <el-form-item prop="password" label="原密码">
          <el-input
              v-model="data.user.password"
              placeholder="请输入原密码"
              autocomplete="off"
              show-password
              size="large"
              prefix-icon="Lock"
          />
        </el-form-item>

        <el-form-item prop="newPassword" label="新密码">
          <el-input
              v-model="data.user.newPassword"
              placeholder="6-20位字符，区分大小写"
              autocomplete="off"
              show-password
              size="large"
              prefix-icon="Key"
          />
          <!-- 密码强度提示（可选） -->
          <div class="password-strength" v-if="data.user.newPassword">
            <div class="strength-bar" :class="strengthClass"></div>
            <span class="strength-text">{{ strengthText }}</span>
          </div>
        </el-form-item>

        <el-form-item prop="confirmPassword" label="确认新密码">
          <el-input
              v-model="data.user.confirmPassword"
              placeholder="请再次输入新密码"
              autocomplete="off"
              show-password
              size="large"
              prefix-icon="Check"
          />
        </el-form-item>

        <div class="form-actions">
          <el-button type="primary" size="large" @click="updatePassword" :loading="submitting">
            确认修改
          </el-button>
        </div>
      </el-form>
    </div>

    <!-- 安全提醒卡片 -->
    <div class="safety-card">
      <el-icon><InfoFilled /></el-icon>
      <div class="safety-text">
        <p class="safety-title">密码安全建议：</p>
        <ul>
          <li>使用字母、数字和符号的组合</li>
          <li>避免使用生日、手机号等常见信息</li>
          <li>定期更换密码，保障账户安全</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from "vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import { useRouter } from "vue-router";
import { ArrowLeft, Lock, Key, Check, InfoFilled } from '@element-plus/icons-vue'

const router = useRouter();
const formRef = ref();
const submitting = ref(false);

const data = reactive({
  user: {
    ...JSON.parse(localStorage.getItem('system-user') || '{}'),
    password: '',
    newPassword: '',
    confirmPassword: ''
  },
  rules: {
    password: [
      { required: true, message: '请输入原密码', trigger: 'blur' },
      { min: 6, max: 20, message: '密码长度应为6-20位', trigger: 'blur' }
    ],
    newPassword: [
      { required: true, message: '请输入新密码', trigger: 'blur' },
      { min: 6, max: 20, message: '密码长度应为6-20位', trigger: 'blur' },
      {
        validator: (rule, value, callback) => {
          if (value && value === data.user.password) {
            callback(new Error('新密码不能与原密码相同'));
          } else {
            callback();
          }
        },
        trigger: 'blur'
      }
    ],
    confirmPassword: [
      { required: true, message: '请确认新密码', trigger: 'blur' },
      {
        validator: (rule, value, callback) => {
          if (value !== data.user.newPassword) {
            callback(new Error('两次输入的密码不一致'));
          } else {
            callback();
          }
        },
        trigger: ['blur', 'change']
      }
    ],
  }
});

// 密码强度计算（简单示例）
const strengthClass = computed(() => {
  const pwd = data.user.newPassword || '';
  if (!pwd) return '';
  let strength = 0;
  if (pwd.length >= 8) strength++;
  if (/[A-Z]/.test(pwd)) strength++;
  if (/[0-9]/.test(pwd)) strength++;
  if (/[^A-Za-z0-9]/.test(pwd)) strength++;

  if (strength <= 1) return 'weak';
  if (strength <= 2) return 'medium';
  return 'strong';
});

const strengthText = computed(() => {
  const map = {
    'weak': '弱',
    'medium': '中',
    'strong': '强'
  };
  return map[strengthClass.value] || '';
});

const updatePassword = async () => {
  if (!formRef.value) return;

  try {
    await formRef.value.validate();

    submitting.value = true;
    request.put('/updatePassword', data.user).then(res => {
      if (res.code === '200') {
        ElMessage.success('密码修改成功，请重新登录');
        logout();
      } else {
        ElMessage.error(res.msg || '修改失败');
      }
    }).finally(() => {
      submitting.value = false;
    });
  } catch (error) {
    console.log('验证失败:', error);
  }
};

const logout = () => {
  localStorage.removeItem('system-user');
  router.push('/login');
};
</script>

<style scoped>
.mobile-password-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 0 0 24px 0;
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
.password-card {
  background: white;
  border-radius: 24px;
  margin: 16px;
  padding: 24px 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

/* 安全提示 */
.security-tip {
  background: #eef2ff;
  border-radius: 20px;
  padding: 12px 16px;
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #4f46e5;
  font-size: 13px;
  border: 1px solid #c7d2fe;
}

.security-tip .el-icon {
  font-size: 18px;
}

/* 移动端表单 */
.mobile-form {
  width: 100%;
}

/* 密码强度指示器 */
.password-strength {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
}

.strength-bar {
  height: 4px;
  width: 60px;
  border-radius: 4px;
  background: #e2e8f0;
  position: relative;
  overflow: hidden;
}

.strength-bar::after {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  transition: width 0.3s, background-color 0.3s;
}

.strength-bar.weak::after {
  width: 33.33%;
  background-color: #ef4444;
}

.strength-bar.medium::after {
  width: 66.66%;
  background-color: #f59e0b;
}

.strength-bar.strong::after {
  width: 100%;
  background-color: #10b981;
}

.strength-text {
  font-size: 12px;
  color: #64748b;
}

/* 表单按钮 */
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

/* 安全建议卡片 */
.safety-card {
  background: white;
  border-radius: 20px;
  margin: 16px;
  padding: 16px;
  display: flex;
  gap: 12px;
  border: 1px solid #e2e8f0;
}

.safety-card .el-icon {
  font-size: 20px;
  color: #3b82f6;
  flex-shrink: 0;
  margin-top: 2px;
}

.safety-text {
  flex: 1;
}

.safety-title {
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 6px 0;
  font-size: 14px;
}

.safety-text ul {
  margin: 0;
  padding-left: 16px;
  color: #64748b;
  font-size: 12px;
  line-height: 1.8;
}

.safety-text li {
  margin-bottom: 2px;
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