package com.xinfei.customer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.xinfei.api.customer.dto.request.InstitutionStaffAddReqDTO;
import com.xinfei.api.customer.dto.request.InstitutionStaffPageQueryReqDTO;
import com.xinfei.api.customer.dto.response.InstitutionStaffResDTO;
import com.xinfei.api.orders.OrdersServeApi;
import com.xinfei.api.orders.dto.response.InstitutionStaffServeCountResDTO;
import com.xinfei.common.expcetions.ForbiddenOperationException;
import com.xinfei.common.model.PageResult;
import com.xinfei.common.utils.BeanUtils;
import com.xinfei.customer.mapper.InstitutionStaffMapper;
import com.xinfei.customer.model.domain.InstitutionStaff;
import com.xinfei.customer.model.dto.request.InstitutionStaffUpsertReqDTO;
import com.xinfei.customer.model.dto.response.InstitutionStaffSimpleResDTO;
import com.xinfei.customer.service.IInstitutionStaffService;
import com.xinfei.mvc.utils.UserContext;
import com.xinfei.mysql.utils.PageUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 机构下属服务人员 服务实现类
 * </p>
 *
 * @author itcast
 * @since 2023-07-18
 */
@Service
public class InstitutionStaffServiceImpl extends ServiceImpl<InstitutionStaffMapper, InstitutionStaff> implements IInstitutionStaffService {
    @Resource
    private OrdersServeApi ordersServeApi;

    /**
     * 新增机构下属服务人员
     *
     * @param institutionStaffUpsertReqDTO 插入更新机构下属服务人员
     */
    @Override
    public void add(InstitutionStaffUpsertReqDTO institutionStaffUpsertReqDTO) {
        InstitutionStaff institutionStaff = BeanUtil.toBean(institutionStaffUpsertReqDTO, InstitutionStaff.class);
        institutionStaff.setCertificationImgs(institutionStaffUpsertReqDTO.getCertificationImgs());
        institutionStaff.setInstitutionId(UserContext.currentUserId());
        institutionStaff.setCode(IdUtil.getSnowflakeNextIdStr());
        baseMapper.insert(institutionStaff);
    }

    @Override
    public void add(InstitutionStaffAddReqDTO institutionStaffAddReqDTO) {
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
        InstitutionStaff institutionStaff = BeanUtil.toBean(institutionStaffUpsertReqDTO, InstitutionStaff.class);
        institutionStaff.setCertificationImgs(institutionStaffUpsertReqDTO.getCertificationImgs());
        institutionStaff.setInstitutionId(UserContext.currentUserId());
        institutionStaff.setId(id);
        baseMapper.updateById(institutionStaff);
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
