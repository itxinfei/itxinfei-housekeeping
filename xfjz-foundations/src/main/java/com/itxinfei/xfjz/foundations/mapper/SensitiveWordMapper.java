package com.itxinfei.xfjz.foundations.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.xfjz.foundations.model.domain.SensitiveWord;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 敏感词库 Mapper
 * </p>
 *
 * @author itxinfei
 * @since 2026-11-24
 */
@Mapper
public interface SensitiveWordMapper extends BaseMapper<SensitiveWord> {
}
