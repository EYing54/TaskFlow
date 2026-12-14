import vue from "@vitejs/plugin-vue";
import { defineConfig, loadEnv } from "vite";

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), "");

  return {
    plugins: [vue()],

    server: {
      port: 5173,

      strictPort: true,

      proxy: {
        "/backend": {
          target: env.BACKEND_PROXY_TARGET || "http://localhost:8080",

          changeOrigin: true,

          rewrite: (path) => path.replace(/^\/backend(?=\/|$)/, ""),
        },
      },
    },
  };
});
