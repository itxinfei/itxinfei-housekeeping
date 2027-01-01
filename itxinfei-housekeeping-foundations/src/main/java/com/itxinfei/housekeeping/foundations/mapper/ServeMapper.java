package com.itxinfei.housekeeping.foundations.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itxinfei.housekeeping.api.foundations.dto.response.ServeAggregationResDTO;
import com.itxinfei.housekeeping.foundations.model.domain.Serve;
import com.itxinfei.housekeeping.foundations.model.dto.response.ServeAggregationSimpleResDTO;
import com.itxinfei.housekeeping.foundations.model.dto.response.ServeAggregationTypeSimpleResDTO;
import com.itxinfei.housekeeping.foundations.model.dto.response.ServeCategoryResDTO;
import com.itxinfei.housekeeping.foundations.model.dto.response.ServeResDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2023-07-03
 */
public interface ServeMapper extends BaseMapper<Serve> {

    /**
     * 根据区域id查询服务列表（MyBatis-Plus 分页，首参为 IPage）
     *
     * @param page 分页参数
     * @param regionId 区域id
     * @return 服务列表
     */
    IPage<ServeResDTO> queryServeListByRegionId(IPage<ServeResDTO> page, @Param("regionId") Long regionId);

    /**
     * 根据区域id查询热门服务列表
     *
     * @param regionId 区域id
     * @return 热门服务列表
     */
    List<ServeAggregationSimpleResDTO> findHotServeListByRegionId(@Param("regionId")Long regionId);

    /**
     * 根据区域id查询服务类型列表
     *
     * @param regionId 区域id
     * @return 服务类型列表
     */
    List<ServeAggregationTypeSimpleResDTO> findServeTypeListByRegionId(@Param("regionId")Long regionId);

    /**
     * 根据区域id查询服务图标
     *
     * @param regionId 区域id
     * @return 服务图标
     */
    List<ServeCategoryResDTO> findServeIconCategoryByRegionId(@Param("regionId")Long regionId);

    /**
     * 根据id查询详情
     *
     * @param id 服务id
     * @return 服务详情
     */
    ServeAggregationResDTO findServeDetailById(@Param("id") Long id);
}
