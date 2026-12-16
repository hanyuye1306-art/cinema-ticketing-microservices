/*
 * 所在模块：gouyan-common。 包：com.gouyan.common.constant。
 * 文件职责：承载 电影Ranking列表 相关的类型和操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.common.constant;

// public 允许其他类访问。
public class MovieRankingList {

    // listNames 保存列表Names，String[] 字符串数组。public 允许其他类访问，static 表示由类持有或调用，final 限制再次赋值。
    public static final String[] listNames = new String[4];

    static {
        listNames[0] = "hotMovieList";
        listNames[1] = "domesticBoxOfficeList";
        listNames[2] = "europeanAndAmericanBoxOfficeList";
        listNames[3] = "top100List";
    }

}
