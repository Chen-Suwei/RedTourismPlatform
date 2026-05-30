<template>
  <div>
    <div style="height: 60px; background-color: #C62F2F; display: flex; align-items: center; border-bottom: 1px solid #ddd; padding: 0 20px;">
      <div style="display: flex; align-items: center; flex: 1;">
        <img src="@/assets/imgs/logo.png" alt="" style="width: 40px">
        <div style="font-weight: bold; font-size: 24px; margin-left: 5px; color: #fff">星火之旅</div>
      </div>
      <el-dropdown trigger="click" @command="handleCommand">
        <div style="display: flex; align-items: center; cursor: pointer;">
          <el-avatar :size="36" :src="data.user.avatar">
            {{ data.user.name?.charAt(0) || '管' }}
          </el-avatar>
          <span style="color: #fff; margin: 0 8px;">{{ data.user.name || '管理员' }}</span>
          <el-icon style="color:#fff;"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="person">
              <el-icon><User /></el-icon>个人信息
            </el-dropdown-item>
            <el-dropdown-item command="password">
              <el-icon><Lock /></el-icon>修改密码
            </el-dropdown-item>
            <el-dropdown-item command="adminLog" divided>
              <el-icon><Document /></el-icon>我的操作日志
            </el-dropdown-item>
            <el-dropdown-item command="logout" divided style="color:#F56C6C;">
              <el-icon><SwitchButton /></el-icon>退出系统
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>

    <div style="display: flex">
      <div style="width: 210px; border-right: 1px solid #ddd; min-height: calc(100vh - 60px); overflow-y: auto;">
        <el-menu
            router
            style="border: none"
            :default-active="router.currentRoute.value.path"
            :default-openeds="['info', 'resource', 'scenicMgr']"
        >
          <el-menu-item index="/manager/home">
            <el-icon><HomeFilled /></el-icon>
            <span>系统首页</span>
          </el-menu-item>

          <!-- 用户管理 -->
          <el-sub-menu index="user" v-if="menuVisible(['super_admin'])">
            <template #title><el-icon><User /></el-icon><span>用户管理</span></template>
            <el-sub-menu index="userAdmin">
              <template #title><span>管理员管理</span></template>
              <el-menu-item index="/manager/admin"><span>管理员信息</span></el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="userNormal">
              <template #title><span>用户管理</span></template>
              <el-menu-item index="/manager/user"><span>普通用户</span></el-menu-item>
            </el-sub-menu>
          </el-sub-menu>

          <!-- 资源管理（景点+门票+路线） -->
          <el-sub-menu index="resource" v-if="menuVisible(['super_admin','scenic_admin','scenic_module_admin'])">
            <template #title><el-icon><Guide /></el-icon><span>资源管理</span></template>
            <el-sub-menu index="scenicMgr">
              <template #title><span>景点管理</span></template>
              <el-menu-item index="/manager/scenic"><span>景点信息</span></el-menu-item>
              <el-menu-item index="/manager/scenicLocation" v-if="menuVisible(['super_admin','scenic_module_admin'])"><span>景点位置</span></el-menu-item>
              <el-menu-item index="/manager/theme" v-if="menuVisible(['super_admin','scenic_module_admin'])"><span>景点分类</span></el-menu-item>
              <el-menu-item index="/manager/scenicCarousel" v-if="menuVisible(['super_admin','scenic_module_admin'])"><span>景点轮播</span></el-menu-item>
              <el-menu-item index="/manager/scenicCollect" v-if="menuVisible(['super_admin','scenic_module_admin'])"><span>景点收藏</span></el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="ticketMgr">
              <template #title><span>门票管理</span></template>
              <el-menu-item index="/manager/ticket"><span>门票信息</span></el-menu-item>
              <el-menu-item index="/manager/ticketCalendar"><span>门票日期</span></el-menu-item>
              <el-menu-item index="/manager/ticketType" v-if="menuVisible(['super_admin','scenic_module_admin'])"><span>门票类型</span></el-menu-item>
              <el-menu-item index="/manager/ticketStatistics"><span>售票统计</span></el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="routeMgr" v-if="menuVisible(['super_admin'])">
              <template #title><span>路线与打卡</span></template>
              <el-menu-item index="/manager/route"><span>路线管理</span></el-menu-item>
              <el-menu-item index="/manager/checkIn"><span>打卡管理</span></el-menu-item>
            </el-sub-menu>
          </el-sub-menu>

          <!-- 商品管理 -->
          <el-sub-menu index="goodsMenu" v-if="menuVisible(['super_admin','scenic_admin','goods_module_admin'])">
            <template #title><el-icon><Goods /></el-icon><span>商品管理</span></template>
            <el-sub-menu index="goodsBasic">
              <template #title><span>商品基础</span></template>
              <el-menu-item index="/manager/goods"><span>商品信息</span></el-menu-item>
              <el-menu-item index="/manager/category" v-if="menuVisible(['super_admin','goods_module_admin'])"><span>商品分类</span></el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="goodsDisplay" v-if="menuVisible(['super_admin','goods_module_admin'])">
              <template #title><span>商品展示</span></template>
              <el-menu-item index="/manager/goodsCarousel"><span>商品轮播</span></el-menu-item>
              <el-menu-item index="/manager/goodsCollect"><span>商品收藏</span></el-menu-item>
            </el-sub-menu>
          </el-sub-menu>

          <!-- 内容管理 -->
          <el-sub-menu index="content" v-if="menuVisible(['super_admin','content_reviewer'])">
            <template #title><el-icon><Notebook /></el-icon><span>内容管理</span></template>
            <el-sub-menu index="articleMgr">
              <template #title><span>文章管理</span></template>
              <el-menu-item index="/manager/article"><span>文章信息</span></el-menu-item>
              <el-menu-item index="/manager/articleCarousel"><span>文章轮播</span></el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="commentMgr">
              <template #title><span>评论管理</span></template>
              <el-menu-item index="/manager/scenicComment"><span>景点评论</span></el-menu-item>
              <el-menu-item index="/manager/goodsComment"><span>商品评论</span></el-menu-item>
              <el-menu-item index="/manager/articleComment"><span>文章评论</span></el-menu-item>
            </el-sub-menu>
          </el-sub-menu>

          <!-- 交易管理 -->
          <el-sub-menu index="trade" v-if="menuVisible(['super_admin','scenic_admin','goods_module_admin'])">
            <template #title><el-icon><Money /></el-icon><span>交易管理</span></template>
            <el-sub-menu index="orderMgr">
              <template #title><span>订单管理</span></template>
              <el-menu-item index="/manager/orders"><span>全部订单</span></el-menu-item>
            </el-sub-menu>
            <el-sub-menu index="statMgr" v-if="menuVisible(['super_admin','goods_module_admin'])">
              <template #title><span>统计报表</span></template>
              <el-menu-item index="/manager/statistics"><span>数据统计</span></el-menu-item>
            </el-sub-menu>
          </el-sub-menu>
        </el-menu>
      </div>
      <div style="flex: 1; width: 0; background-color: #FFFBF7; padding: 10px; overflow-y: auto; max-height: calc(100vh - 60px);">
        <router-view @updateUser="updateUser" />
      </div>
    </div>

  </div>
</template>

<script setup>
import { reactive, computed } from "vue";
import router from "@/router";
import {ElMessage} from "element-plus";
import { ArrowDown } from '@element-plus/icons-vue'

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}')
})

// 用户角色类型
const roleType = computed(() => data.user?.roleType || 'super_admin')

// 根据角色控制菜单可见性
const menuVisible = (menuRoles) => {
  return menuRoles.includes(roleType.value)
}

if (!data.user?.id) {
  ElMessage.error('请登录！')
  router.push('/login')
}

const updateUser = () => {
  data.user = JSON.parse(localStorage.getItem('system-user') || '{}')
}

// 右上角头像下拉菜单命令处理
const handleCommand = (cmd) => {
  switch (cmd) {
    case 'person': router.push('/manager/person'); break
    case 'password': router.push('/manager/password'); break
    case 'adminLog': router.push('/manager/adminLog'); break
    case 'logout': logout(); break
  }
}

const logout = () => {
  router.push('/login')
  ElMessage.success('退出成功')
  localStorage.removeItem('system-user')
}
</script>

<style scoped>
.el-menu-item.is-active {
  background-color: #d7d7e6 !important;
}
.el-menu-item:hover {
  color: #000;
}
/* 三级菜单缩进 */
.el-menu .el-menu .el-menu-item {
  padding-left: 48px !important;
  font-size: 13px;
}
.el-menu .el-menu .el-sub-menu .el-menu-item {
  padding-left: 64px !important;
  font-size: 13px;
}
.el-menu .el-sub-menu .el-sub-menu__title {
  font-size: 13px;
}
/* 一级菜单图标间距 */
.el-sub-menu .el-sub-menu__title .el-icon {
  margin-right: 4px;
}
</style>