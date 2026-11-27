/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfjz
 * 描述：样式存量基线守卫 —— stylelint 违规按「文件 + 规则 + 该行声明文本」生成指纹，
 *       基线内放行、新增即失败；同时盯内联 style= 与直写表格标签的数量只降不升。
 *
 * 用法：
 *   npm run ui:style                检查（有新增就退出码 1）
 *   npm run ui:style:baseline       首次生成 / 清完一页后下调基线
 *
 * 注意：基线是债务清单，不是许可证。清掉一页才允许下调一次，
 *       不要用它把新写的裸值洗成存量。
 */
import { createRequire } from 'node:module';
import { execFileSync } from 'node:child_process';
import { readFileSync, writeFileSync, existsSync, readdirSync, statSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const require = createRequire(import.meta.url);

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const BASELINE_FILE = path.join(ROOT, 'ui-style-baseline.json');
const STYLELINT_BIN = path.join(ROOT, 'node_modules', 'stylelint', 'bin', 'stylelint.js');
const GLOB = 'src/**/*.{vue,less,css}';
const SKIP_DIRS = new Set(['node_modules', 'dist', '.git', 'unpackage']);
const UPDATE = process.argv.includes('--update-baseline') || process.argv.includes('--update');

const toPosix = (p) => p.split(path.sep).join('/');

/** 递归收集 src 下的 .vue，用于统计内联 style 与表格标签 */
function walkVue(dir, out = []) {
  for (const name of readdirSync(dir)) {
    if (SKIP_DIRS.has(name)) continue;
    const full = path.join(dir, name);
    const st = statSync(full);
    if (st.isDirectory()) walkVue(full, out);
    else if (name.endsWith('.vue')) out.push(full);
  }
  return out;
}

/** 统计模板里的内联 style 与直写表格标签 */
function collectMetrics() {
  const metrics = {
    inlineStyle: { files: 0, occurrences: 0 },
    tableTags: { files: 0, occurrences: 0 },
  };
  for (const file of walkVue(path.join(ROOT, 'src'))) {
    const code = readFileSync(file, 'utf8');
    const inline = (code.match(/(?:^|\s)(?::|v-bind:)?style\s*=\s*["']/g) || []).length;
    const tables = (code.match(/<(?:el-table|t-table|a-table)[\s>]/g) || []).length;
    if (inline > 0) {
      metrics.inlineStyle.files += 1;
      metrics.inlineStyle.occurrences += inline;
    }
    if (tables > 0) {
      metrics.tableTags.files += 1;
      metrics.tableTags.occurrences += tables;
    }
  }
  return metrics;
}

/** 跑 stylelint，产出「指纹 -> 次数」以及每个指纹的一个位置样本 */
function collectViolations() {
  if (!existsSync(STYLELINT_BIN)) {
    console.error(`找不到 stylelint：${STYLELINT_BIN}\n先在本项目执行 npm install。`);
    process.exit(2);
  }
  // 走 CLI 而不是 Node API：本项目 package.json 是 type=module，Node API 里 require 配置会踩 ESM 作用域
  let out = '';
  try {
    out = execFileSync(process.execPath, [STYLELINT_BIN, GLOB, '--formatter', 'json'], {
      cwd: ROOT,
      encoding: 'utf8',
      maxBuffer: 64 * 1024 * 1024,
    });
  } catch (e) {
    out = e.stdout || '';
    if (!out.trim()) throw e;
  }
  const results = JSON.parse(out);
  const counts = new Map();
  const sample = new Map();
  const lineCache = new Map();

  for (const result of results) {
    if (!result.source) continue;
    const rel = toPosix(path.relative(ROOT, result.source));
    for (const w of result.warnings || []) {
      let lines = lineCache.get(result.source);
      if (!lines) {
        lines = readFileSync(result.source, 'utf8').split(/\r?\n/);
        lineCache.set(result.source, lines);
      }
      const decl = (lines[w.line - 1] || '').trim();
      const fp = `${rel}|${w.rule}|${decl}`;
      counts.set(fp, (counts.get(fp) || 0) + 1);
      if (!sample.has(fp)) sample.set(fp, { file: rel, line: w.line, rule: w.rule, decl });
    }
  }
  return { counts, sample };
}

function loadBaseline() {
  if (!existsSync(BASELINE_FILE)) return null;
  try {
    return JSON.parse(readFileSync(BASELINE_FILE, 'utf8'));
  } catch (e) {
    console.error(`基线文件解析失败：${BASELINE_FILE}\n${e.message}`);
    process.exit(2);
  }
}

function writeBaseline(counts, metrics) {
  const obj = {
    note: '样式存量基线（7.7）。基线内放行，新增即失败；清一页下调一次，不要用它洗新违规。',
    fingerprint: '文件|规则|该行声明文本',
    generatedAt: new Date().toISOString(),
    total: [...counts.values()].reduce((a, b) => a + b, 0),
    metrics,
    counts: Object.fromEntries([...counts.entries()].sort(([a], [b]) => (a < b ? -1 : 1))),
  };
  writeFileSync(BASELINE_FILE, JSON.stringify(obj, null, 2) + '\n', 'utf8');
  return obj;
}

const fmtMetric = (cur, base) =>
  `${cur.files} 文件 ${cur.occurrences} 处` + (base ? `（基线 ${base.files}/${base.occurrences}）` : '（基线未记录）');

async function main() {
  const { counts, sample } = collectViolations();
  const metrics = collectMetrics();
  const currentTotal = [...counts.values()].reduce((a, b) => a + b, 0);
  const baseline = loadBaseline();

  if (!baseline || UPDATE) {
    const obj = writeBaseline(counts, metrics);
    console.log(`已写入基线：${path.basename(BASELINE_FILE)}`);
    console.log(`  样式违规 ${obj.total} 处（${new Set([...counts.keys()].map((k) => k.split('|')[0])).size} 个文件）`);
    console.log(`  内联 style=：${fmtMetric(metrics.inlineStyle)}`);
    console.log(`  表格标签直写：${fmtMetric(metrics.tableTags)}`);
    if (UPDATE && baseline) {
      console.log('  提醒：基线只应在清掉一页后下调；把新违规写进基线等于放弃守卫。');
    }
    return;
  }

  const baseCounts = baseline.counts || {};
  const newOnes = [];
  for (const [fp, cur] of counts) {
    const base = baseCounts[fp] || 0;
    if (cur > base) newOnes.push({ ...sample.get(fp), extra: cur - base });
  }
  const removed = Object.entries(baseCounts).reduce((n, [fp, base]) => {
    const cur = counts.get(fp) || 0;
    return n + Math.max(0, base - cur);
  }, 0);

  const metricFails = [];
  for (const key of ['inlineStyle', 'tableTags']) {
    const cur = metrics[key];
    const base = (baseline.metrics || {})[key];
    if (!base) continue;
    if (cur.occurrences > base.occurrences) {
      metricFails.push(`${key} 增加了 ${cur.occurrences - base.occurrences} 处`);
    }
  }

  console.log(`样式守卫：基线 ${baseline.total} 处 / 当前 ${currentTotal} 处`);
  console.log(`  新增 ${newOnes.length} 处，可下调 ${removed} 处`);
  console.log(`  内联 style=：${fmtMetric(metrics.inlineStyle, (baseline.metrics || {}).inlineStyle)}`);
  console.log(`  表格标签直写：${fmtMetric(metrics.tableTags, (baseline.metrics || {}).tableTags)}`);

  if (newOnes.length === 0 && metricFails.length === 0) {
    console.log('  PASS');
    return;
  }

  if (newOnes.length) {
    console.log(`\n新增违规 ${newOnes.length} 处（必须修掉）：`);
    for (const v of newOnes.slice(0, 50)) {
      console.log(`  ${v.file}:${v.line}  ${v.decl}  [${v.rule}]${v.extra > 1 ? ` ×${v.extra}` : ''}`);
    }
    if (newOnes.length > 50) console.log(`  …还有 ${newOnes.length - 50} 处`);
  }
  for (const msg of metricFails) console.log(`\n指标上升：${msg}（只降不升）`);

  process.exit(1);
}

main().catch((e) => {
  console.error(e);
  process.exit(2);
});
