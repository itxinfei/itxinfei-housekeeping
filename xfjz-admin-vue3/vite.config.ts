import { ConfigEnv, UserConfig, loadEnv } from 'vite'
import { fileURLToPath, URL } from 'node:url'
import { viteMockServe } from 'vite-plugin-mock'
import createVuePlugin from '@vitejs/plugin-vue'
import vueJsx from '@vitejs/plugin-vue-jsx'
import svgLoader from 'vite-svg-loader'

// vite 8 以 ESM 加载配置，vite 2 时代的 __dirname 失效，改用 fileURLToPath
const CWD = fileURLToPath(new URL('.', import.meta.url))

// https://vitejs.dev/config/
export default ({ mode }: ConfigEnv): UserConfig => {
  const { VITE_BASE_URL } = loadEnv(mode, CWD)
  return {
    base: VITE_BASE_URL,
    define: {},
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url))
      }
    },

    css: {
      preprocessorOptions: {
        less: {
          modifyVars: {
            hack: `true; @import (reference) "${fileURLToPath(new URL('./src/style/variables.less', import.meta.url))}";`
          },
          math: 'strict',
          javascriptEnabled: true
        }
      }
    },

    plugins: [
      createVuePlugin(),
      vueJsx(),
      viteMockServe({
        mockPath: 'mock',
        // 仅 mock 模式启用假数据；dev:pro/development 走真实后端
        localEnabled: mode === 'mock',
        prodEnabled: mode === 'mock',
        supportTs: true,
        logger: true,
        injectCode: `
          import { setupProdMockServer } from '../mockProdServer';
          setupProdMockServer();
        `
      }),
      svgLoader()
    ],

    server: {
      port: 3000,
      host: '0.0.0.0',
      open: false,
      hmr: true,
      proxy: {
        '/api': {
          target: 'http://localhost:11500',
          changeOrigin: true,
          rewrite: (path) => path.replace(/^\/api/, '')
        }
      }
    }
  }
}
