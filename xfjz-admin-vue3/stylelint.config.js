/**
 * 守卫层：让 DESIGN.md 里的 token 变成"写了就报错"，而不是"写在文档里没人看"。
 *
 * 背景：src/style/theme/default.less 已经有 --brand、--space-N、--radius-N 等 token，
 *       但没有任何规则强制使用，所以组件里仍在写 1104 个裸 px、41 个裸 hex。
 * 现在：颜色、间距、圆角只能写 var(--xxx)。裸值会被 stylelint 标出来。
 *
 * 分级：新规则一律 severity=warning —— 存量 1000+ 处违规不会挂掉构建与提交，
 *       但会打印在 `npm run stylelint` 的输出里，作为迁移清单。
 *       真正的门禁是 `npm run ui:style`（ui-style.mjs）：按「文件+规则+声明文本」生成指纹，
 *       基线内放行、新增即失败。清掉一页才下调一次基线，不要用它洗新违规。
 *
 * 放行：src/style 目录是 token 定义处，天然允许字面量，故整体 ignore。
 */
module.exports = {
  defaultSeverity: 'error',
  extends: ['stylelint-config-prettier'],
  plugins: ['stylelint-less', 'stylelint-declaration-strict-value'],
  rules: {
    // 颜色 / 间距 / 圆角：禁止裸值，必须来自 token
    'scale-unlimited/declaration-strict-value': [
      [
        '/color$/',
        'background',
        'fill',
        'stroke',
        'box-shadow',
        'border-radius',
        'font-size',
        'padding',
        'padding-top',
        'padding-right',
        'padding-bottom',
        'padding-left',
        'margin',
        'margin-top',
        'margin-right',
        'margin-bottom',
        'margin-left',
        'gap',
        'row-gap',
        'column-gap'
      ],
      {
        ignoreValues: [
          'transparent',
          'currentColor',
          'inherit',
          'none',
          'auto',
          'unset',
          'initial',
          '0',
          '0px',
          '100%',
          '50%'
        ],
        severity: 'warning',
        message:
          '禁止裸值：请用 DESIGN.md 的 token（颜色 var(--brand)、间距 var(--space-N)、圆角 var(--radius-N)、字号 var(--font-base)）'
      }
    ],

    // !important：本质是在跟组件库打架，应该改用 --td 变量或组件插槽
    'declaration-no-important': [
      true,
      {
        severity: 'warning',
        message: '不要用 !important：优先 var(--td-*) 覆盖或换用组件插槽'
      }
    ]
  },
  ignoreFiles: [
    'src/style/**',
    'src/styles/**',
    'node_modules/**',
    'dist/**',
    '**/*.min.css'
  ]
}
