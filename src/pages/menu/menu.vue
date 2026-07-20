<template>
  <view class="page">
    <!-- 顶部 -->
    <view class="header">
      <view class="brand">
        <text class="logo">ORDER</text>
        <view class="brand-text">
          <text class="brand-title">美味点餐</text>
          <text class="brand-sub">扫码点餐·方便快捷</text>
        </view>
      </view>
      <view class="table-tag" :class="{ warn: !tableStore.ready }">
        <text v-if="tableStore.ready">{{ tableStore.tableId }}号桌</text>
        <text v-else>未识别桌号</text>
      </view>
    </view>

    <!-- 主体 -->
    <view class="body">
      <!-- 左侧分类 -->
      <scroll-view class="cat-nav" scroll-y>
        <view
          v-for="(cat, i) in menu"
          :key="cat.categoryId"
          class="cat-item"
          :class="{ active: activeIdx === i }"
          @tap="onCategoryClick(i)"
        >
          <text class="cat-name">{{ cat.categoryName }}</text>
        </view>
      </scroll-view>

      <!-- 右侧菜品 -->
      <scroll-view
        class="dish-list"
        scroll-y
        :scroll-into-view="scrollToId"
        @scroll="onScroll"
      >
        <view v-if="loading" class="loading-wrap">
          <text class="loading-text">加载菜单中…</text>
        </view>
        <view v-else-if="errored" class="error-wrap">
          <text class="error-text">菜单加载失败</text>
          <view class="retry-btn" @tap="retry"><text class="retry-txt">重新加载</text></view>
        </view>
        <view v-else-if="menu.length === 0" class="empty-wrap">
          <text class="empty-text">暂无菜品</text>
        </view>
        <view v-else>
          <view
            v-for="(cat, i) in menu"
            :key="'s'+cat.categoryId"
            :id="'cat-'+i"
            class="section"
          >
            <view class="section-title">
              <view class="dot"></view>
              <text>{{ cat.categoryName }}</text>
            </view>
            <view v-if="cat.dishes && cat.dishes.length">
              <DishCard
                v-for="dish in cat.dishes"
                :key="dish.id"
                :dish="dish"
                @add="flyToCart"
              />
            </view>
            <text v-else class="empty-cat">该分类暂无菜品</text>
          </view>
          <view class="list-end">
            <text>— 已经到底啦 —</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 底部购物车栏 -->
    <CartBar @checkout="goCheckout" @open-cart="showCart = true" />

    <!-- 购物车弹层 -->
    <CartPopup
      :show="showCart"
      @update:show="(v) => showCart = v"
      @checkout="goCheckout"
      @add="(id) => cart.increase(id)"
      @minus="(id) => cart.decrease(id)"
    />
  </view>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getMenu } from '../../api/menu'
import { useTableStore } from '../../store/table'
import { useCartStore } from '../../store/cart'
import DishCard from '../../components/DishCard.vue'
import CartBar from '../../components/CartBar.vue'
import CartPopup from '../../components/CartPopup.vue'

const tableStore = useTableStore()
const cart = useCartStore()

const loading = ref(true)
const errored = ref(false)
const menu = ref([])
const activeIdx = ref(0)
const showCart = ref(false)
const scrollToId = ref('')

let lastToast = 0

async function loadMenu() {
  loading.value = true
  errored.value = false
  try {
    const data = await getMenu()
    menu.value = Array.isArray(data) ? data : []
  } catch (e) {
    errored.value = true
  } finally {
    loading.value = false
  }
}

function onCategoryClick(i) {
  activeIdx.value = i
  scrollToId.value = 'cat-' + i
  nextTick(() => { scrollToId.value = '' })
}

function onScroll(e) {
  const top = e.detail.scrollTop
  for (let i = 0; i < menu.value.length; i++) {
    // 用简易算法:每个分类平均高度≈dish数*100+60,推算当前位置所属分类
    let acc = 0
    for (let j = 0; j < menu.value.length; j++) {
      const dishCount = (menu.value[j].dishes || []).length
      const h = dishCount * 100 + 60
      if (top < acc + h - 30) {
        if (activeIdx.value !== j) activeIdx.value = j
        return
      }
      acc += h
    }
  }
}

function flyToCart() {
  const now = Date.now()
  if (now - lastToast < 800) return
  lastToast = now
  uni.showToast({ title: '已加入购物车', icon: 'success', duration: 800 })
}

function goCheckout() {
  if (!tableStore.ensureTable()) return
  if (cart.isEmpty) {
    uni.showToast({ title: '请先选择菜品', icon: 'none' })
    return
  }
  uni.navigateTo({ url: '/pages/submit/submit' })
}

function retry() { loadMenu() }
onMounted(loadMenu)
</script>

<style scoped>
.page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f6f7f9;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px;
  background: #ff5b2e;
}
.brand { display: flex; align-items: center; gap: 10px; }
.logo { font-size: 18px; font-weight: 700; color: #fff; }
.brand-title { font-size: 18px; font-weight: 700; color: #fff; display: block; }
.brand-sub { font-size: 11px; color: rgba(255,255,255,0.85); display: block; margin-top: 2px; }
.table-tag {
  background: rgba(255,255,255,0.22);
  border-radius: 16px;
  padding: 6px 12px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}
.table-tag.warn { background: rgba(0,0,0,0.25); }

.body { flex: 1; display: flex; min-height: 0; }
.cat-nav {
  flex: 0 0 84px;
  background: #efefef;
  height: auto;
}
.cat-item { padding: 14px 10px; text-align: center; }
.cat-item.active { background: #fff; }
.cat-item.active .cat-name { color: #ff5b2e; font-weight: 700; }
.cat-name { font-size: 13px; color: #595959; }

.dish-list {
  flex: 1;
  background: #f6f7f9;
  padding: 10px;
  height: auto;
}
.section { margin-bottom: 8px; }
.section-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 600;
  padding: 8px 4px;
}
.dot {
  width: 4px; height: 14px;
  border-radius: 2px;
  background: #ff5b2e;
}
.empty-cat {
  text-align: center;
  color: #8c8c8c;
  font-size: 12px;
  padding: 20px 0;
  display: block;
}
.list-end {
  text-align: center;
  color: #8c8c8c;
  font-size: 12px;
  padding: 16px 0 8px;
}
.loading-wrap, .error-wrap, .empty-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 0;
}
.loading-text, .error-text, .empty-text { font-size: 14px; color: #8c8c8c; margin-bottom: 12px; }
.retry-btn {
  padding: 8px 20px;
  background: #ff5b2e;
  border-radius: 16px;
}
.retry-txt { font-size: 13px; color: #fff; }
</style>
