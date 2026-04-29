<template>
  <div class="ticket-edit-container">
    <el-card v-loading="loading">
      <template #header>
        <span>编辑工单</span>
      </template>
      
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="工单号">
          <el-input :value="form.ticketNo" disabled />
        </el-form-item>
        
        <el-form-item label="工单类型" prop="typeId">
          <el-select v-model="form.typeId" placeholder="请选择工单类型" style="width: 100%">
            <el-option
              v-for="item in ticketTypes"
              :key="item.id"
              :label="item.typeName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="优先级" prop="priority">
          <el-radio-group v-model="form.priority">
            <el-radio :label="1">低</el-radio>
            <el-radio :label="2">中</el-radio>
            <el-radio :label="3">高</el-radio>
            <el-radio :label="4">紧急</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="待分配" :value="0" />
            <el-option label="待处理" :value="1" />
            <el-option label="处理中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已关闭" :value="4" />
          </el-select>
        </el-form-item>
        
        <el-divider content-position="left">工单详情</el-divider>
        
        <el-form-item label="工单标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入工单标题" />
        </el-form-item>
        
        <el-form-item label="工单内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            placeholder="请输入工单内容"
          />
        </el-form-item>
        
        <el-divider content-position="left">客户信息</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="客户姓名">
              <el-input v-model="form.customerName" placeholder="请输入客户姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="form.customerPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="电子邮箱">
              <el-input v-model="form.customerEmail" placeholder="请输入电子邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客户地址">
              <el-input v-model="form.customerAddress" placeholder="请输入客户地址" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAllTicketTypes } from '../../api/ticketType'
import { getTicket, updateTicket } from '../../api/ticket'

export default {
  name: 'TicketEdit',
  setup() {
    const router = useRouter()
    const route = useRoute()
    
    const loading = ref(false)
    const submitting = ref(false)
    const formRef = ref(null)
    const ticketTypes = ref([])
    
    const form = reactive({
      id: null,
      ticketNo: '',
      typeId: null,
      priority: 2,
      status: 0,
      title: '',
      content: '',
      customerName: '',
      customerPhone: '',
      customerEmail: '',
      customerAddress: ''
    })
    
    const rules = {
      typeId: [{ required: true, message: '请选择工单类型', trigger: 'change' }],
      priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
      title: [{ required: true, message: '请输入工单标题', trigger: 'blur' }],
      content: [{ required: true, message: '请输入工单内容', trigger: 'blur' }]
    }
    
    const loadTicketTypes = async () => {
      try {
        const res = await getAllTicketTypes()
        ticketTypes.value = res.data
      } catch (error) {
        console.error('Load ticket types error:', error)
      }
    }
    
    const loadData = async () => {
      const id = route.params.id
      if (!id) return
      
      loading.value = true
      try {
        const res = await getTicket(id)
        Object.assign(form, {
          id: res.data.id,
          ticketNo: res.data.ticketNo,
          typeId: res.data.typeId,
          priority: res.data.priority,
          status: res.data.status,
          title: res.data.title,
          content: res.data.content,
          customerName: res.data.customerName,
          customerPhone: res.data.customerPhone,
          customerEmail: res.data.customerEmail,
          customerAddress: res.data.customerAddress
        })
      } catch (error) {
        console.error('Load data error:', error)
      } finally {
        loading.value = false
      }
    }
    
    const handleSubmit = async () => {
      const valid = await formRef.value.validate().catch(() => false)
      if (!valid) return
      
      submitting.value = true
      try {
        await updateTicket(form)
        ElMessage.success('保存成功')
        router.push(`/ticket/detail/${form.id}`)
      } catch (error) {
        console.error('Submit error:', error)
      } finally {
        submitting.value = false
      }
    }
    
    const handleCancel = () => {
      router.back()
    }
    
    onMounted(() => {
      loadTicketTypes()
      loadData()
    })
    
    return {
      loading,
      submitting,
      formRef,
      ticketTypes,
      form,
      rules,
      handleSubmit,
      handleCancel
    }
  }
}
</script>

<style lang="scss" scoped>
.ticket-edit-container {
}
</style>
