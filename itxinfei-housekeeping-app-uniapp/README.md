# 心飞家政 itxinfei-housekeeping · 用户端（uni-app）

家政服务 · 上门维修 O2O 的用户端工程，用户在这里选服务、填地址、下单、支付、评价，也能注册成服务人员接单。

## 技术栈

- uni-app（`vueVersion: 3`）+ Vue 3 + Vite
- uni-ui 组件库（`uni_modules/uni-ui`）
- 高德地图定位与地图选点
- 目标端：H5、微信小程序、App

## 目录结构

```
├── pages/            页面：登录、首页、城市选择、服务技能、服务范围、下单、订单详情、评价、历史、我的等
├── components/       业务组件
├── api/              接口封装
├── utils/            请求封装、地址库、H5 定位数据等
├── static/           图片等静态资源
├── uni_modules/      uni-ui 组件库
├── manifest.json     应用配置（App 打包、小程序 appid、H5 配置）
├── pages.json        页面路由与导航配置
└── vite.config.js    开发服务器与接口代理
```

## 本地运行

1. 用 HBuilderX 导入本目录（推荐）。
2. 先把 `itxinfei-housekeeping-gateway` 起起来，网关默认端口 `11500`。
3. 确认 `vite.config.js` 里的代理目标指向你的后端网关。
4. HBuilderX 菜单「运行」选择 H5 或微信小程序。

H5 开发服务器端口固定 `8080`，接口统一走 `/api` 前缀，由 Vite 代理转发到网关。

## 定位数据说明

H5 端浏览器定位不可靠，`utils/h5Data.js` 里放了一份默认经纬度与城市信息，H5 调试时用它兜底；真机（小程序 / App）走系统定位。

## 相关工程

- 服务端：仓库根目录的 Java 微服务
- 机构端 / 管理后台：`itxinfei-housekeeping-admin-vue3`
