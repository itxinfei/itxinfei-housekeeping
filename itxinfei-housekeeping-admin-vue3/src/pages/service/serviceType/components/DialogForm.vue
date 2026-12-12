<!-- 新增编辑服务类型弹窗（复用 baseDialogForm） -->
<template>
  <base-dialog-form
    :visible="visible"
    :title="title"
    :label-width="110"
    :data="formData"
    :rules="rules"
    submit-text="保存"
    :auto-close="false"
    :clone-data="false"
    @close="onClickCloseBtn"
    @submit="onSubmit"
  >
    <template #default="{ formData: fd }">
      <t-form-item label="服务类型：" name="name">
        <t-input
          v-model="fd.name"
          class="wt-400"
          placeholder="请输入类型名称"
          clearable
        />
      </t-form-item>
      <t-form-item label="排序：" name="sortNum">
        <t-input-number
          v-model="fd.sortNum"
          theme="column"
          :min="1"
          class="wt-400"
          placeholder="请输入数字"
        />
      </t-form-item>
      <t-form-item label="服务类型图标：" name="serveTypeIcon">
        <t-upload
          ref="uploadRef1"
          v-model="fd.serveTypeIcon"
          action="/api/publics/storage/upload"
          :is-batch-upload="true"
          tips="请上传png格式图片，尺寸：126*126px，在400k以内"
          theme="image"
          accept="image/*"
          :size-limit="10240"
          class="wt-400"
          :headers="{ Authorization: token }"
          :allow-upload-duplicate-file="true"
          @validate="onValidate"
          @fail="handleFail"
          @success="(e) => handleSuccess(e, 1, fd)"
        />
      </t-form-item>
      <t-form-item label="服务类型图片：" name="img">
        <t-upload
          ref="uploadRef2"
          v-model="fd.img"
          action="/api/publics/storage/upload"
          :is-batch-upload="true"
          class="wt-400"
          :headers="{ Authorization: token }"
          :size-limit="10240"
          tips="请上传png格式图片，尺寸：532*200px，在800k以内"
          theme="image"
          accept="image/*"
          :allow-upload-duplicate-file="true"
          @success="(e) => handleSuccess(e, 2, fd)"
          @validate="onValidate"
          @fail="handleFail"
        />
      </t-form-item>
    </template>
  </base-dialog-form>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { validateNum, validateText5 } from '@/utils/validate'
import BaseDialogForm from '@/components/baseDialogForm/index.vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  data: {
    type: Object,
    default: () => {
      return {}
    }
  },
  title: {
    type: String,
    default: '新建产品'
  }
})
const emit: Function = defineEmits(['handleClose', 'fetchData', 'handleSubmit'])
// 表单数据
const formData = ref<any>({
  name: '',
  sortNum: '',
  img: [],
  serveTypeIcon: []
})
const token = localStorage.getItem('xzb')
// 提交表单（接口成功后由父组件调用 onClickCloseBtn 关闭）
const onSubmit = (data: Record<string, any>) => {
  emit('handleSubmit', data)
}
const handleSuccess = (params: any, id: number, fd: any) => {
  if (id === 1) {
    fd.serveTypeIcon[0].url = params.response.data.url
  } else {
    fd.img[0].url = params.response.data.url
  }
}
// 关闭弹窗（父组件把 visible 置 false 后，弹窗容器同步关闭）
const onClickCloseBtn = () => {
  emit('handleClose')
}
// 打开时把接口返回的图片地址包装成上传组件需要的结构
watch(
  () => props.visible,
  () => {
    const data = JSON.parse(JSON.stringify(props.data))
    if (data.img) {
      formData.value.name = data.name
      formData.value.sortNum = data.sortNum
      formData.value.img = [{ url: data.img }]
      formData.value.serveTypeIcon = [{ url: data.serveTypeIcon }]
    }
  }
)
// 上传图片失败
const handleFail = () => {
  MessagePlugin.error('文件上传失败')
}
// 超过大小或者文件格式错误报错提示
const onValidate = (params) => {
  const { files, type } = params
  const messageMap = {
    FILE_OVER_SIZE_LIMIT: files[0].response.error,
    FILES_OVER_LENGTH_LIMIT: '文件数量超出限制，仅上传未超出数量的文件',
    FILTER_FILE_SAME_NAME: '不允许上传同名文件',
    BEFORE_ALL_FILES_UPLOAD: 'beforeAllFilesUpload 方法拦截了文件',
    CUSTOM_BEFORE_UPLOAD: 'beforeUpload 方法拦截了文件'
  }
  if (messageMap[type]) {
    MessagePlugin.warning(messageMap[type])
  }
}
// 表单校验
const rules = {
  name: [
    {
      required: true,
      message: '请输入名称',
      type: 'error' as const,
      trigger: 'blur' as const
    },
    {
      validator: validateText5,
      message: '分类名称输入不符，请输入2-5个字符',
      type: 'error' as const,
      trigger: 'blur' as const
    }
  ],
  sortNum: [
    {
      required: true,
      message: '请输入序号',
      type: 'error' as const,
      trigger: 'blur' as const
    },
    {
      validator: validateNum,
      message: '请输入正确格式的序号，0-999',
      type: 'error' as const,
      trigger: 'change' as const
    },
    {
      validator: validateNum,
      message: '请输入正确格式的序号，0-999',
      type: 'error' as const,
      trigger: 'blur' as const
    }
  ],
  img: [
    {
      required: true,
      message: '请上传图片',
      type: 'error' as const,
      trigger: 'blur' as const
    }
  ],
  serveTypeIcon: [
    {
      required: true,
      message: '请上传图片',
      type: 'error' as const,
      trigger: 'blur' as const
    }
  ]
}
defineExpose({
  onClickCloseBtn
})
</script>
<style lang="less" scoped>
.wt-400 {
  width: 400px;
}

:deep(.t-upload) {
  display: flex;
  align-items: center;

  .t-upload__tips {
    margin-left: var(--space-5);
    width: 227px;
    height: 40px;
    margin-top: 0;
  }
}

:deep(.t-upload__card-name) {
  width: 120px;
}

:deep(.t-input-number.t-is-controls-right) {
  .t-input-number__decrease,
  .t-input-number__increase {
    opacity: 1;
    visibility: inherit;
  }
}
</style>
