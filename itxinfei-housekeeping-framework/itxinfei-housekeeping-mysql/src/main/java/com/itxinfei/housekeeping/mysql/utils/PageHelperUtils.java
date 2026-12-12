package com.itxinfei.housekeeping.mysql.utils;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.pagehelper.PageHelper;
import com.itxinfei.housekeeping.common.model.PageResult;
import com.itxinfei.housekeeping.common.model.dto.PageQueryDTO;
import com.itxinfei.housekeeping.common.utils.CollUtils;
import com.itxinfei.housekeeping.common.utils.StringUtils;

import java.util.List;

/**
 * 底层使用pageHelper实现的分页查询
 *
 */
public class PageHelperUtils {

    /**
     * 分页查询数据
     *
     * @param pageQueryDTO
     * @param condition
     * @return
     */
    public static <T> PageResult<T> selectPage(PageQueryDTO pageQueryDTO, QueryExecutor<T> condition) {

        PageHelper.startPage(pageQueryDTO.getPageNo().intValue(), pageQueryDTO.getPageSize().intValue(), getOrder(pageQueryDTO));
        List<T> data = condition.query();
        if (data instanceof Page) {
            Page page = (Page) data;
            return new PageResult<>(page.getPages() * 1L, page.getTotal(), data);
        }
        long total = CollUtils.size(data);
        long pages = total % pageQueryDTO.getPageSize() == 0 ? total / pageQueryDTO.getPageSize() : total / pageQueryDTO.getPageSize() + 1;
        return new PageResult<>(pages, total, data);
    }

    /**
     * 构建 MyBatis-Plus 分页参数。
     * <p>
     * 用于替代 {@link #selectPage(PageQueryDTO, QueryExecutor)}：PageHelper 6.1.x 依赖 jsqlparser 4.7，
     * 与 mybatis-plus-jsqlparser(3.5.18+) 引入的 jsqlparser 5.x 存在 NoSuchMethodError 冲突，
     * 自定义 SQL 分页统一改用 MyBatis-Plus PaginationInnerInterceptor。
     */
    public static <T> Page<T> mpPage(PageQueryDTO query) {
        long pageNo = query.getPageNo() == null ? 1L : query.getPageNo();
        long pageSize = query.getPageSize() == null ? 10L : query.getPageSize();
        return new Page<>(pageNo, pageSize);
    }

    /**
     * MyBatis-Plus 分页结果转换。
     */
    public static <T> PageResult<T> mpResult(IPage<T> page) {
        return new PageResult<>(page.getPages(), page.getTotal(), page.getRecords());
    }

    private static String getOrder(PageQueryDTO pageQueryDTO) {
        if (StringUtils.isEmpty(pageQueryDTO.getOrderBy1()) && StringUtils.isEmpty(pageQueryDTO.getOrderBy2())) {
            return null;
        }
        StringBuffer buffer = new StringBuffer(" ");
        if (StringUtils.isNotEmpty(pageQueryDTO.getOrderBy1())) {
            buffer.append(StringUtils.toSymbolCase(pageQueryDTO.getOrderBy1(), '_'))
                    .append(pageQueryDTO.getIsAsc1() ? " asc " : " desc ");
        }
        if (StringUtils.isNotEmpty(pageQueryDTO.getOrderBy2())) {
            // 两个排序项需要中间添加“，”
            if (StringUtils.isNotEmpty(pageQueryDTO.getOrderBy1())) {
                buffer.append(",");
            }
            buffer.append(StringUtils.toSymbolCase(pageQueryDTO.getOrderBy2(), '_'))
                    .append(pageQueryDTO.getIsAsc2() ? " asc " : " desc ");
        }
        return buffer.toString();
    }

    /**
     * 查询执行器
     *
     * @param <T>
     */
    public interface QueryExecutor<T> {
        List<T> query();
    }
}
