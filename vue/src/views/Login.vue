<template>
  <div class="login-container">
    <div class="login-box">
      <div style="font-weight: bold; font-size: 30px; text-align: center; margin-bottom: 30px; color: #C62F2F">欢 迎 登 录</div>
      <el-form :model="data.form"  ref="formRef" :rules="data.rules">
        <el-form-item prop="username">
          <el-input :prefix-icon="User" size="large" v-model="data.form.username" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input :prefix-icon="Lock" size="large" v-model="data.form.password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item prop="role">
          <el-select size="large" style="width: 100%" v-model="data.form.role">
            <el-option value="普通用户" label="普通用户"></el-option>
            <el-option value="管理员" label="管理员"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button size="large" style="width: 100%; background-color: #C62F2F; border-color: #C62F2F; color: white" @click="login">登 录</el-button>
        </el-form-item>
      </el-form>
      <div style="text-align: right;">
        还没有账号？请 <a href="/register" style="color: #C62F2F">注册</a>
      </div>
    </div>

  </div>
</template>

<script setup>
  import { reactive, ref, onMounted } from "vue";
  import { User, Lock } from "@element-plus/icons-vue";
  import request from "@/utils/request";
  import {ElMessage} from "element-plus";
  import router from "@/router";

  const data = reactive({
    form: { role: '普通用户' },
    rules: {
      username: [
        { required: true, message: '请输入账号', trigger: 'blur' },
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
      ],
    }
  })

  const formRef = ref()

  // 判断是否为移动端
  const isMobileDevice = () => {
    // 方法1：通过用户代理判断
    const userAgent = navigator.userAgent.toLowerCase();
    const mobileKeywords = [
      'mobile', 'android', 'iphone', 'ipod', 'blackberry',
      'windows phone', 'webos', 'opera mini', 'iemobile'
    ];

    // 方法2：通过屏幕宽度判断（更常用）
    const isMobileByScreen = window.innerWidth <= 768;

    // 结合两种方法判断
    return isMobileByScreen || mobileKeywords.some(keyword => userAgent.includes(keyword));
  }

  // 点击登录按钮的时候会触发这个方法
  const login = () => {
    formRef.value.validate((valid => {
      if (valid) {
        // 调用后台的接口
        request.post('/login', data.form).then(res => {
          if (res.code === '200') {
            ElMessage.success("登录成功")
            localStorage.setItem('system-user', JSON.stringify(res.data))

            // 根据用户角色和设备类型进行跳转
            const mobile = isMobileDevice();
            const userRole = res.data.role;

            if (userRole === '管理员') {
              // 管理员统一跳转到管理后台，如需移动端管理页可修改这里
              router.push('/manager/home')
            } else {
              // 普通用户根据设备类型跳转
              if (mobile) {
                router.push('/h5/home')
              } else {
                router.push('/front/home')
              }
            }
          } else {
            ElMessage.error(res.msg)
          }
        })
      }
    })).catch(error => {
      console.error(error)
    })
  }

  // 可选：页面加载时检测设备类型并存储
  onMounted(() => {
    const mobile = isMobileDevice();
    localStorage.setItem('isMobileDevice', mobile.toString());
  })

</script>

<style scoped>
.login-container {
  height: 100vh;
  overflow:hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #FFFBF7;
  background-size: cover;
}
.login-box {
  width: 350px;
  padding: 50px 30px;
  border-radius: 5px;
  box-shadow: 0 0 10px rgba(255, 255, 255, 0.3);
  background-color: #fff;
}

/* 移动端适配 */
@media screen and (max-width: 768px) {
  .login-box {
    width: 90%;
    max-width: 320px;
    padding: 40px 20px;
  }

  .login-container {
    padding: 20px;
  }
}
</style>