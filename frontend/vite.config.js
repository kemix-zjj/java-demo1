import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Vite 配置。
// 数据流中的位置：浏览器请求 /api/users 时，Vite 开发服务器把请求代理到 8080 端口，
// 浏览器眼里只有 5173 一个源，所以开发阶段不会触发跨域。
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true // 转发时把 HTTP 的`Host`(localhost:5173) 头改成`localhost:8080`
        // 后端接口本身就带 /api 前缀，所以这里不做 rewrite
      }
    }
  }
})
