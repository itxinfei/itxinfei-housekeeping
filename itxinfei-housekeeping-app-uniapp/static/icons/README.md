# 心飞家政图标库

描边风格：24×24 网格、1.8 描边、圆头圆角，单色（`currentColor`），可随主题色变化。

## 目录

- `svg/`：矢量源文件，命名 `xf-<名称>.svg`；`< -active>` 为底部导航选中态（品牌红 `#F74346`）。
- `png/48|96|144/`：位图三档（透明底），适配 tabBar / 列表 / 大屏场景。

## 命名清单

- 导航：home、order、message、mine（各有 `-active` 选中态）
- 服务：clean、appliance、move、maternity、childcare、hourly、repair、plumbing
- 通用：search、scan、location、phone、chat、bell、star、star-fill、heart、heart-fill、
  share、settings、card、coupon、calendar、camera、plus、minus、close、check、
  arrow-right、arrow-left、arrow-down、eye、eye-off、edit、delete、filter、refresh、
  user、users、id-card、qrcode、pay、invoice、shield、headset、send

## 使用

```html
<!-- H5 / Vue：直接使用 SVG 并继承颜色 -->
<img src="@/static/icons/svg/xf-home.svg" style="width:48rpx;height:48rpx">

<!-- 需要品牌红时改用 active 版本或内联 -->
<img src="@/static/icons/svg/xf-home-active.svg">

<!-- tabBar / 小程序图标位（要求 png） -->
<image src="@/static/icons/png/96/xf-home.png" />
```

预览页：`docs/design/xf-icons-preview.html`
