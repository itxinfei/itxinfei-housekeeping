package com.itxinfei.housekeeping.foundations.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.housekeeping.foundations.model.domain.SensitiveWord;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 敏感词库 Mapper
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Mapper
public interface SensitiveWordMapper extends BaseMapper<SensitiveWord> {
}
