import request from "../utils/request";

// 获取统计看板数据
export const getStatisticsOverview = () => {
  return request.get("/api/stats/overview");
};
