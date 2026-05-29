<template>
  <div class="shell">
    <aside class="shell__sidebar">
      <div class="shell__brand">
        <div class="shell__brand-mark">OZ</div>
        <div>
          <div class="shell__brand-title">Ozon AI Workbench</div>
          <div class="shell__brand-subtitle">商品图文生产平台</div>
        </div>
      </div>

      <div class="shell__nav-group">
        <div class="shell__nav-group-title">运营工作</div>
        <RouterLink class="shell__nav-item" :class="{ 'is-active': activeMenu === 'products' }" to="/workbench/products">
          <span class="shell__nav-item-text">商品工作台</span>
        </RouterLink>
      </div>

      <div class="shell__nav-group">
        <div class="shell__nav-group-title">后台管理</div>
        <RouterLink class="shell__nav-item" :class="{ 'is-active': activeMenu === 'admin-config' }" to="/admin/config">
          <span class="shell__nav-item-text">配置中心</span>
        </RouterLink>
      </div>
    </aside>

    <div class="shell__content">
      <header class="shell__header">
        <div>
          <div class="shell__header-title">{{ currentTitle }}</div>
          <div class="shell__header-subtitle">{{ currentSubtitle }}</div>
        </div>
      </header>

      <main class="shell__main">
        <RouterView />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { RouterLink, RouterView, useRoute } from "vue-router";

const route = useRoute();

const activeMenu = computed(() => {
  if (route.path.startsWith("/admin/config")) {
    return "admin-config";
  }
  return "products";
});

const currentTitle = computed(() => {
  if (typeof route.meta.title === "string" && route.meta.title) {
    return route.meta.title;
  }
  return "Ozon AI Workbench";
});

const currentSubtitle = computed(() => {
  if (typeof route.meta.subtitle === "string" && route.meta.subtitle) {
    return route.meta.subtitle;
  }
  return "围绕商品事实、AI 生成和图片图位的统一工作区";
});
</script>
