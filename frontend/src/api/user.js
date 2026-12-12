import request from "../utils/request";

// 用户注册
export const userRegister = (username, password, nickname) => {
  return request.post("/register", {
    username,
    password,
    nickname,
  });
};

// 用户登录
export const userLogin = (username, password) => {
  return request.post("/login", {
    username,
    password,
  });
};

// 获取当前用户
export const getCurrentUser = () => {
  return request.get("/auth/me");
};

// 退出登录
export const userLogout = () => {
  return request.post("/logout");
};
