<!-- src/components/CardInsertPanel.vue -->
<template>
  <div class="card-insert-panel">
    <el-drawer
        v-model="drawerVisible"
        title="插入卡片"
        :size="400"
        direction="rtl"
        :before-close="handleClose"
        destroy-on-close
    >
      <div class="card-panel-content">
        <!-- 搜索和筛选 -->
        <div class="panel-header">
          <el-input
              v-model="searchKeyword"
              placeholder="搜索卡片..."
              :prefix-icon="Search"
              clearable
              size="small"
          />
          <el-select
              v-model="selectedCategory"
              placeholder="全部分类"
              size="small"
              clearable
              @change="handleCategoryChange"
          >
            <el-option label="全部分类" value="" />
            <el-option
                v-for="category in categories"
                :key="category"
                :label="category"
                :value="category"
            />
          </el-select>
        </div>

        <!-- 卡片列表 -->
        <div class="cards-list">
          <div
              v-for="card in filteredCards"
              :key="card.id"
              class="card-item"
              @click="insertCard(card)"
          >
            <div class="card-preview" v-html="card.previewHtml"></div>
            <div class="card-info">
              <div class="card-name">
                <span class="card-icon">{{ getIconSymbol(card.icon) }}</span>
                <span>{{ card.name }}</span>
              </div>
              <span class="card-desc">{{ card.description }}</span>
            </div>
          </div>
        </div>

        <!-- 自定义卡片按钮 -->
        <div class="panel-footer">
          <el-button type="primary" @click="showCustomCardDialog" size="small">
            <el-icon><Plus /></el-icon>
            自定义卡片
          </el-button>
        </div>
      </div>
    </el-drawer>

    <!-- 自定义卡片对话框 -->
    <el-dialog
        v-model="customDialogVisible"
        title="自定义卡片"
        width="500px"
        destroy-on-close
    >
      <el-form :model="customCard" label-width="80px">
        <el-form-item label="卡片名称">
          <el-input v-model="customCard.name" placeholder="请输入卡片名称" />
        </el-form-item>
        <el-form-item label="HTML内容">
          <el-input
              v-model="customCard.html"
              type="textarea"
              rows="8"
              placeholder="请输入HTML代码"
          />
        </el-form-item>
        <el-form-item label="预览">
          <div class="custom-preview" v-html="customCard.html"></div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="customDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveCustomCard">插入卡片</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { cardTemplates } from '@/utils/cardTemplates'
import { placeholders } from '@/utils/placeholders'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  editor: {
    type: Object,
    required: false,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'insert'])

// 抽屉可见性
const drawerVisible = computed({
  get: () => props.modelValue,
  set: (val) => {
    if (!val) {
      searchKeyword.value = ''
      selectedCategory.value = ''
    }
    emit('update:modelValue', val)
  }
})

// 搜索和筛选
const searchKeyword = ref('')
const selectedCategory = ref('')

// 处理卡片HTML，确保样式类名正确
const processCardHtml = (html) => {
  // 替换图片路径
  let processed = html
      .replace(/src="\/placeholder-image.jpg"/g, `src="${placeholders.defaultCover}"`)
      .replace(/src="\/default-avatar.png"/g, `src="${placeholders.defaultAvatar}"`)

  // 确保所有卡片都有 custom-card 类
  processed = processed.replace(/class="/g, 'class="custom-card ')

  return processed
}

// 生成预览HTML
const generatePreviewHtml = (html) => {
  return `<div style="transform: scale(0.8); transform-origin: top left; max-height: 100px; overflow: hidden;">${processCardHtml(html)}</div>`
}

// 所有卡片
const allCards = ref(cardTemplates.map(card => ({
  ...card,
  html: processCardHtml(card.html),
  previewHtml: generatePreviewHtml(card.html)
})))

// 自定义卡片
const customCards = ref([])

// 合并所有卡片
const mergedCards = computed(() => {
  return [...allCards.value, ...customCards.value]
})

// 分类列表
const categories = computed(() => {
  const cats = new Set()
  mergedCards.value.forEach(card => cats.add(card.category))
  return Array.from(cats)
})

// 筛选后的卡片
const filteredCards = computed(() => {
  return mergedCards.value.filter(card => {
    const matchSearch = !searchKeyword.value ||
        card.name.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
        (card.description && card.description.toLowerCase().includes(searchKeyword.value.toLowerCase()))

    const matchCategory = !selectedCategory.value || card.category === selectedCategory.value

    return matchSearch && matchCategory
  })
})

// 自定义卡片对话框
const customDialogVisible = ref(false)
const customCard = ref({
  name: '',
  html: '',
  category: '自定义'
})

// 图标符号映射
const getIconSymbol = (iconName) => {
  const icons = {
    'InfoFilled': 'ℹ️',
    'Warning': '⚠️',
    'SuccessFilled': '✅',
    'Quote': '"',
    'Code': '</>',
    'Picture': '🖼️',
    'User': '👤',
    'Link': '🔗',
    'DataLine': '📊',
    'Timer': '⏱️',
    'Edit': '✏️'
  }
  return icons[iconName] || '📄'
}

// 插入卡片
const insertCard = (card) => {
  if (!props.editor) {
    ElMessage.error('编辑器未初始化')
    return
  }

  try {
    console.log('尝试插入卡片:', card.name)

    // 获取编辑器选中位置或光标位置
    let index = 0
    try {
      const selection = props.editor.getSelection()
      index = selection ? selection.index : props.editor.getLength()
    } catch (e) {
      console.warn('获取光标位置失败，使用末尾位置', e)
      index = props.editor.getLength() || 0
    }

    // 构建完整的卡片HTML
    const cardHtml = card.html

    // 使用 insertText 插入HTML（Quill会自动处理）
    props.editor.insertText(index, cardHtml)

    ElMessage.success(`已插入 ${card.name}`)

    // 触发插入事件
    emit('insert', card)

    // 插入后自动关闭抽屉
    setTimeout(() => {
      drawerVisible.value = false
    }, 500)

  } catch (error) {
    console.error('插入卡片失败:', error)
    ElMessage.error(`插入卡片失败: ${error.message || '未知错误'}`)
  }
}

// 显示自定义卡片对话框
const showCustomCardDialog = () => {
  customCard.value = {
    name: '',
    html: '',
    category: '自定义'
  }
  customDialogVisible.value = true
}

// 保存自定义卡片
const saveCustomCard = () => {
  if (!customCard.value.name || !customCard.value.html) {
    ElMessage.warning('请填写完整信息')
    return
  }

  const newCard = {
    ...customCard.value,
    id: `custom-${Date.now()}`,
    description: '自定义卡片',
    html: processCardHtml(customCard.value.html),
    previewHtml: generatePreviewHtml(customCard.value.html)
  }

  customCards.value.push(newCard)
  customDialogVisible.value = false

  // 插入自定义卡片
  insertCard(newCard)
}

// 处理关闭
const handleClose = () => {
  drawerVisible.value = false
}

// 处理分类变化
const handleCategoryChange = () => {
  // 不需要额外处理
}
</script>

<style>
.card-insert-panel {
  position: relative;
}

.card-panel-content {
  padding: 20px;
  height: 100%;
  overflow-y: auto;
}

.panel-header {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 20px;
}

.cards-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 20px;
}

.card-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.card-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}
 
.card-preview {
  margin-bottom: 10px;
  border-radius: 4px;
  background: #f5f7fa;
  min-height: 60px;
}

.card-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.card-name {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  color: #303133;
}

.card-icon {
  font-size: 16px;
  width: 20px;
  text-align: center;
}

.card-desc {
  font-size: 12px;
  color: #909399;
}

.panel-footer {
  position: sticky;
  bottom: 0;
  background: white;
  padding: 20px 0;
  border-top: 1px solid #ebeef5;
  margin-top: 20px;
}

.custom-preview {
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
  padding: 10px;
  min-height: 80px;
  max-height: 200px;
  overflow-y: auto;
  background: #fafafa;
}
</style>