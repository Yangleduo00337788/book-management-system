<template>
  <div class="page-container">
    <n-grid :cols="4" :x-gap="16" :y-gap="16">
      <n-grid-item>
        <div class="stat-card">
          <div class="stat-value" style="color: #2080f0">{{ data.totalBooks || 0 }}</div>
          <div class="stat-label">图书总数</div>
        </div>
      </n-grid-item>
      <n-grid-item>
        <div class="stat-card">
          <div class="stat-value" style="color: #18a058">{{ data.totalUsers || 0 }}</div>
          <div class="stat-label">用户总数</div>
        </div>
      </n-grid-item>
      <n-grid-item>
        <div class="stat-card">
          <div class="stat-value" style="color: #f0a020">{{ data.borrowingCount || 0 }}</div>
          <div class="stat-label">借阅中</div>
        </div>
      </n-grid-item>
      <n-grid-item>
        <div class="stat-card">
          <div class="stat-value" style="color: #d03050">{{ data.overdueCount || 0 }}</div>
          <div class="stat-label">已逾期</div>
        </div>
      </n-grid-item>
    </n-grid>

    <n-grid :cols="2" :x-gap="16" style="margin-top: 16px">
      <n-grid-item>
        <n-card title="借阅趋势" :bordered="false">
          <v-chart :option="borrowChartOption" style="height: 300px" autoresize />
        </n-card>
      </n-grid-item>
      <n-grid-item>
        <n-card title="分类统计" :bordered="false">
          <v-chart :option="categoryChartOption" style="height: 300px" autoresize />
        </n-card>
      </n-grid-item>
    </n-grid>

    <n-grid :cols="2" :x-gap="16" style="margin-top: 16px">
      <n-grid-item>
        <n-card title="热门图书" :bordered="false">
          <n-data-table
            :columns="hotBookColumns"
            :data="data.hotBooks || []"
            :pagination="false"
            size="small"
          />
        </n-card>
      </n-grid-item>
      <n-grid-item>
        <n-card title="活跃用户" :bordered="false">
          <n-data-table
            :columns="activeUserColumns"
            :data="data.activeUsers || []"
            :pagination="false"
            size="small"
          />
        </n-card>
      </n-grid-item>
    </n-grid>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent, TitleComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { getDashboard } from '@/api/ai'

use([CanvasRenderer, LineChart, PieChart, GridComponent, TooltipComponent, LegendComponent, TitleComponent])

const data = ref({})

const borrowChartOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: {
    type: 'category',
    data: (data.value.monthlyBorrows || []).map(item => item.month)
  },
  yAxis: { type: 'value' },
  series: [{
    data: (data.value.monthlyBorrows || []).map(item => item.count),
    type: 'line',
    smooth: true,
    areaStyle: { opacity: 0.3 },
    itemStyle: { color: '#2080f0' }
  }]
}))

const categoryChartOption = computed(() => ({
  tooltip: { trigger: 'item' },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    data: (data.value.categoryStats || []).map(item => ({
      name: item.categoryName,
      value: item.count
    })),
    emphasis: {
      itemStyle: {
        shadowBlur: 10,
        shadowOffsetX: 0,
        shadowColor: 'rgba(0, 0, 0, 0.5)'
      }
    }
  }]
}))

const hotBookColumns = [
  { title: '书名', key: 'title', ellipsis: { tooltip: true } },
  { title: '作者', key: 'author', ellipsis: { tooltip: true } },
  { title: '借阅次数', key: 'borrowedCount', width: 100, sorter: (a, b) => a.borrowedCount - b.borrowedCount },
  { title: '评分', key: 'rating', width: 80 }
]

const activeUserColumns = [
  { title: '用户名', key: 'username' },
  { title: '姓名', key: 'realName' },
  { title: '借阅次数', key: 'borrowCount', sorter: (a, b) => a.borrowCount - b.borrowCount }
]

onMounted(async () => {
  try {
    const res = await getDashboard()
    if (res.code === 200) {
      data.value = res.data
    }
  } catch (e) {
    console.error('获取仪表盘数据失败', e)
  }
})
</script>
