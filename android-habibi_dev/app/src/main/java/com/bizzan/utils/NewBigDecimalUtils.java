package com.bizzan.utils;

import android.text.TextUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NewBigDecimalUtils {

    //默认除法运算精度
    private static final int DEF_DIV_SCALE = 8;



    public static String reserveDecimalPoint(String string,int scale){
        BigDecimal number = new BigDecimal(string);
        // 保留两位小数，使用RoundingMode.HALF_UP作为舍入模式
        BigDecimal roundedNumber = number.setScale(scale, RoundingMode.HALF_UP);
        return roundedNumber.toPlainString();
    }

    /**
     * 比较是否大于0
     * @param number
     * @return
     */
    public static boolean isCompareZero(String number){
        if(number.compareTo("0") >= 0){
            return true;
        }
        return false;
    }

    /**
     * 比较两个数字的大小
     * @param number1
     * @param number2
     * @return
     *  -1 a小于b
     *  0 a等于b
     *  1 a大于b
     */
    public static int isCompareNumber(String number1,String number2){
        int number = number1.compareTo(number2);
        return number;
    }
    /**
     * 提供精确的加法运算。
     *
     * @param v1 被加数
     * @param v2 加数
     * @return 两个参数的和
     */
    public static String add(String v1, String v2) {
        if (!AppStringUtils.isNumber(v1) || !AppStringUtils.isNumber(v2)) {
            return "0";
        }
        BigDecimal b1 = new BigDecimal(TextUtils.isEmpty(v1) ? "0" : v1);
        BigDecimal b2 = new BigDecimal(TextUtils.isEmpty(v2) ? "0" : v2);
        return b1.add(b2).toPlainString();
    }

    /**
     * 提供精确的减法运算。
     *
     * @param v1 被减数
     * @param v2 减数
     * @return 两个参数的差
     */
    public  static String sub(String v1, String v2) {
        if (!AppStringUtils.isNumber(v1) || !AppStringUtils.isNumber(v2)) {
            return "0";
        }
        BigDecimal b1 = new BigDecimal(TextUtils.isEmpty(v1) ? "0" : v1);
        BigDecimal b2 = new BigDecimal(TextUtils.isEmpty(v2) ? "0" : v2);
        return b1.subtract(b2).toPlainString();
    }

    /**
     * 提供精确的乘法运算。
     *
     * @param v1 被乘数
     * @param v2 乘数
     * @return 两个参数的积
     */
    public static String mul(String v1, String v2) {
        if (StringUtils.isEmpty(v1) || StringUtils.isEmpty(v2)) {
            return "0";
        }

        if (!AppStringUtils.isNumber(v1) || !AppStringUtils.isNumber(v2)) {
            return "0";
        }

        if (Double.parseDouble(v1) == 0 || Double.parseDouble(v2) == 0) {
            return "0";
        }
        BigDecimal b1 = new BigDecimal(TextUtils.isEmpty(v1) ? "0" : v1);
        BigDecimal b2 = new BigDecimal(TextUtils.isEmpty(v2) ? "0" : v2);
        return b1.multiply(b2).toPlainString();
    }
    public static String mul2(String v1, String v2, int scale) {
        if (StringUtils.isEmpty(v1) || StringUtils.isEmpty(v2)) {
            return "0";
        }

        if (!AppStringUtils.isNumber(v1) || !AppStringUtils.isNumber(v2)) {
            return "0";
        }

        if (Double.parseDouble(v1) == 0 || Double.parseDouble(v2) == 0) {
            return "0";
        }
        BigDecimal b1 = new BigDecimal(TextUtils.isEmpty(v1) ? "0" : v1);
        BigDecimal b2 = new BigDecimal(TextUtils.isEmpty(v2) ? "0" : v2);
        return b1.multiply(b2).setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }


    /**
     * 提供精确的乘法运算。返回整数
     *
     * @param v1 被乘数
     * @param v2 乘数
     * @return 两个参数的积
     */
    public static String intMul(String v1, String v2) {
        if (StringUtils.isEmpty(v1) || StringUtils.isEmpty(v2)) {
            return "0";
        }
        if (v1.equals(".") || v2.equals(".")) {
            return "0";
        }

        if (!AppStringUtils.isNumber(v1) || !AppStringUtils.isNumber(v2)) {
            return "0";
        }

        BigDecimal b1 = new BigDecimal(TextUtils.isEmpty(v1) ? "0" : v1);
        BigDecimal b2 = new BigDecimal(TextUtils.isEmpty(v2) ? "0" : v2);
        return round(b1.multiply(b2).toPlainString(), 0);
    }

    /**
     * 提供（相对）精确的除法运算，当发生除不尽的情况时，精确到
     * 小数点以后10位，以后的数字四舍五入。
     *
     * @param v1 被除数
     * @param v2 除数
     * @return 两个参数的商
     */
    public static String div(String v1, String v2) {
        return div(v1, v2, DEF_DIV_SCALE);
    }

    /**
     * 提供（相对）精确的除法运算。当发生除不尽的情况时，由scale参数指
     * 定精度，以后的数字四舍五入。
     *
     * @param v1    被除数
     * @param v2    除数
     * @param scale 表示表示需要精确到小数点以后几位。
     * @return 两个参数的商
     */
    public static String div(String v1, String v2, int scale) {
        if (scale < 0) {
            throw new IllegalArgumentException("The scale must be a positive integer or zero");
        }

        if (StringUtils.isEmpty(v1) || StringUtils.isEmpty(v2)) {
            return "0";
        }

        if (!AppStringUtils.isNumber(v1) || !AppStringUtils.isNumber(v2)) {
            return "0";
        }

        if (Double.parseDouble(v1) == 0 || Double.parseDouble(v2) == 0) {
            return round("0", scale);
        }

        BigDecimal b1 = new BigDecimal(TextUtils.isEmpty(v1) ? "0" : v1);
        BigDecimal b2 = new BigDecimal(TextUtils.isEmpty(v2) ? "0" : v2);
        return b1.divide(b2, scale, BigDecimal.ROUND_HALF_UP).toPlainString();
    }

    /**
     * 提供精确的小数位四舍五入处理。
     *
     * @param v     需要四舍五入的数字
     * @param scale 小数点后保留几位
     * @return 四舍五入后的结果
     */
    public static String round(String v, int scale) {
        if (!AppStringUtils.isNumber(v)) {
            return v;
        }

        if (scale < 0) {
            throw new IllegalArgumentException("The scale must be a positive integer or zero");
        }
        BigDecimal b = new BigDecimal(TextUtils.isEmpty(v) ? "0" : v);
        BigDecimal one = new BigDecimal("1");
        return b.divide(one, scale, BigDecimal.ROUND_HALF_UP).toPlainString();
    }

    /**
     * 提供精确的小数位 不进行四舍五入处理。
     *
     * @param v     需要去除的数字
     * @param scale 小数点后保留几位
     * @return 四舍五入后的结果
     */
    public static String nRound(String v, int scale) {
        if (!AppStringUtils.isNumber(v)) {
            return v;
        }
        if (scale < 0) {
            throw new IllegalArgumentException("The scale must be a positive integer or zero");
        }
        BigDecimal b = new BigDecimal(TextUtils.isEmpty(v) ? "0" : v);
        BigDecimal one = new BigDecimal("1");
        return b.divide(one, scale, BigDecimal.ROUND_HALF_DOWN).toPlainString();
    }

    /**
     * 默认返回整数
     * 提供精确的小数位四舍五入处理。  ,小于0的话前进为1
     *
     * @param v 需要四舍五入的数字
     * @return 四舍五入后的结果
     */
    public static String roundx(String v) {
        if (!AppStringUtils.isNumber(v)) {
            return v;
        }
        int scale = 0;
        BigDecimal b = new BigDecimal(TextUtils.isEmpty(v) ? "0" : v);
        BigDecimal one = new BigDecimal("1");
        String num = b.divide(one, scale, BigDecimal.ROUND_HALF_UP).toPlainString();

        if (Double.parseDouble(num) <= 0) {
            num = "1";
        }
        return num;
    }

    /**
     * 提供精确的小数位 8位
     *
     * @param v 需要四舍五入的数字
     * @return 四舍五入后的结果
     */
    public static String round8(String v) {
        if (v == null) {
            return v;
        }
        if (!AppStringUtils.isNumber(v)) {
            return v;
        }
        BigDecimal b = new BigDecimal(TextUtils.isEmpty(v) ? "0" : v);
        BigDecimal one = new BigDecimal("1");
        return b.divide(one, DEF_DIV_SCALE, BigDecimal.ROUND_HALF_UP).toPlainString();
    }

}
