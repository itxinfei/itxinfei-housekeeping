import { MockMethod } from 'vite-plugin-mock'
import Mock from 'mockjs'

const BaseTag = '/api'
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
          ordersStatus: [100, 200, 300, 400, 500, 600, 700][i % 7],
          serveStartTime: `2026-11-${String(12 + i).padStart(2, '0')} 09:00:00`,
          contactsName: ['张女士', '李先生', '王阿姨', '赵先生'][i % 4],
          contactsPhone: `138****${String(1000 + i)}`,
          totalAmount: (88 + i * 10).toFixed(2),
          realPayAmount: (86.5 + i * 10).toFixed(2),
          payStatus: i % 3 === 0 ? 2 : 4,
          refundStatus: i % 5 === 0 ? 2 : ''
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
          remark: ['日常保洁订单', '深度保洁订单', '用户取消退款', '平台补贴', '券分摊', '人工调整'][i],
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
  }
] as MockMethod[]
