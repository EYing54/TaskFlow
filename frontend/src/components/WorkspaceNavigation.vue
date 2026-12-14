<template>
  <div class="workspace-navigation">
    <div class="brand">TaskFlow</div>

    <nav class="navigation" aria-label="工作区导航">
      <p class="navigation-heading">工作区</p>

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
  </div>
</template>

<style scoped>
.workspace-navigation {
  width: 100%;
}

.brand {
  padding: 8px 16px 28px;
  color: var(--md-sys-color-on-surface);
  font-size: var(--md-sys-typescale-title-large-size);
  font-weight: 500;
}

.navigation {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.navigation-heading {
  margin: 0;
  padding: 12px 16px;
  color: var(--md-sys-color-on-surface-variant);
  font-size: var(--md-sys-typescale-label-medium-size);
  font-weight: 500;
}

.navigation-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 56px;
  padding: 0 16px;
  border-radius: var(--md-sys-shape-corner-full);
  color: var(--md-sys-color-on-surface-variant);
  font-size: var(--md-sys-typescale-label-large-size);
  font-weight: 500;
  text-decoration: none;
  isolation: isolate;
}

.navigation-item::before {
  position: absolute;
  z-index: -1;
  inset: 0;
  border-radius: inherit;
  background: currentColor;
  opacity: 0;
  content: "";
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

.navigation-item.selected {
  background: var(--md-sys-color-secondary-container);
  color: var(--md-sys-color-on-secondary-container);
}

.navigation-icon {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
}

@media (max-width: 720px) {
  .brand {
    padding-bottom: 12px;
  }

  .navigation {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 8px;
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
