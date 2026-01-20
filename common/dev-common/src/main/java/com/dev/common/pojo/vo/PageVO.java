package com.dev.common.pojo.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 分页VO
 *
 * @param <T> VO类
 * @author zhuyouyi
 * @date 2022年02月24日
 */
@Data
public class PageVO<T> {

    /**
     * 页码，从1开始
     */
    private Integer pageNum;
    /**
     * 页面大小
     */
    private Integer pageSize;
    /**
     * 总数
     */
    private Long total;
    /**
     * 总页数
     */
    private Integer pages;
    /**
     * 数据
     */
    private List<T> data;

    private PageVO(int pageNum, int pageSize, long total, List<T> data) {

        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.total = total;
        this.pages = (int) calcPages(total, pageSize);
        this.data = data;

        // 根据输入可能错误的当前号码进行自动纠正
        if (this.pageNum < 1) {
            this.pageNum = 1;
        } else if (this.pageNum > this.pages) {
            this.pageNum = this.pages > 0 ? this.pages : 1;
        }
    }

    /**
     * 构造
     *
     * @param <T>      VO类
     * @param pageSize 页面大小
     * @return {@link PageVO}
     */
    public static <T> PageVO<T> empty(int pageSize) {
        return new PageVO<>(1, pageSize, 0L, new ArrayList<>());
    }

    /**
     * 构造
     *
     * @param <T>      VO类
     * @param pageNum  页码
     * @param pageSize 页面大小
     * @return {@link PageVO}
     */
    public static <T> PageVO<T> empty(int pageNum, int pageSize) {
        return new PageVO<>(pageNum, pageSize, 0L, new ArrayList<>());
    }

    /**
     * 构造
     *
     * @param <T>      VO类
     * @param pageNum  页码
     * @param pageSize 页面大小
     * @param total    总数
     * @return {@link PageVO}
     */
    public static <T> PageVO<T> empty(int pageNum, int pageSize, long total) {
        return new PageVO<>(pageNum, pageSize, total, new ArrayList<>());
    }

    /**
     * 构造
     *
     * @param <T>      VO类
     * @param pageNum  页码
     * @param pageSize 页面大小
     * @param total    总数
     * @param data     数据
     * @return {@link PageVO}
     */
    public static <T> PageVO<T> of(int pageNum, int pageSize, long total, List<T> data) {
        return new PageVO<>(pageNum, pageSize, total, data);
    }

    /**
     * 构造
     *
     * @param <T>       VO类
     * @param page      {@link PageVO}
     * @param converter {@link IConverter}
     * @return {@link PageVO}
     */
    public static <S, T> PageVO<T> of(PageVO<S> page, IConverter<S, T> converter) {
        return of(page.getPageNum(), page.getPageSize(), page.getTotal(), converter.apply(page.getData()));
    }

    /**
     * 转换
     *
     * @param <S> 源类
     * @param <T> 目标类
     */
    public interface IConverter<S, T> {

        /**
         * 转换
         *
         * @param sources 源数据
         * @return 返回 目标数据
         */
        List<T> apply(List<S> sources);
    }

    private long calcPages(long total, int pageSize) {
        return total <= 0 ? 0 : (total - 1) / pageSize + 1;
    }
}
