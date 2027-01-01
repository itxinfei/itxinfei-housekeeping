package com.itxinfei.housekeeping.customer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itxinfei.housekeeping.customer.model.domain.ServeProvider;
import com.itxinfei.housekeeping.customer.model.dto.request.ServeProviderPageQueryReqDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.ServeProviderBasicInformationResDTO;
import com.itxinfei.housekeeping.customer.model.dto.response.ServeProviderListResDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 服务人员/机构表 Mapper 接口
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-07-17
 */
public interface ServeProviderMapper extends BaseMapper<ServeProvider> {

    /**
     * 分页查询服务人员（MyBatis-Plus 分页，首参为 IPage）
     *
     * @param page 分页参数
     * @param serveProviderPageQueryReqDTO 分页查询请求体
     * @return 服务人员列表
     */
    IPage<ServeProviderListResDTO> queryWorkerList(IPage<ServeProviderListResDTO> page,
            @Param("q") ServeProviderPageQueryReqDTO serveProviderPageQueryReqDTO);


    /**
     * 分页查询机构（MyBatis-Plus 分页，首参为 IPage）
     *
     * @param page 分页参数
     * @param serveProviderPageQueryReqDTO 分页查询请求体
     * @return 机构列表
     */
    IPage<ServeProviderListResDTO> queryAgencyList(IPage<ServeProviderListResDTO> page,
            @Param("q") ServeProviderPageQueryReqDTO serveProviderPageQueryReqDTO);

    /**
     * 根据服务人员/机构id查询基本信息
     *
     * @param id 服务人员/机构id
     * @return 基本信息
     */
    ServeProviderBasicInformationResDTO findBasicInformationById(@Param("id") Long id);
}
