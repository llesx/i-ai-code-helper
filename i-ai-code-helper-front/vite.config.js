import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    host: '0.0.0.0',    // ← 新增：监听所有网络接口
    port: 5173,
    proxy: {
      '/api/aicode': {
        target: 'http://localhost:9301',
        changeOrigin: true
      }
    }
  }
})
