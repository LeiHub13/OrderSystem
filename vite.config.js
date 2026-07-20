import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 收银端 PC —— Vite 配置
// 后端地址: http://localhost:8080
// 通过 dev 代理把 /api 与 /ws 转发到后端,前端用相对路径即可,避免跨域
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5175,
    // 本地后端固定 8080
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      // WebSocket 代理: 前端连 ws://localhost:5175/ws/orders → 转发到后端
      '/ws': {
        target: 'ws://localhost:8080',
        ws: true,
        changeOrigin: true
      }
    }
  }
})
