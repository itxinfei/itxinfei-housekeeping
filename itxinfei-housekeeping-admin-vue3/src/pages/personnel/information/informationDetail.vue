<!-- 服务人员信息 -->
<template>
  <div class="topBox bg-wt">
    <div class="title">基本信息</div>
    <div class="body">
      <div class="right">
        <div class="card">
          <div class="leftBox">
            <div class="tag">
              <div class="label">真实姓名</div>
              <div class="content">{{ formData.name }}</div>
            </div>
          </div>
          <div class="rightBox">
            <div class="tag">
              <div class="label">登录账号</div>
              <div class="content">
                {{ formData.phone ? formData.phone : '-' }}
              </div>
            </div>
          </div>
        </div>
        <div class="card">
          <div class="leftBox">
            <div class="tag">
              <div class="label">服务分类</div>
              <div class="content">
                {{ formData.serveTypes ? formData.serveTypes : '-' }}
              </div>
            </div>
          </div>
          <div class="rightBox">
            <div class="tag">
              <div class="label">服务技能</div>
              <div class="content">
                {{ formData.serveSkills ? formData.serveSkills : '-' }}
              </div>
            </div>
          </div>
        </div>
        <div class="card">
          <div class="leftBox">
            <div class="tag">
              <div class="label">服务城市</div>
              <div class="content">
                {{ formData.cityName ? formData.cityName : '-' }}
              </div>
            </div>
          </div>
          <div class="rightBox">
            <div class="tag">
              <div class="label">服务地址</div>
              <div class="content">
                {{ formData.intentionScope ? formData.intentionScope : '-' }}
              </div>
            </div>
          </div>
        </div>
        <div class="card">
          <div class="leftBox">
            <div class="tag">
              <div class="label">接单状态</div>
              <div
                class="content status-dot"
                :class="`status-dot-${formData.canPickUp + 1}`"
              >
                {{
                  formData.canPickUp === -1
                    ? '未设置'
                    : formData.canPickUp === 0
                    ? '休息中'
                    : '接单中'
                }}
              </div>
            </div>
          </div>
          <div class="rightBox">
            <div class="tag">
              <div class="label">综合评分</div>
              <div class="content">
                {{ formData.score ? formData.score + '分' : '-' }}
              </div>
            </div>
          </div>
        </div>
        <div class="card">
          <div class="leftBox">
            <div class="tag">
              <div class="label">账号状态</div>
              <div
                class="content status-dot"
                :class="`status-dot-${formData.status === 0 ? 2 : 1}`"
              >
                {{ formData.status === 0 ? '正常' : '冻结' }}
              </div>
            </div>
          </div>
          <div class="rightBox">
            <div class="tag">
              <div class="label">认证时间</div>
              <div class="content">
                {{
                  formatDateTimeToDateTimeString(
                    new Date(formData.certificationTime)
                  )
                    ? formatDateTimeToDateTimeString(
                        new Date(formData.certificationTime)
                      )
                    : '-'
                }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
  <div class="bodyBox bg-wt">
    <switchBar
      :data="tableBar"
      :current-id="currentId"
      @changeId="changeId"
    ></switchBar>
    <!-- 认证信息 -->
    <div v-if="isActive === 1" class="authentication">
      <div class="leftBox">
        <div class="authTag">
          <div class="authLabel">真实姓名</div>
          <div class="authContent">
            {{ authData.name ? authData.name : '-' }}
          </div>
        </div>
        <div class="authImgBox">
          <div class="authImgTag">
            <div class="authLabel">身份证人像照片</div>
            <t-image-viewer
              v-if="authData.frontImg"
              :images="[authData.frontImg]"
            >
              <template #trigger="{ open }">
                <div class="tdesign-demo-image-viewer__ui-image">
                  <img
                    alt="test"
                    :src="authData.frontImg"
                    class="tdesign-demo-image-viewer__ui-image--img"
                  />
                  <div
                    class="tdesign-demo-image-viewer__ui-image--hover"
                    @click="open"
                  >
                    <span>
                      <ZoomInIcon size="1.8em" />
                    </span>
                  </div>
                </div>
              </template>
            </t-image-viewer>
            <div v-else>-</div>
          </div>
        </div>
        <div class="authImgBox">
          <div class="authImgTag">
            <div class="authLabel">证件资料</div>
            <t-image-viewer :images="[authData.certificationMaterial]">
              <template #trigger="{ open }">
                <div class="tdesign-demo-image-viewer__ui-image">
                  <img
                    alt="test"
                    :src="authData.certificationMaterial"
                    class="tdesign-demo-image-viewer__ui-image--img"
                  />
                  <div
                    class="tdesign-demo-image-viewer__ui-image--hover"
                    @click="open"
                  >
                    <span>
                      <ZoomInIcon size="1.8em" />
                    </span>
                  </div>
                </div>
              </template>
            </t-image-viewer>
          </div>
        </div>
      </div>
      <div class="rightBox">
        <div class="authTag">
          <div class="authLabel">身份证号</div>
          <div class="authContent">{{ authData.idCardNo }}</div>
        </div>
        <div class="authImgBox">
          <div class="authImgTag">
            <div class="authLabel">身份证国徽照片</div>
            <t-image-viewer
              v-if="authData.backImg"
              :images="[authData.backImg]"
            >
              <template #trigger="{ open }">
                <div class="tdesign-demo-image-viewer__ui-image">
                  <img
                    alt="test"
                    :src="authData.backImg"
                    class="tdesign-demo-image-viewer__ui-image--img"
                  />
                  <div
                    class="tdesign-demo-image-viewer__ui-image--hover"
                    @click="open"
                  >
                    <span>
                      <ZoomInIcon size="1.8em" />
                    </span>
                  </div>
                </div>
              </template>
            </t-image-viewer>
            <div v-else>-</div>
          </div>
        </div>
      </div>
    </div>
    <!-- end -->
    <!-- 账户信息 -->
    <div v-if="isActive === 2" class="authentication">
      <div class="leftBox">
        <div class="authTag">
          <div class="authLabel">户名</div>
          <div class="authContent">
            {{ accountData.name ? accountData.name : '-' }}
          </div>
        </div>
        <div class="authTag">
          <div class="authLabel">开户行</div>
          <div
            v-if="
              accountData.district || accountData.city || accountData.province
            "
            class="authContent"
          >
            {{
              accountData.province === accountData.city
                ? ''
                : accountData.province
            }}
            {{ accountData.city }} {{ accountData.district }}
          </div>
          <div v-else class="authContent">-</div>
        </div>
        <div class="authTag">
          <div class="authLabel">银行账号</div>
          <div class="authContent">
            {{ accountData.account ? accountData.account : '-' }}
          </div>
        </div>
      </div>
      <div class="rightBox">
        <div class="authTag">
          <div class="authLabel">银行</div>
          <div class="authContent">
            {{ accountData.bankName ? accountData.bankName : '-' }}
          </div>
        </div>
        <div class="authTag">
          <div class="authLabel">网点</div>
          <div class="authContent">
            {{ accountData.branch ? accountData.branch : '-' }}
          </div>
        </div>
        <div class="authImgBox">
          <div class="authImgTag">
            <div class="authLabel">开户证明</div>
            <t-image-viewer
              v-if="accountData.accountCertification"
              :images="[accountData.accountCertification]"
            >
              <template #trigger="{ open }">
                <div class="tdesign-demo-image-viewer__ui-image">
                  <img
                    alt="test"
                    :src="accountData.accountCertification"
                    class="tdesign-demo-image-viewer__ui-image--img"
                  />
                  <div
                    class="tdesign-demo-image-viewer__ui-image--hover"
                    @click="open"
                  >
                    <span>
                      <ZoomInIcon size="1.8em" />
                    </span>
                  </div>
                </div>
              </template>
            </t-image-viewer>
            <div v-else>-</div>
          </div>
        </div>
      </div>
    </div>
    <!-- end -->
    <tableList
      v-show="isActive !== 1 && isActive !== 2"
      :list-data="listData"
      :pagination="pagination"
      :is-active="isActive"
      @onPageChange="handleSortChange"
      @handleSortChange="handleSortChange"
    ></tableList>
  </div>
</template>
<script lang="ts">
export default {
  name: 'UserIndex'
}
</script>
<script setup lang="ts">
import { ref, onMounted, reactive, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ZoomInIcon } from 'tdesign-icons-vue-next'
import { MessagePlugin } from 'tdesign-vue-next'
import switchBar from '@/components/switchBar/switchBartop.vue'
import {
  servicePersonDetail,
  servicePersonAuditDetail,
  servicePersonBankDetail,
  servicePersonData
} from '@/api/service'
import tableList from './components/TableList.vue' // 表格
import { formatDateTimeToDateTimeString } from '@/utils/date'
// 引用正则

const isActive = ref() // 当前选中的tab
const route = useRoute()
const { id } = route.params
const requestServiceData = ref({
  isAsc1: false,
  orderBy1: 'realServeEndTime',
  pageNo: 1,
  pageSize: 10,
  serveProviderId: id,
  userType: 2
})
const formData = ref({
  name: '',
  serveTypes: '',
  cityName: '',
  canPickUp: null,
  status: null,
  accountLockReason: '',
  phone: '',
  serveSkills: '',
  serveAddress: '',
  score: '',
  certificationTime: '',
  intentionScope: ''
})
// 服务人员请求数据
const listData = ref([]) // 表格数据
const pagination = reactive({
  defaultPageSize: 10,
  total: 0,
  defaultCurrent: 1 // 默认当前页
}) // 分页数据
// 认证信息
const authData = ref({
  name: '',
  idCardNo: '',
  frontImg: '',
  backImg: '',
  certificationMaterial: ''
})
// 账户信息
const accountData = ref({
  name: '',
  province: '',
  city: '',
  district: '',
  bankName: '',
  branch: '',
  account: '',
  accountCertification: ''
})
const currentId = ref() // 当前选中的id
const tableBar = ref([
  {
    id: 1,
    name: '认证信息'
  },
  {
    id: 2,
    name: '账户信息'
  },
  {
    id: 3,
    name: '服务数据'
  }
])

// 生命周期
onMounted(() => {
  isActive.value = 1
  if (id) {
    getData(id)
    getAuthData(id)
  }
})
watch(
  () => route.query,
  () => {
    isActive.value = 1
    currentId.value = 1
    if (id) {
      getData(id)
      getAuthData(id)
    }
  }
)
// 获取接口数据
const getData = async (val) => {
  await servicePersonDetail(val).then((res) => {
    if (res.code === 200) {
      formData.value = res.data
    } else {
      MessagePlugin.error(res.msg)
    }
  })
}
// 获取认证信息
const getAuthData = async (val) => {
  await servicePersonAuditDetail(val).then((res) => {
    if (res.code === 200) {
      authData.value = res.data
    } else {
      MessagePlugin.error(res.msg)
    }
  })
}
// 获取账户信息
const getAccountData = async (val) => {
  await servicePersonBankDetail(val).then((res) => {
    if (res.code === 200) {
      accountData.value = res.data
    } else {
      MessagePlugin.error(res.msg)
    }
  })
}
// 翻页
const handleSortChange = (val) => {
  pagination.defaultCurrent = val.defaultCurrent
  requestServiceData.value.pageSize = val.defaultPageSize
  requestServiceData.value.pageNo = val.defaultCurrent
  serviceData()
}
// 切换tab
const changeId = (val) => {
  isActive.value = val
  currentId.value = val
  // 用switch代替if判断，当val===1时，执行getAuthData
  switch (val) {
    case 1:
      getAuthData(id)
      break
    case 2:
      getAccountData(id)
      break
    case 3:
      serviceData()
      break
    default:
      break
  }
}
// 服务数据
const serviceData = async () => {
  await servicePersonData(requestServiceData.value).then((res) => {
    if (res.code === 200) {
      listData.value = res.data.list
      pagination.total = Number(res.data.total)
    } else {
      MessagePlugin.error(res.msg)
    }
  })
}
</script>

<style lang="less" scoped>
.topBox {
  padding: var(--space-4) var(--space-4);
  margin-bottom: var(--space-4);
  .title {
    font-size: var(--font-lg);
    font-weight: 600;
    color: var(--color-bk1);
    margin-bottom: var(--space-6);
  }
  .body {
    display: flex;
    .left {
      margin-right: var(--space-6);
      img {
        width: 70px;
        height: 70px;
        border-radius: 50%;
      }
    }
    .right {
      width: 100%;

      .card {
        display: flex;
        margin-bottom: var(--space-6);
        &:last-child {
          margin-bottom: var(--space-1);
        }
      }
      .leftBox,
      .rightBox {
        width: 50%;
        padding-left: var(--space-4);
        .tag {
          display: flex;

          .label {
            width: 72px;
            min-width: 72px;
            height: 20px;
            font-weight: 400;
            font-size: var(--font-base);
            color: var(--color-bk3);
            margin-right: var(--space-3);
            letter-spacing: 0;
            text-align: justify;
          }
          .content {
            flex: 1;
            font-weight: 400;
            font-size: var(--font-base);
            color: var(--color-bk1);
            letter-spacing: 0;
            text-align: justify;
          }
        }
      }
      .leftBox {
        padding-left: 0;
      }
    }
  }
}
.bodyBox {
  padding: var(--space-5) var(--space-4) var(--space-6) var(--space-4);
  :deep(.headBox) {
    padding-bottom: var(--space-3);
    margin-bottom: 19.5px;
    // tab
    .sw-box {
      .title {
        padding-left: 3px;
        padding-right: 3px;
        margin-right: 36px;
      }
      .line {
        padding-left: 3px;
        padding-right: 3px;
        &::before {
          bottom: -12px;
        }
      }
    }
  }
  .authentication {
    padding-top: var(--space-4);
    display: flex;
    padding-left: 26px;
    // 宽占满容器
    .leftBox,
    .rightBox {
      width: 50%;
    }
    .authTag {
      display: flex;
      margin-bottom: var(--space-6);
      .authLabel {
        width: 122px;
        margin-right: 25px;
        color: var(--color-bk3);
      }
      .authContent {
        color: var(--color-bk1);
      }
    }
    .authImgBox {
      .authImgTag {
        width: 48%;
        margin-bottom: 27.5px;
        display: flex;
        &:last-child {
          margin-bottom: 0;
        }
        .authLabel {
          margin-bottom: 25px;
          width: 122px;
          margin-right: 25px;
          color: var(--color-bk3);
        }
        .tdesign-demo-image-viewer__ui-image {
          width: 60px;
          height: 60px;
          margin-bottom: var(--space-6);
          background: var(--color-white);
          border: 1px solid var(--line);
        }
      }
    }
  }
  :deep(.tableBoxs) {
    margin: 0;
  }
}
</style>
