import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import amapConfig from '@/config/amap'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'

import '@/assets/css/global.css'
import './assets/main.css'
import '@/assets/css/cards.css'

// 全局配置高德地图安全密钥（统一从 config/amap.js 读取）
window._AMapSecurityConfig = {
    securityJsCode: amapConfig.securityJsCode
}

// 验证配置是否生效
console.log('高德地图安全密钥已配置:', window._AMapSecurityConfig)

const app = createApp(App)

app.use(router)
app.use(ElementPlus, {
    locale: zhCn,
})
app.mount('#app')

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}