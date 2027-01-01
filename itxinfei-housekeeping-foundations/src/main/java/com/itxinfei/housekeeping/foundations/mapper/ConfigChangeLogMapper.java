package com.itxinfei.housekeeping.foundations.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.housekeeping.foundations.model.domain.ConfigChangeLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 配置变更审计日志 Mapper
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-10
 */
@Mapper
public interface ConfigChangeLogMapper extends BaseMapper<ConfigChangeLog> {
}
