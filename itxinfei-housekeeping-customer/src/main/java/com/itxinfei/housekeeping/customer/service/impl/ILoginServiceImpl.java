package com.itxinfei.housekeeping.customer.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.itxinfei.housekeeping.api.publics.SmsCodeApi;
import com.itxinfei.housekeeping.api.publics.WechatApi;
import com.itxinfei.housekeeping.api.publics.dto.response.OpenIdResDTO;
import com.itxinfei.housekeeping.common.constants.CommonStatusConstants;
import com.itxinfei.housekeeping.common.constants.ErrorInfo;
import com.itxinfei.housekeeping.common.constants.SaTokenConstants;
import com.itxinfei.housekeeping.common.constants.UserType;
import com.itxinfei.housekeeping.common.enums.SmsBussinessTypeEnum;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.expcetions.CommonException;
import com.itxinfei.housekeeping.common.model.CurrentUserInfo;
import com.itxinfei.housekeeping.common.utils.StringUtils;
import com.itxinfei.housekeeping.customer.model.domain.CommonUser;
import com.itxinfei.housekeeping.customer.model.domain.ServeProvider;
import com.itxinfei.housekeeping.customer.model.dto.request.LoginForCustomerReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.request.LoginForWorkReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.LoginResDTO;
import com.itxinfei.housekeeping.customer.service.ICommonUserService;
import com.itxinfei.housekeeping.customer.service.ILoginService;
import com.itxinfei.housekeeping.customer.service.IServeProviderService;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

@Service
public class ILoginServiceImpl implements ILoginService {

    /**
     * 开发环境专用登录 code：H5/浏览器拿不到微信 code，用固定 openId 直接建/查 C 端用户。
     * 仅在 dev/test profile 下生效，prod 走正常微信换 openId。
     */
    private static final String DEV_LOGIN_CODE = "__DEV_WX_CODE__";

    private static final String DEV_OPEN_ID = "dev-open-id-c-user";

    @Resource
    private Environment environment;

    @Resource
    private ICommonUserService commonUserService;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private IServeProviderService serveProviderService;
    @Resource
    private WechatApi wechatApi;
    @Resource
    private SmsCodeApi smsCodeApi;



    @Override
    public LoginResDTO loginForPassword(LoginForWorkReqDTO loginForWorkReqDTO) {
        // 1.数据校验
        if(StringUtils.isEmpty(loginForWorkReqDTO.getPassword())) {
            throw new BadRequestException("请输入密码");
        }

        // 2.登录校验
        // 2.1.根据手机号和用户类型获取服务人员或机构信息
        ServeProvider serveProvider = serveProviderService.findByPhoneAndType(loginForWorkReqDTO.getPhone(), loginForWorkReqDTO.getUserType());
        // 账号禁用校验
        if(serveProvider != null && CommonStatusConstants.USER_STATUS_FREEZE == serveProvider.getStatus()) {
            throw new CommonException(ErrorInfo.Code.ACCOUNT_FREEZED, serveProvider.getAccountLockReason());
        }
        //密码校验
        if(serveProvider == null || !passwordEncoder.matches(loginForWorkReqDTO.getPassword(), serveProvider.getPassword())){
            throw new BadRequestException("账号或密码错误，请重新输入");
        }


        // 3.生成登录token
        String token = login(serveProvider.getId(), serveProvider.getName(), serveProvider.getAvatar(), loginForWorkReqDTO.getUserType());
        return new LoginResDTO(token);

    }

    @Override
    public LoginResDTO loginForVerify(LoginForWorkReqDTO loginForWorkReqDTO) {

        // 数据校验
        if(StringUtils.isEmpty(loginForWorkReqDTO.getVeriryCode())){
            throw new BadRequestException("验证码错误，请重新获取");
        }
        // 远程调用publics服务校验验证码是否正确
        boolean verifyResult = smsCodeApi.verify(loginForWorkReqDTO.getPhone(), SmsBussinessTypeEnum.SERVE_STAFF_LOGIN, loginForWorkReqDTO.getVeriryCode()).getIsSuccess();
        if(!verifyResult) {
            throw new BadRequestException("验证码错误，请重新获取");
        }
        // 登录校验
        // 根据手机号和用户类型获取服务人员或机构信息
        ServeProvider serveProvider = serveProviderService.findByPhoneAndType(loginForWorkReqDTO.getPhone(), loginForWorkReqDTO.getUserType());
        // 账号禁用校验
        if(serveProvider != null && CommonStatusConstants.USER_STATUS_FREEZE == serveProvider.getStatus()) {
            throw new CommonException(ErrorInfo.Code.ACCOUNT_FREEZED, serveProvider.getAccountLockReason());
        }
        // 自动注册
        if(serveProvider == null) {
            serveProvider = serveProviderService.add(loginForWorkReqDTO.getPhone(), UserType.WORKER, null);
        }

        // 生成登录token
        String token = login(serveProvider.getId(), serveProvider.getName(), serveProvider.getAvatar(), loginForWorkReqDTO.getUserType());
        return new LoginResDTO(token);
    }

    @Override
    public LoginResDTO loginForCommonUser(LoginForCustomerReqDTO loginForCustomerReqDTO) {
        // code换openId；dev/test 下允许用约定 code 走固定测试账号（前端 H5 联调用）
        String openId;
        if (isDevProfile() && DEV_LOGIN_CODE.equals(loginForCustomerReqDTO.getCode())) {
            openId = DEV_OPEN_ID;
        } else {
            OpenIdResDTO openIdResDTO = wechatApi.getOpenId(loginForCustomerReqDTO.getCode());
            if (ObjectUtil.isEmpty(openIdResDTO) || ObjectUtil.isEmpty(openIdResDTO.getOpenId())) {
                // openid申请失败
                throw new CommonException(ErrorInfo.Code.LOGIN_TIMEOUT, ErrorInfo.Msg.REQUEST_FAILD);
            }
            openId = openIdResDTO.getOpenId();
        }
        CommonUser commonUser = commonUserService.findByOpenId(openId);
        //如果未从数据库查到，需要新增数据
        if (ObjectUtil.isEmpty(commonUser)) {
            commonUser = BeanUtil.toBean(loginForCustomerReqDTO, CommonUser.class);
            long snowflakeNextId = IdUtil.getSnowflakeNextId();
            commonUser.setId(snowflakeNextId);
            commonUser.setOpenId(openId);
            commonUser.setNickname("普通用户"+ RandomUtil.randomInt(10000,99999));
            commonUser.setIsDeleted(0);
            commonUserService.save(commonUser);
        }else if(CommonStatusConstants.USER_STATUS_FREEZE == commonUser.getStatus()) {
            // 被冻结
            throw new CommonException(ErrorInfo.Code.ACCOUNT_FREEZED, commonUser.getAccountLockReason());
        }else if(CommonStatusConstants.USER_IS_DELETED == commonUser.getIsDeleted()) {
            // 已注销（CU-AUTH-002）
            throw new BadRequestException("该账号已注销，如有疑问请联系客服");
        }

        //构建token
        String token = login(commonUser.getId(), commonUser.getNickname(), commonUser.getAvatar(), UserType.C_USER);
        return new LoginResDTO(token);
    }

    /**
     * 是否为开发/测试环境（用于放行前端联调专用登录 code）
     *
     * @return true=dev 或 test
     */
    private boolean isDevProfile() {
        return environment.matchesProfiles("dev") || environment.matchesProfiles("test");
    }

    /**
     * sa-token登录并返回token
     *
     * @param id       用户id
     * @param name     用户姓名/昵称
     * @param avatar   头像
     * @param userType 用户类型
     * @return token
     */
    private String login(Long id, String name, String avatar, Integer userType) {
        CurrentUserInfo currentUserInfo = new CurrentUserInfo(id, name, avatar, userType);
        StpUtil.login(currentUserInfo.getUserType() + SaTokenConstants.LOGIN_ID_SEPARATOR + currentUserInfo.getId());
        StpUtil.getSession().set(SaTokenConstants.SESSION_USER_INFO_KEY, currentUserInfo);
        return StpUtil.getTokenValue();
    }
}
