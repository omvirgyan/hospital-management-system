import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: Number(process.env.VITE_DEV_PORT || 5173),
    proxy: {
      '/api': process.env.VITE_API_PROXY_TARGET || 'http://localhost:8080',
      '/v3/api-docs': process.env.VITE_API_PROXY_TARGET || 'http://localhost:8080',
      '/swagger-ui': process.env.VITE_API_PROXY_TARGET || 'http://localhost:8080',
    },
  },
});
