# 预见猿份 云岚到家项目 安装配置-OSS配置文档 - yjoffer.com

> 来源：https://yjoffer.com/yunlan/setup_oss/setup_oss.html

# OSS配置文档 [​](#OSS配置文档)

## 注册阿里云账号 [​](#注册阿里云账号)

<https://www.aliyun.com/>

![](https://yjoffer.com/assets/img_01.C-PoCKrw.png)

注册成功登录阿里云。

## 配置bucket [​](#配置bucket)

进入控制台：

![](https://yjoffer.com/assets/img_02.CO7RgTLh.png)

搜索OSS

![](https://yjoffer.com/assets/img_03.CL3mc1Xr.png)

点击上图中控制台"对象存储OSS"，立即创建Bucket:

![](https://yjoffer.com/assets/img_04.DofGy3G2.png)

点击"立即创建"，填写bucket的信息，如下图：

注意：Bucket名称不能重复，除了Bucket外其它项目按下图填写

![](https://yjoffer.com/assets/img_05.DBE5eTE3.png)

点击"确定":

![](https://yjoffer.com/assets/img_06.C4adSkvI.png)

点击"进入Bucket"，到此Bucket创建成功

![](https://yjoffer.com/assets/img_07.DJsdgxIh.png)

## 获取访问凭证 [​](#获取访问凭证)

鼠标移动到右上角头像处，如下图：

![](https://yjoffer.com/assets/img_08.BMnf9_PW.png)

点击"AccessKey管理"，如下图：

![](https://yjoffer.com/assets/img_09.DlmfmOue.png)

点击"创建AccessKey",进行安装验证，如下图，选择手机号验证。

![](https://yjoffer.com/assets/img_10.BeBxVxNu.png)

验证成功，创建AccessKey成功，如下图：

![](https://yjoffer.com/assets/img_11._n3Jsq-m.png)

点击"复制"，将AccessKey ID和密钥保存好，稍后使用。

**到此拿到了两个参数：accessKeyId和accessKeySecret。**

重新进入OSS控制台，进入Bucket列表，如下图：

![](https://yjoffer.com/assets/img_12.Bs0dMQsM.png)

点击创建的Bucket

![](https://yjoffer.com/assets/img_13.C1krgKab.png)

进入概览

![](https://yjoffer.com/assets/img_14.CUp5W1t-.png)

复制Bucket名称此时拿到了bucket参数，如下图：

![](https://yjoffer.com/assets/img_15.DnwRKTK_.png)

在本页面下方复制外网访问域名，此时拿到了endpoint参数。

![](https://yjoffer.com/assets/img_16.D5EyUz7R.png)

**到此我们共拿到了四个参数：**

```
**endpoint: 外网访问域名**

**accessKeyId: 访问key**

**accessKeySecret: 密钥**

**bucketName: 桶的名称**
```

## 在nacos配置 [​](#在nacos配置)

进入nacos在jzo2o-publics.ymal中配置上边拿到四个参数：

![](https://yjoffer.com/assets/img_17.DucnwWg6.png)

---
