<!-- src/components/CardStyles.vue -->
<template>
  <div style="display: none;">
    <!-- 这个组件只用于注入样式，不显示任何内容 -->
  </div>
</template>

<script setup>
// 这个组件不需要任何逻辑，只是用来在父组件中引入样式
</script>

<style>
/* 全局卡片样式 - 不使用 scoped，确保在所有地方生效 */
.custom-card {
  margin: 20px 0 !important;
  padding: 16px !important;
  border-radius: 8px !important;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1) !important;
  transition: all 0.3s !important;
  box-sizing: border-box !important;
}

.info-card {
  background: linear-gradient(135deg, #e6f3ff, #cce7ff) !important;
  border-left: 4px solid #409eff !important;
}

.warning-card {
  background: linear-gradient(135deg, #fff3e6, #ffe7cc) !important;
  border-left: 4px solid #e6a23c !important;
}

.success-card {
  background: linear-gradient(135deg, #e6ffe6, #ccffcc) !important;
  border-left: 4px solid #67c23a !important;
}

.quote-card {
  background: #f9f9f9 !important;
  padding: 20px 20px 20px 40px !important;
  border-left: 4px solid #909399 !important;
  position: relative !important;
  font-style: italic !important;
}

.quote-card::before {
  content: '"' !important;
  position: absolute !important;
  left: 10px !important;
  top: 10px !important;
  font-size: 40px !important;
  color: #909399 !important;
  opacity: 0.5 !important;
}

.code-card {
  background: #1e1e1e !important;
  color: #d4d4d4 !important;
  font-family: 'Courier New', monospace !important;
  padding: 0 !important;
  overflow: hidden !important;
}

.code-header {
  background: #2d2d2d !important;
  padding: 8px 12px !important;
  border-bottom: 1px solid #3d3d3d !important;
  display: flex !important;
  justify-content: space-between !important;
}

.code-content {
  padding: 12px !important;
  margin: 0 !important;
  overflow-x: auto !important;
}

.image-card {
  padding: 0 !important;
  overflow: hidden !important;
}

.image-card img {
  width: 100% !important;
  max-height: 400px !important;
  object-fit: cover !important;
}

.profile-card {
  display: flex !important;
  align-items: center !important;
  gap: 20px !important;
  background: linear-gradient(135deg, #667eea, #764ba2) !important;
  color: white !important;
}

.profile-avatar img {
  width: 80px !important;
  height: 80px !important;
  border-radius: 50% !important;
  border: 3px solid white !important;
}

.link-card {
  display: flex !important;
  align-items: center !important;
  gap: 15px !important;
  background: #f5f7fa !important;
  text-decoration: none !important;
  color: inherit !important;
  transition: all 0.3s !important;
}

.link-card:hover {
  background: #e6e9f0 !important;
  transform: translateY(-2px) !important;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15) !important;
}

.stats-card {
  background: linear-gradient(135deg, #43e97b, #38f9d7) !important;
  color: white !important;
}

.stats-grid {
  display: grid !important;
  grid-template-columns: repeat(2, 1fr) !important;
  gap: 15px !important;
  margin-top: 15px !important;
}

.stat-item {
  text-align: center !important;
  padding: 10px !important;
  background: rgba(255, 255, 255, 0.1) !important;
  border-radius: 4px !important;
}

.timeline-card {
  background: #f9f9f9 !important;
}

.timeline-item {
  display: flex !important;
  gap: 15px !important;
  margin-bottom: 15px !important;
  position: relative !important;
}

.timeline-item:last-child {
  margin-bottom: 0 !important;
}

.timeline-dot {
  width: 12px !important;
  height: 12px !important;
  background: #409eff !important;
  border-radius: 50% !important;
  margin-top: 4px !important;
  border: 2px solid white !important;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1) !important;
}

.card-title {
  margin: 0 0 8px 0 !important;
  font-size: 18px !important;
  font-weight: 600 !important;
}

.card-text {
  margin: 0 !important;
  color: #606266 !important;
}

.quote-author {
  margin-top: 8px !important;
  text-align: right !important;
  color: #909399 !important;
}
</style>