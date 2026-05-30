<template>
  <div>
    <!-- 查询区域 -->
    <div class="card" style="margin-bottom: 5px;">
      <el-input v-model="data.name" style="width: 200px; margin-right: 10px" placeholder="门票名称" clearable></el-input>
      <el-select v-model="data.scenicId" placeholder="选择景点" style="width: 200px; margin-right: 10px" clearable>
        <el-option v-for="item in data.scenicList" :key="item.id" :value="item.id" :label="item.name"></el-option>
      </el-select>
      <el-select v-model="data.ticketTypeId" placeholder="选择门票类型" style="width:200px; margin-right:10px" clearable>
        <el-option v-for="item in data.ticketTypeList" :key="item.id" :value="item.id" :label="item.typeName"></el-option>
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" @click="reset">重置</el-button>
    </div>

    <!-- 表格 -->
    <div class="card" style="margin-bottom: 5px">
      <div style="margin-bottom: 10px">
        <el-button type="primary" @click="handleAdd">新增</el-button>
      </div>
      <el-table :data="data.tableData" stripe border>
        <el-table-column prop="scenicName" label="景点名称" width="120"></el-table-column>
        <el-table-column prop="ticketTypeName" label="门票类型" width="120"></el-table-column>
        <el-table-column prop="name" label="门票名称" width="150"></el-table-column>
        <el-table-column prop="description" label="门票描述" width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="price" label="价格(元)" width="100"></el-table-column>
        <el-table-column prop="dailyLimit" label="每日限购" width="80"></el-table-column>
        <el-table-column prop="advanceDays" label="提前天数" width="80"></el-table-column>
        <el-table-column prop="refundPolicy" label="退改政策" width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="status" label="上架状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === '上架' ? 'success' : 'danger'">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="creatTime" label="创建时间" width="160"></el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="card">
      <el-pagination @current-change="load" background layout="total, prev, pager, next"
                     v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="data.form.id ? '编辑门票' : '新增门票'" width="40%" v-model="data.formVisible"
               :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="100px" style="padding-right: 30px; padding-top: 20px">
        <el-form-item label="景点" prop="scenicId">
          <el-select v-model="data.form.scenicId" placeholder="请选择景点" style="width: 100%"
                     @change="val => { data.form.scenicName = data.scenicList.find(item => item.id === val)?.name || '' }">
            <el-option v-for="item in data.scenicList" :key="item.id" :value="item.id" :label="item.name"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="门票类型" prop="ticketTypeId">
          <el-select v-model="data.form.ticketTypeId" placeholder="请选择门票类型" style="width:100%"
                     @change="val => { data.form.ticketTypeName = data.ticketTypeList.find(item => item.id === val)?.typeName || '' }">
            <el-option v-for="item in data.ticketTypeList" :key="item.id" :value="item.id" :label="item.typeName"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="门票名称" prop="name">
          <el-input v-model="data.form.name" placeholder="请输入门票名称"></el-input>
        </el-form-item>
        <el-form-item label="门票描述" prop="description">
          <el-input type="textarea" :rows="2" v-model="data.form.description" placeholder="请输入门票描述"></el-input>
        </el-form-item>
        <el-form-item label="价格(元)" prop="price">
          <el-input-number v-model="data.form.price" :min="0.01" :precision="2" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="每日限购" prop="dailyLimit">
          <el-input-number v-model="data.form.dailyLimit" :min="1" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="提前预订天数" prop="advanceDays">
          <el-input-number v-model="data.form.advanceDays" :min="0" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="退改政策" prop="refundPolicy">
          <el-select v-model="data.form.refundPolicy" placeholder="请选择退改政策" style="width: 100%">
            <el-option label="不可退改" value="不可退改"></el-option>
            <el-option label="出发前24小时免费退改" value="出发前24小时免费退改"></el-option>
            <el-option label="随时退" value="随时退"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="上架状态" prop="status">
          <el-radio-group v-model="data.form.status">
            <el-radio-button label="上架" value="上架"></el-radio-button>
            <el-radio-button label="下架" value="下架"></el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取消</el-button>
          <el-button type="primary" @click="save">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import { reactive, ref, onMounted } from "vue";
import { ElMessageBox, ElMessage } from "element-plus";

const formRef = ref();
const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  scenicList: [],
  scenicId: null,
  ticketTypeList: [],
  ticketTypeId: null,
  name: null,
  rules: {
    scenicId: [
      { required: true, message: '请选择景点', trigger: 'change' }
    ],
    ticketTypeId: [
      { required: true, message: '请选择门票类型', trigger: 'change' }
    ],
    name: [
      { required: true, message: '请输入门票名称', trigger: 'blur' }
    ],
    //description: [
    //  { required: true, message: '请输入门票描述', trigger: 'blur' }
    //],
    price: [
      { required: true, message: '请输入价格', trigger: 'blur' }
    ],
    dailyLimit: [
      { required: true, message: '请输入每日限购数量', trigger: 'blur' }
    ],
    advanceDays: [
      { required: true, message: '请输入提前预订天数', trigger: 'blur' }
    ],
    //refundPolicy: [
    //  { required: true, message: '请选择退改政策', trigger: 'change' }
    //],
    status: [
      { required: true, message: '请选择上架状态', trigger: 'change' }
    ]
  }
});

// 加载景点列表（排除免费景点）
const loadScenicList = () => {
  request.get('/scenic/selectAll').then(res => {
    // 过滤掉 ticket 为 '免费' 的景点
    data.scenicList = (res.data || []).filter(item => item.ticket !== '免费');
  });
};

// 加载门票类型列表
const loadTicketTypeList = () => {
  request.get('/ticketType/selectAll').then(res => {
    data.ticketTypeList = res.data || [];
  });
};

// 分页查询
const load = () => {
  request.get('/ticket/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      scenicId: data.scenicId,
      ticketTypeId: data.ticketTypeId
    }
  }).then(res => {
    data.tableData = res.data?.list || [];
    data.total = res.data?.total || 0;
  });
};

// 新增
const handleAdd = () => {
  data.form = {
    status: '上架',
    dailyLimit: 100,
    advanceDays: 0
  };
  data.formVisible = true;
};

// 编辑
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row));
  data.formVisible = true;
};

// 新增保存
const add = () => {
  request.post('/ticket/add', data.form).then(res => {
    if (res.code === '200') {
      load();
      ElMessage.success('操作成功');
      data.formVisible = false;
    } else {
      ElMessage.error(res.msg);
    }
  });
};

// 编辑保存
const update = () => {
  request.put('/ticket/update', data.form).then(res => {
    if (res.code === '200') {
      load();
      ElMessage.success('操作成功');
      data.formVisible = false;
    } else {
      ElMessage.error(res.msg);
    }
  });
};

// 弹窗保存
const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.id ? update() : add();
    }
  });
};

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(() => {
    request.delete('/ticket/delete/' + id).then(res => {
      if (res.code === '200') {
        load();
        ElMessage.success('操作成功');
      } else {
        ElMessage.error(res.msg);
      }
    });
  }).catch(() => {});
};

// 重置
const reset = () => {
  data.name = null;
  data.scenicId = null;
  data.ticketTypeId = null;
  load();
};

// 初始化加载
onMounted(() => {
  loadScenicList();
  loadTicketTypeList();
  load();
});
</script>