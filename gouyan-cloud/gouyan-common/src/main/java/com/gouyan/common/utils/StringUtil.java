/*
 * 所在模块：gouyan-common。 包：com.gouyan.common.utils。
 * 文件职责：工具类，集中提供调用方可复用的操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.common.utils;

/**
 * 字符串工具类，抽取一些常用操作
 */
// public 允许其他类访问。
public class StringUtil {

    /**
     * 判断val是否不为空(null/"")
     * @param val
     * @return
     */
    public static boolean isNotEmpty(String val){
        return val != null && !"".equals(val);
    }

    /**
     * 将给定的驼峰命名值转换为下划线命名
     * @param val
     * @return
     */
    public static String toUnderScoreCase(String val){
        // if 检查 (!isNotEmpty(val))，成立时立即返回并跳过后续语句。
        if(!isNotEmpty(val)){
            return val;
        }
        StringBuilder sb = new StringBuilder(val);
        // 每轮先检查 i < sb.length()，条件成立时执行循环体，条件为假时退出。
        for(int i = 0; i < sb.length(); i++){
            if(sb.charAt(i) >= 'A' && sb.charAt(i) <= 'Z'){
                //将大写字母 "A" 替换为 "_a"
                sb.replace(i, i + 1, "_" + (char)(sb.charAt(i) + 32));
            }
        }
        return sb.toString();
    }

}
