/**
 * 演示环境的假数据拦截层（不依赖 mockjs，只拦 XMLHttpRequest / fetch）。
 *
 * 为什么不用 vite-plugin-mock 的 createProdMockServer：
 * rolldown 打包后 mockjs 会被求值两份，XHR 包装互相递归，send 直接栈溢出。
 * 这里自己实现一层，路由表仍然复用 mock/index.ts，保证 dev:mock 与演示构建是同一份数据。
 *
 * 只在 --mode mock 构建里通过 installDemoMock() 安装；release 构建不会打进这段逻辑。
 */
import mockList from '../../mock/index'

type AnyRule = {
  url: string | RegExp
  method?: string
  response?: any
}

const rules = mockList as unknown as AnyRule[]

function toPath(raw: string): string {
  try {
    const u = new URL(raw, location.href)
    return u.pathname + u.search
  } catch {
    return raw
  }
}

function hit(rule: AnyRule, method: string, rawUrl: string): boolean {
  // method 缺省视为任意方法（mock 表末尾的兜底规则就是这种写法）
  if (rule.method && rule.method.toLowerCase() !== method.toLowerCase()) return false
  const u = rule.url
  if (u instanceof RegExp) {
    return u.test(rawUrl) || u.test(toPath(rawUrl))
  }
  return rawUrl.indexOf(u) > -1 || toPath(rawUrl).split('?')[0].endsWith(u)
}

function resolveBody(rawUrl: string, method: string, body: any) {
  const rule = rules.find((r) => hit(r, method, rawUrl))
  if (!rule) return { code: 404, msg: '演示数据未覆盖该接口', data: null }
  const resp = rule.response
  const data = typeof resp === 'function' ? resp({ url: rawUrl, method, body }) : resp
  return data === undefined ? { code: 200, msg: 'ok', data: null } : data
}

type Listener = ((ev?: any) => void) | null

class DemoXHR {
  static UNSENT = 0
  static OPENED = 1
  static HEADERS_RECEIVED = 2
  static LOADING = 3
  static DONE = 4

  readyState = 0
  status = 0
  statusText = ''
  response = ''
  responseText = ''
  responseType = ''
  responseURL = ''
  timeout = 0
  withCredentials = false
  upload: any = {}

  onreadystatechange: Listener = null
  onload: Listener = null
  onloadend: Listener = null
  onerror: Listener = null
  onabort: Listener = null
  ontimeout: Listener = null

  private _method = 'GET'
  private _url = ''
  private _headers: Record<string, string> = {}
  private _listeners: Record<string, Listener[]> = {}
  private _sent = false

  open(method: string, url: string, _async = true) {
    this._method = (method || 'GET').toUpperCase()
    this._url = url
    this.responseURL = url
    this.readyState = 1
    this.emit('readystatechange')
  }

  setRequestHeader(k: string, v: string) {
    this._headers[k] = v
  }

  getAllResponseHeaders() {
    return 'content-type: application/json;charset=utf-8\r\n'
  }

  getResponseHeader(name: string) {
    return name.toLowerCase() === 'content-type' ? 'application/json;charset=utf-8' : null
  }

  addEventListener(type: string, fn: Listener) {
    ;(this._listeners[type] = this._listeners[type] || []).push(fn)
  }

  removeEventListener(type: string, fn: Listener) {
    const arr = this._listeners[type]
    if (!arr) return
    const i = arr.indexOf(fn)
    if (i > -1) arr.splice(i, 1)
  }

  private emit(type: string) {
    const handler = (this as any)['on' + type] as Listener
    if (typeof handler === 'function') handler.call(this, { type, target: this })
    const arr = this._listeners[type]
    if (arr) arr.slice().forEach((fn) => fn && fn.call(this, { type, target: this }))
  }

  send(body?: any) {
    if (this._sent) return
    this._sent = true
    let payload: any = body
    if (typeof body === 'string' && body) {
      try {
        payload = JSON.parse(body)
      } catch {
        payload = body
      }
    }
    // 走一个宏任务，保持与真实网络一致（调用方一定已经挂好回调）
    setTimeout(() => {
      const result = resolveBody(this._url, this._method.toLowerCase(), payload)
      const text = JSON.stringify(result)
      this.status = 200
      this.statusText = 'OK'
      this.responseText = text
      this.response = this.responseType === 'json' ? result : text
      this.readyState = 4
      this.emit('readystatechange')
      this.emit('load')
      this.emit('loadend')
    }, 0)
  }

  abort() {
    this.readyState = 0
    this.emit('abort')
    this.emit('loadend')
  }
}

export function installDemoMock() {
  const g = window as any
  if (g.__demoMockInstalled) return
  g.__demoMockInstalled = true

  g.XMLHttpRequest = DemoXHR as any

  const rawFetch = g.fetch ? g.fetch.bind(g) : null
  g.fetch = (input: any, init?: any) => {
    const url = typeof input === 'string' ? input : input && input.url
    const method = ((init && init.method) || (input && input.method) || 'GET').toLowerCase()
    if (!/\/api\//.test(String(url))) {
      return rawFetch ? rawFetch(input, init) : Promise.reject(new Error('no fetch'))
    }
    const result = resolveBody(url, method, init && init.body)
    return Promise.resolve(
      new Response(JSON.stringify(result), {
        status: 200,
        headers: { 'Content-Type': 'application/json' }
      })
    )
  }
}