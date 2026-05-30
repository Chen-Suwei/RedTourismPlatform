<template>
  <div class="front-container">
    <div style="display: flex; grid-gap: 20px; margin-bottom: 20px">
      <div style="flex: 1; display: flex; align-items: center; grid-gap: 20px">
        <div :class="{'active': null === data.themeId}" @click="loadByTheme(null)"
             style="font-size: 16px; cursor: pointer; padding-bottom: 5px;">全部</div>
        <div :class="{'active': item.id === data.themeId}" @click="loadByTheme(item.id)"
             style="font-size: 16px; cursor: pointer; padding-bottom: 5px;"
             v-for="item in data.themeList" :key="item.id">{{ item.name }}</div>
      </div>
      <div>
        <el-input clearable @clear="load" style="height: 40px; width: 300px" v-model="data.name" placeholder="请输入景点名称搜索"></el-input>
        <el-button type="primary" style="height: 40px; margin-left: 5px">搜 索</el-button>
      </div>
    </div>
    <div v-if="data.total > 0">
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in data.tableData" :key="item.id">
          <div @click="router.push('/front/scenicDetail?id=' + item.id)" class="card mod-item"
               style="width: 100%; padding: 0; border-radius: 5px; margin-bottom: 20px">
            <img :src="item.cover" alt="" style="width: 100%; height: 180px; border-radius: 5px 5px 0 0">
            <div style="padding: 5px">
              <div class="line1" style="font-size: 18px; margin-bottom: 5px">{{ item.name }}</div>
              <div>
                <span style="color: #666">浏览量：{{ item.visitCount }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <div v-if="data.total > 0">
        <el-pagination style="background-color: white; width: fit-content; padding: 5px 10px; border-radius: 5px" @current-change="load" layout="total, prev, pager, next"
                       v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
      </div>
    </div>
    <div v-else style="padding: 50px; text-align: center; color: #666">暂无数据...</div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import router from "@/router";
import request from "@/utils/request";

const data = reactive({
  pageNum: 1,
  pageSize: 8,
  total: 0,
  name: router.currentRoute.value.query.name,
  tableData: [],
  scenicList: [],
  themeId: null,
  themeList: []
})

const loadByTheme = (themeId) => {
  data.themeId = themeId
  load()
}

// 分页查询
const load = () => {
  request.get('/scenic/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      themeId: data.themeId
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

const loadTheme = () => {
  request.get('/theme/selectAll').then(res => {
    data.themeList = res.data
  })
}
loadTheme()

const clearPathParam = () => {
  let url = location.href
  url = url.replace(/(\?|#)[^'"]*/, '');           //去除参数
  window.history.pushState({},0, url);
}
clearPathParam()
</script>

<style scoped>
.active {
  font-weight: bold;
  color: #333333;
  border-bottom: 2px solid #C62F2F;
}

.mod-item {
  cursor: pointer;
  transition: all 0.5s;
}
.mod-item:hover {
  transform: scale(1.05);
}
</style>