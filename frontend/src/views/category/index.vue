<template>
  <div class="page-container">
    <div class="page-header">
      <h2>分类管理</h2>
      <n-button type="primary" @click="handleAdd" v-if="userStore.hasPermission('category:add')">
        <template #icon><n-icon><AddOutline /></n-icon></template>
        新增分类
      </n-button>
    </div>

    <div class="table-container">
      <n-data-table
        :columns="columns"
        :data="tableData"
        :loading="loading"
        :pagination="false"
      />
    </div>

    <n-modal v-model:show="showModal" preset="dialog" :title="isEdit ? '编辑分类' : '新增分类'" style="width: 500px">
      <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
        <n-form-item label="分类名称" path="categoryName">
          <n-input v-model:value="form.categoryName" placeholder="请输入分类名称" />
        </n-form-item>
        <n-form-item label="上级分类" path="parentId">
          <n-select v-model:value="form.parentId" :options="parentOptions" placeholder="无（顶级分类）" clearable />
        </n-form-item>
        <n-form-item label="描述" path="description">
          <n-input v-model:value="form.description" type="textarea" placeholder="请输入分类描述" :rows="2" />
        </n-form-item>
        <n-form-item label="排序" path="sortOrder">
          <n-input-number v-model:value="form.sortOrder" :min="0" style="width: 100%" />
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
import { ref, reactive, onMounted, h, computed } from 'vue'
import { useMessage, useDialog, NButton, NSpace, NIcon } from 'naive-ui'
import { AddOutline, CreateOutline, TrashOutline } from '@vicons/ionicons5'
import { getCategoryTree, createCategory, updateCategory, deleteCategory } from '@/api/book'
import { useUserStore } from '@/stores/user'

const message = useMessage()
const dialog = useDialog()
const userStore = useUserStore()

const loading = ref(false)
const submitting = ref(false)
const showModal = ref(false)
const isEdit = ref(false)
const tableData = ref([])

const parentOptions = computed(() => {
  const options = []
  function traverse(list, prefix = '') {
    for (const item of list) {
      options.push({ label: prefix + item.categoryName, value: item.id })
      if (item.children && item.children.length > 0) {
        traverse(item.children, prefix + '  ')
      }
    }
  }
  traverse(tableData.value)
  return options
})

const form = ref({
  id: null,
  categoryName: '',
  parentId: 0,
  description: '',
  sortOrder: 0
})

const rules = {
  categoryName: { required: true, message: '请输入分类名称', trigger: 'blur' }
}

const columns = computed(() => {
  const cols = [
    { title: '分类名称', key: 'categoryName', width: 200 },
    { title: '描述', key: 'description', ellipsis: { tooltip: true } },
    { title: '排序', key: 'sortOrder', width: 80 }
  ]

  if (userStore.hasPermission('category:edit') || userStore.hasPermission('category:delete')) {
    cols.push({
      title: '操作',
      key: 'actions',
      width: 160,
      render: (row) => {
        const actions = []
        if (userStore.hasPermission('category:edit')) {
          actions.push(h(NButton, { size: 'small', type: 'primary', onClick: () => handleEdit(row) }, { default: () => '编辑' }))
        }
        if (userStore.hasPermission('category:delete')) {
          actions.push(h(NButton, { size: 'small', type: 'error', onClick: () => handleDelete(row) }, { default: () => '删除' }))
        }
        return h(NSpace, { size: 'small' }, { default: () => actions })
      }
    })
  }

  return cols
})

async function loadData() {
  loading.value = true
  try {
    const res = await getCategoryTree()
    if (res.code === 200) {
      tableData.value = res.data
    }
  } catch (e) {
    message.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  form.value = { id: null, categoryName: '', parentId: 0, description: '', sortOrder: 0 }
  showModal.value = true
}

function handleEdit(row) {
  isEdit.value = true
  form.value = { ...row, parentId: row.parentId || 0 }
  showModal.value = true
}

function handleDelete(row) {
  dialog.warning({
    title: '确认删除',
    content: `确定要删除分类 ${row.categoryName} 吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await deleteCategory(row.id)
        message.success('删除成功')
        loadData()
      } catch (e) {
        message.error(e.message || '删除失败')
      }
    }
  })
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateCategory(form.value)
      message.success('更新成功')
    } else {
      await createCategory(form.value)
      message.success('创建成功')
    }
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
