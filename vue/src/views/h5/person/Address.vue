<template>
  <div class="h5-address">
    <div class="page-header">
      <el-button text @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <span style="font-size: 18px; font-weight: bold;">收货地址</span>
      <el-button text @click="showAddDialog">添加</el-button>
    </div>

    <div v-if="data.loading" style="padding: 40px; text-align: center;">
      <el-skeleton :rows="3" animated />
    </div>

    <div v-else-if="data.addressList.length === 0" style="padding: 60px 20px; text-align: center;">
      <el-empty description="暂无收货地址" />
      <el-button type="primary" @click="showAddDialog" style="margin-top: 20px;">添加新地址</el-button>
    </div>

    <div v-else class="address-list">
      <div v-for="item in data.addressList" :key="item.id" class="address-item">
        <div class="address-content">
          <div class="address-top">
            <span class="name">{{ item.receiverName }}</span>
            <span class="phone">{{ item.receiverPhone }}</span>
            <el-tag v-if="item.isDefault === 1" size="small" type="danger">默认</el-tag>
            <el-tag v-if="item.label" size="small" type="warning" style="margin-left: 5px;">{{ item.label }}</el-tag>
          </div>
          <div class="address-text">{{ item.province }}{{ item.city }}{{ item.district }}{{ item.detailAddress }}</div>
        </div>
        <div class="address-actions">
          <el-button type="primary" link size="small" @click="showEditDialog(item)">编辑</el-button>
          <el-button type="danger" link size="small" @click="deleteAddress(item)">删除</el-button>
        </div>
      </div>
    </div>

    <el-dialog :title="data.editTitle" v-model="data.dialogVisible" width="95%" :close-on-click-modal="false">
      <el-form :model="data.form" label-width="80px" label-position="left">
        <el-form-item label="收件人">
          <el-input v-model="data.form.receiverName" placeholder="收件人姓名" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="data.form.receiverPhone" placeholder="联系电话" />
        </el-form-item>
        <el-form-item label="地区">
          <el-row :gutter="8" style="width:100%">
            <el-col :span="8"><el-input v-model="data.form.province" placeholder="省" /></el-col>
            <el-col :span="8"><el-input v-model="data.form.city" placeholder="市" /></el-col>
            <el-col :span="8"><el-input v-model="data.form.district" placeholder="区" /></el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="data.form.detailAddress" placeholder="街道门牌号" />
        </el-form-item>
        <el-form-item label="标签">
          <el-radio-group v-model="data.form.label">
            <el-radio value="">无</el-radio>
            <el-radio value="家">家</el-radio>
            <el-radio value="公司">公司</el-radio>
            <el-radio value="学校">学校</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="data.form.isDefault" :true-value="1" :false-value="0">设为默认地址</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import router from "@/router";
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";
import { ArrowLeft } from "@element-plus/icons-vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  addressList: [],
  loading: true,
  dialogVisible: false,
  editTitle: '添加地址',
  isEdit: false,
  form: { id: null, userId: null, receiverName: '', receiverPhone: '', province: '', city: '', district: '', detailAddress: '', label: '', isDefault: 0 }
})

const loadAddressList = () => {
  const userId = data.user?.id;
  if (!userId) return;
  data.loading = true;
  request.get('/userLocation/selectByUserId/' + userId).then(res => {
    if (res.code === '200') data.addressList = res.data || [];
  }).finally(() => { data.loading = false; });
}

const showAddDialog = () => {
  data.isEdit = false;
  data.editTitle = '添加地址';
  data.form = { id: null, userId: data.user.id, receiverName: '', receiverPhone: '', province: '', city: '', district: '', detailAddress: '', label: '', isDefault: 0 };
  data.dialogVisible = true;
}

const showEditDialog = (item) => {
  data.isEdit = true;
  data.editTitle = '编辑地址';
  data.form = { ...item, isDefault: item.isDefault || 0 };
  data.dialogVisible = true;
}

const saveAddress = () => {
  if (!data.form.receiverName || !data.form.receiverPhone || !data.form.detailAddress) {
    ElMessage.warning('请填写完整信息'); return;
  }
  const fn = data.isEdit ? request.put : request.post;
  const url = data.isEdit ? '/userLocation/update' : '/userLocation/add';
  fn(url, { ...data.form, userId: data.user.id }).then(res => {
    if (res.code === '200') {
      ElMessage.success('保存成功');
      data.dialogVisible = false;
      loadAddressList();
    } else { ElMessage.error(res.msg); }
  });
}

const deleteAddress = (item) => {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(() => {
    request.delete('/userLocation/delete/' + item.id).then(res => {
      if (res.code === '200') { ElMessage.success('已删除'); loadAddressList(); }
    });
  }).catch(() => {});
}

onMounted(loadAddressList);
</script>

<style scoped>
.h5-address { padding: 10px; background: #f5f5f5; min-height: 100vh; }
.page-header { display: flex; justify-content: space-between; align-items: center; padding: 10px 0; }
.address-item { background: #fff; border-radius: 8px; padding: 14px; margin-bottom: 10px; display: flex; }
.address-content { flex: 1; }
.address-top { margin-bottom: 6px; }
.name { font-weight: bold; font-size: 15px; }
.phone { color: #666; margin-left: 10px; font-size: 14px; }
.address-text { font-size: 13px; color: #606266; }
.address-actions { display: flex; flex-direction: column; justify-content: center; gap: 5px; margin-left: 10px; }
</style>
