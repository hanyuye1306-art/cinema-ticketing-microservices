/*
 * 所在模块：gouyan-common。 包：com.gouyan.common.utils。
 * 文件职责：工具类，集中提供调用方可复用的操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.common.utils;

import java.util.Random;

/**
 * 生成随机盐工具类
 */
// public 允许其他类访问。
public class SaltUtils {

    // 访问Salt。方法中调用 sb.append、sb.toString。参数 n（n，int）。返回 String。
    public static String getSalt(int n){
        //返回长度为n的随机盐
        StringBuilder sb = new StringBuilder();
        char[] chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()".toCharArray();
        // 每轮先检查 i < n，条件成立时执行循环体，条件为假时退出。
        for (int i = 0; i < n; i++) {
            char c = chars[new Random().nextInt(chars.length)];
            sb.append(c);
        }
        return sb.toString();
    }

    // JVM 可以直接调用静态 main 方法。String[] args 接收命令行参数，此工具的入口用于 演示生成盐值。
    public static void main(String[] args) {
        System.out.println(getSalt(8));
    }

}
