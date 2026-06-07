package com.ecommerce.agent.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页结果封装
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Long pages;

    /**
     * 当前页
     */
    private Long current;

    /**
     * 每页大小
     */
    private Long size;

    /**
     * 记录列表
     */
    private List<T> records;

    public PageResult() {
        this.total = 0L;
        this.pages = 0L;
        this.current = 1L;
        this.size = 10L;
        this.records = Collections.emptyList();
    }

    public PageResult(Long total, Long pages, Long current, Long size, List<T> records) {
        this.total = total;
        this.pages = pages;
        this.current = current;
        this.size = size;
        this.records = records;
    }

    public PageResult(IPage<T> page) {
        this.total = page.getTotal();
        this.pages = page.getPages();
        this.current = page.getCurrent();
        this.size = page.getSize();
        this.records = page.getRecords();
    }

    public static <T> PageResult<T> of(IPage<T> page) {
        return new PageResult<>(page);
    }

    public static <T> PageResult<T> of(Long total, Long pages, Long current, Long size, List<T> records) {
        return new PageResult<>(total, pages, current, size, records);
    }

    /**
     * 便捷方法：根据记录列表、总数、页数、当前页创建分页结果
     */
    public static <T> PageResult<T> of(List<T> records, long total, long current, long size) {
        long pages = size > 0 ? (total + size - 1) / size : 0;
        return new PageResult<>(total, pages, current, size, records);
    }

    public static <T> PageResult<T> empty(Long current, Long size) {
        return new PageResult<>(0L, 0L, current, size, Collections.emptyList());
    }

    public boolean isEmpty() {
        return records == null || records.isEmpty();
    }

    public boolean hasNext() {
        return current < pages;
    }

    public boolean hasPrevious() {
        return current > 1;
    }

    /**
     * 获取记录列表（兼容旧代码中的getList调用）
     */
    public List<T> getList() {
        return this.records;
    }
}
