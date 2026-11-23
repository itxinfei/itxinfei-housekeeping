package com.xinfei.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.trade.model.domain.ReconciliationDiff;
import org.apache.ibatis.annotations.Mapper;

/**
 * 对账差异表 Mapper 接口
 *
 * @author itxinfei
 */
@Mapper
public interface ReconciliationDiffMapper extends BaseMapper<ReconciliationDiff> {
}
