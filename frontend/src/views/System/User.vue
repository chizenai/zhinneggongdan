<template>
  <div class="user-manage-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增用户
          </el-button>
        </div>
      </template>
      
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.userName" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable />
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
        <el-table-column prop="userName" label="用户名" width="120" />
        <el-table-column prop="nickName" label="昵称" width="120" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="sex" label="性别" width="80">
          <template #default="scope">
            {{ scope.row.sex === 0 ? '男' : scope.row.sex === 1 ? '女' : '未知' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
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
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="warning" link @click="handleResetPassword(scope.row)">重置密码</el-button>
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
        <el-form-item label="用户名" prop="userName">
          <el-input v-model="form.userName" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickName">
          <el-input v-model="form.nickName" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.sex">
            <el-radio :label="0">男</el-radio>
            <el-radio :label="1">女</el-radio>
            <el-radio :label="2">未知</el-radio>
          </el-radio-group>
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
import { getUserList, createUser, updateUser, resetPassword, deleteUser } from '../../api/user'

export default {
  name: 'UserManage',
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
      userName: '',
      phone: '',
      status: null
    })
    
    const form = reactive({
      id: null,
      userName: '',
      nickName: '',
      password: '',
      email: '',
      phone: '',
      sex: 2,
      status: 1
    })
    
    const rules = {
      userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
      nickName: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
      password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
    }
    
    const dialogTitle = computed(() => isEdit.value ? '编辑用户' : '新增用户')
    
    const fetchData = async () => {
      loading.value = true
      try {
        const res = await getUserList(searchForm)
        tableData.value = res.data.records
        total.value = res.total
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
      searchForm.userName = ''
      searchForm.phone = ''
      searchForm.status = null
      searchForm.pageNum = 1
      fetchData()
    }
    
    const handleAdd = () => {
      isEdit.value = false
      form.id = null
      form.userName = ''
      form.nickName = ''
      form.password = ''
      form.email = ''
      form.phone = ''
      form.sex = 2
      form.status = 1
      dialogVisible.value = true
    }
    
    const handleEdit = (row) => {
      isEdit.value = true
      form.id = row.id
      form.userName = row.userName
      form.nickName = row.nickName
      form.email = row.email || ''
      form.phone = row.phone || ''
      form.sex = row.sex ?? 2
      form.status = row.status ?? 1
      dialogVisible.value = true
    }
    
    const handleResetPassword = async (row) => {
      try {
        const { value: newPassword } = await ElMessageBox.prompt('请输入新密码', '重置密码', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputType: 'password',
          inputPlaceholder: '请输入新密码'
        })
        
        if (!newPassword || newPassword.length < 6) {
          ElMessage.warning('密码长度不能少于6位')
          return
        }
        
        await resetPassword(row.id, newPassword)
        ElMessage.success('密码重置成功')
      } catch {
        // 用户取消
      }
    }
    
    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await deleteUser(row.id)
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
        if (isEdit.value) {
          await updateUser(form)
          ElMessage.success('更新成功')
        } else {
          await createUser(form)
          ElMessage.success('创建成功')
        }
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
      handleResetPassword,
      handleDelete,
      handleSubmit
    }
  }
}
</script>

<style lang="scss" scoped>
.user-manage-container {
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
