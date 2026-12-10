package com.example.diary.common;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果封装类
 *
 * @param <T> 数据泛型
 * @author diary-system
 * @since 1.0.0
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 当前页数据列表
     */
    private List<T> records;

    /**
     * 当前页码
     */
    private Long current;

    /**
     * 每页大小
     */
    private Long size;

    /**
     * 总页数
     */
    private Long pages;

    /**
     * 构建分页结果
     *
     * @param total   总记录数
     * @param records 数据列表
     * @param current 当前页
     * @param size    每页大小
     * @param <T>     泛型
     * @return PageResult
     */
    public static <T> PageResult<T> of(Long total, List<T> records, Long current, Long size) {
        PageResult<T> pageResult = new PageResult<>();
        // total为空时按0处理，避免自动拆箱空指针
        Long safeTotal = total == null ? 0L : total;
        pageResult.setTotal(safeTotal);
        pageResult.setRecords(records);
        pageResult.setCurrent(current);
        pageResult.setSize(size);
        // 计算总页数，避免除零异常
        if (size == null || size <= 0) {
            pageResult.setPages(0L);
        } else {
            pageResult.setPages((safeTotal + size - 1) / size);
        }
        return pageResult;
    }
}