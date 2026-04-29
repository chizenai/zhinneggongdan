<template>
  <div class="dashboard-container">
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
            <span>近7天工单趋势</span>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近工单</span>
              <el-button type="primary" link @click="goToTicketList">查看全部</el-button>
            </div>
          </template>
          <el-table :data="recentTickets" style="width: 100%">
            <el-table-column prop="ticketNo" label="工单号" width="200" />
            <el-table-column prop="title" label="标题" min-width="200" />
            <el-table-column prop="statusName" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">{{ getStatusName(scope.row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="submitUserName" label="提交人" width="100" />
            <el-table-column prop="submitTime" label="提交时间" width="160">
              <template #default="scope">
                {{ scope.row.submitTime || '-' }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { Document, Clock, CircleCheck, User } from '@element-plus/icons-vue'
import { getDashboardData } from '../../api/statistics'

export default {
  name: 'Dashboard',
  components: { Document, Clock, CircleCheck, User },
  setup() {
    const router = useRouter()
    
    const statusChartRef = ref(null)
    const trendChartRef = ref(null)
    const dashboardData = reactive({})
    const recentTickets = ref([])
    
    const getStatusName = (status) => {
      const map = { 0: '待分配', 1: '待处理', 2: '处理中', 3: '已完成', 4: '已关闭' }
      return map[status] || '未知'
    }
    
    const getStatusType = (status) => {
      const map = { 0: 'info', 1: 'warning', 2: 'primary', 3: 'success', 4: 'info' }
      return map[status] || 'info'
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
    
    const initTrendChart = () => {
      if (!trendChartRef.value) return
      
      const chart = echarts.init(trendChartRef.value)
      
      const weeklyTrend = dashboardData.weeklyTrend || []
      const dates = weeklyTrend.map(item => item.date)
      const created = weeklyTrend.map(item => item.created)
      const completed = weeklyTrend.map(item => item.completed)
      
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['新建工单', '完成工单']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: dates
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '新建工单',
            type: 'line',
            stack: 'Total',
            data: created,
            smooth: true,
            areaStyle: {
              color: 'rgba(64, 158, 255, 0.3)'
            }
          },
          {
            name: '完成工单',
            type: 'line',
            stack: 'Total',
            data: completed,
            smooth: true,
            areaStyle: {
              color: 'rgba(103, 194, 58, 0.3)'
            }
          }
        ],
        color: ['#409EFF', '#67C23A']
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
        initTrendChart()
      } catch (error) {
        console.error('Load dashboard error:', error)
      }
    }
    
    const goToTicketList = () => {
      router.push('/ticket/list')
    }
    
    onMounted(() => {
      loadDashboardData()
    })
    
    return {
      statusChartRef,
      trendChartRef,
      dashboardData,
      recentTickets,
      getStatusName,
      getStatusType,
      goToTicketList
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard-container {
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
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
