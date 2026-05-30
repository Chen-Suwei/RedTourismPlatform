<template>
  <!-- 移动端H5适配版本 - 仅保留首页、打卡、我的 -->
  <div class="mobile-container">
    <!-- 固定头部 -->
    <div class="mobile-header">
      <div class="header-left" @click="goHome">
        <img src="@/assets/imgs/logo.png" alt="logo" class="logo-img" />
        <span class="logo-text">星火之旅</span>
      </div>
      <div class="header-right">
        <el-dropdown teleported trigger="click" @command="handleDropdownCommand">
          <div class="user-avatar-wrap">
            <img
                class="user-avatar"
                :src="data.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
                alt="avatar"
            />
            <span class="user-name">{{ data.user.name || '游客' }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="userCollect">我的收藏</el-dropdown-item>
              <el-dropdown-item command="person">个人信息</el-dropdown-item>
              <el-dropdown-item command="password">修改密码</el-dropdown-item>
              <el-dropdown-item command="cart">购物车</el-dropdown-item>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 主内容区域 -->
    <div class="mobile-content">
      <router-view @updateUser="updateUser" />
    </div>

    <!-- 移动端底部导航栏 - 仅三个核心模块 -->
    <div class="mobile-tabbar">
      <div
          v-for="item in tabbarList"
          :key="item.path"
          class="tab-item"
          :class="{ active: isActive(item.path) }"
          @click="handleTabClick(item)"
      >
        <span class="tab-icon">{{ item.icon }}</span>
        <span class="tab-label">{{ item.label }}</span>
      </div>
    </div>

    <!-- 隐藏原有Footer -->
    <Footer v-if="false" />

    <!-- AI智能助手 -->
    <AiChat />
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import { useRouter, useRoute } from "vue-router";
import { ElMessage, ElDropdown, ElDropdownMenu, ElDropdownItem } from "element-plus";
import Footer from "@/components/Footer.vue";
import AiChat from "@/components/AiChat.vue";

const router = useRouter();
const route = useRoute();

const data = reactive({
  user: JSON.parse(localStorage.getItem("system-user") || "{}"),
});

// 底部导航栏 - 仅保留三个模块
const tabbarList = [
  { path: "/h5/home", label: "首页", icon: "🏠" },
  { path: "/h5/checkInPublish", label: "打卡", icon: "📸" },
  { path: "/h5/userCenter", label: "我的", icon: "👤" },
];

// 判断当前路由是否激活
const isActive = (path) => {
  return route.path === path || route.path.startsWith(path + "/");
};

// 处理底部导航点击
const handleTabClick = (item) => {
  if (route.path !== item.path) {
    router.push(item.path);
  }
};

// 返回首页
const goHome = () => {
  router.push("/h5/home");
};

// 处理下拉菜单命令
const handleDropdownCommand = (command) => {
  switch (command) {
    case "userCollect":
      router.push("/h5/userCollect");
      break;
    case "person":
      router.push("/h5/person");
      break;
    case "password":
      router.push("/h5/password");
      break;
    case "cart":
      router.push("/h5/cart");
      break;
    case "logout":
      logout();
      break;
    default:
      break;
  }
};

// 退出登录
const logout = () => {
  localStorage.removeItem("system-user");
  router.push("/login");
  ElMessage.success("退出成功");
};

// 更新用户信息
const updateUser = () => {
  data.user = JSON.parse(localStorage.getItem("system-user") || "{}");
};

// 进入时检查登录
onMounted(() => {
  if (!data.user?.id) {
    ElMessage.error("请登录！");
    router.push("/login");
  }
});
</script>

<style scoped>
/* 移动端全局样式 */
.mobile-container {
  max-width: 480px;
  margin: 0 auto;
  background-color: #fffbf7;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  position: relative;
  box-shadow: 0 0 10px rgba(0,0,0,0.05);
}

/* 头部样式 */
.mobile-header {
  height: 52px;
  background-color: #c62f2f;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 12px 0 16px;
  color: white;
  flex-shrink: 0;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}

.logo-img {
  width: 30px;
  height: 30px;
  object-fit: contain;
}

.logo-text {
  font-weight: bold;
  font-size: 20px;
  color: white;
  letter-spacing: 0.5px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-avatar-wrap {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid rgba(255,255,255,0.3);
}

.user-name {
  font-size: 14px;
  color: white;
  max-width: 70px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

/* 内容区域 - 仅底部留出tabbar空间，左右由各页面自行控制 */
.mobile-content {
  flex: 1;
  overflow-y: auto;
  padding: 0 0 72px 0;
  background-color: #f8f9fc;
  -webkit-overflow-scrolling: touch;
}

/* 底部导航栏 - 三个模块均匀分布 */
.mobile-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  max-width: 480px;
  margin: 0 auto;
  height: 60px;
  background-color: white;
  display: flex;
  align-items: center;
  justify-content: space-around;
  border-top: 1px solid #f0e4d5;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.03);
  z-index: 99;
  padding-bottom: env(safe-area-inset-bottom, 0);
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  color: #7e6b5c;
  font-size: 12px;
  transition: color 0.2s;
  cursor: pointer;
  padding: 6px 0;
  max-width: 80px; /* 控制单个宽度，避免过于分散 */
}

.tab-item.active {
  color: #c62f2f;
  font-weight: 500;
}

.tab-icon {
  font-size: 22px;
  line-height: 1;
}

.tab-label {
  font-size: 11px;
  transform: scale(0.9);
}

.footer-container {
  display: none;
}
</style>

<style>
/* 确保移动端下拉菜单位置正确 */
.el-dropdown__popper {
  min-width: 120px !important;
}
.el-dropdown__popper .el-dropdown-menu {
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
.el-dropdown__popper .el-popper__arrow {
  display: none;
}
</style>