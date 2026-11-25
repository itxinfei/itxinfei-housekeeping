export default {
  isRequestProxy: true,
  development: {
    // 本地联调：留空走 Vite 代理（/api 由 vite.config.ts rewrite 去掉后转发到本机网关 11500），
    // 避免浏览器直连时带 /api 前缀导致网关路由 404
    host: '',
    // 开发环境 cdn 路径
    cdn: ''
  },
  test: {
    // 测试环境接口地址
    host: '',
    // 测试环境 cdn 路径
    cdn: ''
  },
  release: {
    // 正式环境接口地址
    host: 'http://192.168.101.1:11500',
    // 正式环境 cdn 路径
    cdn: ''
  }
}
