<template>
  <div class="page-container">
    <div class="page-header">
      <h2>通知管理</h2>
      <n-button type="primary" @click="showPublishModal = true" v-if="userStore.hasPermission('notification:publish')">
        <template #icon><n-icon><AddOutline /></n-icon></template>
        发布通知
      </n-button>
    </div>

    <n-data-table
      :columns="columns"
      :data="notifications"
      :loading="loading"
      :pagination="pagination"
      :row-key="row => row.id"
      @update:page="handlePageChange"
      @update:page-size="handlePageSizeChange"
    />

    <!-- 发布通知弹窗 -->
    <n-modal v-model:show="showPublishModal" preset="dialog" title="发布通知" style="width: 600px">
      <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
        <n-form-item label="通知标题" path="title">
          <n-input v-model:value="form.title" placeholder="请输入通知标题" />
        </n-form-item>
        <n-form-item label="通知类型" path="type">
          <n-select v-model:value="form.type" :options="typeOptions" placeholder="请选择通知类型" />
        </n-form-item>
        <n-form-item label="通知内容" path="content">
          <n-input v-model:value="form.content" type="textarea" placeholder="请输入通知内容" :rows="6" />
        </n-form-item>
        <n-form-item label="接收人" path="userId">
          <n-select
            v-model:value="form.userId"
            :options="userOptions"
            placeholder="留空表示发送给所有用户"
            clearable
            filterable
          />
        </n-form-item>
      </n-form>
      <template #action>
        <n-button @click="showPublishModal = false">取消</n-button>
        <n-button type="primary" :loading="submitting" @click="handlePublish">发布</n-button>
      </template>
    </n-modal>
  </div>
</template>

<script setup>
import { h, ref, reactive, onMounted } from 'vue'
import { useMessage, useDialog, NButton, NTag, NSpace, NIcon } from 'naive-ui'
import { AddOutline } from '@vicons/ionicons5'
import { getNotificationPage, publishNotification, deleteNotification } from '@/api/notification'
import { getUserPage } from '@/api/user'
import { useUserStore } from '@/stores/user'

const message = useMessage()
const dialog = useDialog()
const userStore = useUserStore()
const loading = ref(false)
const submitting = ref(false)
const showPublishModal = ref(false)
const notifications = ref([])
const userOptions = ref([])

const pagination = reactive({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  showSizePicker: true,
  pageSizes: [10, 20, 50],
  onChange: (page) => {
    pagination.page = page
    loadData()
  },
  onUpdatePageSize: (pageSize) => {
    pagination.pageSize = pageSize
    pagination.page = 1
    loadData()
  }
})

const typeOptions = [
  { label: '系统通知', value: 1 },
  { label: '借阅提醒', value: 2 },
  { label: '逾期提醒', value: 3 },
  { label: '预约通知', value: 4 }
]

const form = ref({
  title: '',
  content: '',
  type: 1,
  userId: null
})

const rules = {
  title: { required: true, message: '请输入通知标题', trigger: 'blur' },
  content: { required: true, message: '请输入通知内容', trigger: 'blur' },
  type: { required: true, message: '请选择通知类型', trigger: 'change' }
}

const columns = [
  { title: 'ID', key: 'id', width: 60 },
  { title: '标题', key: 'title', ellipsis: { tooltip: true } },
  {
    title: '类型',
    key: 'type',
    width: 100,
    render(row) {
      const typeMap = { 1: { label: '系统通知', type: 'warning' }, 2: { label: '借阅提醒', type: 'info' }, 3: { label: '逾期提醒', type: 'error' }, 4: { label: '预约通知', type: 'success' } }
      const t = typeMap[row.type] || { label: '未知', type: 'default' }
      return h(NTag, { type: t.type, size: 'small' }, { default: () => t.label })
    }
  },
  { title: '内容', key: 'content', ellipsis: { tooltip: true } },
  { title: '用户ID', key: 'userId', width: 80 },
  {
    title: '状态',
    key: 'isRead',
    width: 80,
    render(row) {
      return h(NTag, { type: row.isRead === 1 ? 'success' : 'default', size: 'small' }, { default: () => row.isRead === 1 ? '已读' : '未读' })
    }
  },
  { title: '创建时间', key: 'createTime', width: 170 },
  {
    title: '操作',
    key: 'actions',
    width: 100,
    render(row) {
      return h(NSpace, { size: 'small' }, {
        default: () => [
          h(NButton, { size: 'small', type: 'error', onClick: () => handleDelete(row) }, { default: () => '删除' })
        ]
      })
    }
  }
]

async function loadData() {
  loading.value = true
  try {
    const res = await getNotificationPage({ page: pagination.page, size: pagination.pageSize })
    if (res.code === 200) {
      notifications.value = res.data.records
      pagination.itemCount = res.data.total
    }
  } catch (e) {
    message.error('加载数据失败: ' + (e.message || '权限不足'))
  } finally {
    loading.value = false
  }
}

async function loadUsers() {
  if (!userStore.hasPermission('user:view')) return
  try {
    const res = await getUserPage({ page: 1, size: 1000 })
    if (res.code === 200) {
      userOptions.value = res.data.records.map(u => ({ label: `${u.realName || u.username} (${u.username})`, value: u.id }))
    }
  } catch (e) {
    // ignore - user list will be empty
  }
}

function handlePageChange(page) {
  pagination.page = page
}

function handlePageSizeChange(pageSize) {
  pagination.pageSize = pageSize
  pagination.page = 1
}

async function handlePublish() {
  submitting.value = true
  try {
    const res = await publishNotification(form.value)
    if (res.code === 200) {
      message.success('通知发布成功')
      showPublishModal.value = false
      form.value = { title: '', content: '', type: 1, userId: null }
      loadData()
    }
  } catch (e) {
    message.error(e.message || '发布失败')
  } finally {
    submitting.value = false
  }
}

function handleDelete(row) {
  dialog.warning({
    title: '确认删除',
    content: `确定要删除通知"${row.title}"吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await deleteNotification(row.id)
        message.success('删除成功')
        loadData()
      } catch (e) {
        message.error('删除失败')
      }
    }
  })
}

onMounted(() => {
  loadData()
  loadUsers()
})
</script>

<style scoped>
.page-container {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
}
</style>
