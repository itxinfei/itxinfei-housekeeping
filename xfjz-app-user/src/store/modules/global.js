// 全局模块：跨页面共享的轻量状态
export default {
  state: {
    footStatus: 0 // 底部导航激活项
  },
  mutations: {
    setFootStatus(state, status) {
      state.footStatus = status
    }
  },
  actions: {},
  getters: {}
}
