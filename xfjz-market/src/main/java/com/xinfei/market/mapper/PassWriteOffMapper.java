package com.xinfei.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.market.model.domain.PassWriteOff;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 次卡核销记录 Mapper（MK-CARD-001）
 * </p>
 *
 * @author itxinfei
 * @since 2026-11-24
 */
@Mapper
public interface PassWriteOffMapper extends BaseMapper<PassWriteOff> {
}
