package com.itxinfei.housekeeping.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.housekeeping.market.model.domain.PassWriteOff;
import com.itxinfei.housekeeping.market.model.dto.response.PassWriteOffCountDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 次卡核销记录 Mapper（MK-CARD-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Mapper
public interface PassWriteOffMapper extends BaseMapper<PassWriteOff> {

    /**
     * 按用户次卡分组统计未回退的核销条数（台账「额度与流水是否一致」校验用）
     *
     * @param passUserIds 用户次卡id集合
     * @return 分组统计结果
     */
    @Select("<script>"
            + "SELECT pass_user_id AS passUserId, COUNT(*) AS cnt FROM pass_write_off "
            + "WHERE is_rollback = 0 AND pass_user_id IN "
            + "<foreach collection='passUserIds' item='id' open='(' separator=',' close=')'>#{id}</foreach> "
            + "GROUP BY pass_user_id"
            + "</script>")
    List<PassWriteOffCountDTO> countUnrolledByPassUserIds(@Param("passUserIds") Collection<Long> passUserIds);

}
