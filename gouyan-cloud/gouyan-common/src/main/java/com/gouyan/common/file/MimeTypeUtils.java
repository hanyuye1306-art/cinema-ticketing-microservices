/*
 * 所在模块：gouyan-common。 包：com.gouyan.common.file。
 * 文件职责：工具类，集中提供调用方可复用的操作。
 * 阅读位置：通过下方类型声明、方法签名和注解查看它与调用方或框架的关系。
 */
package com.gouyan.common.file;

/**
 * 媒体类型工具类
 * 
 */
// public 允许其他类访问。
public class MimeTypeUtils
{
    // IMAGE_PNG 保存IMAGE_PNG，String 文本，保留字符形式。在 getExtension 中使用。public 允许其他类访问，static 表示由类持有或调用，final 限制再次赋值。
    public static final String IMAGE_PNG = "image/png";

    // IMAGE_JPG 保存IMAGE_JPG，String 文本，保留字符形式。在 getExtension 中使用。public 允许其他类访问，static 表示由类持有或调用，final 限制再次赋值。
    public static final String IMAGE_JPG = "image/jpg";

    // IMAGE_JPEG 保存IMAGE_JPEG，String 文本，保留字符形式。在 getExtension 中使用。public 允许其他类访问，static 表示由类持有或调用，final 限制再次赋值。
    public static final String IMAGE_JPEG = "image/jpeg";

    // IMAGE_BMP 保存IMAGE_BMP，String 文本，保留字符形式。在 getExtension 中使用。public 允许其他类访问，static 表示由类持有或调用，final 限制再次赋值。
    public static final String IMAGE_BMP = "image/bmp";

    // IMAGE_GIF 保存IMAGE_GIF，String 文本，保留字符形式。在 getExtension 中使用。public 允许其他类访问，static 表示由类持有或调用，final 限制再次赋值。
    public static final String IMAGE_GIF = "image/gif";
    
    // IMAGE_EXTENSION 保存IMAGE_EXTENSION，String[] 字符串数组。public 允许其他类访问，static 表示由类持有或调用，final 限制再次赋值。
    public static final String[] IMAGE_EXTENSION = { "bmp", "gif", "jpg", "jpeg", "png" };

    // DEFAULT_ALLOWED_EXTENSION 保存DEFAULT_ALLOWED_EXTENSION，String[] 字符串数组。public 允许其他类访问，static 表示由类持有或调用，final 限制再次赋值。
    public static final String[] DEFAULT_ALLOWED_EXTENSION = {"bmp", "gif", "jpg", "jpeg", "png"};

    // 访问Extension。参数 prefix（prefix，String）。返回 String。
    public static String getExtension(String prefix)
    {
        switch (prefix)
        {
            case IMAGE_PNG:
                return "png";
            case IMAGE_JPG:
                return "jpg";
            case IMAGE_JPEG:
                return "jpeg";
            case IMAGE_BMP:
                return "bmp";
            case IMAGE_GIF:
                return "gif";
            default:
                return "";
        }
    }
}
