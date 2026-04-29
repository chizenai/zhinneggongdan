<template>
  <div class="ticket-detail-container">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>工单详情</span>
          <div>
            <el-button v-if="canEdit" type="primary" link @click="goToEdit">编辑</el-button>
            <el-button 
              v-if="canTake"
              type="success" 
              @click="handleTake"
            >
              接单
            </el-button>
            <el-button 
              v-if="canComplete"
              type="success" 
              @click="handleComplete"
            >
              完成工单
            </el-button>
            <el-button 
              v-if="canClose"
              type="danger" 
              @click="handleClose"
            >
              关闭工单
            </el-button>
          </div>
        </div>
      </template>
      
      <el-descriptions :column="2" border>
        <el-descriptions-item label="工单号">{{ ticket.ticketNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(ticket.status)">{{ getStatusName(ticket.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="工单类型">{{ ticket.typeName }}</el-descriptions-item>
        <el-descriptions-item label="优先级">
          <el-tag :type="getPriorityType(ticket.priority)">{{ getPriorityName(ticket.priority) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="提交人">{{ ticket.submitUserName }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatTime(ticket.submitTime) }}</el-descriptions-item>
        <el-descriptions-item label="处理人">{{ ticket.handleUserName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ formatTime(ticket.handleTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ formatTime(ticket.completeTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="期望完成时间">{{ formatTime(ticket.expectedTime) || '-' }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider>工单内容</el-divider>
      
      <div class="ticket-content">
        <h4>{{ ticket.title }}</h4>
        <p>{{ ticket.content }}</p>
      </div>
      
      <el-divider>客户信息</el-divider>
      
      <el-descriptions :column="2" border>
        <el-descriptions-item label="客户姓名">{{ ticket.customerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ ticket.customerPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="电子邮箱">{{ ticket.customerEmail || '-' }}</el-descriptions-item>
        <el-descriptions-item label="客户地址">{{ ticket.customerAddress || '-' }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider v-if="ticket.aiAnalysis">AI分析结果</el-divider>
      
      <el-alert
        v-if="ticket.aiAnalysis"
        :title="ticket.aiAnalysis"
        type="info"
        show-icon
        :closable="false"
      />
      
      <el-divider>处理记录</el-divider>
      
      <el-timeline>
        <el-timeline-item
          v-for="(record, index) in records"
          :key="record.id"
          :timestamp="formatTime(record.createTime)"
          placement="top"
        >
          <el-card :shadow="hover">
            <template #header>
              <div class="timeline-header">
                <span>{{ record.actionType }}</span>
                <span class="user">{{ record.createUserName || '系统' }}</span>
              </div>
            </template>
            {{ record.actionContent }}
          </el-card>
        </el-timeline-item>
        
        <el-timeline-item
          v-if="records.length === 0"
          timestamp=""
          placement="top"
        >
          <el-card>
            暂无处理记录
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTicket, getTicketRecords, takeTicket, completeTicket, closeTicket } from '../../api/ticket'

export default {
  name: 'TicketDetail',
  setup() {
    const router = useRouter()
    const route = useRoute()
    const store = useStore()
    
    const loading = ref(false)
    const ticket = ref({})
    const records = ref([])
    
    const isOperator = computed(() => store.getters.isOperator)
    const isAdmin = computed(() => store.getters.isAdmin)
    const currentUserId = computed(() => store.state.user?.id)
    
    const canEdit = computed(() => {
      return ticket.value.submitUserId === currentUserId.value || isAdmin.value
    })
    
    const canTake = computed(() => {
      return isOperator.value && ticket.value.status === 0
    })
    
    const canComplete = computed(() => {
      return isOperator.value && 
             ticket.value.handleUserId === currentUserId.value &&
             (ticket.value.status === 1 || ticket.value.status === 2)
    })
    
    const canClose = computed(() => {
      return (ticket.value.submitUserId === currentUserId.value || isAdmin.value) &&
             ticket.value.status !== 4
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
      if (!time) return ''
      return time
    }
    
    const loadData = async () => {
      const id = route.params.id
      if (!id) return
      
      loading.value = true
      try {
        const [ticketRes, recordsRes] = await Promise.all([
          getTicket(id),
          getTicketRecords(id)
        ])
        ticket.value = ticketRes.data
        records.value = recordsRes.data
      } catch (error) {
        console.error('Load data error:', error)
      } finally {
        loading.value = false
      }
    }
    
    const goToEdit = () => {
      router.push(`/ticket/edit/${route.params.id}`)
    }
    
    const handleTake = async () => {
      try {
        await ElMessageBox.confirm('确定要接这个工单吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await takeTicket(route.params.id)
        ElMessage.success('接单成功')
        loadData()
      } catch {
        // 用户取消
      }
    }
    
    const handleComplete = async () => {
      try {
        const { value: handleContent } = await ElMessageBox.prompt('请输入处理结果', '完成工单', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          inputPlaceholder: '请输入处理结果（选填）',
          inputType: 'textarea'
        })
        
        await completeTicket(route.params.id, handleContent)
        ElMessage.success('工单已完成')
        loadData()
      } catch {
        // 用户取消
      }
    }
    
    const handleClose = async () => {
      try {
        await ElMessageBox.confirm('确定要关闭这个工单吗？关闭后将无法恢复。', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await closeTicket(route.params.id)
        ElMessage.success('工单已关闭')
        loadData()
      } catch {
        // 用户取消
      }
    }
    
    onMounted(() => {
      loadData()
    })
    
    return {
      loading,
      ticket,
      records,
      canEdit,
      canTake,
      canComplete,
      canClose,
      getStatusName,
      getStatusType,
      getPriorityName,
      getPriorityType,
      formatTime,
      goToEdit,
      handleTake,
      handleComplete,
      handleClose
    }
  }
}
</script>

<style lang="scss" scoped>
.ticket-detail-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .ticket-content {
    h4 {
      margin: 0 0 10px 0;
      color: #303133;
    }
    p {
      white-space: pre-wrap;
      color: #606266;
      line-height: 1.6;
    }
  }
  
  .timeline-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .user {
      color: #909399;
      font-size: 12px;
    }
  }
}
</style>
