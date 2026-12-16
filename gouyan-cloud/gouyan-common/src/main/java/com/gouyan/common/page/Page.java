/*
 * 所在模块：gouyan-common。 包：com.gouyan.common.page。
 * 文件职责：承载 页码 相关的类型和操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.common.page;

import com.gouyan.common.utils.StringUtil;

/**
 * 获取分页请求参数的实体类
 */
// public 允许其他类访问。
public class Page {

    //页码
    private Integer pageNum = 1;

    //页大小
    private Integer pageSize = 1000;

    //按列排序
    private String orderByColumn;

    //升序还是降序,"asc"表示升序(默认)、"desc"表示降序
    private String isAsc = "asc";

    // 访问页码Num。返回 Integer。
    public Integer getPageNum() {
        return pageNum;
    }

    // 设置页码Num。参数 pageNum（页码Num，Integer）。返回 void（无结果值）。
    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    // 访问页码大小。返回 Integer。
    public Integer getPageSize() {
        return pageSize;
    }

    // 设置页码大小。参数 pageSize（页码大小，Integer）。返回 void（无结果值）。
    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    /**
     * 将isAsc拼接在orderby后边
     * @return
     */
    public String getOrderByColumn() {
        // if 检查 (!StringUtil.isNotEmpty(orderByColumn))，成立时立即返回并跳过后续语句。
        if(!StringUtil.isNotEmpty(orderByColumn)){
            return "";
        }
        return orderByColumn + " " +isAsc;
    }

    // 设置OrderByColumn。参数 orderByColumn（orderByColumn，String）。返回 void（无结果值）。
    public void setOrderByColumn(String orderByColumn) {
        this.orderByColumn = orderByColumn;
    }

    // 访问IsAsc。返回 String。
    public String getIsAsc() {
        return isAsc;
    }

    // 设置IsAsc。参数 isAsc（isAsc，String）。返回 void（无结果值）。
    public void setIsAsc(String isAsc) {
        if(StringUtil.isNotEmpty(isAsc)){
            this.isAsc = isAsc;
        }
    }
}
