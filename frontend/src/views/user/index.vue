<template>
  <div class="page-container">
    <div class="page-header">
      <h2>用户管理</h2>
      <n-button type="primary" @click="handleAdd" v-if="userStore.hasPermission('user:add')">
        <template #icon><n-icon><AddOutline /></n-icon></template>
        新增用户
      </n-button>
    </div>

    <div class="search-bar">
      <n-space>
        <n-input v-model:value="searchParams.keyword" placeholder="搜索用户名/姓名/手机号" clearable style="width: 300px" @clear="loadData" @keydown.enter="loadData" />
        <n-select v-model:value="searchParams.status" :options="[{label:'启用',value:1},{label:'禁用',value:0}]" placeholder="选择状态" clearable style="width: 150px" @update:value="loadData" />
        <n-button type="primary" @click="loadData">搜索</n-button>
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

    <!-- 用户编辑弹窗 -->
    <n-modal v-model:show="showModal" preset="dialog" :title="isEdit ? '编辑用户' : '新增用户'" style="width: 500px">
      <n-form ref="formRef" :model="form" :rules="rules" label-placement="left" label-width="80">
        <n-form-item label="用户名" path="username">
          <n-input v-model:value="form.username" placeholder="请输入用户名" :disabled="isEdit" />
        </n-form-item>
        <n-form-item v-if="!isEdit" label="密码" path="password">
          <n-input v-model:value="form.password" type="password" placeholder="请输入密码" />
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
        <n-form-item label="角色" path="roleId">
          <n-select v-model:value="form.roleId" :options="roleOptions" placeholder="请选择角色" />
        </n-form-item>
        <n-form-item label="性别" path="gender">
          <n-radio-group v-model:value="form.gender">
            <n-radio :value="0">未知</n-radio>
            <n-radio :value="1">男</n-radio>
            <n-radio :value="2">女</n-radio>
          </n-radio-group>
        </n-form-item>
      </n-form>
      <template #action>
        <n-button @click="showModal = false">取消</n-button>
        <n-button type="primary" :loading="submitting" @click="handleSubmit">确定</n-button>
      </template>
    </n-modal>

    <!-- 权限管理弹窗 -->
    <n-modal v-model:show="showPermissionModal" preset="dialog" title="权限管理" style="width: 600px">
      <div class="permission-header">
        <p>为用户 <strong>{{ currentPermissionUser?.username }}</strong> 分配权限</p>
        <p class="permission-tip">灰色项为角色固有权限（不可取消），可勾选项为额外分配权限</p>
      </div>
      <n-spin :show="permissionLoading">
        <div class="permission-tree">
          <n-tree
            v-if="displayMenuTree.length > 0"
            :data="displayMenuTree"
            checkable
            :checked-keys="allCheckedKeys"
            :default-expand-all="true"
            key-field="id"
            label-field="menuName"
            children-field="children"
            @update:checked-keys="onPermissionChange"
          />
        </div>
      </n-spin>
      <template #action>
        <n-button @click="showPermissionModal = false">取消</n-button>
        <n-button type="primary" :loading="permissionSaving" @click="handleSavePermissions">保存</n-button>
      </template>
    </n-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, h, computed } from 'vue'
import { useMessage, useDialog, NButton, NSpace, NTag, NIcon, NTree } from 'naive-ui'
import { AddOutline, CreateOutline, TrashOutline, KeyOutline, ShieldOutline } from '@vicons/ionicons5'
import { getUserPage, createUser, updateUser, deleteUser, updateUserStatus, resetPassword, getUserPermissions, updateUserPermissions, getUserRolePermissions } from '@/api/user'
import { getMenuTree } from '@/api/menu'
import { useUserStore } from '@/stores/user'

const message = useMessage()
const dialog = useDialog()
const userStore = useUserStore()

const loading = ref(false)
const submitting = ref(false)
const showModal = ref(false)
const isEdit = ref(false)
const tableData = ref([])

// 权限管理相关
const showPermissionModal = ref(false)
const permissionLoading = ref(false)
const permissionSaving = ref(false)
const currentPermissionUser = ref(null)
const menuTree = ref([])
const checkedMenuIds = ref([])
const allMenuIds = ref([])
const roleMenuIds = ref([])
const displayMenuTree = ref([])

const roleOptions = [
  { label: '管理员', value: 1 },
  { label: '馆员', value: 2 },
  { label: '读者', value: 3 }
]

const searchParams = reactive({
  keyword: '',
  status: null,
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
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  roleId: null,
  gender: 0
})

const rules = {
  username: { required: true, message: '请输入用户名', trigger: 'blur' },
  password: { required: true, message: '请输入密码', trigger: 'blur' },
  roleId: { required: true, message: '请选择角色', trigger: 'change', type: 'number' }
}

const columns = computed(() => {
  const cols = [
    { title: '用户名', key: 'username', width: 120 },
    { title: '姓名', key: 'realName', width: 120 },
    { title: '手机号', key: 'phone', width: 140 },
    { title: '邮箱', key: 'email', width: 180, ellipsis: { tooltip: true } },
    {
      title: '状态',
      key: 'status',
      width: 80,
      render: (row) => h(NTag, { type: row.status === 1 ? 'success' : 'error', size: 'small' }, { default: () => row.status === 1 ? '启用' : '禁用' })
    },
    { title: '最后登录', key: 'lastLoginTime', width: 180 }
  ]

  // 操作列
  const actions = []
  if (userStore.hasPermission('user:edit')) {
    actions.push({ label: '编辑', type: 'primary', handler: 'edit' })
  }
  if (userStore.hasPermission('user:permission')) {
    actions.push({ label: '权限', type: 'info', handler: 'permission' })
  }
  if (userStore.hasPermission('user:edit')) {
    actions.push({ label: 'toggleStatus', type: 'warning', handler: 'toggleStatus' })
  }
  if (userStore.hasPermission('user:resetpwd')) {
    actions.push({ label: '重置密码', type: 'info', handler: 'resetPwd' })
  }
  if (userStore.hasPermission('user:delete')) {
    actions.push({ label: '删除', type: 'error', handler: 'delete' })
  }

  if (actions.length > 0) {
    cols.push({
      title: '操作',
      key: 'actions',
      width: 320,
      render: (row) => h(NSpace, { size: 'small' }, {
        default: () => actions.map(a => {
          const btnProps = { size: 'small', type: a.type }
          let btnLabel = a.label
          let onClick

          switch (a.handler) {
            case 'edit':
              onClick = () => handleEdit(row)
              break
            case 'permission':
              onClick = () => handlePermission(row)
              break
            case 'toggleStatus':
              btnLabel = row.status === 1 ? '禁用' : '启用'
              onClick = () => handleToggleStatus(row)
              break
            case 'resetPwd':
              onClick = () => handleResetPwd(row)
              break
            case 'delete':
              onClick = () => handleDelete(row)
              break
          }

          return h(NButton, { ...btnProps, onClick }, { default: () => btnLabel })
        })
      })
    })
  }

  return cols
})

async function loadData() {
  loading.value = true
  try {
    const res = await getUserPage(searchParams)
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

async function loadMenuTree() {
  try {
    const res = await getMenuTree()
    if (res.code === 200) {
      menuTree.value = res.data
      // 收集所有菜单ID
      collectMenuIds(res.data)
    }
  } catch (e) {
    console.error('加载菜单失败', e)
  }
}

function collectMenuIds(menus) {
  for (const menu of menus) {
    allMenuIds.value.push(menu.id)
    if (menu.children && menu.children.length > 0) {
      collectMenuIds(menu.children)
    }
  }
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

function handleAdd() {
  isEdit.value = false
  form.value = { id: null, username: '', password: '', realName: '', phone: '', email: '', roleId: null, gender: 0 }
  showModal.value = true
}

function handleEdit(row) {
  isEdit.value = true
  form.value = { ...row }
  showModal.value = true
}

async function handlePermission(row) {
  currentPermissionUser.value = row
  showPermissionModal.value = true
  permissionLoading.value = true
  checkedMenuIds.value = []
  roleMenuIds.value = []

  try {
    const [permRes, roleRes] = await Promise.all([
      getUserPermissions(row.id),
      getUserRolePermissions(row.id)
    ])
    if (permRes.code === 200) {
      checkedMenuIds.value = permRes.data
    }
    if (roleRes.code === 200) {
      roleMenuIds.value = roleRes.data
    }
    // 构建带禁用状态的菜单树
    displayMenuTree.value = buildDisplayTree(menuTree.value)
  } catch (e) {
    message.error('加载权限失败')
  } finally {
    permissionLoading.value = false
  }
}

function buildDisplayTree(menus) {
  return menus.map(menu => {
    const isRolePerm = roleMenuIds.value.includes(menu.id)
    const node = {
      ...menu,
      disabled: isRolePerm,
      menuName: isRolePerm ? `${menu.menuName}（角色权限）` : menu.menuName
    }
    if (menu.children && menu.children.length > 0) {
      node.children = buildDisplayTree(menu.children)
    }
    return node
  })
}

const allCheckedKeys = computed(() => {
  return [...new Set([...checkedMenuIds.value, ...roleMenuIds.value])]
})

function onPermissionChange(keys) {
  // 只保留非角色权限的部分作为个人权限
  checkedMenuIds.value = keys.filter(k => !roleMenuIds.value.includes(k))
}

async function handleSavePermissions() {
  permissionSaving.value = true
  try {
    const res = await updateUserPermissions(currentPermissionUser.value.id, checkedMenuIds.value)
    if (res.code === 200) {
      message.success('权限更新成功')
      showPermissionModal.value = false
    }
  } catch (e) {
    message.error(e.message || '权限更新失败')
  } finally {
    permissionSaving.value = false
  }
}

function handleToggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '启用' : '禁用'
  dialog.warning({
    title: '确认操作',
    content: `确定要${action}用户 ${row.username} 吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await updateUserStatus(row.id, newStatus)
        message.success(`${action}成功`)
        loadData()
      } catch (e) {
        message.error(`${action}失败`)
      }
    }
  })
}

function handleResetPwd(row) {
  dialog.warning({
    title: '重置密码',
    content: `确定要重置用户 ${row.username} 的密码为 123456 吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await resetPassword(row.id, '123456')
        message.success('密码重置成功')
      } catch (e) {
        message.error('密码重置失败')
      }
    }
  })
}

function handleDelete(row) {
  dialog.warning({
    title: '确认删除',
    content: `确定要删除用户 ${row.username} 吗？`,
    positiveText: '确定',
    negativeText: '取消',
    onPositiveClick: async () => {
      try {
        await deleteUser(row.id)
        message.success('删除成功')
        loadData()
      } catch (e) {
        message.error('删除失败')
      }
    }
  })
}

const formRef = ref(null)

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    if (isEdit.value) {
      await updateUser(form.value)
      message.success('更新成功')
    } else {
      await createUser(form.value)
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

onMounted(() => {
  loadData()
  loadMenuTree()
})
</script>

<style scoped>
.page-container { background: #fff; padding: 20px; border-radius: 8px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.page-header h2 { margin: 0; font-size: 20px; }
.search-bar { margin-bottom: 16px; }
.table-container { margin-top: 16px; }

.permission-header {
  margin-bottom: 16px;
}

.permission-header p {
  margin: 4px 0;
}

.permission-tip {
  font-size: 12px;
  color: #999;
}

.permission-tree {
  max-height: 400px;
  overflow-y: auto;
  border: 1px solid #eee;
  border-radius: 4px;
  padding: 12px;
}
</style>
