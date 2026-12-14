<template>
  <div class="workspace-layout">
    <!-- 公共侧边栏 -->
    <aside class="workspace-sidebar">
      <WorkspaceNavigation />

      <!-- 页面专属侧边栏内容 -->
      <div
        v-show="route.meta.hasSidebarContent"
        id="workspace-sidebar-extra"
      ></div>

      <UserMenu />
    </aside>

    <!-- 子路由内容 -->
    <main ref="mainContent" class="workspace-main">
      <RouterView />
    </main>
  </div>
</template>

<script setup>
import { ref, watch } from "vue";
import { useRoute } from "vue-router";

import WorkspaceNavigation from "../components/layout/WorkspaceNavigation.vue";
import UserMenu from "../components/layout/UserMenu.vue";

const route = useRoute();

const mainContent = ref(null);

// 页面切换后恢复滚动位置
watch(
  () => route.path,
  () => {
    if (mainContent.value) {
      mainContent.value.scrollTop = 0;
    }

    window.scrollTo(0, 0);
  },
  {
    flush: "post",
  },
);
</script>

<style scoped>
/* 工作区整体布局 */
.workspace-layout {
  display: flex;

  height: 100vh;
  height: 100dvh;

  overflow: hidden;

  background: var(--md-sys-color-surface);
  color: var(--md-sys-color-on-surface);
}

/* 公共侧边栏 */
.workspace-sidebar {
  display: flex;
  flex-direction: column;
  gap: var(--app-spacing-4);

  width: var(--app-layout-sidebar-width);
  height: 100%;

  flex-shrink: 0;

  padding: 16px 14px;

  background: var(--md-sys-color-surface-container-low);

  border-right: 1px solid var(--md-sys-color-outline-variant);

  overflow-y: auto;
  overscroll-behavior: contain;

  scrollbar-width: thin;
  scrollbar-color: var(--md-sys-color-outline-variant) transparent;
}

/* 避免侧边栏内容在高度不足时被压缩 */
.workspace-sidebar > * {
  flex-shrink: 0;
}

/* 页面专属导航区域 */
#workspace-sidebar-extra {
  width: 100%;
}

/* 主要内容区域 */
.workspace-main {
  flex: 1;

  min-width: 0;
  min-height: 0;

  overflow-y: auto;
  overscroll-behavior: contain;

  scrollbar-width: thin;
  scrollbar-color: var(--md-sys-color-outline-variant) transparent;
}

/* 紧凑宽度布局 */
@media (max-width: 720px) {
  .workspace-layout {
    flex-direction: column;

    height: auto;
    min-height: 100vh;
    min-height: 100dvh;

    overflow: visible;
  }

  .workspace-sidebar {
    width: 100%;
    height: auto;

    padding: var(--app-spacing-4);

    border-right: none;

    border-bottom: 1px solid var(--md-sys-color-outline-variant);

    overflow: visible;
  }

  .workspace-main {
    overflow: visible;
  }
}
</style>
