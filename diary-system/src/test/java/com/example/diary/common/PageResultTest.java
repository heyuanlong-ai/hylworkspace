package com.example.diary.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * PageResult 单元测试
 *
 * @author diary-system
 * @since 1.0.0
 */
@DisplayName("分页结果封装测试")
class PageResultTest {

    @Test
    @DisplayName("正常分页：总页数向上取整")
    void of_shouldCalculatePages() {
        PageResult<String> result = PageResult.of(25L, List.of("a", "b"), 1L, 10L);

        assertEquals(25L, result.getTotal());
        assertEquals(3L, result.getPages());
        assertEquals(1L, result.getCurrent());
        assertEquals(10L, result.getSize());
        assertEquals(2, result.getRecords().size());
    }

    @Test
    @DisplayName("总数为空时按0处理，不抛空指针")
    void of_shouldHandleNullTotal() {
        PageResult<String> result = PageResult.of(null, List.of(), 1L, 10L);

        assertEquals(0L, result.getTotal());
        assertEquals(0L, result.getPages());
    }

    @Test
    @DisplayName("每页大小为0或空时总页数为0，不抛除零异常")
    void of_shouldHandleInvalidSize() {
        assertEquals(0L, PageResult.of(10L, List.of(), 1L, 0L).getPages());
        assertEquals(0L, PageResult.of(10L, List.of(), 1L, null).getPages());
    }

    @Test
    @DisplayName("数据列表为空时原样保留")
    void of_shouldKeepNullRecords() {
        PageResult<String> result = PageResult.of(0L, null, 1L, 10L);

        assertNull(result.getRecords());
        assertEquals(0L, result.getTotal());
    }
}