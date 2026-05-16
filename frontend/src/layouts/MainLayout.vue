<template>
  <n-layout has-sider style="height: 100vh">
    <n-layout-sider
      bordered
      :width="240"
      :collapsed-width="64"
      :collapsed="collapsed"
      show-trigger
      @collapse="collapsed = true"
      @expand="collapsed = false"
      :native-scrollbar="false"
      style="background: #001529"
    >
      <div class="logo" :class="{ collapsed }">
        <n-icon size="28" color="#2080f0">
          <BookOutline />
        </n-icon>
        <span v-if="!collapsed" class="logo-text">图书管理系统</span>
      </div>
      <n-menu
        :collapsed="collapsed"
        :collapsed-width="64"
        :collapsed-icon-size="22"
        :options="menuOptions"
        :value="activeMenu"
        @update:value="handleMenuClick"
        inverted
      />
    </n-layout-sider>

    <n-layout>
      <n-layout-header bordered style="height: 64px; display: flex; align-items: center; justify-content: space-between; padding: 0 24px;">
        <n-breadcrumb>
          <n-breadcrumb-item>
            <n-icon><HomeOutline /></n-icon>
          </n-breadcrumb-item>
          <n-breadcrumb-item>{{ currentRoute.meta?.title }}</n-breadcrumb-item>
        </n-breadcrumb>

        <div style="display: flex; align-items: center; gap: 16px;">
          <n-tooltip trigger="hover">
            <template #trigger>
              <n-badge :value="notificationCount" :max="99" @click="openNotificationDrawer">
                <n-button quaternary circle>
                  <template #icon><n-icon><NotificationsOutline /></n-icon></template>
                </n-button>
              </n-badge>
            </template>
            消息通知
          </n-tooltip>

          <n-dropdown :options="userMenuOptions" @select="handleUserMenu">
            <div style="display: flex; align-items: center; gap: 8px; cursor: pointer;">
              <n-avatar :size="32" round>{{ userStore.userInfo?.realName?.[0] || 'U' }}</n-avatar>
              <span>{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
            </div>
          </n-dropdown>
        </div>
      </n-layout-header>

      <n-layout-content
        content-style="padding: 16px;"
        :native-scrollbar="false"
        style="background: #f0f2f5;"
      >
        <router-view />
      </n-layout-content>
    </n-layout>

    <!-- 消息通知抽屉 -->
    <n-drawer v-model:show="showNotificationDrawer" :width="420" placement="right">
      <n-drawer-content title="消息通知">
        <!-- 通知列表 -->
        <div v-if="!detailNotification" class="notification-list">
          <div
            v-for="item in notifications"
            :key="item.id"
            class="notification-item"
            :class="{ unread: item.isRead === 0 }"
            @click="viewDetail(item)"
          >
            <div class="notification-dot" v-if="item.isRead === 0"></div>
            <div class="notification-body">
              <div class="notification-header">
                <n-tag :type="getNotificationType(item.type)" size="small" :bordered="false">
                  {{ getNotificationLabel(item.type) }}
                </n-tag>
                <span class="notification-title">{{ item.title }}</span>
              </div>
              <div class="notification-preview">{{ item.content }}</div>
              <div class="notification-time">{{ item.createTime }}</div>
            </div>
          </div>
          <n-empty v-if="notifications.length === 0" description="暂无消息" style="padding: 40px 0;" />
        </div>

        <!-- 通知详情 -->
        <div v-else class="notification-detail">
          <div class="detail-back" @click="detailNotification = null">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
              <path d="M19 12H5M12 19l-7-7 7-7" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            返回列表
          </div>
          <div class="detail-card">
            <div class="detail-header">
              <n-tag :type="getNotificationType(detailNotification.type)" size="small" :bordered="false">
                {{ getNotificationLabel(detailNotification.type) }}
              </n-tag>
              <span class="detail-time">{{ detailNotification.createTime }}</span>
            </div>
            <h3 class="detail-title">{{ detailNotification.title }}</h3>
            <div class="detail-content">{{ detailNotification.content }}</div>
            <div class="detail-actions">
              <n-button
                v-if="detailNotification.isRead === 0"
                type="primary"
                size="small"
                @click="handleMarkRead(detailNotification)"
              >
                标记已读
              </n-button>
              <n-tag v-else type="success" size="small" :bordered="false">已读</n-tag>
            </div>
          </div>

          <!-- 回复区域 -->
          <div class="reply-section">
            <div class="reply-label">回复</div>
            <n-input
              v-model:value="replyContent"
              type="textarea"
              placeholder="输入回复内容..."
              :rows="3"
            />
            <n-button
              type="primary"
              size="small"
              :disabled="!replyContent.trim()"
              :loading="replying"
              @click="handleReply"
              style="margin-top: 8px; float: right;"
            >
              发送回复
            </n-button>
          </div>
        </div>

        <template #footer>
          <n-space>
            <n-button @click="handleMarkAllRead" :disabled="notificationCount === 0" size="small">全部已读</n-button>
            <n-button @click="router.push('/notification')" size="small" quaternary>查看全部通知</n-button>
          </n-space>
        </template>
      </n-drawer-content>
    </n-drawer>

    <!-- 浮动AI助手 -->
    <FloatingAiAssistant />
  </n-layout>
</template>

<script setup>
import { h, ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { NIcon, useMessage } from 'naive-ui'
import {
  BookOutline,
  HomeOutline,
  StatsChartOutline,
  FolderOutline,
  SwapHorizontalOutline,
  CalendarOutline,
  PeopleOutline,
  SettingsOutline,
  NotificationsOutline,
  LogOutOutline,
  PersonOutline
} from '@vicons/ionicons5'
import { useUserStore } from '@/stores/user'
import { getMyNotifications, markAllAsRead, markAsRead, replyNotification } from '@/api/notification'
import FloatingAiAssistant from '@/components/FloatingAiAssistant.vue'

const router = useRouter()
const currentRoute = useRoute()
const userStore = useUserStore()
const message = useMessage()
const collapsed = ref(false)
const notificationCount = ref(0)
const showNotificationDrawer = ref(false)
const notifications = ref([])
const detailNotification = ref(null)
const replyContent = ref('')
const replying = ref(false)
let notificationWs = null

function getNotificationType(type) {
  const map = { 1: 'warning', 2: 'info', 3: 'error', 4: 'success' }
  return map[type] || 'default'
}

function getNotificationLabel(type) {
  const map = { 1: '系统', 2: '借阅', 3: '逾期', 4: '预约' }
  return map[type] || '通知'
}

async function loadNotifications() {
  try {
    const res = await getMyNotifications()
    if (res.code === 200) {
      notifications.value = res.data
      notificationCount.value = res.data.filter(n => n.isRead === 0).length
    }
  } catch (e) {
    // ignore
  }
}

function openNotificationDrawer() {
  showNotificationDrawer.value = true
  detailNotification.value = null
  loadNotifications()
}

function viewDetail(item) {
  detailNotification.value = item
  replyContent.value = ''
}

async function handleMarkRead(item) {
  try {
    await markAsRead(item.id)
    item.isRead = 1
    notificationCount.value = Math.max(0, notificationCount.value - 1)
    message.success('已标记为已读')
  } catch (e) {
    message.error('操作失败')
  }
}

async function handleMarkAllRead() {
  try {
    await markAllAsRead()
    notifications.value.forEach(n => n.isRead = 1)
    notificationCount.value = 0
    message.success('全部已读')
  } catch (e) {
    message.error('操作失败')
  }
}

async function handleReply() {
  if (!replyContent.value.trim()) return
  replying.value = true
  try {
    const res = await replyNotification({
      title: `回复: ${detailNotification.value.title}`,
      content: replyContent.value.trim()
    })
    if (res.code === 200) {
      message.success('回复已发送给管理员')
      replyContent.value = ''
    }
  } catch (e) {
    message.error('回复发送失败')
  } finally {
    replying.value = false
  }
}

function connectNotificationWs() {
  const token = localStorage.getItem('token')
  if (!token) return

  const wsUrl = `ws://${window.location.host}/api/ws/notification?token=${token}`
  notificationWs = new WebSocket(wsUrl)

  notificationWs.onmessage = (event) => {
    const data = JSON.parse(event.data)
    if (data.type === 'notification') {
      notifications.value.unshift(data.data)
      notificationCount.value++
    }
  }

  notificationWs.onclose = () => {
    setTimeout(connectNotificationWs, 5000)
  }
}

const activeMenu = computed(() => currentRoute.path)

const menuOptions = computed(() => [
  {
    label: '仪表盘',
    key: '/dashboard',
    icon: () => h(NIcon, null, { default: () => h(StatsChartOutline) })
  },
  {
    label: '图书管理',
    key: '/book',
    icon: () => h(NIcon, null, { default: () => h(BookOutline) }),
    show: userStore.hasPermission('book:view')
  },
  {
    label: '分类管理',
    key: '/category',
    icon: () => h(NIcon, null, { default: () => h(FolderOutline) }),
    show: userStore.hasPermission('category:view')
  },
  {
    label: '借阅管理',
    key: '/borrow',
    icon: () => h(NIcon, null, { default: () => h(SwapHorizontalOutline) }),
    show: userStore.hasPermission('borrow:view')
  },
  {
    label: '预约管理',
    key: '/reservation',
    icon: () => h(NIcon, null, { default: () => h(CalendarOutline) }),
    show: userStore.hasPermission('reservation:view')
  },
  {
    label: '通知管理',
    key: '/notification',
    icon: () => h(NIcon, null, { default: () => h(NotificationsOutline) }),
    show: userStore.hasPermission('notification:view')
  },
  {
    label: '用户管理',
    key: '/user',
    icon: () => h(NIcon, null, { default: () => h(PeopleOutline) }),
    show: userStore.hasPermission('user:view')
  },
  {
    label: 'AI配置',
    key: '/ai-config',
    icon: () => h(NIcon, null, { default: () => h(SettingsOutline) }),
    show: userStore.hasPermission('ai:config')
  }
].filter(item => item.show !== false))

const userMenuOptions = [
  {
    label: '个人信息',
    key: 'profile',
    icon: () => h(NIcon, null, { default: () => h(PersonOutline) })
  },
  {
    type: 'divider',
    key: 'd1'
  },
  {
    label: '退出登录',
    key: 'logout',
    icon: () => h(NIcon, null, { default: () => h(LogOutOutline) })
  }
]

function handleMenuClick(key) {
  router.push(key)
}

async function handleUserMenu(key) {
  if (key === 'profile') {
    router.push('/profile')
  } else if (key === 'logout') {
    await userStore.logout()
    router.push('/login')
  }
}

onMounted(async () => {
  if (userStore.token && !userStore.userInfo) {
    await userStore.fetchUserInfo()
  }
  loadNotifications()
  connectNotificationWs()
})

onUnmounted(() => {
  if (notificationWs) {
    notificationWs.close()
  }
})
</script>

<style scoped>
.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);

  &.collapsed {
    .logo-text {
      display: none;
    }
  }

  .logo-text {
    font-size: 18px;
    font-weight: 700;
    color: #fff;
    white-space: nowrap;
  }
}

/* Notification List */
.notification-list {
  padding: 4px 0;
}

.notification-item {
  display: flex;
  gap: 10px;
  padding: 14px 16px;
  cursor: pointer;
  transition: background 0.15s;
  border-bottom: 1px solid #f1f5f9;
  position: relative;
}

.notification-item:hover {
  background: #f8fafc;
}

.notification-item.unread {
  background: #f0f5ff;
}

.notification-item.unread:hover {
  background: #e8f0fe;
}

.notification-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #3b82f6;
  flex-shrink: 0;
  margin-top: 6px;
}

.notification-body {
  flex: 1;
  min-width: 0;
}

.notification-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.notification-title {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-preview {
  font-size: 13px;
  color: #64748b;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notification-time {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 4px;
}

/* Notification Detail */
.notification-detail {
  padding: 0 4px;
}

.detail-back {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #6366f1;
  cursor: pointer;
  padding: 8px 0;
  margin-bottom: 8px;
}

.detail-back:hover {
  color: #4f46e5;
}

.detail-card {
  background: #f8fafc;
  border-radius: 10px;
  padding: 16px;
  border: 1px solid #e2e8f0;
}

.detail-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.detail-time {
  font-size: 12px;
  color: #94a3b8;
}

.detail-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 10px;
}

.detail-content {
  font-size: 14px;
  color: #475569;
  line-height: 1.7;
  white-space: pre-wrap;
}

.detail-actions {
  margin-top: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* Reply */
.reply-section {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #e2e8f0;
}

.reply-label {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 8px;
}
</style>
