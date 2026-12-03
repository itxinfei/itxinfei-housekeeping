// 通用声明
declare type ClassName = { [className: string]: any } | ClassName[] | string

declare interface ImportMeta {
  env: {
    MODE: 'mock' | 'development' | 'test' | 'release'
  }
  // eslint-disable-next-line no-unused-vars
  glob: (
    url: string,
    options?: { eager?: boolean; [key: string]: any }
  ) => Record<string, any>
}

declare module '*.svg' {
  const CONTENT: string
  export default CONTENT
}
