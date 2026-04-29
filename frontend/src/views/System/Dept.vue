<template>
  <div class="dept-manage-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>部门管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增部门
          </el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" row-key="id" default-expand-all style="width: 100%">
        <el-table-column prop="deptName" label="部门名称" />
        <el-table-column prop="orderNum" label="排序" width="100" />
        <el-table-column prop="leader" label="负责人" width="120" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleAdd(scope.row)">新增子部门</el-button>
            <el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级部门">
          <el-tree-select
            v-model="form.parentId"
            :data="deptTree"
            :props="{ label: 'deptName', value: 'id', children: 'children' }"
            placeholder="请选择上级部门"
            clearable
            check-strictly
            :default-expand-all="true"
          />
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" placeholder="请输入部门名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.orderNum" :min="0" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.leader" placeholder="请输入负责人" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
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
  name: 'DeptManage',
  components: { Plus },
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const tableData = ref([])
    const deptTree = ref([])
    const dialogVisible = ref(false)
    const formRef = ref(null)
    const isEdit = ref(false)
    
    const form = reactive({
      id: null,
      parentId: 0,
      deptName: '',
      orderNum: 0,
      leader: '',
      phone: '',
      email: '',
      status: 1
    })
    
    const rules = {
      deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
    }
    
    const dialogTitle = computed(() => isEdit.value ? '编辑部门' : '新增部门')
    
    const mockDeptData = [
      {
        id: 1,
        parentId: 0,
        deptName: '总公司',
        orderNum: 0,
        leader: '张总',
        phone: '13800138000',
        email: 'admin@company.com',
        status: 1,
        children: [
          {
            id: 2,
            parentId: 1,
            deptName: '技术部',
            orderNum: 1,
            leader: '李经理',
            phone: '13800138001',
            email: 'tech@company.com',
            status: 1,
            children: []
          },
          {
            id: 3,
            parentId: 1,
            deptName: '运维部',
            orderNum: 2,
            leader: '王经理',
            phone: '13800138002',
            email: 'ops@company.com',
            status: 1,
            children: []
          },
          {
            id: 4,
            parentId: 1,
            deptName: '客服部',
            orderNum: 3,
            leader: '赵经理',
            phone: '13800138003',
            email: 'customer@company.com',
            status: 1,
            children: []
          }
        ]
      }
    ]
    
    const fetchData = async () => {
      loading.value = true
      try {
        tableData.value = mockDeptData
        deptTree.value = mockDeptData
      } catch (error) {
        console.error('Fetch data error:', error)
      } finally {
        loading.value = false
      }
    }
    
    const handleAdd = (parent) => {
      isEdit.value = false
      form.id = null
      form.parentId = parent ? parent.id : 0
      form.deptName = ''
      form.orderNum = 0
      form.leader = ''
      form.phone = ''
      form.email = ''
      form.status = 1
      dialogVisible.value = true
    }
    
    const handleEdit = (row) => {
      isEdit.value = true
      form.id = row.id
      form.parentId = row.parentId
      form.deptName = row.deptName
      form.orderNum = row.orderNum
      form.leader = row.leader
      form.phone = row.phone
      form.email = row.email
      form.status = row.status
      dialogVisible.value = true
    }
    
    const handleDelete = async (row) => {
      if (row.children && row.children.length > 0) {
        ElMessage.warning('该部门存在子部门，不允许删除')
        return
      }
      
      try {
        await ElMessageBox.confirm('确定要删除该部门吗？', '提示', {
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
      deptTree,
      dialogVisible,
      formRef,
      isEdit,
      form,
      rules,
      dialogTitle,
      handleAdd,
      handleEdit,
      handleDelete,
      handleSubmit
    }
  }
}
</script>

<style lang="scss" scoped>
.dept-manage-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
