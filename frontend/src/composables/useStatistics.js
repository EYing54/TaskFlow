import { ref, onMounted, onBeforeUnmount } from "vue";

import { getStatisticsOverview } from "../api/statistics";

export function useStatistics() {
  // 统计数据状态
  const overview = ref(null);
  const loading = ref(true);
  const errorMessage = ref("");

  // 请求控制
  let disposed = false;
  let requestVersion = 0;

  // 加载统计数据
  const loadStatistics = async () => {
    if (disposed) {
      return;
    }

    const version = ++requestVersion;

    loading.value = true;
    errorMessage.value = "";

    try {
      const response = await getStatisticsOverview();

      // 忽略已经失效的请求
      if (disposed || version !== requestVersion) {
        return;
      }

      overview.value = response.data;
    } catch (error) {
      if (disposed || version !== requestVersion) {
        return;
      }

      overview.value = null;

      errorMessage.value =
        error.response?.data?.message || "无法获取统计数据，请稍后重试";
    } finally {
      if (!disposed && version === requestVersion) {
        loading.value = false;
      }
    }
  };

  // 页面挂载后加载统计数据
  onMounted(loadStatistics);

  // 页面卸载时使请求失效
  onBeforeUnmount(() => {
    disposed = true;
    requestVersion++;
  });

  return {
    overview,
    loading,
    errorMessage,
    loadStatistics,
  };
}
