<template>
  <div class="page-container">
    <div class="page-header">
      <h2>借阅管理</h2>
      <n-button type="primary" @click="handleBorrow" v-if="userStore.hasPermission('borrow:add')">
        <template #icon><n-icon><AddOutline /></n-icon></template>
        借阅图书
      </n-button>
    </div>

    <div class="search-bar">
      <n-space>
        <n-select v-model:value="searchParams.status" :options="statusOptions" placeholder="选择状态" clearable style="width: 200px" />
        <n-button type="primary" @click="loadData">搜索</n-button>
        <n-button @click="handleReset">重置</n-button>
      </n-space>
    </div>

    <n-data-table
      :columns="columns"
      :data="tableData"
      :loading="loading"
      :pagination="pagination"
      @update:page="handlePageChange"
      @update:page-size="handlePageSizeChange"
    />

    <n-modal v-model:show="showBorrowModal" preset="dialog" title="借阅图书" style="width: 500px">
      <n-form :model="borrowForm" :rules="borrowRules" label-placement="left" label-width="80">
        <n-form-item label="选择图书" path="bookId">
          <n-select v-model:value="borrowForm.bookId" :options="bookOptions" filterable placeholder="输入书名搜索" :loading="bookLoading" @search="searchBooks" remote />
        </n-form-item>
        <n-form-item label="备注" path="remark">
          <n-input v-model:value="borrowForm.remark" type="textarea" placeholder="请输入备注" :rows="2" />
        </n-form-item>
      </n-form>
      <template #action>
        <n-button @click="showBorrowModal = false">取消</n-button>
        <n-button type="primary" :loading="submitting" @click="handleSubmitBorrow">确定</n-button>
      </template>
    </n-modal>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, h } from 'vue'
import { useMessage, NButton, NSpace, NTag, NIcon, NImage } from 'naive-ui'
import { AddOutline } from '@vicons/ionicons5'
import { getBorrowPage, borrowBook, returnBook, renewBook, sendReminder } from '@/api/borrow'
import { getBookPage } from '@/api/book'
import { useUserStore } from '@/stores/user'
import { format } from 'date-fns'

const message = useMessage()
const userStore = useUserStore()

const loading = ref(false)
const submitting = ref(false)
const showBorrowModal = ref(false)
const bookLoading = ref(false)
const tableData = ref([])
const bookOptions = ref([])

const isLibrarian = userStore.hasRole('librarian')
const isAdmin = userStore.hasRole('admin')

const statusOptions = [
  { label: '借阅中', value: 1 },
  { label: '已归还', value: 2 },
  { label: '已逾期', value: 3 }
]

const statusMap = {
  0: { label: '已取消', type: 'default' },
  1: { label: '借阅中', type: 'info' },
  2: { label: '已归还', type: 'success' },
  3: { label: '已逾期', type: 'error' }
}

const searchParams = reactive({ status: null, page: 1, size: 10 })
const pagination = reactive({
  page: 1, pageSize: 10, itemCount: 0,
  showSizePicker: true, pageSizes: [10, 20, 50],
  prefix: ({ itemCount }) => `共 ${itemCount} 条`
})

const borrowForm = ref({ bookId: null, remark: '' })
const borrowRules = { bookId: { required: true, message: '请选择图书', trigger: 'change', type: 'number' } }

function fmtTime(t) {
  if (!t) return '-'
  return format(new Date(t), 'yyyy-MM-dd HH:mm:ss')
}

const columns = computed(() => {
  const cols = [
    {
      title: '封面', key: 'bookCover', width: 70,
      render: (row) => row.bookCover
        ? h(NImage, { src: row.bookCover, width: 40, height: 56, objectFit: 'cover', lazy: true, previewDisabled: true })
        : h('div', { style: 'width:40px;height:56px;background:#f0f0f0;border-radius:4px;display:flex;align-items:center;justify-content:center;font-size:10px;color:#999;' }, '无')
    },
    { title: '图书名称', key: 'bookTitle', ellipsis: { tooltip: true } }
  ]

  if (!isAdmin && !isLibrarian) {
    // 读者不显示借阅人列
  } else {
    cols.push({ title: '借阅人', key: 'userName', width: 100 })
  }

  cols.push(
    { title: '借阅时间', key: 'borrowTime', width: 160, render: (row) => fmtTime(row.borrowTime) },
    { title: '应还时间', key: 'dueTime', width: 160, render: (row) => fmtTime(row.dueTime) },
    {
      title: '状态', key: 'status', width: 90,
      render: (row) => {
        const s = statusMap[row.status] || { label: '未知', type: 'default' }
        return h(NTag, { type: s.type, size: 'small' }, { default: () => s.label })
      }
    },
    { title: '逾期天数', key: 'overdueDays', width: 90, render: (row) => row.overdueDays || 0 },
    { title: '罚款', key: 'overdueFee', width: 80, render: (row) => row.overdueFee || '0.00' }
  )

  // 操作列
  const actions = []

  // 读者可以归还/续借自己的
  if (userStore.hasPermission('borrow:return') && !isLibrarian && !isAdmin) {
    actions.push({ label: '归还', perm: 'borrow:return', type: 'primary', status: [1, 3] })
    actions.push({ label: '续借', perm: 'borrow:renew', type: 'info', status: [1] })
  }

  // 馆员可以归还/续借/提醒
  if (isLibrarian) {
    actions.push({ label: '归还', perm: 'borrow:return', type: 'primary', status: [1, 3] })
    actions.push({ label: '续借', perm: 'borrow:renew', type: 'info', status: [1] })
    actions.push({ label: '提醒', perm: 'borrow:remind', type: 'warning', status: [1, 3] })
  }

  if (actions.length > 0) {
    cols.push({
      title: '操作', key: 'actions', width: isLibrarian ? 240 : 160,
      render: (row) => {
        const btns = []
        for (const a of actions) {
          if (a.status.includes(row.status) && userStore.hasPermission(a.perm)) {
            const handler = a.label === '提醒' ? () => handleRemind(row)
              : a.label === '归还' ? () => handleReturn(row)
              : () => handleRenew(row)
            btns.push(h(NButton, { size: 'small', type: a.type, onClick: handler }, { default: () => a.label }))
          }
        }
        return h(NSpace, { size: 'small' }, { default: () => btns })
      }
    })
  }

  return cols
})

async function loadData() {
  loading.value = true
  try {
    const res = await getBorrowPage(searchParams)
    if (res.code === 200) { tableData.value = res.data.records; pagination.itemCount = res.data.total }
  } catch (e) { message.error('加载数据失败') }
  finally { loading.value = false }
}

async function searchBooks(query) {
  if (!query?.trim()) { loadHotBooks(); return }
  bookLoading.value = true
  try {
    const res = await getBookPage({ keyword: query, size: 20, status: 1 })
    if (res.code === 200) {
      bookOptions.value = res.data.records.filter(b => b.availableCount > 0).map(b => ({
        label: `${b.title} (${b.author}) - 可借:${b.availableCount}`, value: b.id
      }))
    }
  } finally { bookLoading.value = false }
}

async function loadHotBooks() {
  bookLoading.value = true
  try {
    const res = await getBookPage({ size: 20, status: 1 })
    if (res.code === 200) {
      bookOptions.value = res.data.records.filter(b => b.availableCount > 0).map(b => ({
        label: `${b.title} (${b.author}) - 可借:${b.availableCount}`, value: b.id
      }))
    }
  } finally { bookLoading.value = false }
}

function handlePageChange(page) { pagination.page = page; searchParams.page = page; loadData() }
function handlePageSizeChange(ps) { pagination.pageSize = ps; searchParams.size = ps; searchParams.page = 1; pagination.page = 1; loadData() }
function handleReset() { searchParams.status = null; searchParams.page = 1; pagination.page = 1; loadData() }
function handleBorrow() { borrowForm.value = { bookId: null, remark: '' }; showBorrowModal.value = true; loadHotBooks() }

async function handleSubmitBorrow() {
  submitting.value = true
  try { await borrowBook(borrowForm.value); message.success('借阅成功'); showBorrowModal.value = false; loadData() }
  catch (e) { message.error(e.message || '借阅失败') }
  finally { submitting.value = false }
}

async function handleReturn(row) {
  try { await returnBook(row.id); message.success('归还成功'); loadData() }
  catch (e) { message.error(e.message || '归还失败') }
}

async function handleRenew(row) {
  try { await renewBook(row.id); message.success('续借成功'); loadData() }
  catch (e) { message.error(e.message || '续借失败') }
}

async function handleRemind(row) {
  try { await sendReminder(row.id); message.success('提醒已发送'); loadData() }
  catch (e) { message.error(e.message || '发送失败') }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h2 { margin: 0; font-size: 20px; }
.search-bar { margin-bottom: 16px; }
</style>
