<template>
  <div class="ticket-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>工单列表</span>
          <el-button type="primary" @click="goToAdd">
            <el-icon><Plus /></el-icon>
            新建工单
          </el-button>
        </div>
      </template>
      
      <el-form :model="searchForm" inline class="search-form">
        <el-form-item label="工单号">
          <el-input v-model="searchForm.ticketNo" placeholder="请输入工单号" clearable />
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="searchForm.title" placeholder="请输入标题" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待分配" :value="0" />
            <el-option label="待处理" :value="1" />
            <el-option label="处理中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已关闭" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="searchForm.priority" placeholder="请选择优先级" clearable>
            <el-option label="低" :value="1" />
            <el-option label="中" :value="2" />
            <el-option label="高" :value="3" />
            <el-option label="紧急" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="ticketNo" label="工单号" width="200" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="typeName" label="类型" width="120" />
        <el-table-column prop="priorityName" label="优先级" width="80">
          <template #default="scope">
            <el-tag :type="getPriorityType(scope.row.priority)">
              {{ getPriorityName(scope.row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="statusName" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusName(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitUserName" label="提交人" width="100" />
        <el-table-column prop="handleUserName" label="处理人" width="100" />
        <el-table-column prop="submitTime" label="提交时间" width="160">
          <template #default="scope">
            {{ formatTime(scope.row.submitTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="goToDetail(scope.row.id)">详情</el-button>
            <el-button type="primary" link @click="goToEdit(scope.row.id)">编辑</el-button>
            <el-button 
              v-if="isOperator && scope.row.status === 0"
              type="success" 
              link 
              @click="handleTake(scope.row)"
            >
              接单
            </el-button>
            <el-button 
              v-if="isOperator && (scope.row.status === 1 || scope.row.status === 2)"
              type="success" 
              link 
              @click="handleComplete(scope.row)"
            >
              完成
            </el-button>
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
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getTicketList, takeTicket, completeTicket } from '../../api/ticket'

export default {
  name: 'TicketList',
  components: { Plus },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const store = useStore()
    
    const loading = ref(false)
    const tableData = ref([])
    const total = ref(0)
    
    const isOperator = computed(() => store.getters.isOperator)
    
    const searchForm = reactive({
      pageNum: 1,
      pageSize: 10,
      ticketNo: '',
      title: '',
      status: null,
      priority: null
    })
    
    const getStatusName = (status) => {
      const map = { 0: '待分配', 1: '待处理', 2: '处理中', 3: '已完成', 4: '已关闭' }
      return map[status] || '未知'
    }
    
    const getStatusType = (status) => {
      const map = { 0: 'info', 1: 'warning', 2: 'primary', 3: 'success', 4: 'info' }
      return map[status] || 'info'
    }
    
    const getPriorityName = (priority) => {
      const map = { 1: '低', 2: '中', 3: '高', 4: '紧急' }
      return map[priority] || '中'
    }
    
    const getPriorityType = (priority) => {
      const map = { 1: 'info', 2: 'warning', 3: 'danger', 4: 'danger' }
      return map[priority] || 'warning'
    }
    
    const formatTime = (time) => {
      if (!time) return '-'
      return time
    }
    
    const fetchData = async () => {
      loading.value = true
      try {
        const params = { ...searchForm }
        
        const type = route.query.type
        if (type === 'my') {
          params.submitUserId = store.state.user?.id
        } else if (type === 'handle') {
          params.handleUserId = store.state.user?.id
        }
        
        const res = await getTicketList(params)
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
      searchForm.ticketNo = ''
      searchForm.title = ''
      searchForm.status = null
      searchForm.priority = null
      searchForm.pageNum = 1
      fetchData()
    }
    
    const goToAdd = () => router.push('/ticket/add')
    const goToDetail = (id) => router.push(`/ticket/detail/${id}`)
    const goToEdit = (id) => router.push(`/ticket/edit/${id}`)
    
    const handleTake = async (row) => {
      try {
        await ElMessageBox.confirm('确定要接这个工单吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await takeTicket(row.id)
        ElMessage.success('接单成功')
        fetchData()
      } catch {
        // 用户取消
      }
    }
    
    const handleComplete = async (row) => {
      try {
        const { value: handleContent } = await ElMessageBox.prompt('请输入处理结果', '完成工单', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputPlaceholder: '请输入处理结果（选填）',
          inputType: 'textarea'
        })
        
        await completeTicket(row.id, handleContent)
        ElMessage.success('工单已完成')
        fetchData()
      } catch {
        // 用户取消
      }
    }
    
    watch(() => route.query.type, () => {
      fetchData()
    })
    
    onMounted(() => {
      fetchData()
    })
    
    return {
      loading,
      tableData,
      total,
      searchForm,
      isOperator,
      getStatusName,
      getStatusType,
      getPriorityName,
      getPriorityType,
      formatTime,
      handleSearch,
      resetSearch,
      goToAdd,
      goToDetail,
      goToEdit,
      handleTake,
      handleComplete
    }
  }
}
</script>

<style lang="scss" scoped>
.ticket-list-container {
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
