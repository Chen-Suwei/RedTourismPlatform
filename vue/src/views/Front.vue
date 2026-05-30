<script>
</script>
<template>
  <div>
    <div style="height: 60px; background-color: #C62F2F; display: flex; align-items: center;">
      <div style="width: 20%">
        <div style="padding-left: 20px; display: flex; align-items: center">
          <img src="@/assets/imgs/logo.png" alt="" style="width: 40px">
          <h2 style="font-weight: bold; font-size: 32px; margin-left: 5px; color: #fff">星火之旅</h2>
        </div>
      </div>
      <div style="width: 60%; height: 60px; display: flex; align-items: center">
        <div style="flex: 1">
          <el-menu router :default-active="router.currentRoute.value.path" style="background-color: #C62F2F;" ellipsis mode="horizontal">
            <el-menu-item index="/front/home"><h2 style="color: white">首页</h2></el-menu-item>
            <el-menu-item index="/front/scenicOverview"><h3 style="color: white">景点总览</h3></el-menu-item>
            <el-menu-item index="/front/article"><h3 style="color: white">攻略文章</h3></el-menu-item>
            <el-menu-item index="/front/route"><h3 style="color: white">旅游路线</h3></el-menu-item>
            <el-menu-item index="/front/goods"><h3 style="color: white">精选商品</h3></el-menu-item>
            <el-menu-item index="/front/checkInPublish"><h3 style="color: white">拍照打卡</h3></el-menu-item>
            <el-menu-item index="/front/userCenter"><h3 style="color: white">用户中心</h3></el-menu-item>
          </el-menu>
        </div>
      </div>
      <div style="width: 20%; text-align: right; padding-right: 10px;">
        <el-dropdown>
          <div style="display: flex; align-items: center;">
            <img style="width: 40px; height: 40px; border-radius: 50%" :src="data.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="">
            <span style="color: #fff; margin-left: 5px">{{ data.user.name || '游客用户' }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click.native="router.push('/front/userCollect')">我的收藏</el-dropdown-item>
              <el-dropdown-item @click.native="router.push('/front/person')">个人信息</el-dropdown-item>
              <el-dropdown-item @click.native="router.push('/front/password')">修改密码</el-dropdown-item>
              <el-dropdown-item @click.native="router.push('/front/cart')">购物车</el-dropdown-item>
              <el-dropdown-item @click.native="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </div>

  <div style="background-color: #FFFBF7">
    <router-view @updateUser="updateUser" />
  </div>

  <AiChat />

  <Footer />

</template>

<script setup>
import { reactive } from "vue";
import router from "@/router";
import {ElMessage} from "element-plus";
import Footer from "@/components/Footer.vue";
import AiChat from "@/components/AiChat.vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  scenicName: null,
})

if (!data.user?.id) {
  ElMessage.error('请登录！')
  router.push('/login')
}

const logout = () => {
  localStorage.removeItem('system-user')
  router.push('/login')
  ElMessage.success('退出成功')
}

//更新front里面的user对象为最新值
const updateUser = () => {
  data.user = JSON.parse(localStorage.getItem('system-user') || '{}')
}
</script>

<style>
.el-tooltip__trigger {
  cursor: pointer;
  outline: none !important;
}

.el-menu--horizontal .el-menu-item {
  color: white;
}
.el-menu--horizontal {
  border: none !important;
}
.el-menu--horizontal .el-menu-item {
  border: none;
  height: 60px;
}
.el-menu--horizontal .el-menu-item:hover {
  color: white !important;
  background-color: #E05454 !important;
}
.el-menu--horizontal .el-menu-item.is-active {
  border: none;
  color: white !important;
  background-color: #D4A657 !important;
}
.el-menu--horizontal .el-menu-item.is-active:hover {
  color: white !important;
  background-color: #E87C4D !important;
}
</style>