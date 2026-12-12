package com.itxinfei.housekeeping.foundations.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.housekeeping.foundations.model.domain.SysConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统配置 Mapper
 *
 * @author itxinfei
 * @since 2026-11-10
 */
@Mapper
public interface SysConfigMapper extends BaseMapper<SysConfig> {
}
