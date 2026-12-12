// 用户模块（C 端）：登录态与基础信息
export default {
  namespaced: true,
  state() {
    return {
      token: '',
      userInfo: {}
    }
  },
  mutations: {
    setToken(state, token) {
      state.token = token
    },
    setUserInfo(state, info) {
      state.userInfo = info || {}
    },
    clear(state) {
      state.token = ''
      state.userInfo = {}
    }
  },
  actions: {},
  getters: {
    isLogin: (state) => Boolean(state.token)
  }
}
