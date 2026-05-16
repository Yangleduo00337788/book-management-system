<template>
  <div class="page-container">
    <div class="page-header">
      <h2>预约管理</h2>
    </div>

    <n-data-table
      :columns="columns"
      :data="tableData"
      :loading="loading"
      :pagination="pagination"
      @update:page="handlePageChange"
      @update:page-size="handlePageSizeChange"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, h, computed } from 'vue'
import { useMessage, NButton, NSpace, NTag } from 'naive-ui'
import { getReservationPage, cancelReservation, approveReservation, rejectReservation } from '@/api/borrow'
import { useUserStore } from '@/stores/user'
import { format } from 'date-fns'

const message = useMessage()
const userStore = useUserStore()

const loading = ref(false)
const tableData = ref([])

const isLibrarian = userStore.hasRole('librarian')
const isAdmin = userStore.hasRole('admin')

const statusMap = {
  0: { label: '已取消', type: 'default' },
  1: { label: '预约中', type: 'warning' },
  4: { label: '已过期', type: 'error' },
  5: { label: '已通过', type: 'success' },
  6: { label: '已驳回', type: 'error' }
}

const pagination = reactive({
  page: 1, pageSize: 10, itemCount: 0,
  showSizePicker: true, pageSizes: [10, 20, 50],
  prefix: ({ itemCount }) => `共 ${itemCount} 条`
})

function fmtTime(t) {
  if (!t) return '-'
  return format(new Date(t), 'yyyy-MM-dd HH:mm:ss')
}

const columns = computed(() => {
  const cols = [
    { title: '图书名称', key: 'bookTitle', ellipsis: { tooltip: true } }
  ]

  if (isLibrarian || isAdmin) {
    cols.push({ title: '预约人', key: 'userName', width: 120 })
  }

  cols.push(
    { title: '预约时间', key: 'borrowTime', width: 170, render: (row) => fmtTime(row.borrowTime) },
    { title: '过期时间', key: 'dueTime', width: 170, render: (row) => fmtTime(row.dueTime) },
    {
      title: '状态', key: 'status', width: 90,
      render: (row) => {
        const s = statusMap[row.status] || { label: '未知', type: 'default' }
        return h(NTag, { type: s.type, size: 'small' }, { default: () => s.label })
      }
    }
  )

  // 操作列
  cols.push({
    title: '操作', key: 'actions', width: 260,
    render: (row) => {
      const btns = []

      // 读者可以取消自己的预约
      if (row.status === 1 && userStore.hasPermission('reservation:cancel') && !isLibrarian && !isAdmin) {
        btns.push(h(NButton, { size: 'small', type: 'error', onClick: () => handleCancel(row) }, { default: () => '取消预约' }))
      }

      // 馆员可以通过或驳回
      if (row.status === 1 && isLibrarian) {
        btns.push(h(NButton, { size: 'small', type: 'success', onClick: () => handleApprove(row) }, { default: () => '通过' }))
        btns.push(h(NButton, { size: 'small', type: 'warning', onClick: () => handleReject(row) }, { default: () => '驳回' }))
      }

      if (btns.length === 0) {
        return h('span', { style: 'color: #999; font-size: 12px;' }, '-')
      }

      return h(NSpace, { size: 'small' }, { default: () => btns })
    }
  })

  return cols
})

async function loadData() {
  loading.value = true
  try {
    const res = await getReservationPage({ page: pagination.page, size: pagination.pageSize })
    if (res.code === 200) { tableData.value = res.data.records; pagination.itemCount = res.data.total }
  } catch (e) { message.error('加载数据失败') }
  finally { loading.value = false }
}

function handlePageChange(page) { pagination.page = page; loadData() }
function handlePageSizeChange(ps) { pagination.pageSize = ps; pagination.page = 1; loadData() }

async function handleCancel(row) {
  try { await cancelReservation(row.id); message.success('取消成功'); loadData() }
  catch (e) { message.error(e.message || '取消失败') }
}

async function handleApprove(row) {
  try { await approveReservation(row.id); message.success('已通过'); loadData() }
  catch (e) { message.error(e.message || '操作失败') }
}

async function handleReject(row) {
  try { await rejectReservation(row.id); message.success('已驳回'); loadData() }
  catch (e) { message.error(e.message || '操作失败') }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h2 { margin: 0; font-size: 20px; }
</style>
