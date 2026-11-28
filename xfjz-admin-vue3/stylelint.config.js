/**
 * 样式规则只有一份：真正的规则在 stylelint.ui-guard.cjs（由 ~/.aiglobal/ui-kit 维护）。
 * 这里只做转发，让编辑器 / `npm run stylelint` 和 `npm run ui:check` 用的是同一套口径，
 * 避免两处各写一遍规则后慢慢漂移。
 */
module.exports = require('./stylelint.ui-guard.cjs');
