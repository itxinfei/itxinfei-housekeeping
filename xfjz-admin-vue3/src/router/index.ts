import {
  useRoute,
  createRouter,
  createWebHashHistory,
  RouteRecordRaw
} from 'vue-router'
// 去重
import uniq from 'lodash/uniq'

// 自动导入modules文件夹下所有ts文件
const modules = import.meta.glob('./modules/**/*.ts', { eager: true })
// 路由暂存
const routeModuleList: Array<RouteRecordRaw> = []

Object.keys(modules).forEach((key) => {
  const mod = modules[key].default || {}
  const modList = Array.isArray(mod) ? [...mod] : [mod]
  routeModuleList.push(...modList)
})

// 关于单层路由，meta 中设置 { single: true } 即可为单层路由，{ hidden: true } 即可在侧边栏隐藏该路由

// 存放动态路由
export const asyncRouterList: Array<RouteRecordRaw> = [...routeModuleList]

// 存放固定的路由
const defaultRouterList: Array<RouteRecordRaw> = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/pages/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    redirect: '/dashboard/base'
  },
  {
    path: '/404',
    name: 'pageNotFound',
    component: () => import('@/pages/default/404.vue'),
    meta: { title: '页面不存在', hidden: true }
  },
  {
    path: '/forbidden',
    name: 'forbidden',
    component: () => import('@/pages/default/forbidden.vue'),
    meta: { title: '无权限', hidden: true }
  },
  {
    path: '/500',
    name: 'serviceError',
    component: () => import('@/pages/default/serviceError.vue'),
    meta: { title: '服务器出错', hidden: true }
  },
  {
    path: '/network-anomaly',
    name: 'networkAnomaly',
    component: () => import('@/pages/default/netWorkAnomaly.vue'),
    meta: { title: '网络崩溃', hidden: true }
  },
  {
    path: '/network-disconnect',
    name: 'networkDisconnect',
    component: () => import('@/pages/default/netWorkDisconnection.vue'),
    meta: { title: '网络开小差', hidden: true }
  },
  {
    path: '/:pathMatch(.*)*',
    name: '404Page',
    redirect: '/404'
  }
]
// 所有路由合并
export const allRoutes = [...defaultRouterList, ...asyncRouterList]

// 过滤一个铺平的路由数组
export const getRoutesExpanded = () => {
  const expandedRoutes = []

  allRoutes.forEach((item) => {
    if (item.meta && item.meta.expanded) {
      expandedRoutes.push(item.path)
    }
    if (item.children && item.children.length > 0) {
      item.children
        .filter((child) => child.meta && child.meta.expanded)
        .forEach((child: RouteRecordRaw) => {
          expandedRoutes.push(item.path)
          expandedRoutes.push(`${item.path}/${child.path}`)
        })
    }
  })
  return uniq(expandedRoutes)
}

export const getActive = (maxLevel = 3): string => {
  const route = useRoute()
  if (!route.path) {
    return ''
  }
  return route.path
    .split('/')
    .filter((_item: string, index: number) => index <= maxLevel && index > 0)
    .map((item: string) => `/${item}`)
    .join('')
}

const router = createRouter({
  history: createWebHashHistory(),
  routes: allRoutes,
  scrollBehavior() {
    return {
      el: '#app',
      top: 0,
      behavior: 'smooth'
    }
  }
})

export default router
