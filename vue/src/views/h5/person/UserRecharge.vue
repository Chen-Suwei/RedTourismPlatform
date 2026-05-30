<template>
  <div class="mobile-recharge-container">
    <!-- 顶部导航栏 -->
    <div class="page-header">
      <el-button class="back-btn" text @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <span>我的充值记录</span>
      <el-button class="add-btn" text @click="handleAdd">
        <el-icon><Plus /></el-icon>
      </el-button>
    </div>

    <!-- 余额卡片 -->
    <div class="balance-card">
      <div class="balance-label">当前账户余额</div>
      <div class="balance-amount">
        <span class="currency">¥</span>
        <span class="number">{{ data.user.account || '0.00' }}</span>
      </div>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="date-filter">
        <el-date-picker
            v-model="data.time"
            type="date"
            placeholder="选择日期查询"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            size="large"
            clearable
            @change="load"
        />
      </div>
      <div class="filter-actions">
        <el-button type="primary" size="large" @click="load" :icon="Search">查询</el-button>
        <el-button size="large" @click="reset" :icon="Refresh">重置</el-button>
      </div>
    </div>

    <!-- 统计标题 -->
    <div class="record-stats">
      <span class="stats-label">充值记录</span>
      <el-tag size="small" type="info" round>共 {{ data.total }} 条</el-tag>
    </div>

    <!-- 充值记录卡片列表 (移动端替代表格) -->
    <div class="record-list">
      <el-card v-for="item in data.tableData" :key="item.id" class="record-card" shadow="hover" body-style="padding: 16px">
        <div class="record-header">
          <div class="payment-type">
            <img v-if="item.type === '微信'" src="../../../assets/imgs/wechat.png" class="payment-icon" alt="微信">
            <img v-else-if="item.type === '支付宝'" src="../../../assets/imgs/alipay.png" class="payment-icon" alt="支付宝">
            <span class="type-text">{{ item.type }}</span>
          </div>
          <div class="record-actions">
            <el-button type="danger" text size="small" @click="handleDelete(item.id)">删除</el-button>
          </div>
        </div>
        <div class="record-body">
          <div class="record-info">
            <div class="info-item">
              <span class="label">充值金额</span>
              <span class="value money">¥{{ item.money }}</span>
            </div>
            <div class="info-item">
              <span class="label">充值时间</span>
              <span class="value">{{ item.time }}</span>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 空状态 -->
      <el-empty v-if="data.tableData.length === 0" description="暂无充值记录" :image-size="100" />
    </div>

    <!-- 分页 -->
    <div class="pagination-wrap">
      <el-pagination
          background
          layout="prev, pager, next"
          v-model:page-size="data.pageSize"
          v-model:current-page="data.pageNum"
          :total="data.total"
          @current-change="load"
          hide-on-single-page
      />
    </div>

    <!-- 充值弹窗 (移动端适配) -->
    <el-dialog
        v-model="data.formVisible"
        title="发起充值"
        :show-close="true"
        :close-on-click-modal="false"
        width="90%"
        class="mobile-dialog"
        destroy-on-close
    >
      <el-form
          ref="formRef"
          :model="data.form"
          :rules="data.rules"
          label-width="0"
          class="mobile-form"
      >
        <div class="form-field">
          <div class="field-label">充值金额</div>
          <el-input-number
              v-model="data.form.money"
              :min="1"
              :precision="2"
              controls-position="right"
              class="money-input"
          />
        </div>

        <div class="form-field">
          <div class="field-label">支付方式</div>
          <div class="payment-options">
            <div
                class="payment-option"
                :class="{ active: data.form.type === '微信' }"
                @click="data.form.type = '微信'"
            >
              <img src="../../../assets/imgs/wechat.png" class="option-icon">
              <span>微信</span>
            </div>
            <div
                class="payment-option"
                :class="{ active: data.form.type === '支付宝' }"
                @click="data.form.type = '支付宝'"
            >
              <img src="../../../assets/imgs/alipay.png" class="option-icon">
              <span>支付宝</span>
            </div>
          </div>
        </div>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button size="large" @click="data.formVisible = false">取消</el-button>
          <el-button type="primary" size="large" @click="save" :loading="submitting">立即充值</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import request from "@/utils/request";
import { ElMessageBox, ElMessage } from "element-plus";
import { ArrowLeft, Plus, Search, Refresh } from '@element-plus/icons-vue';

const router = useRouter();
const formRef = ref();
const submitting = ref(false);

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {
    money: 1,
    type: '微信'
  },
  tableData: [],
  time: null,
  rules: {
    money: [
      { required: true, message: '请输入金额', trigger: 'blur' }
    ],
    type: [
      { required: true, message: '请选择支付方式', trigger: 'change' }
    ]
  }
})

// 加载账户余额
const loadAccount = () => {
  request.get(`/user/selectById/` + data.user.id).then(res => {
    data.user.account = res.data.account
  })
}
loadAccount()

// 分页查询充值记录
const load = () => {
  request.get('/recharge/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      userId: data.user.id,
      time: data.time || undefined
    }
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total || 0
  })
}
load()

// 新增充值
const handleAdd = () => {
  data.form = { money: 1, type: '微信' }
  data.formVisible = true
}

// 保存充值
const add = () => {
  submitting.value = true
  data.form.userId = data.user.id
  request.post('/recharge/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('充值成功')
      data.formVisible = false
      load()
      loadAccount()
    } else {
      ElMessage.error(res.msg)
    }
  }).finally(() => {
    submitting.value = false
  })
}

// 弹窗保存
const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      add()
    }
  })
}

// 删除记录
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(() => {
    request.delete('/recharge/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

// 重置筛选
const reset = () => {
  data.time = null
  data.pageNum = 1
  load()
}
</script>

<style scoped>
.mobile-recharge-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 0 0 24px 0;
}

/* 顶部导航 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: white;
  border-bottom: 1px solid #edf2f7;
  position: sticky;
  top: 0;
  z-index: 10;
}

.page-header span {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.back-btn, .add-btn {
  padding: 8px;
  font-size: 20px;
  color: #334155;
}

/* 余额卡片 */
.balance-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  margin: 16px;
  padding: 20px;
  border-radius: 24px;
  color: white;
  box-shadow: 0 10px 20px rgba(102, 126, 234, 0.2);
}

.balance-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 8px;
}

.balance-amount {
  display: flex;
  align-items: baseline;
}

.currency {
  font-size: 20px;
  margin-right: 2px;
}

.number {
  font-size: 36px;
  font-weight: 700;
  line-height: 1.2;
}

/* 筛选栏 */
.filter-bar {
  background: white;
  border-radius: 20px;
  margin: 0 16px 16px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
}

.date-filter {
  margin-bottom: 12px;
}

.date-filter .el-input__wrapper {
  width: 100%;
  border-radius: 30px;
  padding: 0 16px;
}

.filter-actions {
  display: flex;
  gap: 12px;
}

.filter-actions .el-button {
  flex: 1;
  border-radius: 30px;
  height: 44px;
}

/* 记录统计 */
.record-stats {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  margin-bottom: 12px;
}

.stats-label {
  font-weight: 600;
  color: #1e293b;
  font-size: 16px;
}

/* 记录卡片列表 */
.record-list {
  padding: 0 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.record-card {
  border-radius: 20px;
  border: none;
  overflow: hidden;
}

.record-card .el-card__body {
  padding: 16px;
}

.record-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f1f5f9;
}

.payment-type {
  display: flex;
  align-items: center;
  gap: 8px;
}

.payment-icon {
  width: 24px;
  height: 24px;
  object-fit: contain;
}

.type-text {
  font-size: 15px;
  font-weight: 500;
  color: #334155;
}

.record-body {
  margin-bottom: 4px;
}

.record-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.info-item .label {
  color: #64748b;
  font-size: 13px;
}

.info-item .value {
  color: #1e293b;
  font-size: 14px;
  font-weight: 500;
}

.info-item .value.money {
  color: #ef4444;
  font-size: 16px;
  font-weight: 700;
}

/* 分页 */
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin: 24px 0 12px;
}

.el-pagination {
  background: white;
  padding: 8px 16px;
  border-radius: 40px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
}

/* 移动端弹窗 */
.mobile-dialog .el-dialog__header {
  padding: 20px 20px 10px;
  border-bottom: 1px solid #edf2f7;
}

.mobile-dialog .el-dialog__title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.mobile-dialog .el-dialog__body {
  padding: 20px;
}

/* 弹窗表单 */
.mobile-form {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.form-field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field-label {
  font-size: 15px;
  font-weight: 600;
  color: #334155;
}

.money-input {
  width: 100%;
}

.money-input .el-input-number__increase,
.money-input .el-input-number__decrease {
  background: #f1f5f9;
  border: none;
  width: 44px;
}

.money-input .el-input__wrapper {
  padding: 0 50px;
  height: 48px;
  border-radius: 30px;
}

.money-input .el-input__inner {
  text-align: center;
  font-size: 16px;
}

/* 支付方式选项 */
.payment-options {
  display: flex;
  gap: 12px;
}

.payment-option {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 12px;
  background: #f8fafc;
  border: 2px solid transparent;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s;
}

.payment-option.active {
  border-color: #409eff;
  background: #f0f9ff;
}

.option-icon {
  width: 48px;
  height: 48px;
  object-fit: contain;
}

.payment-option span {
  font-size: 14px;
  color: #334155;
}

.dialog-footer {
  display: flex;
  gap: 12px;
  padding: 0 20px 20px;
}

.dialog-footer .el-button {
  flex: 1;
  height: 48px;
  border-radius: 30px;
  font-size: 16px;
}

/* 隐藏原布局容器 */
.front-container {
  display: none;
}
</style>