/*
 * 所在模块：gouyan-common。 包：com.gouyan.common.page。
 * 文件职责：承载 页码Builder 相关的类型和操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.common.page;

import com.gouyan.common.utils.ServletUtil;
import com.gouyan.common.utils.StringUtil;

import javax.servlet.http.HttpServletRequest;

/**
 * 构建页对象，通过ServletUtil减少Controller方法上的请求参数
 */
// public 允许其他类访问。
public class PageBuilder {

    //当前页码
    public static final String PAGE_NUM = "pageNum";

    //页大小
    public static final String PAGE_SIZE = "pageSize";

    //总记录数
    public static final String TOTAL = "total";

    //按列排序
    public static final String ORDER_BY_COLUMN = "orderByColumn";

    //升序还是降序
    public static final String IS_ASC = "isAsc";

    // buildPage。方法中调用 request.getParameter、page.setPageNum、page.setPageSize、page.setIsAsc、page.setOrderByColumn。返回 Page。
    public static Page buildPage(){
        Page page = new Page();
        HttpServletRequest request = ServletUtil.getRequest();

        String pageNum = request.getParameter(PAGE_NUM);
        if(StringUtil.isNotEmpty(pageNum)){
            page.setPageNum(Integer.parseInt(pageNum));
        }

        String pageSize = request.getParameter(PAGE_SIZE);
        if(StringUtil.isNotEmpty(pageSize)) {
            page.setPageSize(Integer.parseInt(pageSize));
        }

        page.setIsAsc(request.getParameter(IS_ASC));
        page.setOrderByColumn(StringUtil.toUnderScoreCase(request.getParameter(ORDER_BY_COLUMN)));
        return page;
    }

}
