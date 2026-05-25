package com.suse.blog.common;

import java.util.List;

public class PageResult<T> {
    private long total;      // 总记录数
    private List<T> rows;    // 当前页数据

    public PageResult() {}

    public PageResult(long total, List<T> rows) {
        this.total = total;
        this.rows = rows;
    }

    // getter / setter
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public List<T> getRows() { return rows; }
    public void setRows(List<T> rows) { this.rows = rows; }
}