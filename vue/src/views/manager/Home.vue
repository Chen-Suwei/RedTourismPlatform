<template>
  <div>

    <div class="card" style="line-height: 30px; margin-bottom: 10px">
      <div style="margin-bottom: 20px; font-size: 24px">北京市红色文化旅游平台</div>
      <div>老师们好！我是 <a href="https://space.bilibili.com/451308281">陈素伟</a>，接下来我会展示一套完整的毕设Web项目。</div>
      <div>技术栈：SpringBoot3 + Vue3 + MySQL，前后端分离</div>
      <div>目标是学会做一套完整的前后端分离的项目，<b>宣传北京市红色文化旅游景点！</b></div>
    </div>

    <div class="card">
      欢迎来到 <b style="color: red">北京市红色文化旅游平台！</b> 请老师们审阅！
    </div>

  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
})
</script>