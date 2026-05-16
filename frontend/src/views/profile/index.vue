<template>
  <div class="page-container">
    <div class="page-header">
      <h2>个人信息</h2>
    </div>

    <n-card style="max-width: 600px; margin: 0 auto;">
      <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
        <n-form-item label="用户名">
          <n-input :value="form.username" disabled />
        </n-form-item>
        <n-form-item label="真实姓名" path="realName">
          <n-input v-model:value="form.realName" placeholder="请输入真实姓名" />
        </n-form-item>
        <n-form-item label="手机号" path="phone">
          <n-input v-model:value="form.phone" placeholder="请输入手机号" />
        </n-form-item>
        <n-form-item label="邮箱" path="email">
          <n-input v-model:value="form.email" placeholder="请输入邮箱" />
        </n-form-item>
        <n-form-item label="性别" path="gender">
          <n-radio-group v-model:value="form.gender">
            <n-radio :value="0">未知</n-radio>
            <n-radio :value="1">男</n-radio>
            <n-radio :value="2">女</n-radio>
          </n-radio-group>
        </n-form-item>
        <n-form-item label="角色">
          <n-tag v-for="role in userStore.roles" :key="role" type="info" style="margin-right: 8px;">{{ role }}</n-tag>
        </n-form-item>
        <n-form-item label="上次登录">
          <span>{{ userStore.userInfo?.lastLoginTime || '暂无' }}</span>
        </n-form-item>
      </n-form>

      <div style="text-align: center; margin-top: 16px;">
        <n-button type="primary" :loading="saving" @click="handleSave">保存修改</n-button>
      </div>
    </n-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useMessage } from 'naive-ui'
import { useUserStore } from '@/stores/user'
import { updateUser } from '@/api/user'

const message = useMessage()
const userStore = useUserStore()
const formRef = ref(null)
const saving = ref(false)

const form = ref({
  id: null,
  username: '',
  realName: '',
  phone: '',
  email: '',
  gender: 0
})

const rules = {
  email: { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
}

async function handleSave() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  saving.value = true
  try {
    await updateUser({
      id: form.value.id,
      realName: form.value.realName,
      phone: form.value.phone,
      email: form.value.email,
      gender: form.value.gender
    })
    message.success('保存成功')
    await userStore.fetchUserInfo()
  } catch (e) {
    message.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  if (userStore.userInfo) {
    form.value = {
      id: userStore.userInfo.id,
      username: userStore.userInfo.username,
      realName: userStore.userInfo.realName || '',
      phone: userStore.userInfo.phone || '',
      email: userStore.userInfo.email || '',
      gender: userStore.userInfo.gender || 0
    }
  }
})
</script>
