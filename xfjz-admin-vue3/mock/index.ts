import { MockMethod } from 'vite-plugin-mock'
import Mock from 'mockjs'

const BaseTag = '/api'

// 演示用内联占位图（data URI，不依赖外网，破图不会撑高表格行）
const DemoPhoto =
  'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="80" height="80"><rect width="80" height="80" fill="%23F2F3F5"/><circle cx="40" cy="30" r="14" fill="%23C9CDD4"/><rect x="14" y="50" width="52" height="16" rx="8" fill="%23C9CDD4"/></svg>'
export default [
  // 登录
  {
    url: `${BaseTag}/accounts/login`,
    method: 'post',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: 'eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJ1c2VyIjp7InVzZXJJZCI6MTU2OTg1Mjg2NzIwOTUyMzIwMiwicm9sZUlkIjoyfSwiZXhwIjoxNjczMzM0MDYzfQ.PvsLpM47UHuIO9imEtkKNRCP16d84KielSrwkl0OzJfyDMfkxbT3hzGgPJbUTszpRc2B1spcOjloAI1lkj_YgUBOS8k64AuW33Gb9oe0HzhAKjqG8ztRj0VGyxS29Y4Ozy90ERqltg69hvIXTlc3OHqwPWDjaiB2VawlAOMi8bQGYBKek4f9ubIuuhEavH9kGzma48A_Tkp4TfV3NMWgiByKE-extIPkMK24Ei9niQMCpf5d865heB7FTCJR8jee5Uu2vKN94AnCb5DyIbvvN5AzTHz0M6KTNywngCbnkf5oEPdcfPO-DGsKNi8avGo2mTsV6WUm2MWxIa3zx8V1Xw',
      requestId: 'ee052dcfeb4a4af3938e155dcfd3821e'
    })
  },
  // 账号登录（xfjz foundations）
  {
    url: `${BaseTag}/foundations/open/login`,
    method: 'post',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: 'eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJ1c2VyIjp7InVzZXJJZCI6MTU2OTg1Mjg2NzIwOTUyMzIwMiwicm9sZUlkIjoyfSwiZXhwIjoxNjczMzM0MDYzfQ.PvsLpM47UHuIO9imEtkKNRCP16d84KielSrwkl0OzJfyDMfkxbT3hzGgPJbUTszpRc2B1spcOjloAI1lkj_YgUBOS8k64AuW33Gb9oe0HzhAKjqG8ztRj0VGyxS29Y4Ozy90ERqltg69hvIXTlc3OHqwPWDjaiB2VawlAOMi8bQGYBKek4f9ubIuuhEavH9kGzma48A_Tkp4TfV3NMWgiByKE-extIPkMK24Ei9niQMCpf5d865heB7FTCJR8jee5Uu2vKN94AnCb5DyIbvvN5AzTHz0M6KTNywngCbnkf5oEPdcfPO-DGsKNi8avGo2mTsV6WUm2MWxIa3zx8V1Xw',
      requestId: 'ee052dcfeb4a4af3938e155dcfd3821e'
    })
  },
  // 首页统计数据
  {
    url: `${BaseTag}/orders-history/operation/orders-statistics/homePage`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        effectiveOrderNum: 1286,
        cancelOrderNum: 57,
        closeOrderNum: 23,
        realPayAveragePrice: 86.5,
        effectiveOrderTotalAmount: 111291.0,
        ordersTrend: Array.from({ length: 12 }, (_, i) => ({
          dateTime: `2025-${String(i + 1).padStart(2, '0')}-01`,
          count: 60 + Math.floor(Math.random() * 80)
        }))
      }
    })
  },
  // 订单分页列表
  {
    url: `${BaseTag}/orders-manager/operation/orders/page`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 24,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: `XF202611${String(1000 + i)}`,
          serveItemName: ['日常保洁', '深度保洁', '家电清洗', '开荒保洁'][
            i % 4
          ],
          createTime: `2026-11-${String(10 + i).padStart(2, '0')} 10:2${i}:00`,
          serveAddress:
            '浙江省杭州市西湖区文三路 XXX 号 XX 小区 X 幢 X 单元 XXX 室',
          ordersStatus: [100, 0, 300, 400, 500, 600, 700][i % 7],
          // -1 未设置 0 休息中 1 接单中
          canPickUp: [1, 1, 0, -1][i % 4],
          distance: (1 + i * 0.8).toFixed(1),
          serveProviderStaffName: ['王秀兰', '李建国', '张美玲'][i % 3],
          serveProviderStaffPhone: `139****${String(2000 + i)}`,
          serveProviderName: [
            '杭州安心家政服务有限公司',
            '武汉洁净到家服务有限公司'
          ][i % 2],
          // 0 未超时 1 已超时转人工
          isTransferManual: i % 4 === 0 ? 1 : 0,
          serveStartTime: `2026-11-${String(12 + i).padStart(2, '0')} 09:00:00`,
          contactsName: ['张女士', '李先生', '王阿姨', '赵先生'][i % 4],
          contactsPhone: `138****${String(1000 + i)}`,
          totalAmount: (88 + i * 10).toFixed(2),
          realPayAmount: (86.5 + i * 10).toFixed(2),
          // 交易状态由订单状态派生：待支付(0) 则未支付(2)，其余视为已支付(4)
          payStatus: [100, 0, 300, 400, 500, 600, 700][i % 7] === 0 ? 2 : 4,
          refundStatus: i % 5 === 0 ? 2 : '',
          updateTime: `2026-11-${String(10 + i).padStart(2, '0')} 12:3${i}:00`
        }))
      }
    })
  },
  // 获取用户信息
  {
    url: `${BaseTag}/users/me`,
    method: 'get',
    response: () => ({
      code: 200,
      data: {
        icon: 'https://yjy-oss-videos.oss-accelerate.aliyuncs.com/grzxhz.jpg',
        id: '1569852867209523202',
        name: 'admin',
        roleName: '管理员',
        type: 0,
        msg: 'OK',
        requestId: 'd2701c0a7a7b4703a4b070aa71491e07'
      }
    })
  },

  // 下面是原始数据 暂时不要动 等页面替换的差不多了 直接删掉
  {
    url: `${BaseTag}/get-list`,
    method: 'get',
    response: () => ({
      code: 200,
      data: {
        ...Mock.mock({
          'list|1-1000': [
            {
              'index|+1': 1, // 规则编号
              // 描述
              'description|1': [
                '测试服务测试服务测试服务测试服务测试服务测试服务测试服务测试服务测试服务测试服务',
                '测试服务1',
                '测试服务2',
                '测试服务3',
                '测试服务4',
                '测试服务5'
              ],
              'name|1': '@cname', // 服务名称
              'phoneNumber|1': '@natural(10000000000, 19999999999)', // 服务电话
              // 头像
              'headPortrait|1': [
                'https://yjy-oss-videos.oss-accelerate.aliyuncs.com/grzxhz.jpg'
              ],
              'serviceErrorNumber|1': '@natural(100, 1000)', // 服务调用次数
              'serviceCallNumber|1': '@natural(100, 1000)', // 服务调用次数
              'status|1': '@natural(0, 3)', // 状态
              'updateTime|1': "@datetime('yyyy-MM-dd HH:mm:ss')", // 更新时间。时间戳
              'list|1-10': [
                {
                  'index|1': '@natural(1000, 10000)', // 规则编号
                  // 描述
                  'description|1': [
                    '测试服务测试',
                    '测试服务1',
                    '测试服务2',
                    '测试服务3',
                    '测试服务4',
                    '测试服务5'
                  ],
                  'name|1': '@cname', // 服务名称
                  'phoneNumber|1': '@natural(10000000000, 19999999999)', // 服务电话
                  // 头像
                  'headPortrait|1': ['@/assets/test-img/pic-touxiang.png'],
                  'serviceCallNumber|1': '@natural(100, 1000)', // 服务调用次数
                  'status|1': '@natural(0, 3)', // 状态
                  'updateTime|1': "@datetime('yyyy-MM-dd HH:mm:ss')" // 更新时间。时间戳
                }
              ]
            }
          ]
        })
      }
    })
  },
  // 获取下拉列表数据
  {
    url: `${BaseTag}/get-select`,
    method: 'get',
    response: () => ({
      code: 200,
      data: {
        ...Mock.mock({
          'list|10': [
            {
              'index|+1': 1, // 规则编号
              'total|1': '@natural(100, 999)',
              // 描述
              'description|1': [
                '测试服务测试服务测试服务测试服务测试服务测试服务测试服务测试服务测试服务测试服务',
                '测试服务1',
                '测试服务2',
                '测试服务3',
                '测试服务4',
                '测试服务5'
              ],
              'name|1': '@cname', // 服务名称
              'phoneNumber|1': '@natural(10000000000, 19999999999)', // 服务电话
              // 头像
              'headPortrait|1': ['@/assets/test-img/pic-touxiang.png'],
              'serviceCallNumber|1': '@natural(100, 1000)', // 服务调用次数
              'status|1': '@natural(0, 3)', // 状态
              'updateTime|1': "@datetime('yyyy-MM-dd HH:mm:ss')", // 更新时间。时间戳
              'list|1-10': [
                {
                  'index|+1': 1000, // 规则编号
                  // 描述
                  'description|1': [
                    '测试服务测试',
                    '测试服务1',
                    '测试服务2',
                    '测试服务3',
                    '测试服务4',
                    '测试服务5'
                  ],
                  'name|1': '@cname', // 服务名称
                  'phoneNumber|1': '@natural(10000000000, 19999999999)', // 服务电话
                  // 头像
                  'headPortrait|1': ['@/assets/test-img/pic-touxiang.png'],
                  'serviceCallNumber|1': '@natural(100, 1000)', // 服务调用次数
                  'status|1': '@natural(0, 3)', // 状态
                  'updateTime|1': "@datetime('yyyy-MM-dd HH:mm:ss')" // 更新时间。时间戳
                }
              ]
            }
          ]
        })
      }
    })
  },
  // 带tab的列表
  {
    url: `${BaseTag}/get-tab-list`,
    method: 'get',
    response: () => ({
      code: 200,
      data: {
        ...Mock.mock({
          'list|1-1000': [
            {
              'index|+1': 1, // 规则编号
              // 描述
              'description|1': [
                '测试服务测试服务测试服务测试服务测试服务测试服务测试服务测试服务测试服务测试服务',
                '测试服务1',
                '测试服务2',
                '测试服务3',
                '测试服务4',
                '测试服务5'
              ],
              'name|1': '@cname', // 服务名称
              'phoneNumber|1': '@natural(10000000000, 19999999999)', // 服务电话
              // 头像
              'headPortrait|1': [
                'https://yjy-oss-videos.oss-accelerate.aliyuncs.com/grzxhz.jpg'
              ],
              'serviceCallNumber|1': '@natural(100, 1000)', // 服务调用次数
              'status|1': '@natural(0, 3)', // 状态
              'updateTime|1': "@datetime('yyyy-MM-dd HH:mm:ss')", // 更新时间。时间戳
              'list|1-10': [
                {
                  'index|1': '@natural(1000, 10000)', // 规则编号
                  // 描述
                  'description|1': [
                    '测试服务测试',
                    '测试服务1',
                    '测试服务2',
                    '测试服务3',
                    '测试服务4',
                    '测试服务5'
                  ],
                  'name|1': '@cname', // 服务名称
                  'phoneNumber|1': '@natural(10000000000, 19999999999)', // 服务电话
                  // 头像
                  'headPortrait|1': ['@/assets/test-img/pic-touxiang.png'],
                  'serviceCallNumber|1': '@natural(100, 1000)', // 服务调用次数
                  'status|1': '@natural(0, 3)', // 状态
                  'updateTime|1': "@datetime('yyyy-MM-dd HH:mm:ss')" // 更新时间。时间戳
                }
              ]
            }
          ]
        })
      }
    })
  },
  // 个人信息数据
  {
    url: `${BaseTag}/get-personal`,
    method: 'get',
    response: () => ({
      code: 200,
      data: {
        ...Mock.mock({
          account: 'admin',
          nickname: 'admin',
          description: '这是一个管理员',
          region: '110114',
          address: '西三旗三旗百汇',
          phone: '123456789',
          headPortrait:
            'https://yjy-oss-videos.oss-accelerate.aliyuncs.com/grzxhz.jpg'
        })
      }
    })
  },
  // 修改个人信息
  {
    url: `${BaseTag}/update-personal`,
    method: 'post',
    response: ({ body }) => {
      const {
        account,
        nickname,
        description,
        region,
        address,
        phone,
        headPortrait
      } = body
      return {
        code: 200,
        data: {
          account,
          nickname,
          description,
          region,
          address,
          phone,
          headPortrait
        }
      }
    }
  },
  // 新建和编辑基础列表弹窗，发送的数据
  {
    url: `${BaseTag}list-basic/add`,
    method: 'post',
    // 接收的数据类型
    response: ({ body }) => {
      const { index, description, serviceCallNumber, status, updateTime } = body
      return {
        code: 200,
        data: {
          index,
          description,
          serviceCallNumber,
          status,
          updateTime
        }
      }
    }
  },
  // 删除基础列表的数据
  {
    url: `${BaseTag}list-basic/delete`,
    method: 'post',
    // 接收的数据类型
    response: ({ body }) => {
      const { index } = body
      return {
        code: 200,
        data: {
          index
        }
      }
    }
  },
  {
    url: `${BaseTag}/detail-basic`,
    method: 'get',
    response: () => ({
      code: 0,
      data: {
        ...Mock.mock({
          name: 'td_20023747',
          loginType: 'Web',
          currentRole: 'Admin',
          rightsList: '通用权限',
          userStatus: '启用',
          language: '简体中文',
          timeZone: '(GMT+08:00)中国时区—北京（Asia/Beijing）'
        })
      }
    })
  },
  // 树形列表的数据
  {
    url: `${BaseTag}/get-tree-list`,
    method: 'get',
    response: () => {
      return {
        code: 200,
        data: {
          ...Mock.mock({
            'list|1': [
              {
                // 取货单号
                'index|+1': '@natural(100000000, 999999999)',
                // 状态
                'status|1': '@natural(0, 3)',
                // 销售单号
                'saleOrderNumber|1': '@natural(10000000000, 19999999999)',
                // 子订单
                'subOrderchildrenNumber|1': '@natural(10000000, 99999999)',
                // 用户姓名
                'userName|1': '@cname',
                // 用户手机号
                'userPhone|1': '@natural(10000000000, 19999999999)',
                // 常用仓库
                'commonWarehouse|1': '菜鸟仓储',
                // 取货地址
                'address|1': '@county(true)'
              }
            ]
          })
        }
      }
    }
  },
  {
    url: `${BaseTag}/get-card-list`,
    method: 'get',
    response: () => ({
      code: 200,
      data: {
        ...Mock.mock({
          'list|48-50': [
            {
              'index|+1': 1,
              'type|1': '@natural(1, 3)',
              'modelNumber|1': 'DXQM_@natural(100000, 999999)',
              'name|1': ['验证码', 'SSL证书', 'CVM', '云数据库', '云防火墙'],
              'createTime|1': "@datetime('yyyy-MM-dd HH:mm:ss')" // 更新时间。时间戳
            }
          ]
        })
      }
    })
  },
  {
    url: `${BaseTag}/get-project-list`,
    method: 'get',
    response: () => ({
      code: 0,
      data: {
        ...Mock.mock({
          'list|1-50': [
            {
              'index|+1': 1,
              adminPhone: '+86 13587609955',
              updateTime: '2020-05-30 @date("HH:mm:ss")',
              'adminName|1': ['顾娟	', '常刚', '郑洋'],
              'name|1': [
                '沧州市办公用品采购项目',
                '红河哈尼族彝族自治州办公用品采购项目	',
                '铜川市办公用品采购项目',
                '陇南市办公用品采购项目	',
                '六安市办公用品采购项目	 '
              ]
            }
          ]
        })
      }
    })
  },
  {
    url: `${BaseTag}/post`,
    method: 'post',
    timeout: 2000,
    response: {
      code: 0,
      data: {
        name: 'vben'
      }
    }
  },
  // 验证密码
  {
    url: `${BaseTag}/validate-password`,
    method: 'post',
    response: ({ body }) => {
      const { password } = body
      if (password === '123456') {
        return {
          code: 200,
          data: {
            name: 'vben'
          }
        }
      }
      return {
        code: 200,
        msg: '密码错误'
      }
    }
  },
  // 分布表单页接受的数据
  {
    url: `${BaseTag}/form/step`,
    method: 'post',
    // 接收的数据类型
    response: ({ body }) => {
      const { name, type, account, payAccount, amount } = body
      return {
        code: 200,
        data: {
          name,
          type,
          account,
          payAccount,
          amount
        }
      }
    }
  },
  // 折叠列表
  {
    url: '/api/get-collapse-list',
    method: 'get',
    response: () => ({
      code: 200,
      data: {
        ...Mock.mock({
          'list|1-3': [
            {
              'index|+1': 1, // 规则编号
              canUpdate: true,
              'name|1': ['第一章	', '第二章', '第三章'],
              maxIndexOnShelf: 0,
              maxSectionIndexOnShelf: 0,
              'id|+1': 1, // 规则编号
              sections: [
                {
                  'id|+1': 1,
                  'index|+1': 1, // 规则编号
                  'subId|+1': 1,
                  canUpdate: true,
                  maxIndexOnShelf: 0,
                  maxSectionIndexOnShelf: 0,
                  'name|1': ['第一小节', '第二小节', '第三小节'],
                  sort: 1
                }
              ]
            }
          ]
        })
      }
    })
  },
  // 穿梭框列表
  {
    url: '/api/get-transfer-list',
    method: 'get',
    response: () => ({
      code: 200,
      data: {
        ...Mock.mock({
          'list|1-5': [
            {
              'name|1': [
                '沧州市办公用品采购项目沧州市办公用品采购项目沧州市办公用品采购项目沧州市办公用品采购项目',
                '红河哈尼族彝族自治州办公用品采购项目	',
                '铜川市办公用品采购项目',
                '陇南市办公用品采购项目	',
                '六安市办公用品采购项目	 '
              ],
              'id|+1': 1 // 规则编号
            }
          ]
        })
      }
    })
  },
  // 卡片列表
  {
    url: `${BaseTag}/get-cardsort-list`,
    method: 'get',
    response: () => ({
      code: 200,
      data: {
        ...Mock.mock({
          'list|1-3': [
            {
              'index|+1': 1,
              isShow: false,
              'name|1': ['顾娟	', '常刚', '郑洋'],
              'photo|1': [
                'https://tdesign.gtimg.com/starter/cloud-db.jpg',
                'https://tdesign.gtimg.com/starter/cloud-server.jpg',
                'https://tdesign.gtimg.com/starter/ssl.jpg',
                'https://tdesign.gtimg.com/starter/t-sec.jpg',
                'https://tdesign.gtimg.com/starter/face-recognition.jpg'
              ],
              'num|1': ['2	', '3', '8'],
              'phone|1': '@natural(10000000000, 19999999999)',
              'introduce|1': [
                '沧州市办公用品采购项目',
                '红河哈尼族彝族自治州办公用品采购项目红河哈尼族彝族自治州办公用品采购项目红河哈尼族彝族自治州办公用品采购项目红河哈尼族彝族自治州办公用品采购项目	',
                '铜川市办公用品采购项目',
                '陇南市办公用品采购项目	',
                '六安市办公用品采购项目	 '
              ]
            }
          ]
        })
      }
    })
  },
  // 列表弹层例表数据
  {
    url: `${BaseTag}/get-dialog-list`,
    method: 'get',
    response: () => ({
      code: 200,
      data: {
        ...Mock.mock({
          'list|1-65': [
            {
              'id|+1': 1,
              isShow: false,
              'name|1': ['顾娟	', '常刚', '郑洋'],
              'photo|1': [
                'https://tdesign.gtimg.com/starter/cloud-db.jpg',
                'https://tdesign.gtimg.com/starter/cloud-server.jpg',
                'https://tdesign.gtimg.com/starter/ssl.jpg',
                'https://tdesign.gtimg.com/starter/t-sec.jpg',
                'https://tdesign.gtimg.com/starter/face-recognition.jpg'
              ],
              'num|1': ['2	', '3', '8'],
              'phone|1': '@natural(10000000000, 19999999999)',
              'introduce|1': [
                '沧州市办公用品采购项目',
                '红河哈尼族彝族自治州办公用品采购项目红河哈尼族彝族自治州办公用品采购项目红河哈尼族彝族自治州办公用品采购项目红河哈尼族彝族自治州办公用品采购项目	',
                '铜川市办公用品采购项目',
                '陇南市办公用品采购项目	',
                '六安市办公用品采购项目	 '
              ]
            }
          ]
        })
      }
    })
  },
  // 数据详情页例表数据
  {
    url: `${BaseTag}/get-detail-list`,
    method: 'get',
    response: () => ({
      code: 200,
      data: {
        ...Mock.mock({
          'list|1-65': [
            {
              'id|+1': 1,
              'index|+1': 1,
              'name|1': [
                '沧州市办公用品采购项目',
                '红河哈尼族彝族自治州办购项目红河哈尼族彝族自目	',
                '铜川市办公用品采购项目',
                '陇南市办公用品采购项目	',
                '六安市办公用品采购项目	 '
              ],
              'pdName|1': ['产品1', '产品2', '产品3'],
              'adminName|1': ['admin1', 'admin2', 'admin3'],
              'purchaseNum|1': ['2	', '3', '8'],
              'pdNum|1': ['2	', '3', '8'],
              'updateTime|1': "@datetime('yyyy-MM-dd HH:mm:ss')" // 更新时间。时间戳
            }
          ]
        })
      }
    })
  },
  // 结算单分页（mock 演示数据，仅 mock 模式生效）
  {
    url: `${BaseTag}/trade/operation/settlement`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 12,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: 9001 + i,
          settlementNo: `JS202611${String(100 + i)}`,
          subjectType: i % 2 === 0 ? 2 : 3,
          cityCode: '420100',
          periodStart: '2026-11-01',
          periodEnd: '2026-11-15',
          orderCount: 12 + i,
          grossAmount: 1280 + i * 100,
          commissionAmount: 128 + i * 10,
          refundAmount: i * 20,
          penaltyAmount: 0,
          adjustAmount: 0,
          netAmount: 1152 + i * 90,
          // 状态：1 待生成 2 待确认 3 已确认 4 已打款 5 已归档 6 有异议
          status: [3, 4, 6, 2, 5][i % 5],
          createTime: `2026-11-${String(16 + i).padStart(2, '0')} 09:30:00`
        }))
      }
    })
  },
  // 结算单详情（表头 + 结算明细）
  {
    url: /\/api\/trade\/operation\/settlement\/\d+$/,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        settlement: {
          id: 9001,
          settlementNo: 'JS202611100',
          subjectType: 2,
          cityCode: '420100',
          periodStart: '2026-11-01',
          periodEnd: '2026-11-15',
          orderCount: 12,
          status: 4,
          grossAmount: 1280,
          commissionAmount: 128,
          refundAmount: 0,
          penaltyAmount: 0,
          adjustAmount: 0,
          netAmount: 1152,
          platformSubsidy: 32,
          couponShare: 18,
          carryForward: 0,
          confirmAt: '2026-11-16 10:00:00',
          confirmBy: '运营-李四',
          payAt: '2026-11-18 15:20:00',
          payVoucher: 'PAY20261118001',
          payOperator: '财务-王五',
          disputeReason: ''
        },
        items: Array.from({ length: 6 }, (_, i) => ({
          id: 1 + i,
          // 明细类型：1 订单收入 2 退款扣回 3 罚金 4 人工调整 5 平台补贴 6 券分摊
          itemType: [1, 1, 2, 5, 6, 4][i],
          gross: 200 + i * 30,
          commissionRate: 0.1,
          commission: 20 + i * 3,
          net: 180 + i * 27,
          remark: [
            '日常保洁订单',
            '深度保洁订单',
            '用户取消退款',
            '平台补贴',
            '券分摊',
            '人工调整'
          ][i],
          createTime: `2026-11-${String(16 + i).padStart(2, '0')} 09:30:00`
        }))
      }
    })
  },
  // 结算单写操作（打款/调整/归档/异议处理）统一成功响应
  {
    url: /\/api\/trade\/operation\/settlement\/\d+\/(pay|adjust|archive|dispute\/resolve)$/,
    method: 'post',
    response: () => ({ code: 200, msg: 'ok', data: true })
  },

  // ==================== 演示数据（2026-11-26，仅 mock 模式，用于列表页视觉巡检）====================
  // 客户列表
  {
    url: `${BaseTag}/customer/operation/common-user/page`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 24,
        list: Array.from({ length: 10 }, (_, i) => ({
          index: i,
          id: `15698528672${String(9523202 + i).slice(-8)}`,
          nickname: ['张*女士', '李先生', '王*阿姨', '赵先生'][i % 4],
          phone: `138****${String(1000 + i)}`,
          createTime: `2026-11-${String(10 + i).padStart(2, '0')} 10:2${i}:00`,
          status: i % 2
        }))
      }
    })
  },
  // 优惠券活动列表
  {
    url: `${BaseTag}/market/operation/activity/page`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 18,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: `HD202611${String(100 + i)}`,
          name: ['新客立减券', '满 100 减 20 元', '深度保洁 9 折券'][i % 3],
          // 1 满减 2 折扣
          type: i % 2 === 0 ? 1 : 2,
          amountCondition: [0, 100, 200][i % 3],
          discountAmount: 20,
          discountRate: 90,
          serveAddress:
            '浙江省杭州市西湖区文三路 XXX 号 XX 小区 X 幢 X 单元 XXX 室（仅限主城区使用，超出范围需补差价）',
          serveAddressName: ['全场通用', '仅限主城区', '指定服务项可用'][i % 3],
          targetTypeName: ['全部用户', '新客专享', '会员用户'][i % 3],
          limitPerUser: [1, 2, 3][i % 3],
          distributeStartTime: '2026-11-01 00:00:00',
          distributeEndTime: '2026-11-30 23:59:59',
          validityDays: 30,
          totalNum: [0, 500, 2000][i % 3],
          // 1 待生效 2 进行中 3 已失效 4 作废
          status: [1, 2, 3, 4][i % 4],
          createTime: `2026-11-${String(1 + i).padStart(2, '0')} 09:00:00`
        }))
      }
    })
  },
  // 次卡模板列表
  {
    url: `${BaseTag}/market/operation/pass/template/list`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 6,
        list: Array.from({ length: 6 }, (_, i) => ({
          id: 300 + i,
          name: ['日常保洁 10 次卡', '深度保洁 5 次卡', '家电清洗 3 次卡'][
            i % 3
          ],
          totalCount: [10, 5, 3][i % 3],
          discountRate: [0.9, 0.85, 0.95][i % 3],
          validDays: 365,
          // 1 启用 0 禁用
          status: i % 2,
          createTime: `2026-11-${String(2 + i).padStart(2, '0')} 11:00:00`
        }))
      }
    })
  },
  // 评价列表
  {
    url: `${BaseTag}/customer/operation/evaluation/page`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 30,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: 700 + i,
          evaluatorInfo: {
            nickName: ['小*鱼', '阿*木', 'C*C', '老*张'][i % 4]
          },
          content: [
            '阿姨很专业，厨房油烟机擦得非常干净，下次还找她 😀',
            '迟到二十分钟，也没有提前打电话说明，体验一般',
            '服务很细致，玻璃擦完没有水痕，好评 👍👍',
            '价格透明，干活利索，整体满意'
          ][i % 4],
          targetName: ['日常保洁 · 王阿姨', '深度保洁 · 李师傅'][i % 2],
          pictureArray: [DemoPhoto],
          totalScore: [5, 3, 5, 4][i % 4],
          createTime: `2026-11-${String(8 + i).padStart(2, '0')} 18:00:00`,
          // 0 待审核 1 已通过 2 已驳回
          auditStatus: [0, 1, 2][i % 3]
        }))
      }
    })
  },
  // 服务类型列表
  {
    url: `${BaseTag}/foundations/operation/serve-type/page`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 12,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: 50 + i,
          code: `ST2026${String(10 + i)}`,
          name: ['日常保洁', '深度保洁', '家电清洗', '开荒保洁'][i % 4],
          serveTypeIcon: DemoPhoto,
          img: DemoPhoto,
          sortNum: i + 1,
          // 0 草稿 1 禁用 2 启用
          activeStatus: [2, 2, 1, 0][i % 4],
          updateTime: `2026-11-${String(5 + i).padStart(2, '0')} 14:00:00`
        }))
      }
    })
  },
  // 区域列表
  {
    url: `${BaseTag}/foundations/operation/region/page`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 8,
        list: Array.from({ length: 8 }, (_, i) => ({
          id: 10 + i,
          cityCode: `4201${String(100 + i)}`,
          name: [
            '武汉市江汉区',
            '武汉市武昌区',
            '杭州市西湖区',
            '杭州市滨江区'
          ][i % 4],
          managerName: ['刘经理', '陈经理', '周经理'][i % 3],
          managerPhone: `139****${String(2000 + i)}`,
          // 0 草稿 1 禁用 2 启用
          activeStatus: [2, 2, 1, 0][i % 4],
          updateTime: `2026-11-${String(3 + i).padStart(2, '0')} 16:30:00`
        }))
      }
    })
  },
  // 服务项列表
  {
    url: `${BaseTag}/foundations/operation/serve/page`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 15,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: 80 + i,
          code: `SV2026${String(20 + i)}`,
          name: [
            '日常保洁 2 小时',
            '深度保洁 4 小时',
            '油烟机清洗',
            '开荒保洁'
          ][i % 4],
          serveTypeIcon: DemoPhoto,
          img: DemoPhoto,
          referencePrice: [88, 268, 158, 388][i % 4],
          serveTypeName: ['日常保洁', '深度保洁', '家电清洗', '开荒保洁'][
            i % 4
          ],
          description:
            '含厨房、卫生间、客厅卧室日常清洁，不含高空外墙与地毯深度清洗，节假日价格另计',
          sortNum: i + 1,
          activeStatus: [2, 2, 1, 0][i % 4],
          updateTime: `2026-11-${String(6 + i).padStart(2, '0')} 10:10:00`
        }))
      }
    })
  },
  // 服务人员列表
  {
    url: `${BaseTag}/customer/operation/serve-provider/pageQueryWorker`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 26,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: 900 + i,
          name: ['王秀兰', '李国强', '张桂芳', '陈志强'][i % 4],
          phone: `137****${String(3000 + i)}`,
          idNumber: `4201**********${String(1200 + i)}`,
          cityName: ['武汉市', '杭州市'][i % 2],
          // -1 未设置 0 休息中 1 接单中
          canPickUp: [1, 1, 0, -1][i % 4],
          // 0 正常 1 冻结
          status: i % 5 === 0 ? 1 : 0,
          certificationTime: `2026-10-${String(10 + i).padStart(
            2,
            '0'
          )} 09:20:00`
        }))
      }
    })
  },
  // 机构（企业）列表
  {
    url: `${BaseTag}/customer/operation/serve-provider/pageQueryAgency`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 9,
        list: Array.from({ length: 9 }, (_, i) => ({
          id: 950 + i,
          name: ['杭州安心家政服务有限公司', '武汉洁净到家服务有限公司'][i % 2],
          phone: `135****${String(4000 + i)}`,
          idNumber: `91330100MA2${String(1000 + i)}XY`,
          cityName: ['武汉市', '杭州市'][i % 2],
          canPickUp: [1, 1, 0, -1][i % 4],
          status: i % 6 === 0 ? 1 : 0,
          certificationTime: `2026-10-${String(12 + i).padStart(
            2,
            '0'
          )} 15:00:00`
        }))
      }
    })
  },
  // 机构认证审核列表
  {
    url: `${BaseTag}/customer/operation/agency-certification-audit/page`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 11,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: 990 + i,
          name: ['杭州安心家政服务有限公司', '武汉洁净到家服务有限公司'][i % 2],
          idNumber: `91330100MA2${String(2000 + i)}XY`,
          legalPersonName: ['周建国', '孙丽娟'][i % 2],
          legalPersonIdCardNo: `3301**********${String(3300 + i)}`,
          businessLicense: DemoPhoto,
          // 0 待审核 1 已审核
          auditStatus: i % 2,
          // 1 待认证 2 认证成功 3 认证失败
          certificationStatus: [1, 2, 3][i % 3],
          rejectReason: i % 3 === 2 ? '营业执照经营范围不含家政服务' : '',
          createTime: `2026-11-${String(2 + i).padStart(2, '0')} 08:30:00`,
          auditorName: i % 2 ? '运营-李四' : '',
          auditTime:
            i % 2 ? `2026-11-${String(3 + i).padStart(2, '0')} 17:00:00` : ''
        }))
      }
    })
  },
  // 异常订单池
  {
    url: `${BaseTag}/orders-manager/operation/orders/exception/page`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 16,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: `XF202611${String(2000 + i)}`,
          serveItemName: ['日常保洁', '深度保洁', '家电清洗', '开荒保洁'][
            i % 4
          ],
          contactsName: ['张女士', '李先生', '王阿姨'][i % 3],
          contactsPhone: `138****${String(5000 + i)}`,
          realPayAmount: (86.5 + i * 12).toFixed(2),
          purNum: (i % 3) + 1,
          serveStartTime: `2026-11-${String(20 + i).padStart(2, '0')} 09:00:00`,
          serveAddress:
            '浙江省杭州市西湖区文三路 XXX 号 XX 小区 X 幢 X 单元 XXX 室',
          // 100 派单中 200 待服务 300 服务中 ...
          ordersStatus: [100, 200, 300, 400][i % 4],
          transferManualTime: `2026-11-${String(21 + i).padStart(
            2,
            '0'
          )} 10:00:00`
        }))
      }
    })
  },
  // 历史订单
  {
    url: `${BaseTag}/orders-history/operation/orders/page`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 32,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: `XF202610${String(3000 + i)}`,
          serveItemName: ['日常保洁', '深度保洁', '家电清洗', '开荒保洁'][
            i % 4
          ],
          placeOrderTime: `2026-10-${String(10 + i).padStart(2, '0')} 10:00:00`,
          serveAddress:
            '浙江省杭州市西湖区文三路 XXX 号 XX 小区 X 幢 X 单元 XXX 室（门禁需提前登记）',
          // 0 待支付 100 派单中 200 待服务 300 服务中 400 待评价 500 订单完成 600 订单取消 700 已关闭
          ordersStatus: [500, 500, 600, 700, 0, 100, 200][i % 7],
          sortTime: `2026-10-${String(11 + i).padStart(2, '0')} 09:00:00`,
          serveProviderStaffName: ['王秀兰', '李国强'][i % 2],
          serveProviderStaffPhone: `137****${String(3000 + i)}`,
          totalAmount: (128 + i * 10).toFixed(2),
          realPayAmount: (118 + i * 10).toFixed(2),
          // 2 未支付 4 已支付：按订单状态派生，只有待支付(0)才是未支付
          payStatus: [500, 500, 600, 700, 0, 100, 200][i % 7] === 0 ? 2 : 4,
          // 1 退款中 2 退款成功 3 退款失败
          refundStatus: i % 6 === 0 ? 2 : ''
        }))
      }
    })
  },
  // 售后工单列表
  {
    url: `${BaseTag}/orders-manager/operation/after-sale/tickets/page`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 14,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: 500 + i,
          ticketNo: `AS202611${String(100 + i)}`,
          ordersCode: `XF202611${String(1000 + i)}`,
          title: [
            '退单申请：服务未上门',
            '投诉：阿姨迟到 40 分钟',
            '咨询：能否改约时间'
          ][i % 3],
          // 1 退款 2 投诉 3 咨询
          type: [1, 2, 3][i % 3],
          // 1 待处理 2 处理中 3 已完成
          status: [1, 2, 3][i % 3],
          createTime: `2026-11-${String(18 + i).padStart(2, '0')} 11:30:00`
        }))
      }
    })
  },
  // 参数配置列表
  {
    url: `${BaseTag}/foundations/operation/sys-config/list`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 18,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: 100 + i,
          configKey: [
            'order.cancel.before.minutes',
            'order.dispatch.auto.enabled',
            'settlement.commission.rate'
          ][i % 3],
          nameCn: ['下单后取消时限', '自动派单开关', '平台佣金比例'][i % 3],
          value: ['30', 'true', '0.1'][i % 3],
          valueType: ['int', 'boolean', 'decimal'][i % 3],
          unit: ['分钟', '', '%'][i % 3],
          description:
            '用户下单后允许免费取消的时间窗口，超过后需走售后工单流程；该配置仅作用于新订单，存量订单按原值执行',
          // 1 启用 0 停用
          status: i % 4 === 0 ? 0 : 1,
          updateTime: `2026-11-${String(10 + i).padStart(2, '0')} 12:00:00`
        }))
      }
    })
  },
  // 敏感词列表
  {
    url: `${BaseTag}/foundations/operation/sensitive-word/list`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 12,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: 200 + i,
          word: ['垃圾服务', '骗子', '退款黑店', '差评威胁'][i % 4],
          remark: ['客服质检重点关注', '评价自动隐藏', ''][i % 3],
          createTime: `2026-11-${String(1 + i).padStart(2, '0')} 09:00:00`,
          updateTime: `2026-11-${String(2 + i).padStart(2, '0')} 09:00:00`
        }))
      }
    })
  },
  // 服务人员认证审核列表
  {
    url: `${BaseTag}/customer/operation/worker-certification-audit/page`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 10,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: 300 + i,
          name: ['王秀兰', '李建国', '张美玲'][i % 3],
          idCardNo: `4201${String(19900101 + i * 37)}${1000 + i}`,
          frontImg: DemoPhoto,
          backImg: DemoPhoto,
          certificationMaterial: DemoPhoto,
          // 0 待审核 1 已审核
          auditStatus: i % 3 === 0 ? 0 : 1,
          // 1 待认证 2 认证成功 3 认证失败
          certificationStatus: [1, 2, 3][i % 3],
          rejectReason: i % 3 === 0 ? '' : '身份证照片模糊，请重新上传清晰原件',
          createTime: `2026-11-${String(3 + i).padStart(2, '0')} 10:20:00`,
          auditorName: i % 3 === 0 ? '' : '李四',
          auditTime:
            i % 3 === 0
              ? ''
              : `2026-11-${String(4 + i).padStart(2, '0')} 15:30:00`
        }))
      }
    })
  },
  // 服务项列表
  {
    url: `${BaseTag}/foundations/operation/serve-item/page`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        total: 10,
        list: Array.from({ length: 10 }, (_, i) => ({
          id: 400 + i,
          code: `SI20261${String(100 + i)}`,
          name: ['日常保洁 2 小时', '深度保洁 3 小时', '家电清洗（挂机）'][
            i % 3
          ],
          serveTypeIcon: DemoPhoto,
          img: DemoPhoto,
          referencePrice: [128, 268, 159][i % 3],
          serveTypeName: ['日常保洁', '深度保洁', '家电清洗'][i % 3],
          description:
            '标准上门服务，含地面清扫、台面擦拭、厨卫深度清洁；超出 80 平米按面积加收，具体以师傅到场评估为准',
          sortNum: 10 + i,
          // 0 草稿 1 禁用 2 启用
          activeStatus: i % 3,
          updateTime: `2026-11-${String(5 + i).padStart(2, '0')} 16:40:00`
        }))
      }
    })
  }
] as MockMethod[]
