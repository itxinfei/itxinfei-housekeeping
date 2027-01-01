package com.itxinfei.housekeeping.foundations.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.itxinfei.housekeeping.foundations.mapper.SensitiveWordMapper;
import com.itxinfei.housekeeping.foundations.model.domain.SensitiveWord;
import com.itxinfei.housekeeping.foundations.service.ISensitiveWordService;
import com.itxinfei.housekeeping.common.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 敏感词库服务实现（GAP-EVL-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
@Service
public class SensitiveWordServiceImpl extends ServiceImpl<SensitiveWordMapper, SensitiveWord>
        implements ISensitiveWordService {

    /**
     * 未删除
     */
    private static final int NOT_DELETED = 0;

    @Override
    public List<SensitiveWord> queryEnabledList() {
        return super.lambdaQuery()
                .eq(SensitiveWord::getIsDeleted, NOT_DELETED)
                .orderByAsc(SensitiveWord::getCreateTime)
                .list();
    }

    @Override
    public boolean add(String word, String remark) {
        if (StringUtils.isEmpty(word)) {
            return false;
        }
        SensitiveWord exists = lambdaQuery().eq(SensitiveWord::getWord, word.trim()).one();
        if (ObjectUtil.isNotNull(exists)) {
            // 同名已存在：已删除则复活，未删除视为重复
            if (ObjectUtil.equal(exists.getIsDeleted(), NOT_DELETED)) {
                return false;
            }
            SensitiveWord revive = new SensitiveWord();
            revive.setId(exists.getId());
            revive.setRemark(remark);
            revive.setIsDeleted(NOT_DELETED);
            revive.setUpdateTime(LocalDateTime.now());
            return super.updateById(revive);
        }
        SensitiveWord entity = new SensitiveWord()
                .setWord(word.trim())
                .setRemark(remark)
                .setIsDeleted(NOT_DELETED)
                .setCreateTime(LocalDateTime.now())
                .setUpdateTime(LocalDateTime.now());
        return super.save(entity);
    }

    @Override
    public void removeById(Long id) {
        SensitiveWord entity = new SensitiveWord();
        entity.setId(id);
        entity.setIsDeleted(1);
        entity.setUpdateTime(LocalDateTime.now());
        super.updateById(entity);
    }
}
