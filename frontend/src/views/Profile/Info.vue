<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>个人信息</span>
          </template>
          
          <div class="user-info">
            <el-avatar :size="100" icon="UserFilled" />
            <h3>{{ userInfo.nickName }}</h3>
            <p class="username">用户名: {{ userInfo.userName }}</p>
            <el-tag v-for="role in userInfo.roles" :key="role.id" class="role-tag">
              {{ role.roleName }}
            </el-tag>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="基本信息" name="basic">
            <el-card>
              <el-form ref="basicFormRef" :model="basicForm" :rules="basicRules" label-width="100px">
                <el-form-item label="昵称" prop="nickName">
                  <el-input v-model="basicForm.nickName" placeholder="请输入昵称" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="basicForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="basicForm.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="性别">
                  <el-radio-group v-model="basicForm.sex">
                    <el-radio :label="0">男</el-radio>
                    <el-radio :label="1">女</el-radio>
                    <el-radio :label="2">未知</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="saving" @click="handleSaveBasic">保存</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-tab-pane>
          
          <el-tab-pane label="修改密码" name="password">
            <el-card>
              <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请确认新密码" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="changing" @click="handleChangePassword">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </el-tab-pane>
        </el-tabs>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getProfile, updateProfile, changePassword } from '../../api/user'

export default {
  name: 'ProfileInfo',
  setup() {
    const activeTab = ref('basic')
    const userInfo = ref({})
    const saving = ref(false)
    const changing = ref(false)
    
    const basicFormRef = ref(null)
    const passwordFormRef = ref(null)
    
    const basicForm = reactive({
      nickName: '',
      email: '',
      phone: '',
      sex: 2
    })
    
    const basicRules = {
      nickName: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
    }
    
    const passwordForm = reactive({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== passwordForm.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    
    const passwordRules = {
      oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
      newPassword: [
        { required: true, message: '请输入新密码', trigger: 'blur' },
        { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请确认新密码', trigger: 'blur' },
        { validator: validateConfirmPassword, trigger: 'blur' }
      ]
    }
    
    const loadUserInfo = async () => {
      try {
        const res = await getProfile()
        userInfo.value = res.data
        basicForm.nickName = res.data.nickName || ''
        basicForm.email = res.data.email || ''
        basicForm.phone = res.data.phone || ''
        basicForm.sex = res.data.sex ?? 2
      } catch (error) {
        console.error('Load user info error:', error)
      }
    }
    
    const handleSaveBasic = async () => {
      const valid = await basicFormRef.value.validate().catch(() => false)
      if (!valid) return
      
      saving.value = true
      try {
        await updateProfile(basicForm)
        ElMessage.success('保存成功')
        loadUserInfo()
      } catch (error) {
        console.error('Save basic info error:', error)
      } finally {
        saving.value = false
      }
    }
    
    const handleChangePassword = async () => {
      const valid = await passwordFormRef.value.validate().catch(() => false)
      if (!valid) return
      
      changing.value = true
      try {
        await changePassword(passwordForm.oldPassword, passwordForm.newPassword)
        ElMessage.success('密码修改成功')
        passwordForm.oldPassword = ''
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
      } catch (error) {
        console.error('Change password error:', error)
      } finally {
        changing.value = false
      }
    }
    
    onMounted(() => {
      loadUserInfo()
    })
    
    return {
      activeTab,
      userInfo,
      saving,
      changing,
      basicFormRef,
      passwordFormRef,
      basicForm,
      basicRules,
      passwordForm,
      passwordRules,
      handleSaveBasic,
      handleChangePassword
    }
  }
}
</script>

<style lang="scss" scoped>
.profile-container {
  .user-info {
    text-align: center;
    padding: 20px 0;
    
    h3 {
      margin: 15px 0 5px 0;
      color: #303133;
    }
    
    .username {
      color: #909399;
      font-size: 14px;
      margin-bottom: 15px;
    }
    
    .role-tag {
      margin: 0 5px;
    }
  }
}
</style>
