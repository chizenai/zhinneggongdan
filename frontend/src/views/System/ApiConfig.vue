<template>
  <div class="api-config-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>API配置管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增配置
          </el-button>
        </div>
      </template>
      
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="配置名称">
          <el-input v-model="searchForm.configName" placeholder="请输入配置名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="configName" label="配置名称" width="180" />
        <el-table-column prop="configKey" label="配置键" width="200" />
        <el-table-column prop="configValue" label="配置值" min-width="200" show-overflow-tooltip>
          <template #default="scope">
            <span v-if="scope.row.configKey.includes('key') || scope.row.configKey.includes('secret')">
              ****{{ scope.row.configValue ? scope.row.configValue.slice(-4) : '' }}
            </span>
            <span v-else>{{ scope.row.configValue }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="scope">
            {{ scope.row.createTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="searchForm.pageNum"
        v-model:page-size="searchForm.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
    
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="配置名称" prop="configName">
          <el-input v-model="form.configName" placeholder="请输入配置名称" />
        </el-form-item>
        <el-form-item label="配置键" prop="configKey">
          <el-input v-model="form.configKey" placeholder="请输入配置键" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="配置值" prop="configValue">
          <el-input
            v-model="form.configValue"
            type="textarea"
            :rows="3"
            placeholder="请输入配置值"
            show-password
          />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="2"
            placeholder="请输入描述"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

export default {
  name: 'ApiConfig',
  components: { Plus },
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const tableData = ref([])
    const total = ref(0)
    const dialogVisible = ref(false)
    const formRef = ref(null)
    const isEdit = ref(false)
    
    const searchForm = reactive({
      pageNum: 1,
      pageSize: 10,
      configName: '',
      status: null
    })
    
    const form = reactive({
      id: null,
      configName: '',
      configKey: '',
      configValue: '',
      description: '',
      status: 1
    })
    
    const rules = {
      configName: [{ required: true, message: '请输入配置名称', trigger: 'blur' }],
      configKey: [{ required: true, message: '请输入配置键', trigger: 'blur' }],
      configValue: [{ required: true, message: '请输入配置值', trigger: 'blur' }]
    }
    
    const dialogTitle = computed(() => isEdit.value ? '编辑配置' : '新增配置')
    
    const mockApiData = [
      {
        id: 1,
        configName: '智谱AI API密钥',
        configKey: 'zhipu_api_key',
        configValue: 'addd08212e6a4c5bac910ff38829df27.EJIxlK6HRpZqG0yN',
        description: '智谱AI开放平台API密钥',
        status: 1,
        createTime: '2024-01-01 00:00:00'
      },
      {
        id: 2,
        configName: '智谱AI Base URL',
        configKey: 'zhipu_base_url',
        configValue: 'https://open.bigmodel.cn/api/paas/v4',
        description: '智谱AI API基础URL',
        status: 1,
        createTime: '2024-01-01 00:00:00'
      }
    ]
    
    const fetchData = async () => {
      loading.value = true
      try {
        tableData.value = mockApiData
        total.value = 2
      } catch (error) {
        console.error('Fetch data error:', error)
      } finally {
        loading.value = false
      }
    }
    
    const handleSearch = () => {
      searchForm.pageNum = 1
      fetchData()
    }
    
    const resetSearch = () => {
      searchForm.configName = ''
      searchForm.status = null
      searchForm.pageNum = 1
      fetchData()
    }
    
    const handleAdd = () => {
      isEdit.value = false
      form.id = null
      form.configName = ''
      form.configKey = ''
      form.configValue = ''
      form.description = ''
      form.status = 1
      dialogVisible.value = true
    }
    
    const handleEdit = (row) => {
      isEdit.value = true
      form.id = row.id
      form.configName = row.configName
      form.configKey = row.configKey
      form.configValue = row.configValue
      form.description = row.description
      form.status = row.status
      dialogVisible.value = true
    }
    
    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm('确定要删除该配置吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        ElMessage.success('删除成功')
        fetchData()
      } catch {
        // 用户取消
      }
    }
    
    const handleSubmit = async () => {
      const valid = await formRef.value.validate().catch(() => false)
      if (!valid) return
      
      submitting.value = true
      try {
        ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
        dialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error('Submit error:', error)
      } finally {
        submitting.value = false
      }
    }
    
    onMounted(() => {
      fetchData()
    })
    
    return {
      loading,
      submitting,
      tableData,
      total,
      dialogVisible,
      formRef,
      isEdit,
      searchForm,
      form,
      rules,
      dialogTitle,
      handleSearch,
      resetSearch,
      handleAdd,
      handleEdit,
      handleDelete,
      handleSubmit
    }
  }
}
</script>

<style lang="scss" scoped>
.api-config-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .search-form {
    margin-bottom: 20px;
  }
}
</style>
