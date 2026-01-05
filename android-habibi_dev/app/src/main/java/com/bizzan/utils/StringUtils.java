package com.bizzan.utils;

/**
 * 创建日期: 2020/8/10 9:27
 * 作者    : lyy
 * 功能描述:
 */
public class StringUtils {
    /**
     * 判断字符串是否为null或长度为0
     *
     * @param s 待校验字符串
     * @return {@code true}: 空<br> {@code false}: 不为空
     */
    public static boolean isEmpty(CharSequence s) {
        return s == null || s.length() == 0;
    }
}
