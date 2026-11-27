package com.example.demo.common;

import lombok.Data;

import java.util.List;

/**
 * 分页响应体。
 *
 * 数据流中的位置：Service 完成「count 查询 + LIMIT 查询」后，
 * 把这一页的数据和总数装进 PageResult，再由 Controller 放进 Result.data 返回前端。
 * 前端最终拿到：{ code, message, data: { list, total, page, size } }
 */
@Data
public class PageResult<T> {

    /** 当前页数据（已是 VO，不是 Entity） */
    private List<T> list;

    /** 符合条件的总条数，由单独的 SELECT COUNT(*) 查询得到 */
    private long total;

    /** 当前页码，从 1 开始 */
    private int page;

    /** 每页条数 */
    private int size;

    public PageResult() {
    }

    public PageResult(List<T> list, long total, int page, int size) {
        this.list = list;
        this.total = total;
        this.page = page;
        this.size = size;
    }

    public static <T> PageResult<T> of(List<T> list, long total, int page, int size) {
        return new PageResult<>(list, total, page, size);
    }
}
