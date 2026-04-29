<template>
  <div class="ticket-add-container">
    <el-card>
      <template #header>
        <span>新建工单</span>
      </template>
      
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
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
        
        <el-divider content-position="left">智能识别</el-divider>
        
        <el-form-item label="识别方式">
          <el-radio-group v-model="analysisMode">
            <el-radio label="text">文字识别</el-radio>
            <el-radio label="image">图片识别</el-radio>
            <el-radio label="both">图文结合</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item v-if="analysisMode !== 'image'" label="问题描述">
          <el-input
            v-model="analysisText"
            type="textarea"
            :rows="6"
            placeholder="请输入问题描述，系统将智能识别并提取相关信息，例如：&#10;我公司设备出现故障，无法正常运行，请尽快处理。&#10;客户信息：&#10;姓名：张三&#10;电话：13800138000&#10;地址：北京市朝阳区xxx街道"
          />
        </el-form-item>
        
        <el-form-item v-if="analysisMode !== 'text'" label="上传图片">
          <el-upload
            class="image-uploader"
            drag
            :auto-upload="false"
            :on-change="handleImageChange"
            :on-remove="handleImageRemove"
            :limit="5"
            list-type="picture"
            accept="image/*"
          >
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              将图片拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 jpg、png、gif 格式，系统将自动识别图片中的文字内容
              </div>
            </template>
          </el-upload>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="analyzing" @click="handleAiAnalyze">
            <el-icon v-if="analyzing"><Loading /></el-icon>
            AI智能解析
          </el-button>
          <el-button @click="resetAiAnalysis">重置解析</el-button>
        </el-form-item>
        
        <el-divider content-position="left">工单详情</el-divider>
        
        <el-alert
          v-if="form.aiAnalysis"
          :title="'AI解析结果：' + form.aiAnalysis"
          type="info"
          show-icon
          :closable="false"
          style="margin-bottom: 20px"
        />
        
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
        
        <el-divider content-position="left">客户信息（AI智能填充）</el-divider>
        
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
          <el-button type="primary" :loading="submitting" @click="handleSubmit">提交工单</el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { UploadFilled, Loading } from '@element-plus/icons-vue'
import { getAllTicketTypes } from '../../api/ticketType'
import { createTicket } from '../../api/ticket'
import { analyzeText, analyzeImage, analyzeImageWithText } from '../../api/ai'

export default {
  name: 'TicketAdd',
  components: { UploadFilled, Loading },
  setup() {
    const router = useRouter()
    
    const formRef = ref(null)
    const ticketTypes = ref([])
    const analysisMode = ref('text')
    const analysisText = ref('')
    const imageFiles = ref([])
    const analyzing = ref(false)
    const submitting = ref(false)
    
    const form = reactive({
      typeId: null,
      priority: 2,
      title: '',
      content: '',
      customerName: '',
      customerPhone: '',
      customerEmail: '',
      customerAddress: '',
      aiAnalysis: ''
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
    
    const handleImageChange = (file) => {
      imageFiles.value.push(file.raw)
    }
    
    const handleImageRemove = (file) => {
      const index = imageFiles.value.indexOf(file.raw)
      if (index > -1) {
        imageFiles.value.splice(index, 1)
      }
    }
    
    const handleAiAnalyze = async () => {
      if (analysisMode.value === 'text') {
        if (!analysisText.value.trim()) {
          ElMessage.warning('请输入需要解析的文本')
          return
        }
      } else if (analysisMode.value === 'image') {
        if (imageFiles.value.length === 0) {
          ElMessage.warning('请上传需要解析的图片')
          return
        }
      } else {
        if (imageFiles.value.length === 0 && !analysisText.value.trim()) {
          ElMessage.warning('请上传图片或输入文本')
          return
        }
      }
      
      analyzing.value = true
      try {
        let res
        
        if (analysisMode.value === 'text') {
          res = await analyzeText(analysisText.value, form.typeId)
        } else if (analysisMode.value === 'image') {
          const formData = new FormData()
          formData.append('image', imageFiles.value[0])
          if (form.typeId) {
            formData.append('ticketTypeId', form.typeId)
          }
          res = await analyzeImage(formData)
        } else {
          const formData = new FormData()
          formData.append('image', imageFiles.value[0])
          if (analysisText.value) {
            formData.append('additionalText', analysisText.value)
          }
          if (form.typeId) {
            formData.append('ticketTypeId', form.typeId)
          }
          res = await analyzeImageWithText(formData)
        }
        
        const aiResult = res.data
        
        if (aiResult.title) form.title = aiResult.title
        if (aiResult.content) form.content = aiResult.content
        if (aiResult.customerName) form.customerName = aiResult.customerName
        if (aiResult.customerPhone) form.customerPhone = aiResult.customerPhone
        if (aiResult.customerEmail) form.customerEmail = aiResult.customerEmail
        if (aiResult.customerAddress) form.customerAddress = aiResult.customerAddress
        if (aiResult.priority) form.priority = aiResult.priority
        if (aiResult.aiAnalysis) form.aiAnalysis = aiResult.aiAnalysis
        
        ElMessage.success('AI解析完成')
      } catch (error) {
        console.error('AI analyze error:', error)
        ElMessage.error('AI解析失败: ' + (error.message || '未知错误'))
      } finally {
        analyzing.value = false
      }
    }
    
    const resetAiAnalysis = () => {
      form.aiAnalysis = ''
      analysisText.value = ''
      imageFiles.value = []
    }
    
    const handleSubmit = async () => {
      const valid = await formRef.value.validate().catch(() => false)
      if (!valid) return
      
      submitting.value = true
      try {
        await createTicket(form)
        ElMessage.success('工单创建成功')
        router.push('/ticket/list')
      } catch (error) {
        console.error('Submit ticket error:', error)
      } finally {
        submitting.value = false
      }
    }
    
    const handleCancel = () => {
      router.back()
    }
    
    onMounted(() => {
      loadTicketTypes()
    })
    
    return {
      formRef,
      ticketTypes,
      analysisMode,
      analysisText,
      analyzing,
      submitting,
      form,
      rules,
      handleImageChange,
      handleImageRemove,
      handleAiAnalyze,
      resetAiAnalysis,
      handleSubmit,
      handleCancel
    }
  }
}
</script>

<style lang="scss" scoped>
.ticket-add-container {
  .image-uploader {
    :deep(.el-upload) {
      width: 100%;
    }
    
    :deep(.el-upload-dragger) {
      width: 100%;
    }
  }
}
</style>
