<template>
  <div class="home-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData.totalTickets || 0 }}</div>
              <div class="stat-label">总工单数</div>
            </div>
            <div class="stat-icon">
              <el-icon :size="40" color="#409EFF"><Document /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData.pendingTickets || 0 }}</div>
              <div class="stat-label">待处理</div>
            </div>
            <div class="stat-icon">
              <el-icon :size="40" color="#E6A23C"><Clock /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData.completedTickets || 0 }}</div>
              <div class="stat-label">已完成</div>
            </div>
            <div class="stat-icon">
              <el-icon :size="40" color="#67C23A"><CircleCheck /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData.totalUsers || 0 }}</div>
              <div class="stat-label">用户总数</div>
            </div>
            <div class="stat-icon">
              <el-icon :size="40" color="#F56C6C"><User /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>工单状态分布</span>
          </template>
          <div ref="statusChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近工单</span>
            <el-button type="primary" link @click="goToTicketList">查看全部</el-button>
          </template>
          <el-table :data="recentTickets" style="width: 100%">
            <el-table-column prop="ticketNo" label="工单号" width="180" />
            <el-table-column prop="title" label="标题" min-width="150" />
            <el-table-column prop="statusName" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">{{ getStatusName(scope.row.status) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>快速操作</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="4">
              <el-card shadow="hover" class="quick-card" @click="goToAddTicket">
                <div class="quick-item">
                  <el-icon :size="40" color="#409EFF"><Plus /></el-icon>
                  <span class="quick-text">新建工单</span>
                </div>
              </el-card>
            </el-col>
            <el-col :span="4">
              <el-card shadow="hover" class="quick-card" @click="goToMyTickets">
                <div class="quick-item">
                  <el-icon :size="40" color="#67C23A"><Document /></el-icon>
                  <span class="quick-text">我的工单</span>
                </div>
              </el-card>
            </el-col>
            <el-col :span="4" v-if="isOperator">
              <el-card shadow="hover" class="quick-card" @click="goToMyHandleTickets">
                <div class="quick-item">
                  <el-icon :size="40" color="#E6A23C"><Edit /></el-icon>
                  <span class="quick-text">待处理工单</span>
                </div>
              </el-card>
            </el-col>
            <el-col :span="4">
              <el-card shadow="hover" class="quick-card" @click="goToDashboard">
                <div class="quick-item">
                  <el-icon :size="40" color="#F56C6C"><DataAnalysis /></el-icon>
                  <span class="quick-text">数据看板</span>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, reactive, onMounted, nextTick, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import * as echarts from 'echarts'
import { Document, Clock, CircleCheck, User, Plus, Edit, DataAnalysis } from '@element-plus/icons-vue'
import { getDashboardData } from '../../api/statistics'

export default {
  name: 'Home',
  components: { Document, Clock, CircleCheck, User, Plus, Edit, DataAnalysis },
  setup() {
    const router = useRouter()
    const store = useStore()
    
    const statusChartRef = ref(null)
    const dashboardData = reactive({})
    const recentTickets = ref([])
    
    const isOperator = computed(() => store.getters.isOperator)
    
    const getStatusName = (status) => {
      const statusMap = {
        0: '待分配',
        1: '待处理',
        2: '处理中',
        3: '已完成',
        4: '已关闭'
      }
      return statusMap[status] || '未知'
    }
    
    const getStatusType = (status) => {
      const typeMap = {
        0: 'info',
        1: 'warning',
        2: 'primary',
        3: 'success',
        4: 'info'
      }
      return typeMap[status] || 'info'
    }
    
    const initStatusChart = () => {
      if (!statusChartRef.value) return
      
      const chart = echarts.init(statusChartRef.value)
      
      const data = dashboardData.statusDistribution || [
        { name: '待分配', value: 0 },
        { name: '待处理', value: 0 },
        { name: '处理中', value: 0 },
        { name: '已完成', value: 0 },
        { name: '已关闭', value: 0 }
      ]
      
      const option = {
        tooltip: {
          trigger: 'item'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '工单状态',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: false
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 16,
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: data
          }
        ],
        color: ['#909399', '#E6A23C', '#409EFF', '#67C23A', '#909399']
      }
      
      chart.setOption(option)
      
      window.addEventListener('resize', () => {
        chart.resize()
      })
    }
    
    const loadDashboardData = async () => {
      try {
        const res = await getDashboardData()
        Object.assign(dashboardData, res.data)
        recentTickets.value = res.data.recentTickets || []
        
        await nextTick()
        initStatusChart()
      } catch (error) {
        console.error('Load dashboard error:', error)
      }
    }
    
    const goToTicketList = () => router.push('/ticket/list')
    const goToAddTicket = () => router.push('/ticket/add')
    const goToMyTickets = () => router.push('/ticket/list?type=my')
    const goToMyHandleTickets = () => router.push('/ticket/list?type=handle')
    const goToDashboard = () => router.push('/statistics/dashboard')
    
    onMounted(() => {
      loadDashboardData()
    })
    
    return {
      statusChartRef,
      dashboardData,
      recentTickets,
      isOperator,
      getStatusName,
      getStatusType,
      goToTicketList,
      goToAddTicket,
      goToMyTickets,
      goToMyHandleTickets,
      goToDashboard
    }
  }
}
</script>

<style lang="scss" scoped>
.home-container {
  .stat-card {
    .stat-content {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .stat-info {
        .stat-value {
          font-size: 32px;
          font-weight: bold;
          color: #303133;
        }
        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 5px;
        }
      }
      
      .stat-icon {
        opacity: 0.3;
      }
    }
  }
  
  .chart-container {
    height: 300px;
  }
  
  .quick-card {
    cursor: pointer;
    
    .quick-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 20px 0;
      
      .quick-text {
        margin-top: 10px;
        font-size: 14px;
        color: #606266;
      }
    }
  }
}
</style>
