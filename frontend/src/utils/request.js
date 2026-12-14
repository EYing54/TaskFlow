import axios from "axios";

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/backend",

  timeout: 5000,

  withCredentials: true,

  headers: {
    "X-TaskFlow-Request": "1",
  },
});

export default request;
