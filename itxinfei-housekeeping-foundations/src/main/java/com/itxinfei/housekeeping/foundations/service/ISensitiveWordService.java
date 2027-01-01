package com.itxinfei.housekeeping.foundations.service;

import com.itxinfei.housekeeping.foundations.model.domain.SensitiveWord;

import java.util.List;

/**
 * <p>
 * 敏感词库服务（GAP-EVL-001）
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2026-11-24
 */
public interface ISensitiveWordService {

    /**
     * 查询全部启用（未删除）敏感词
     *
     * @return 敏感词列表
     */
    List<SensitiveWord> queryEnabledList();

    /**
     * 新增敏感词（自动去重，重复则忽略）
     *
     * @param word   敏感词
     * @param remark 备注
     * @return 是否新增成功
     */
    boolean add(String word, String remark);

    /**
     * 逻辑删除敏感词
     *
     * @param id 主键
     */
    void removeById(Long id);
}
