<template>
  <div class="page-container">
    <div class="page-header">
      <h2>AI配置管理</h2>
      <n-button type="primary" @click="handleAdd">
        <template #icon><n-icon><AddOutline /></n-icon></template>
        新增配置
      </n-button>
    </div>

    <n-grid :cols="2" :x-gap="16" :y-gap="16">
      <n-grid-item v-for="config in configs" :key="config.id">
        <n-card :title="config.providerName || config.provider" :bordered="true">
          <template #header-extra>
            <n-tag :type="config.isDefault ? 'success' : 'default'" size="small">
              {{ config.isDefault ? '默认' : '备用' }}
            </n-tag>
          </template>

          <n-descriptions :column="1" label-placement="left" bordered size="small">
            <n-descriptions-item label="服务商">{{ config.provider }}</n-descriptions-item>
            <n-descriptions-item label="模型">{{ config.modelName }}</n-descriptions-item>
            <n-descriptions-item label="API地址">{{ config.apiUrl }}</n-descriptions-item>
            <n-descriptions-item label="温度">{{ config.temperature }}</n-descriptions-item>
            <n-descriptions-item label="最大Token">{{ config.maxTokens }}</n-descriptions-item>
            <n-descriptions-item label="状态">
              <n-tag :type="config.status === 1 ? 'success' : 'error'" size="small">
                {{ config.status === 1 ? '启用' : '禁用' }}
              </n-tag>
            </n-descriptions-item>
          </n-descriptions>

          <template #action>
            <n-space>
              <n-button size="small" type="primary" @click="handleEdit(config)">编辑</n-button>
              <n-button size="small" type="info" @click="handleTest(config)">测试连接</n-button>
              <n-button v-if="!config.isDefault" size="small" type="success" @click="handleSetDefault(config)">设为默认</n-button>
              <n-button size="small" type="error" @click="handleDelete(config)">删除</n-button>
            </n-space>
          </template>
        </n-card>
      </n-grid-item>
    </n-grid>

    <n-modal v-model:show="showModal" preset="dialog" :title="isEdit ? '编辑配置' : '新增配置'" style="width: 600px">
      <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="100">
        <n-form-item label="服务商" path="provider">
          <n-select v-model:value="form.provider" :options="providerOptions" placeholder="请选择服务商" @update:value="handleProviderChange" />
        </n-form-item>
        <n-form-item label="服务商名称" path="providerName">
          <n-input v-model:value="form.providerName" placeholder="请输入服务商名称" />
        </n-form-item>
        <n-form-item label="API地址" path="apiUrl">
          <n-input v-model:value="form.apiUrl" placeholder="请输入API地址" />
        </n-form-item>
        <n-form-item label="API Key" path="apiKey">
          <n-input v-model:value="form.apiKey" type="password" show-password-on="click" placeholder="请输入API Key" />
        </n-form-item>
        <n-form-item label="模型名称" path="modelName">
          <n-input v-model:value="form.modelName" placeholder="请输入模型名称" />
        </n-form-item>
        <n-form-item label="温度" path="temperature">
          <n-input-number v-model:value="form.temperature" :min="0" :max="2" :step="0.1" :precision="2" style="width: 100%" />
        </n-form-item>
        <n-form-item label="最大Token" path="maxTokens">
          <n-input-number v-model:value="form.maxTokens" :min="100" :max="32000" :step="100" style="width: 100%" />
        </n-form-item>
        <n-form-item label="系统提示词" path="systemPrompt">
          <n-input v-model:value="form.systemPrompt" type="textarea" placeholder="请输入系统提示词" :rows="4" />
        </n-form-item>
        <n-form-item label="启用" path="status">
          <n-switch v-model:value="form.status" :checked-value="1" :unchecked-value="0" />
        </n-form-item>
      </n-form>
      <template #action>
        <n-button @click="showModal = false">取消</n-button>
        <n-button type="primary" :loading="submitting" @click="handleSubmit">确定</n-button>
      </template>
    </n-modal>
  </div>
</template>

<script setup>
import { ref, onMounted, h } from 'vue'
import { useMessage, useDialog, NIcon } from 'naive-ui'
import { AddOutline } from '@vicons/ionicons5'
import { getAiConfigs, saveAiConfig, deleteAiConfig, setDefaultAiConfig, testAiConnection } from '@/api/ai'

const message = useMessage()
const dialog = useDialog()

const loading = ref(false)
const submitting = ref(false)
const showModal = ref(false)
const isEdit = ref(false)
const configs = ref([])

const providerOptions = [
  { label: 'OpenAI', value: 'openai' },
  { label: 'Claude', value: 'claude' },
  { label: 'DeepSeek', value: 'deepseek' },
  { label: '文心一言', value: 'wenxin' },
  { label: '通义千问', value: 'tongyi' },
  { label: '智谱AI', value: 'zhipu' },
  { label: '自定义', value: 'custom' }
]

const providerDefaults = {
  openai: { apiUrl: 'https://api.openai.com/v1/chat/completions', modelName: 'gpt-4', providerName: 'OpenAI' },
  claude: { apiUrl: 'https://api.anthropic.com/v1/messages', modelName: 'claude-3-opus-20240229', providerName: 'Claude' },
  deepseek: { apiUrl: 'https://api.deepseek.com/v1/chat/completions', modelName: 'deepseek-chat', providerName: 'DeepSeek' },
  wenxin: { apiUrl: 'https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat', modelName: 'ernie-bot-4', providerName: '文心一言' },
  tongyi: { apiUrl: 'https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation', modelName: 'qwen-max', providerName: '通义千问' },
  zhipu: { apiUrl: 'https://open.bigmodel.cn/api/paas/v4/chat/completions', modelName: 'glm-4', providerName: '智谱AI' }
}

const form = ref({
  id: null,
  provider: 'openai',
  providerName: 'OpenAI',
  apiKey: '',
  apiUrl: 'https://api.openai.com/v1/chat/completions',
  modelName: 'gpt-4',
  temperature: 0.7,
  maxTokens: 2048,
  topP: 0.9,
  systemPrompt: '你是一个智能图书管理助手，可以帮助用户查询图书、推荐书籍、解答借阅相关问题。',
  isDefault: 0,
  status: 1
})

const rules = {
  provider: { required: true, message: '请选择服务商', trigger: 'change' },
  apiUrl: { required: true, message: '请输入API地址', trigger: 'blur' },
  modelName: { required: true, message: '请输入模型名称', trigger: 'blur' }
}

function handleProviderChange(provider) {
  const defaults = providerDefaults[provider]
  if (defaults) {
    form.value.apiUrl = defaults.apiUrl
    form.value.modelName = defaults.modelName
    form.value.providerName = defaults.providerName
  }
}

async function loadData() {
  loading.value = true
  try {
    const res = await getAiConfigs()
    if (res.code === 200) {
      configs.value = res.data
    }
  } catch (e) {
    message.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  form.value = {
    id: null,
    provider: 'openai',
    providerName: 'OpenAI',
    apiKey: '',
    apiUrl: 'https://api.openai.com/v1/chat/completions',
    modelName: 'gpt-4',
    temperature: 0.7,
    maxTokens: 2048,
    topP: 0.9,
    systemPrompt: '你是一个智能图书管理助手，可以帮助用户查询图书、推荐书籍、解答借阅相关问题。',
    isDefault: 0,
    status: 1
  }
  showModal.value = true
}

function handleEdit(config) {
  isEdit.value = true
  form.value = { ...config }
  showModal.value = true
}

async function handleTest(config) {
  const loadingMessage = message.loading('正在测试连接...', { duration: 0 })
  try {
    const res = await testAiConnection(config.id)
    loadingMessage.destroy()
    if (res.code === 200) {
      message.success(`${config.providerName || config.provider} 连接成功！${res.data}`, { duration: 5000 })
    } else {
      message.error(`${config.providerName || config.provider} 连接失败: ${res.message}`, { duration: 5000 })
    }
  } catch (e) {
    loadingMessage.destroy()
    message.error(`${config.providerName || config.provider} 连接失败: ${e.message || '未知错误'}`, { duration: 5000 })
  }
}

async function handleSetDefault(config) {
  try {
    await setDefaultAiConfig(config.id)
    message.success('设置成功')
    loadData()
  } catch (e) {
    message.error('设置失败')
  }
}

function handleDelete(config) {
  dialog.warning({
    title: '确认删除',
    content: `确定要删除 ${config.providerName || config.provider} 的配置吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await deleteAiConfig(config.id)
        message.success('删除成功')
        loadData()
      } catch (e) {
        message.error('删除失败')
      }
    }
  })
}

async function handleSubmit() {
  submitting.value = true
  try {
    await saveAiConfig(form.value)
    message.success(isEdit.value ? '更新成功' : '创建成功')
    showModal.value = false
    loadData()
  } catch (e) {
    message.error(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

const formRef = ref(null)

onMounted(() => {
  loadData()
})
</script>
