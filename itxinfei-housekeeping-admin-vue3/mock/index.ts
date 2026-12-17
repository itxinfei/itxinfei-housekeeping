import { MockMethod } from 'vite-plugin-mock'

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
  // 账号登录（itxinfei-housekeeping foundations）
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
          serveItemName: ['空调维修', '水电维修', '管道疏通', '家电清洗'][
            i % 4
          ],
          createTime: `2026-11-${String(10 + i).padStart(2, '0')} 10:2${i}:00`,
          serveAddress:
            '浙江省杭州市西湖区文三路 XXX 号 XX 小区 X 幢 X 单元 XXX 室',
          ordersStatus: [100, 0, 300, 400, 500, 600, 700][i % 7],
          // -1 未设置 0 休息中 1 接单中
          canPickUp: [1, 1, 0, -1][i % 4],
          distance: (1 + i * 0.8).toFixed(1),
          serveProviderStaffName: ['王建国', '李志强', '张师傅'][i % 3],
          serveProviderStaffPhone: `139****${String(2000 + i)}`,
          serveProviderName: [
            '杭州速达家电维修服务有限公司',
            '武汉捷修上门维修服务有限公司'
          ][i % 2],
          // 0 未超时 1 已超时转人工
          isTransferManual: i % 4 === 0 ? 1 : 0,
          serveStartTime: `2026-11-${String(12 + i).padStart(2, '0')} 09:00:00`,
          contactsName: ['张女士', '李先生', '王师傅', '赵先生'][i % 4],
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
            '空调维修订单',
            '水电维修订单',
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
          nickname: ['张*女士', '李先生', '王*师傅', '赵先生'][i % 4],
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
          name: ['新客立减券', '满 100 减 20 元', '家电维修 9 折券'][i % 3],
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
          name: ['空调清洗 10 次卡', '水电检修 5 次卡', '家电维修 3 次卡'][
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
            '师傅很专业，空调清洗后制冷明显变好，下次还找他 😀',
            '迟到二十分钟，也没有提前打电话说明，体验一般',
            '维修很细致，漏水点处理完没有再漏，好评 👍👍',
            '价格透明，干活利索，整体满意'
          ][i % 4],
          targetName: ['空调维修 · 王师傅', '水电维修 · 李师傅'][i % 2],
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
          name: ['家电维修', '水电维修', '管道疏通', '家具维修'][i % 4],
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
            '空调维修 2 小时',
            '水电维修 4 小时',
            '油烟机清洗',
            '管道疏通'
          ][i % 4],
          serveTypeIcon: DemoPhoto,
          img: DemoPhoto,
          referencePrice: [88, 268, 158, 388][i % 4],
          serveTypeName: ['家电维修', '水电维修', '家电清洗', '管道疏通'][
            i % 4
          ],
          description:
            '含上门检测、常见故障维修与配件更换，不含高空作业与大件配件费用，节假日价格另计',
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
          name: ['王建国', '李志强', '张桂芳', '陈志强'][i % 4],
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
          name: ['杭州速达家电维修服务有限公司', '武汉捷修上门维修服务有限公司'][i % 2],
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
          name: ['杭州速达家电维修服务有限公司', '武汉捷修上门维修服务有限公司'][i % 2],
          idNumber: `91330100MA2${String(2000 + i)}XY`,
          legalPersonName: ['周建国', '孙丽娟'][i % 2],
          legalPersonIdCardNo: `3301**********${String(3300 + i)}`,
          businessLicense: DemoPhoto,
          // 0 待审核 1 已审核
          auditStatus: i % 2,
          // 1 待认证 2 认证成功 3 认证失败
          certificationStatus: [1, 2, 3][i % 3],
          rejectReason: i % 3 === 2 ? '营业执照经营范围不含家用电器维修服务' : '',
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
          serveItemName: ['空调维修', '水电维修', '管道疏通', '家电清洗'][
            i % 4
          ],
          contactsName: ['张女士', '李先生', '王师傅'][i % 3],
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
          serveItemName: ['空调维修', '水电维修', '管道疏通', '家电清洗'][
            i % 4
          ],
          placeOrderTime: `2026-10-${String(10 + i).padStart(2, '0')} 10:00:00`,
          serveAddress:
            '浙江省杭州市西湖区文三路 XXX 号 XX 小区 X 幢 X 单元 XXX 室（门禁需提前登记）',
          // 0 待支付 100 派单中 200 待服务 300 服务中 400 待评价 500 订单完成 600 订单取消 700 已关闭
          ordersStatus: [500, 500, 600, 700, 0, 100, 200][i % 7],
          sortTime: `2026-10-${String(11 + i).padStart(2, '0')} 09:00:00`,
          serveProviderStaffName: ['王建国', '李志强'][i % 2],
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
            '退单申请：师傅未上门',
            '投诉：维修师傅迟到 40 分钟',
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
          name: ['王建国', '李志强', '张师傅'][i % 3],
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
          name: ['空调维修 2 小时', '水电维修 3 小时', '家电清洗（挂机）'][
            i % 3
          ],
          serveTypeIcon: DemoPhoto,
          img: DemoPhoto,
          referencePrice: [128, 268, 159][i % 3],
          serveTypeName: ['家电维修', '水电维修', '家电清洗'][i % 3],
          description:
            '标准上门维修，含故障检测、常见部件更换与调试；超出常规配件或高空作业另行报价，具体以师傅到场检测为准',
          sortNum: 10 + i,
          // 0 草稿 1 禁用 2 启用
          activeStatus: i % 3,
          updateTime: `2026-11-${String(5 + i).padStart(2, '0')} 16:40:00`
        }))
      }
    })
  },
  // 运营看板首页汇总（OP-DASH-001）：前端 overviewCards 读这 8 个字段，缺 mock 会整排显示「—」
  {
    url: `${BaseTag}/orders-manager/operation/orders/dashboard-summary`,
    method: 'get',
    response: () => ({
      code: 200,
      msg: 'ok',
      data: {
        todayOrderCount: 128,
        todayGmv: 15680.5,
        pendingAcceptCount: 7,
        overTimeCount: { total: 3, noPay: 1, noServe: 2 },
        pendingCertCount: 5,
        refundFailCount: 2,
        activeProviderCount: 64,
        badReviewPendingCount: 4
      }
    })
  },
  // 兜底（必须放在最后，已定义的接口优先命中）：
  // 未实现的查询返回空数据，避免整页报错；写操作一律拒绝，
  // 防止本地演示时穿透 vite proxy 打到 localhost:11500 真实网关产生真实变更
  {
    url: /^\/api\/.*/,
    method: 'post',
    response: () => ({ code: 501, msg: '演示环境不执行写操作', data: null })
  },
  {
    url: /^\/api\/.*/,
    method: 'put',
    response: () => ({ code: 501, msg: '演示环境不执行写操作', data: null })
  },
  {
    url: /^\/api\/.*/,
    method: 'delete',
    response: () => ({ code: 501, msg: '演示环境不执行写操作', data: null })
  },
  {
    url: /^\/api\/.*/,
    response: () => ({ code: 200, msg: 'ok', data: null })
  }
] as MockMethod[]
