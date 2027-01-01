package com.itxinfei.housekeeping.statemachine.snapshot;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.itxinfei.housekeeping.statemachine.core.StatusDefine;
import com.itxinfei.housekeeping.statemachine.mapper.BizSnapshotMapper;
import com.itxinfei.housekeeping.statemachine.model.BizSnapshot;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 业务数据服务层
 *
 * @author itxinfei（心飞为你飞）
 * @create 2023/8/18 20:33
 **/
@Component
public class BizSnapshotServiceImpl implements BizSnapshotService {
    /**
     * 业务快照数据层处理程序
     */
    private final BizSnapshotMapper bizSnapshotMapper;

    /**
     * 默认分库键值，不进行分库时使用
     */
    private static final Long DEFAULT_DB_SHARD_ID = 1L;

    /**
     * 构造器
     *
     * @param bizSnapshotMapper 业务快照数据层处理程序
     */
    public BizSnapshotServiceImpl(BizSnapshotMapper bizSnapshotMapper) {
        this.bizSnapshotMapper = bizSnapshotMapper;
    }

    /**
     * 新增业务快照（GAP-ORD-003 幂等：同一状态机 + 业务 + 状态已有快照则跳过，避免重复回调/重试重复追加）
     *
     * @param dbShardId        分库键
     * @param stateMachineName 状态机名称
     * @param bizId            业务id
     * @param statusDefine     状态
     * @param bizSnapshot      业务快照
     */
    @Override
    public void save(Long dbShardId, String stateMachineName, String bizId, StatusDefine statusDefine, String bizSnapshot) {
        //幂等（GAP-ORD-003）：同状态机 + 业务 + 状态已有快照时，更新最新一条，避免重复回调/重试重复追加；
        //真正的状态流转（目标状态不同）不受影响，仍会新增一条。
        //不用 last("limit 1")：全局分页拦截器会再追加 LIMIT，叠加成非法 SQL（同 foundations P0-2 教训）
        List<BizSnapshot> existList = bizSnapshotMapper.selectList(Wrappers.<BizSnapshot>lambdaQuery()
                .eq(BizSnapshot::getStateMachineName, stateMachineName)
                .eq(BizSnapshot::getBizId, bizId)
                .eq(BizSnapshot::getState, statusDefine.getCode())
                .orderByDesc(BizSnapshot::getCreateTime));
        if (!existList.isEmpty()) {
            BizSnapshot exist = existList.get(0);
            exist.setBizData(bizSnapshot);
            bizSnapshotMapper.updateById(exist);
            return;
        }
        BizSnapshot model = BizSnapshot.builder()
                .id(IdUtil.getSnowflakeNextId())
                .stateMachineName(stateMachineName)
                .bizId(bizId)
                .dbShardId(dbShardId)
                .state(statusDefine.getCode())
                .bizData(bizSnapshot).build();

        //如果分库键为空，即数据库不进行分库，使其默认值为1
        if (null == dbShardId) {
            model.setDbShardId(DEFAULT_DB_SHARD_ID);
        }
        bizSnapshotMapper.insert(model);
    }

    /**
     * 根据业务id和状态查询最新业务快照
     *
     * @param stateMachineName 状态机名称
     * @param bizId            业务id
     * @param state            状态代码
     * @return 业务快照
     */
    @Override
    public String findLastSnapshotByBizIdAndState(String stateMachineName, String bizId, String state) {
        LambdaQueryWrapper<BizSnapshot> queryWrapper = Wrappers.<BizSnapshot>lambdaQuery()
                .eq(ObjectUtil.isNotEmpty(stateMachineName), BizSnapshot::getStateMachineName, stateMachineName)
                .eq(ObjectUtil.isNotEmpty(bizId), BizSnapshot::getBizId, bizId)
                .eq(ObjectUtil.isNotEmpty(state), BizSnapshot::getState, state)
                .gt(BizSnapshot::getDbShardId, 0)
                .orderByDesc(BizSnapshot::getCreateTime);
        //不用 last("limit 1")：全局分页拦截器会再追加 LIMIT，叠加成非法 SQL（同 foundations P0-2 教训）
        List<BizSnapshot> list = bizSnapshotMapper.selectList(queryWrapper);
        return list.isEmpty() ? null : list.get(0).getBizData();
    }
}
