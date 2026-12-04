/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 描述：ESLint flat config（eslint 10 起 .eslintrc 格式废弃，本文件替代 .eslintrc）
 */
import globals from 'globals'
import pluginVue from 'eslint-plugin-vue'
import vueTsEslintConfig from '@vue/eslint-config-typescript'
import scopedCss from 'eslint-plugin-vue-scoped-css'
import configPrettier from 'eslint-config-prettier'

export default [
  {
    ignores: ['dist/**', 'node_modules/**', 'public/**', 'mock/**', '*.cjs', '*.log']
  },
  ...pluginVue.configs['flat/recommended'],
  ...vueTsEslintConfig({ extends: ['recommended'] }),
  {
    languageOptions: {
      globals: {
        ...globals.browser,
        ...globals.node
      }
    }
  },
  {
    files: ['**/*.vue'],
    plugins: { 'vue-scoped-css': scopedCss },
    rules: {
      'vue-scoped-css/enforce-style-type': ['error', { allows: ['scoped'] }],
      // 存量口径（与旧 .eslintrc 对齐）
      'vue/require-default-prop': 'off',
      'vue/multi-word-component-names': 'off',
      'vue/no-reserved-props': 'off',
      'vue/no-v-html': 'off',
      'vue/first-attribute-linebreak': 'off'
    }
  },
  {
    rules: {
      // 存量放宽（与旧 .eslintrc 对齐，保持 2021 年代代码可过）
      'no-console': 'off',
      'no-continue': 'off',
      'no-restricted-syntax': 'off',
      'no-plusplus': 'off',
      'no-param-reassign': 'off',
      'no-shadow': 'off',
      'guard-for-in': 'off',
      '@typescript-eslint/no-explicit-any': 'off',
      '@typescript-eslint/explicit-module-boundary-types': 'off',
      '@typescript-eslint/no-use-before-define': 'off',
      '@typescript-eslint/ban-ts-comment': 'off',
      '@typescript-eslint/ban-types': 'off',
      // typescript-eslint 8 新增严格规则，旧栈（v4 recommended）口径下不存在，保持宽松
      '@typescript-eslint/no-unsafe-function-type': 'off',
      '@typescript-eslint/no-empty-object-type': 'off',
      'class-methods-use-this': 'off',
      'vue/v-on-event-hyphenation': 'off',
      'no-unused-vars': ['error', { argsIgnorePattern: '^_', varsIgnorePattern: '^_' }],
      '@typescript-eslint/no-unused-vars': [
        'error',
        { argsIgnorePattern: '^_', varsIgnorePattern: '^_' }
      ]
    }
  },
  configPrettier
]
