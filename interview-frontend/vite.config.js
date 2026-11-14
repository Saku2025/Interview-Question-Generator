import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    // Forward API calls to the Spring Boot backend.
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        // The backend only allows CORS from ports 5173 and 3000. Proxied calls are
        // same-origin for the browser, so drop the Origin header to keep the backend
        // from rejecting them when Vite runs on another port (e.g. 5174).
        configure: (proxy) => {
          proxy.on('proxyReq', (proxyReq) => proxyReq.removeHeader('origin'))
        },
      },
    },
  },
})
