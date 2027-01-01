package com.itxinfei.housekeeping.customer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.ObjectUtil;
import com.itxinfei.housekeeping.api.customer.dto.request.InstitutionStaffAddReqDTO;
import com.itxinfei.housekeeping.api.customer.dto.request.InstitutionStaffPageQueryReqDTO;
import com.itxinfei.housekeeping.api.customer.dto.response.InstitutionStaffResDTO;
import com.itxinfei.housekeeping.api.orders.OrdersServeApi;
import com.itxinfei.housekeeping.api.orders.dto.response.InstitutionStaffServeCountResDTO;
import com.itxinfei.housekeeping.common.expcetions.BadRequestException;
import com.itxinfei.housekeeping.common.expcetions.ForbiddenOperationException;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.utils.BeanUtils;
import com.itxinfei.housekeeping.common.utils.StringUtils;
import com.itxinfei.housekeeping.customer.mapper.InstitutionStaffMapper;
import com.itxinfei.housekeeping.customer.model.domain.InstitutionStaff;
import com.itxinfei.housekeeping.customer.model.dto.request.InstitutionStaffUpsertReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.InstitutionStaffSimpleResDTO;
import com.itxinfei.housekeeping.customer.service.IInstitutionStaffService;
import com.itxinfei.housekeeping.mvc.utils.UserContext;
import com.itxinfei.housekeeping.mysql.utils.PageUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * <p>
 * 机构下属服务人员 服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-07-18
 */
@Service
public class InstitutionStaffServiceImpl extends ServiceImpl<InstitutionStaffMapper, InstitutionStaff> implements IInstitutionStaffService {

    /** 中国大陆手机号：1 开头，第二位 3-9，共 11 位 */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    @Resource
    private OrdersServeApi ordersServeApi;

    /**
     * 新增机构下属服务人员
     *
     * @param institutionStaffUpsertReqDTO 插入更新机构下属服务人员
     */
    @Override
    public void add(InstitutionStaffUpsertReqDTO institutionStaffUpsertReqDTO) {
        validateStaff(institutionStaffUpsertReqDTO.getName(),
                institutionStaffUpsertReqDTO.getPhone(), institutionStaffUpsertReqDTO.getIdCardNo());
        InstitutionStaff institutionStaff = BeanUtil.toBean(institutionStaffUpsertReqDTO, InstitutionStaff.class);
        institutionStaff.setCertificationImgs(institutionStaffUpsertReqDTO.getCertificationImgs());
        institutionStaff.setInstitutionId(UserContext.currentUserId());
        institutionStaff.setCode(IdUtil.getSnowflakeNextIdStr());
        baseMapper.insert(institutionStaff);
    }

    @Override
    public void add(InstitutionStaffAddReqDTO institutionStaffAddReqDTO) {
        validateStaff(institutionStaffAddReqDTO.getName(),
                institutionStaffAddReqDTO.getPhone(), institutionStaffAddReqDTO.getIdCardNo());
        InstitutionStaff institutionStaff = BeanUtil.toBean(institutionStaffAddReqDTO, InstitutionStaff.class);
        institutionStaff.setCode(IdUtil.getSnowflakeNextIdStr());
        baseMapper.insert(institutionStaff);
    }

    /**
     * 更新机构下属服务人员
     *
     * @param id                           机构下属服务人员id
     * @param institutionStaffUpsertReqDTO 插入更新机构下属服务人员
     */
    @Override
    public void update(Long id, InstitutionStaffUpsertReqDTO institutionStaffUpsertReqDTO) {
        validateStaff(institutionStaffUpsertReqDTO.getName(),
                institutionStaffUpsertReqDTO.getPhone(), institutionStaffUpsertReqDTO.getIdCardNo());
        InstitutionStaff institutionStaff = BeanUtil.toBean(institutionStaffUpsertReqDTO, InstitutionStaff.class);
        institutionStaff.setCertificationImgs(institutionStaffUpsertReqDTO.getCertificationImgs());
        institutionStaff.setInstitutionId(UserContext.currentUserId());
        institutionStaff.setId(id);
        baseMapper.updateById(institutionStaff);
    }

    /**
     * 员工档案本地校验：姓名/手机号/身份证格式。
     *
     * @param name     姓名
     * @param phone    手机号
     * @param idCardNo 身份证号
     */
    private void validateStaff(String name, String phone, String idCardNo) {
        if (StringUtils.isEmpty(name)) {
            throw new BadRequestException("姓名不能为空");
        }
        if (StringUtils.isEmpty(phone) || !PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new BadRequestException("请输入正确的手机号");
        }
        if (StringUtils.isEmpty(idCardNo)) {
            throw new BadRequestException("身份证号不能为空");
        }
        if (!IdcardUtil.isValidCard(idCardNo.trim())) {
            throw new BadRequestException("身份证号格式不正确");
        }
    }

    /**
     * 分页查询
     *
     * @param institutionStaffPageQueryReqDTO 分页查询请求
     * @return 分页结果
     */
    @Override
    public PageResult<InstitutionStaffResDTO> pageQuery(InstitutionStaffPageQueryReqDTO institutionStaffPageQueryReqDTO) {
        Page<InstitutionStaff> page = PageUtils.parsePageQuery(institutionStaffPageQueryReqDTO, InstitutionStaff.class);
        LambdaQueryWrapper<InstitutionStaff> queryWrapper = Wrappers.<InstitutionStaff>lambdaQuery()
                .eq(InstitutionStaff::getInstitutionId, institutionStaffPageQueryReqDTO.getInstitutionId())
                .eq(ObjectUtil.isNotEmpty(institutionStaffPageQueryReqDTO.getName()), InstitutionStaff::getName, institutionStaffPageQueryReqDTO.getName())
                .eq(ObjectUtil.isNotEmpty(institutionStaffPageQueryReqDTO.getPhone()), InstitutionStaff::getPhone, institutionStaffPageQueryReqDTO.getPhone());
        Page<InstitutionStaff> serveTypePage = baseMapper.selectPage(page, queryWrapper);

        return PageUtils.toPage(serveTypePage, InstitutionStaffResDTO.class, (entity, dto) -> {
            if (ObjectUtil.isNotEmpty(entity.getCertificationImgs())) {
                dto.setCertificationImgs(entity.getCertificationImgs());
            } else {
                dto.setCertificationImgs(Collections.emptyList());
            }
        });
    }

    /**
     * 获取机构下属服务人员简略列表
     *
     * @return 服务人员简略列表
     */
    @Override
    public List<InstitutionStaffSimpleResDTO> queryInstitutionStaffList() {
        LambdaQueryWrapper<InstitutionStaff> queryWrapper = Wrappers.<InstitutionStaff>lambdaQuery()
                .eq(InstitutionStaff::getInstitutionId, UserContext.currentUserId())
                .orderByDesc(InstitutionStaff::getCreateTime);
        return BeanUtil.copyToList(baseMapper.selectList(queryWrapper), InstitutionStaffSimpleResDTO.class);
    }

    /**
     * 删除服务人员
     *
     * @param id 服务人员id
     */
    @Override
    public void delete(Long id) {
        //校验服务人员是否有关联服务单
        InstitutionStaffServeCountResDTO institutionStaffServeCountResDTO = ordersServeApi.countByInstitutionStaffId(id);
        if (institutionStaffServeCountResDTO.getCount() > 0) {
            throw new ForbiddenOperationException("该服务人员有关联的服务，不可删除");
        }

        //删除机构下服务人员
        baseMapper.deleteById(id);
    }

    @Override
    public InstitutionStaffResDTO findByIdAndInstitutionId(Long id, Long institutionId) {
        InstitutionStaff institutionStaff = lambdaQuery().eq(InstitutionStaff::getId, id)
                .eq(InstitutionStaff::getInstitutionId, institutionId)
                .one();
        return BeanUtils.toBean(institutionStaff, InstitutionStaffResDTO.class);
    }

    @Override
    public List<InstitutionStaffResDTO> findByInstitutionId(Long institutionId) {

        List<InstitutionStaff> list = lambdaQuery()
                .eq(InstitutionStaff::getInstitutionId, institutionId)
                .list();
        return BeanUtils.copyToList(list, InstitutionStaffResDTO.class);
    }
}
