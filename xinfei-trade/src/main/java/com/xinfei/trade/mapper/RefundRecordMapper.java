package com.xinfei.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.trade.model.domain.RefundRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 退款记录表Mapper接口
 */
@Mapper
public interface RefundRecordMapper extends BaseMapper<RefundRecord> {

}
