<template>
  <div class="screen-container">
    <div class="screen-header">
      <h1>智能工单系统 - 数据大屏</h1>
      <div class="current-time">{{ currentTime }}</div>
    </div>
    
    <div class="screen-content">
      <div class="screen-left">
        <div class="stat-box">
          <div class="stat-item">
            <div class="stat-value">{{ screenData.totalTickets || 0 }}</div>
            <div class="stat-label">总工单数</div>
          </div>
          <div class="stat-item">
            <div class="stat-value warning">{{ screenData.pendingTickets || 0 }}</div>
            <div class="stat-label">待处理</div>
          </div>
          <div class="stat-item">
            <div class="stat-value success">{{ screenData.completedToday || 0 }}</div>
            <div class="stat-label">今日完成</div>
          </div>
        </div>
        
        <div class="chart-box">
          <div class="chart-title">工单状态分布</div>
          <div ref="statusChartRef" class="chart"></div>
        </div>
        
        <div class="chart-box">
          <div class="chart-title">工单类型分布</div>
          <div ref="typeChartRef" class="chart"></div>
        </div>
      </div>
      
      <div class="screen-center">
        <div class="chart-box full">
          <div class="chart-title">24小时工单趋势</div>
          <div ref="trendChartRef" class="chart"></div>
        </div>
        
        <div class="chart-box full">
          <div class="chart-title">实时工单动态</div>
          <div class="ticket-list">
            <div
              v-for="ticket in realTimeTickets"
              :key="ticket.id"
              class="ticket-item"
            >
              <div class="ticket-header">
                <span class="ticket-no">{{ ticket.ticketNo }}</span>
                <el-tag :type="getPriorityType(ticket.priority)" size="small">
                  {{ getPriorityName(ticket.priority) }}
                </el-tag>
              </div>
              <div class="ticket-title">{{ ticket.title }}</div>
              <div class="ticket-footer">
                <span>{{ getStatusName(ticket.status) }}</span>
                <span>{{ ticket.submitTime || '-' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="screen-right">
        <div class="map-box">
          <div class="chart-title">工单区域分布</div>
          <div class="map-placeholder">
            <el-icon :size="80"><MapLocation /></el-icon>
            <p>数据可视化地图</p>
          </div>
        </div>
        
        <div class="chart-box">
          <div class="chart-title">处理效率TOP5</div>
          <div ref="efficiencyChartRef" class="chart"></div>
        </div>
        
        <div class="stat-box">
          <div class="stat-item">
            <div class="stat-value">{{ avgHandleTime }}h</div>
            <div class="stat-label">平均处理时长</div>
          </div>
          <div class="stat-item">
            <div class="stat-value success">{{ completionRate }}%</div>
            <div class="stat-label">完成率</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, onUnmounted, computed, nextTick } from 'vue'
import * as echarts from 'echarts'
import { MapLocation } from '@element-plus/icons-vue'
import { getScreenData } from '../../api/statistics'

export default {
  name: 'Screen',
  components: { MapLocation },
  setup() {
    const statusChartRef = ref(null)
    const typeChartRef = ref(null)
    const trendChartRef = ref(null)
    const efficiencyChartRef = ref(null)
    
    const screenData = reactive({})
    const realTimeTickets = ref([])
    const currentTime = ref('')
    
    let timer = null
    
    const avgHandleTime = computed(() => {
      return '4.5'
    })
    
    const completionRate = computed(() => {
      if (screenData.totalTickets && screenData.totalTickets > 0) {
        return Math.round(((screenData.completedTickets || 0) / screenData.totalTickets) * 100)
      }
      return 0
    })
    
    const getStatusName = (status) => {
      const map = { 0: '待分配', 1: '待处理', 2: '处理中', 3: '已完成', 4: '已关闭' }
      return map[status] || '未知'
    }
    
    const getPriorityName = (priority) => {
      const map = { 1: '低', 2: '中', 3: '高', 4: '紧急' }
      return map[priority] || '中'
    }
    
    const getPriorityType = (priority) => {
      const map = { 1: 'info', 2: 'warning', 3: 'danger', 4: 'danger' }
      return map[priority] || 'warning'
    }
    
    const updateTime = () => {
      const now = new Date()
      currentTime.value = now.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    }
    
    const initStatusChart = () => {
      if (!statusChartRef.value) return
      
      const chart = echarts.init(statusChartRef.value)
      
      const data = screenData.statusDistribution || [
        { name: '待分配', value: 10 },
        { name: '待处理', value: 25 },
        { name: '处理中', value: 15 },
        { name: '已完成', value: 80 },
        { name: '已关闭', value: 5 }
      ]
      
      const option = {
        tooltip: {
          trigger: 'item'
        },
        series: [
          {
            type: 'pie',
            radius: ['40%', '70%'],
            center: ['50%', '50%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 5,
              borderColor: '#0c2d48',
              borderWidth: 2
            },
            label: {
              show: true,
              color: '#fff',
              fontSize: 12
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 14,
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: true,
              lineStyle: {
                color: '#fff'
              }
            },
            data: data
          }
        ],
        color: ['#909399', '#E6A23C', '#409EFF', '#67C23A', '#909399']
      }
      
      chart.setOption(option)
    }
    
    const initTypeChart = () => {
      if (!typeChartRef.value) return
      
      const chart = echarts.init(typeChartRef.value)
      
      const typeDistribution = screenData.typeDistribution || [
        { value: 30, name: '设备故障' },
        { value: 25, name: '软件问题' },
        { value: 20, name: '网络问题' },
        { value: 15, name: '服务请求' },
        { value: 10, name: '其他' }
      ]
      
      const option = {
        tooltip: {
          trigger: 'item'
        },
        series: [
          {
            type: 'pie',
            radius: ['30%', '60%'],
            center: ['50%', '50%'],
            itemStyle: {
              borderRadius: 5,
              borderColor: '#0c2d48',
              borderWidth: 2
            },
            label: {
              show: true,
              color: '#fff',
              fontSize: 10
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 12,
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: true,
              lineStyle: {
                color: '#fff'
              }
            },
            data: typeDistribution
          }
        ],
        color: ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399']
      }
      
      chart.setOption(option)
    }
    
    const initTrendChart = () => {
      if (!trendChartRef.value) return
      
      const chart = echarts.init(trendChartRef.value)
      
      const hourlyTrend = screenData.hourlyTrend || []
      const hours = hourlyTrend.length > 0 
        ? hourlyTrend.map(item => item.hour)
        : Array.from({ length: 24 }, (_, i) => `${String(i).padStart(2, '0')}:00`)
      const values = hourlyTrend.length > 0
        ? hourlyTrend.map(item => item.value)
        : Array.from({ length: 24 }, () => Math.floor(Math.random() * 20))
      
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          top: '10%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: hours,
          axisLine: {
            lineStyle: {
              color: '#2d5f8f'
            }
          },
          axisLabel: {
            color: '#fff',
            fontSize: 10
          }
        },
        yAxis: {
          type: 'value',
          axisLine: {
            lineStyle: {
              color: '#2d5f8f'
            }
          },
          axisLabel: {
            color: '#fff',
            fontSize: 10
          },
          splitLine: {
            lineStyle: {
              color: 'rgba(45, 95, 143, 0.3)'
            }
          }
        },
        series: [
          {
            name: '工单数量',
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 6,
            lineStyle: {
              color: '#00d4ff',
              width: 2
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(0, 212, 255, 0.4)' },
                { offset: 1, color: 'rgba(0, 212, 255, 0.05)' }
              ])
            },
            itemStyle: {
              color: '#00d4ff'
            },
            data: values
          }
        ]
      }
      
      chart.setOption(option)
    }
    
    const initEfficiencyChart = () => {
      if (!efficiencyChartRef.value) return
      
      const chart = echarts.init(efficiencyChartRef.value)
      
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          top: '10%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: ['运维员A', '运维员B', '运维员C', '运维员D', '运维员E'],
          axisLine: {
            lineStyle: {
              color: '#2d5f8f'
            }
          },
          axisLabel: {
            color: '#fff',
            fontSize: 10,
            rotate: 30
          }
        },
        yAxis: {
          type: 'value',
          name: '工单数量',
          axisLine: {
            lineStyle: {
              color: '#2d5f8f'
            }
          },
          axisLabel: {
            color: '#fff',
            fontSize: 10
          },
          splitLine: {
            lineStyle: {
              color: 'rgba(45, 95, 143, 0.3)'
            }
          }
        },
        series: [
          {
            name: '完成工单',
            type: 'bar',
            barWidth: '40%',
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#00d4ff' },
                { offset: 1, color: '#0066cc' }
              ]),
              borderRadius: [4, 4, 0, 0]
            },
            data: [45, 38, 35, 30, 25]
          }
        ]
      }
      
      chart.setOption(option)
    }
    
    const loadScreenData = async () => {
      try {
        const res = await getScreenData()
        Object.assign(screenData, res.data)
        realTimeTickets.value = res.data.realTimeTickets || []
        
        await nextTick()
        initStatusChart()
        initTypeChart()
        initTrendChart()
        initEfficiencyChart()
      } catch (error) {
        console.error('Load screen data error:', error)
        realTimeTickets.value = [
          { id: 1, ticketNo: 'TK202401010001', title: '设备故障报修', status: 1, priority: 3, submitTime: '2024-01-01 10:00:00' },
          { id: 2, ticketNo: 'TK202401010002', title: '软件安装问题', status: 2, priority: 2, submitTime: '2024-01-01 09:30:00' },
          { id: 3, ticketNo: 'TK202401010003', title: '网络连接异常', status: 0, priority: 4, submitTime: '2024-01-01 09:00:00' }
        ]
        
        await nextTick()
        initStatusChart()
        initTypeChart()
        initTrendChart()
        initEfficiencyChart()
      }
    }
    
    onMounted(() => {
      updateTime()
      timer = setInterval(updateTime, 1000)
      loadScreenData()
    })
    
    onUnmounted(() => {
      if (timer) {
        clearInterval(timer)
      }
    })
    
    return {
      statusChartRef,
      typeChartRef,
      trendChartRef,
      efficiencyChartRef,
      screenData,
      realTimeTickets,
      currentTime,
      avgHandleTime,
      completionRate,
      getStatusName,
      getPriorityName,
      getPriorityType
    }
  }
}
</script>

<style lang="scss" scoped>
.screen-container {
  width: 100vw;
  height: 100vh;
  background: linear-gradient(135deg, #0c2d48 0%, #145da0 100%);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  
  .screen-header {
    height: 80px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 40px;
    background: linear-gradient(90deg, rgba(0, 102, 204, 0.3) 0%, rgba(0, 212, 255, 0.3) 50%, rgba(0, 102, 204, 0.3) 100%);
    border-bottom: 2px solid #00d4ff;
    
    h1 {
      color: #fff;
      font-size: 32px;
      font-weight: bold;
      text-shadow: 0 0 20px rgba(0, 212, 255, 0.5);
      margin: 0;
      letter-spacing: 4px;
    }
    
    .current-time {
      color: #00d4ff;
      font-size: 18px;
      font-weight: bold;
    }
  }
  
  .screen-content {
    flex: 1;
    display: flex;
    padding: 20px;
    gap: 20px;
    
    .screen-left,
    .screen-right {
      width: 25%;
      display: flex;
      flex-direction: column;
      gap: 20px;
    }
    
    .screen-center {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 20px;
    }
    
    .stat-box {
      display: flex;
      gap: 15px;
      
      .stat-item {
        flex: 1;
        background: rgba(0, 212, 255, 0.1);
        border: 1px solid rgba(0, 212, 255, 0.3);
        border-radius: 8px;
        padding: 15px;
        text-align: center;
        
        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #00d4ff;
          text-shadow: 0 0 10px rgba(0, 212, 255, 0.5);
          
          &.warning {
            color: #E6A23C;
          }
          
          &.success {
            color: #67C23A;
          }
        }
        
        .stat-label {
          color: rgba(255, 255, 255, 0.7);
          font-size: 12px;
          margin-top: 5px;
        }
      }
    }
    
    .chart-box {
      background: rgba(0, 212, 255, 0.05);
      border: 1px solid rgba(0, 212, 255, 0.2);
      border-radius: 8px;
      padding: 15px;
      flex: 1;
      
      &.full {
        flex: 1;
      }
      
      .chart-title {
        color: #00d4ff;
        font-size: 14px;
        font-weight: bold;
        margin-bottom: 10px;
        padding-left: 10px;
        border-left: 3px solid #00d4ff;
      }
      
      .chart {
        height: calc(100% - 40px);
      }
    }
    
    .map-box {
      background: rgba(0, 212, 255, 0.05);
      border: 1px solid rgba(0, 212, 255, 0.2);
      border-radius: 8px;
      padding: 15px;
      flex: 1.5;
      
      .chart-title {
        color: #00d4ff;
        font-size: 14px;
        font-weight: bold;
        margin-bottom: 10px;
        padding-left: 10px;
        border-left: 3px solid #00d4ff;
      }
      
      .map-placeholder {
        height: calc(100% - 40px);
        display: flex;
        flex-direction: column;
        justify-content: center;
        align-items: center;
        color: rgba(0, 212, 255, 0.5);
        
        p {
          margin-top: 10px;
          font-size: 12px;
        }
      }
    }
    
    .ticket-list {
      height: calc(100% - 40px);
      overflow-y: auto;
      
      .ticket-item {
        background: rgba(0, 212, 255, 0.08);
        border-radius: 6px;
        padding: 12px;
        margin-bottom: 10px;
        border-left: 3px solid #00d4ff;
        
        .ticket-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 8px;
          
          .ticket-no {
            color: #00d4ff;
            font-weight: bold;
            font-size: 12px;
          }
        }
        
        .ticket-title {
          color: #fff;
          font-size: 13px;
          margin-bottom: 8px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
        
        .ticket-footer {
          display: flex;
          justify-content: space-between;
          align-items: center;
          color: rgba(255, 255, 255, 0.6);
          font-size: 11px;
        }
      }
    }
  }
}
</style>
