<template>
  <div class="page-container">
    <div class="page-header">
      <h2>图书管理</h2>
      <n-button type="primary" @click="handleAdd" v-if="userStore.hasPermission('book:add')">
        <template #icon><n-icon><AddOutline /></n-icon></template>
        新增图书
      </n-button>
    </div>

    <div class="search-bar">
      <n-space>
        <n-input v-model:value="searchParams.keyword" placeholder="搜索书名/作者/ISBN" clearable style="width: 300px" @keydown.enter="loadData" />
        <n-select v-model:value="searchParams.categoryId" :options="categoryOptions" placeholder="选择分类" clearable style="width: 200px" />
        <n-button type="primary" @click="loadData">搜索</n-button>
        <n-button @click="handleReset">重置</n-button>
      </n-space>
    </div>

    <div class="table-container">
      <n-data-table
        :columns="columns"
        :data="tableData"
        :loading="loading"
        :pagination="pagination"
        @update:page="handlePageChange"
        @update:page-size="handlePageSizeChange"
      />
    </div>

    <n-modal v-model:show="showModal" preset="dialog" :title="isEdit ? '编辑图书' : '新增图书'" style="width: 600px">
      <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
        <n-form-item label="ISBN" path="isbn">
          <n-input v-model:value="form.isbn" placeholder="请输入ISBN" maxlength="50" />
        </n-form-item>
        <n-form-item label="书名" path="title">
          <n-input v-model:value="form.title" placeholder="请输入书名" maxlength="200" />
        </n-form-item>
        <n-form-item label="作者" path="author">
          <n-input v-model:value="form.author" placeholder="请输入作者" maxlength="100" />
        </n-form-item>
        <n-form-item label="出版社" path="publisher">
          <n-input v-model:value="form.publisher" placeholder="请输入出版社" maxlength="100" />
        </n-form-item>
        <n-form-item label="分类" path="categoryId">
          <n-select v-model:value="form.categoryId" :options="categoryOptions" placeholder="请选择分类" />
        </n-form-item>
        <n-form-item label="数量" path="totalCount">
          <n-input-number v-model:value="form.totalCount" :min="1" style="width: 100%" />
        </n-form-item>
        <n-form-item label="定价" path="price">
          <n-input-number v-model:value="form.price" :min="0" :precision="2" style="width: 100%" />
        </n-form-item>
        <n-form-item label="存放位置" path="location">
          <n-input v-model:value="form.location" placeholder="请输入存放位置" maxlength="100" />
        </n-form-item>
        <n-form-item label="简介" path="description">
          <n-input v-model:value="form.description" type="textarea" placeholder="请输入图书简介" :rows="3" maxlength="1000" show-count />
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
import { useMessage, useDialog, NButton, NSpace, NTag, NIcon, NImage } from 'naive-ui'
import { AddOutline, CreateOutline, TrashOutline } from '@vicons/ionicons5'
import { getBookPage, createBook, updateBook, deleteBook, getCategoryTree } from '@/api/book'
import { useUserStore } from '@/stores/user'

const message = useMessage()
const dialog = useDialog()
const userStore = useUserStore()

const loading = ref(false)
const submitting = ref(false)
const showModal = ref(false)
const isEdit = ref(false)
const tableData = ref([])
const categoryOptions = ref([])

const searchParams = reactive({
  keyword: '',
  categoryId: null,
  page: 1,
  size: 10
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  showSizePicker: true,
  pageSizes: [10, 20, 50],
  prefix: ({ itemCount }) => `共 ${itemCount} 条`
})

const form = ref({
  id: null,
  isbn: '',
  title: '',
  author: '',
  publisher: '',
  categoryId: null,
  totalCount: 1,
  price: 0,
  location: '',
  description: ''
})

const rules = {
  title: { required: true, message: '请输入书名', trigger: 'blur' },
  author: { required: true, message: '请输入作者', trigger: 'blur' },
  categoryId: { required: true, message: '请选择分类', trigger: 'change', type: 'number' },
  totalCount: { required: true, message: '请输入数量', trigger: 'change', type: 'number' }
}

const columns = computed(() => {
  const cols = [
    {
      title: '封面', key: 'coverImage', width: 70,
      render: (row) => row.coverImage
        ? h(NImage, { src: row.coverImage, width: 40, height: 56, objectFit: 'cover', lazy: true, previewDisabled: true })
        : h('div', { style: 'width:40px;height:56px;background:#f0f0f0;border-radius:4px;display:flex;align-items:center;justify-content:center;font-size:10px;color:#999;' }, '无')
    },
    { title: 'ISBN', key: 'isbn', width: 150, ellipsis: { tooltip: true } },
    { title: '书名', key: 'title', width: 180, ellipsis: { tooltip: true } },
    { title: '作者', key: 'author', width: 120, ellipsis: { tooltip: true } },
    { title: '分类', key: 'categoryName', width: 100 },
    { title: '库存', key: 'availableCount', width: 80, render: (row) => `${row.availableCount}/${row.totalCount}` },
    { title: '评分', key: 'rating', width: 70 },
    {
      title: '状态',
      key: 'status',
      width: 80,
      render: (row) => h(NTag, { type: row.status === 1 ? 'success' : 'error', size: 'small' }, { default: () => row.status === 1 ? '正常' : '下架' })
    }
  ]

  // 只有有编辑或删除权限的用户才显示操作列
  if (userStore.hasPermission('book:edit') || userStore.hasPermission('book:delete')) {
    cols.push({
      title: '操作',
      key: 'actions',
      width: 160,
      render: (row) => {
        const actions = []
        if (userStore.hasPermission('book:edit')) {
          actions.push(h(NButton, { size: 'small', type: 'primary', onClick: () => handleEdit(row) }, { default: () => '编辑' }))
        }
        if (userStore.hasPermission('book:delete')) {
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
    const res = await getBookPage(searchParams)
    if (res.code === 200) {
      tableData.value = res.data.records
      pagination.itemCount = res.data.total
    }
  } catch (e) {
    message.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  try {
    const res = await getCategoryTree()
    if (res.code === 200) {
      categoryOptions.value = flattenCategories(res.data)
    }
  } catch (e) {
    console.error('加载分类失败', e)
  }
}

function flattenCategories(tree, prefix = '') {
  const result = []
  for (const item of tree) {
    result.push({ label: prefix + item.categoryName, value: item.id })
    if (item.children && item.children.length > 0) {
      result.push(...flattenCategories(item.children, prefix + '  '))
    }
  }
  return result
}

function handlePageChange(page) {
  pagination.page = page
  searchParams.page = page
  loadData()
}

function handlePageSizeChange(pageSize) {
  pagination.pageSize = pageSize
  searchParams.size = pageSize
  searchParams.page = 1
  pagination.page = 1
  loadData()
}

function handleReset() {
  searchParams.keyword = ''
  searchParams.categoryId = null
  searchParams.page = 1
  pagination.page = 1
  loadData()
}

function handleAdd() {
  isEdit.value = false
  form.value = { id: null, isbn: '', title: '', author: '', publisher: '', categoryId: null, totalCount: 1, price: 0, location: '', description: '' }
  showModal.value = true
}

function handleEdit(row) {
  isEdit.value = true
  form.value = { ...row }
  showModal.value = true
}

function handleDelete(row) {
  dialog.warning({
    title: '确认删除',
    content: `确定要删除图书《${row.title}》吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await deleteBook(row.id)
        message.success('删除成功')
        loadData()
      } catch (e) {
        message.error('删除失败')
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
      await updateBook(form.value)
      message.success('更新成功')
    } else {
      await createBook(form.value)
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
  loadCategories()
})
</script>
