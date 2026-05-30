<template>
  <div class="front-container">
    <!-- 第一行开始 -->
    <div style="display: flex; grid-gap: 10px; margin-bottom: 30px">
      <div style="flex: 1">
        <!-- 轮播图 -->
        <el-carousel height="450px">
          <el-carousel-item v-for="item in data.articleCarouselList" :key="item.id">
            <img @click="router.push('/front/articleDetail?id=' + item.articleId)" :src="item.cover" style="width: 100%; height: 100%; cursor: pointer">
          </el-carousel-item>
        </el-carousel>
      </div>
      <div class="card" style="width: 300px">
        <!-- 推荐位 -->
        <div style="display: flex; border-bottom: 2px solid #C62F2F">
          <div style="display: flex; align-items: center; padding-bottom: 5px;">
            <img src="../../../assets/imgs/love.png" style="width: 25px">
            <div style="color: #C62F2F; font-weight: bold; font-size:20px; margin-left: 2px">为您推荐</div>
          </div>
          <div @click="router.push('/front/articleList  ')"
              style="padding: 10px 20px; cursor: pointer; font-size: 13px; color: #666; align-self: flex-end">
            查看更多>>
          </div>
        </div>

        <div style="padding: 20px 0">
          <div class="top-item" @click="router.push('/front/articleDetail?id=' + item.id)" style="cursor: pointer; display: flex; grid-gap: 10px; margin-bottom: 25px" v-for="item in data.recommendArticle" :key="item.id">
            <img style="width: 100px; height: 70px" :src="item.cover">
            <div class="line2" style="margin-bottom: 5px">{{ item.title }}</div>
          </div>
        </div>
      </div>
    </div>
    <!-- 第一行结束 -->

    <!-- 替换原来的两个 card 为一个 card，内部使用选项卡 -->
    <div class="card" style="padding: 20px; margin-bottom: 20px">
      <!-- 选项卡头部 -->
      <div style="display: flex; border-bottom: 2px solid #e4e7ed; margin-bottom: 20px">
        <div @click="activeTab = 'hot'"
            :style="{padding: '10px 20px', cursor: 'pointer', fontWeight: activeTab === 'hot' ? 'bold' : 'normal', marginBottom: '-2px',
            color: activeTab === 'hot' ? '#C62F2F' : '#333', borderBottom: activeTab === 'hot' ? '2px solid #C62F2F' : '2px solid transparent',}">
          <div style="display: flex; align-items: center">
            <img src="../../../assets/imgs/hot.png" style="width: 25px; margin-right: 5px">
            <span style="font-size: 20px">热门文章</span>
          </div>
        </div>

        <div @click="activeTab = 'new'"
            :style="{padding: '10px 20px', cursor: 'pointer', fontWeight: activeTab === 'new' ? 'bold' : 'normal', marginBottom: '-2px',
            color: activeTab === 'new' ? '#C62F2F' : '#333', borderBottom: activeTab === 'new' ? '2px solid #C62F2F' : '2px solid transparent',}">
          <div style="display: flex; align-items: center">
            <img src="@/assets/imgs/new.png" alt="" style="width: 25px; margin-right: 5px">
            <span style="font-size: 20px">最新文章</span>
          </div>
        </div>

        <div style="flex: 1"></div>

      </div>

      <!-- 选项卡内容 -->
      <div v-if="activeTab === 'hot'">
        <div style="margin-bottom: 40px">
          <el-row :gutter="20">
            <el-col :span="6" v-for="item in data.hotArticle" :key="item.id">
              <div @click="router.push('/front/articleDetail?id=' + item.id)" class="item" style="width: 100%; border-radius: 5px; height: 240px">
                <img :src="item.cover" alt="" style="width: 100%; height: 180px; border-radius: 5px 5px 0 0">
                <div class="line1" style="font-size: 16px;">{{ item.title }}</div>
                <div>
                  <span style="color: #666">阅读量：{{ item.readCount }}</span>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>

      <div v-if="activeTab === 'new'">
        <div>
          <el-row :gutter="20">
            <el-col :span="6" v-for="item in data.newArticle" :key="item.id">
              <div @click="router.push('/front/articleDetail?id=' + item.id)" class="item" style="width: 100%; border-radius: 5px; height: 240px">
                <img :src="item.cover" alt="" style="width: 100%; height: 180px; border-radius: 5px 5px 0 0">
                <div style="padding: 5px">
                  <div class="line1" style="font-size: 16px">{{ item.title }}</div>
                  <div>
                    <span style="color: #666">阅读量：{{ item.readCount }}</span>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>

      <!-- 新增文章按钮 -->
      <el-button @click="router.push('/front/articleEdit')" icon="Edit"
                 style="margin-bottom: 20px; background-color: #c62f2f; color: white">写文章</el-button>
    </div>

  </div>

</template>

<script setup>
import { reactive, ref } from "vue";
import request from "@/utils/request";
import router from "@/router";

const data = reactive({
  articleCarouselList: [],
  hotArticle: [],
  newArticle: [],
  recommendArticle: []
})

const activeTab = ref('hot')

request.get('/articleCarousel/selectAll').then(res => {
  data.articleCarouselList = res.data
})

request.get('/article/selectAll',{
  params: {
    status: '通过'
  }
}).then(res => {
  data.hotArticle = res.data.sort((v1, v2) => v2.readCount - v1.readCount).splice(0, 4)
})

request.get('/article/selectAll', {
  params: {
    status: '通过'
  }
}).then(res => {
  data.newArticle = res.data.splice(0, 4)
})

request.get('/article/selectAll',{
  params: {
    status: '通过'
  }
}).then(res => {
  data.recommendArticle = res.data.filter(v => v.recommend === '是').splice(0, 4)
})

</script>

<style>
.item {
  cursor: pointer;
}
.item:hover {
  border: 1.5px solid #C62F2F
}
.top-item:hover {
  color: #E05454;
}
</style>