<template>
  <nav class="navigation" aria-label="工作区导航">
    <p class="navigation-heading md-label-medium">工作区</p>

    <!-- 任务管理 -->
    <RouterLink
      to="/tasks"
      class="navigation-item"
      exact-active-class="selected"
    >
      <svg
        class="navigation-icon"
        viewBox="0 0 24 24"
        fill="currentColor"
        aria-hidden="true"
      >
        <path d="M9 16.17 4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41L9 16.17Z" />
      </svg>

      <span>我的任务</span>
    </RouterLink>

    <!-- 统计看板 -->
    <RouterLink
      to="/dashboard"
      class="navigation-item"
      exact-active-class="selected"
    >
      <svg
        class="navigation-icon"
        viewBox="0 0 24 24"
        fill="currentColor"
        aria-hidden="true"
      >
        <path
          d="M3 3h8v10H3V3Zm10 0h8v6h-8V3ZM3 15h8v6H3v-6Zm10-4h8v10h-8V11Z"
        />
      </svg>

      <span>统计看板</span>
    </RouterLink>
  </nav>
</template>

<style scoped>
.navigation {
  display: flex;
  flex-direction: column;
  gap: var(--app-spacing-1);

  width: 100%;
}

/* 导航标题 */
.navigation-heading {
  margin: 0;

  padding: 12px 16px;

  color: var(--md-sys-color-on-surface-variant);
}

/* 导航项 */
.navigation-item {
  position: relative;

  display: flex;
  align-items: center;
  gap: var(--app-spacing-3);

  min-height: 56px;
  padding: 0 16px;

  border-radius: var(--md-sys-shape-corner-full);

  color: var(--md-sys-color-on-surface-variant);

  font-size: var(--md-sys-typescale-label-large-size);
  font-weight: var(--md-sys-typescale-label-large-weight);
  line-height: var(--md-sys-typescale-label-large-line-height);

  text-decoration: none;

  isolation: isolate;
}

/* State Layer */
.navigation-item::before {
  position: absolute;

  z-index: -1;
  inset: 0;

  border-radius: inherit;

  background: currentColor;
  opacity: 0;

  content: "";

  transition: opacity var(--app-motion-duration-short)
    var(--app-motion-easing-standard);
}

.navigation-item:hover::before {
  opacity: var(--md-sys-state-hover-opacity);
}

.navigation-item:focus-visible::before {
  opacity: var(--md-sys-state-focus-opacity);
}

.navigation-item:active::before {
  opacity: var(--md-sys-state-pressed-opacity);
}

/* 选中状态 */
.navigation-item.selected {
  background: var(--md-sys-color-secondary-container);
  color: var(--md-sys-color-on-secondary-container);
}

/* 导航图标 */
.navigation-icon {
  width: 24px;
  height: 24px;

  flex-shrink: 0;
}

@media (max-width: 720px) {
  .navigation {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: var(--app-spacing-2);
  }

  .navigation-heading {
    grid-column: 1 / -1;
  }

  .navigation-item {
    justify-content: center;
    padding: 0 12px;
  }
}
</style>
