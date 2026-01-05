package com.bizzan.utils;

import android.text.TextUtils;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Created by Administrator on 2017/8/30.
 */

public class WonderfulMathUtils {

    public static String getRundNumber(double number, int n, String pattern) {
        if (WonderfulStringUtils.isEmpty(pattern)) pattern = "########0.";
        String str = "";
        for (int j = 0; j < n; j++) str += "0";
        pattern += str;
        int m = (int) Math.pow(10, n);
        number = (Math.round(number * m)) / (m * 1.0);
        return new DecimalFormat(pattern).format(number);
    }


    /**
     * 金额转化成十进制
     * 保留6位小数
     * @param value
     * @param decimal
     * @return
     */
    public static String getDividePlainString(String value, int decimal) {
        try {
            if (!TextUtils.isEmpty(value)) {
                BigDecimal tenBig = new BigDecimal("10");
                BigDecimal walletDecimalBig = tenBig.pow(decimal);
                BigDecimal decimalValue = new BigDecimal(value).divide(walletDecimalBig, 6, BigDecimal.ROUND_DOWN);
                return decimalValue.stripTrailingZeros().toPlainString();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return "0";
        }
        return value;
    }

    /**
     * 对BigDecimal进行小数点后6位精度处理，并转换成字符串
     * @param fusionNum
     * @return
     */
    public static String getBigDecimalStatisticalProcess(String fusionNum) {
        return getBigDecimalStatisticalProcess(fusionNum, 6);
    }

    /**
     * 对BigDecimal进行小数点后decimal位精度处理，并转换成字符串
     * @param fusionNum
     * @param decimal
     * @return
     */
    public static String getBigDecimalStatisticalProcess(String fusionNum, int decimal) {
        if (TextUtils.isEmpty(fusionNum))
            return "0";
        BigDecimal bigDecimal = new BigDecimal(fusionNum);
        BigDecimal scale = bigDecimal.setScale(decimal, RoundingMode.DOWN);
        return scale.stripTrailingZeros().toPlainString();
    }

    public static String getDivideBigDecimal(String decimalA, String decimalB) {
        return getDivideBigDecimal(decimalA, decimalB, 6);
    }

    /**
     * 两个数相除
     * @param decimalA
     * @param decimalB
     * @return
     */
    public static String getDivideBigDecimal(String decimalA, String decimalB, int decimal) {
        if (TextUtils.isEmpty(decimalA) || TextUtils.isEmpty(decimalB)) {
            return "0";
        }
        try {
            if (new BigDecimal(decimalA).compareTo(BigDecimal.ZERO) == 0 || new BigDecimal(decimalB).compareTo(BigDecimal.ZERO) == 0) {
                return "0";
            }
            BigDecimal bigDecimalA = new BigDecimal(decimalA);
            BigDecimal scale = bigDecimalA.divide(new BigDecimal(decimalB), decimal, BigDecimal.ROUND_DOWN);
            return scale.stripTrailingZeros().toPlainString();
        } catch (Exception ex) {
            ex.printStackTrace();
            return "0";
        }
    }

    /**
     * 两个数相乘
     * @param decimalA
     * @param decimalB
     * @return
     */
    public static String getMultiplyBigDecimal(String decimalA, String decimalB) {
        return  getMultiplyBigDecimal(decimalA,decimalB,2);
    }


    /**
     * 两个数相乘保留小数位
     * @param decimalA
     * @param decimalB
     * @param scale
     * @return
     */
    public static String getMultiplyBigDecimal(String decimalA, String decimalB,int scale) {
        if (TextUtils.isEmpty(decimalA) || TextUtils.isEmpty(decimalB)) {
            return "0";
        }
        try {
            if (new BigDecimal(decimalA).compareTo(BigDecimal.ZERO) == 0 || new BigDecimal(decimalB).compareTo(BigDecimal.ZERO) == 0) {
                return "0";
            }
            BigDecimal bigDecimalA = new BigDecimal(decimalA);
            BigDecimal bigDecimalB = new BigDecimal(decimalB);
            BigDecimal decimalValue = bigDecimalA.multiply(bigDecimalB).setScale(scale, BigDecimal.ROUND_UP);
            return decimalValue.stripTrailingZeros().toPlainString();
        } catch (Exception ex) {
            ex.printStackTrace();
            return "0";
        }
    }

    /**
     * 两个数相减
     *
     * @param decimalA
     * @param decimalB
     * @return
     */
    public static String bigDecimalSubtract(String decimalA, String decimalB) {
        if (TextUtils.isEmpty(decimalA) && TextUtils.isEmpty(decimalB)) {
            return "0";
        }
        try {
            BigDecimal bigDecimalA = TextUtils.isEmpty(decimalA) ? BigDecimal.ZERO : new BigDecimal(decimalA);
            BigDecimal bigDecimalB = TextUtils.isEmpty(decimalB) ? BigDecimal.ZERO : new BigDecimal(decimalB);
            BigDecimal decimalValue = bigDecimalA.subtract(bigDecimalB);
            return decimalValue.stripTrailingZeros().toPlainString();
        } catch (Exception ex) {
            ex.printStackTrace();
            return "0";
        }
    }

    /**
     * 两个数相加
     *
     * @param decimalA
     * @param decimalB
     * @return
     */
    public static String bigDecimalAdd(String decimalA, String decimalB) {
        if (TextUtils.isEmpty(decimalA) && TextUtils.isEmpty(decimalB)) {
            return "0";
        }
        try {
            BigDecimal bigDecimalA = TextUtils.isEmpty(decimalA) ? BigDecimal.ZERO : new BigDecimal(decimalA);
            BigDecimal bigDecimalB = TextUtils.isEmpty(decimalB) ? BigDecimal.ZERO : new BigDecimal(decimalB);
            BigDecimal decimalValue = bigDecimalA.add(bigDecimalB);
            return decimalValue.stripTrailingZeros().toPlainString();
        } catch (Exception ex) {
            LogUtil.printE("bigDecimalAdd=====================>"+ex.getMessage());
            ex.printStackTrace();
            return "0";
        }
    }

    /**
     * 两个数相加保留两位小数 进位处理
     *
     * @param decimalA
     * @param decimalB
     * @return
     */
    public static String bigDecimalAddTwo(String decimalA, String decimalB) {
        return bigDecimalAddScale(decimalA, decimalB, 2);
    }

    /**
     * 两个数相加保留两位小数 进位处理
     * @param decimalA
     * @param decimalB
     * @param newScale 保留位数
     * @return
     */
    public static String bigDecimalAddScale(String decimalA, String decimalB, int newScale) {
        if (TextUtils.isEmpty(decimalA) && TextUtils.isEmpty(decimalB)) {
            return "0";
        }
        try {
            BigDecimal bigDecimalA = TextUtils.isEmpty(decimalA) ? BigDecimal.ZERO : new BigDecimal(decimalA);
            BigDecimal bigDecimalB = TextUtils.isEmpty(decimalB) ? BigDecimal.ZERO : new BigDecimal(decimalB);
            BigDecimal decimalValue = bigDecimalA.add(bigDecimalB).setScale(newScale, BigDecimal.ROUND_UP);
            return decimalValue.stripTrailingZeros().toPlainString();
        } catch (Exception ex) {
            ex.printStackTrace();
            return "0";
        }
    }

    /**
     * decimalA*获取百分比
     * @param decimalA
     * @param decimalB
     * @return
     */
    public static String getMultiplyBigDecimalAdd(String decimalA, String decimalB) {
        if (TextUtils.isEmpty(decimalA) || TextUtils.isEmpty(decimalB)) {
            return "0";
        }
        try {
            BigDecimal bigDecimalA = new BigDecimal(decimalA);
            BigDecimal bigDecimalB = new BigDecimal(decimalB);
            BigDecimal decimalValue = bigDecimalA.multiply(bigDecimalB);
            BigDecimal result = bigDecimalA.add(decimalValue);
            return result.stripTrailingZeros().toPlainString();
        } catch (Exception ex) {
            ex.printStackTrace();
            return "0";
        }
    }


    /**
     * 获取百分比
     *
     * @param decimalA
     * @param decimalB
     * @return
     */
    public static String getPercentage(String decimalA, String decimalB) {
        if (TextUtils.isEmpty(decimalA) || TextUtils.isEmpty(decimalB)) {
            return "0";
        }
        try {
            BigDecimal bigDecimalA = new BigDecimal(decimalA);
            BigDecimal bigDecimalB = new BigDecimal(decimalB);
            BigDecimal decimalValue = bigDecimalA.multiply(bigDecimalB);
            BigDecimal scale = decimalValue.divide(new BigDecimal("100"), 6, BigDecimal.ROUND_DOWN);
            return scale.stripTrailingZeros().toPlainString();
        } catch (Exception ex) {
            ex.printStackTrace();
            return "0";
        }
    }

    /**
     * 获取精度为decimal位
     * @param value
     * @param decimal
     * @return
     */
    public static String formatBigDecimalStr(String value, int decimal) {
        if (TextUtils.isEmpty(value))
            return "0";
        BigDecimal walletValueBig = new BigDecimal(value);
        BigDecimal tenBig = new BigDecimal("10");
        BigDecimal walletDecimalBig = tenBig.pow(decimal);
        BigDecimal decimalValue = walletValueBig.divide(walletDecimalBig, decimal, BigDecimal.ROUND_DOWN);
        return getBigDecimalStatisticalProcess(String.valueOf(decimalValue), decimal);
    }



    /**
     * 十进制数据转换成大数
     *
     * @param value
     * @param decimal
     * @return
     */
    public static String getBigDecimalStr(String value, int decimal) {
        if (TextUtils.isEmpty(value))
            return "0";
        BigDecimal walletValueBig = new BigDecimal(value);
        BigDecimal walletDecimalBig = BigDecimal.TEN.pow(decimal);
        BigDecimal decimalValue = walletValueBig.multiply(walletDecimalBig);
        return String.valueOf(decimalValue.toBigInteger());
    }

    /**
     * 十进制数据转换成大数
     * @param value
     * @param decimal
     * @return
     */
    public static String getBigDecimalString(String value, int decimal) {
        if (TextUtils.isEmpty(value))
            return "0";
        BigDecimal walletValueBig = new BigDecimal(value);
        BigDecimal walletDecimalBig = BigDecimal.TEN.pow(decimal);
        BigDecimal decimalValue = walletValueBig.multiply(walletDecimalBig);
        return decimalValue.stripTrailingZeros().toPlainString();
    }

    /**
     * 比较两个数据大小
     * @param arg0
     * @param arg1
     * @return arg0>arg1为true
     */
    public static boolean compareTo(String arg0, String arg1) {
        String valueA = arg0;
        String valueB = arg1;
        if (TextUtils.isEmpty(arg0))
            valueA = "0";
        if (TextUtils.isEmpty(arg1))
            valueB = "0";
        return new BigDecimal(valueA).compareTo(new BigDecimal(valueB)) > 0;
    }

    /**
     * 数据是否大于0
     * @param arg0
     * @return arg0>arg1为true
     */
    public static boolean compareZero(String arg0) {
        String valueA = arg0;
        if (TextUtils.isEmpty(arg0))
            valueA = "0";
        return new BigDecimal(valueA).compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * 格式化替换地址
     *
     * @param address
     * @return
     */
    public static String formatAddress(String address) {
        if (TextUtils.isEmpty(address) || address.length() < 10)
            return address;
        String formatAddress = address.substring(0, 6) + "..." + address.substring(address.length() - 4);
        return formatAddress;

    }

    public static String formatAmount(String amount,int newScale) {
        return formatAmount(getBigDecimalStatisticalProcess(amount,newScale));

    }

    /**
     * 数字格式化
     * @param amount
     * @return
     */
    public static String formatAmount(String amount) {
        if (TextUtils.isEmpty(amount)) return amount;
        String formatAmount;
        try {
//            NumberFormat numberFormat = NumberFormat.getNumberInstance();
//            String formatNumberVal = numberFormat.format(amount);
            BigDecimal str = new BigDecimal(amount);
            DecimalFormat decimalFormat = new DecimalFormat(",###.##");
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.CHINESE);
            decimalFormat.setDecimalFormatSymbols(symbols);
            formatAmount = decimalFormat.format(str);
        } catch (Exception ex) {
            LogUtil.printE(ex.getMessage());
            formatAmount = amount;
        }
        return formatAmount;
    }

    /**
     * 整数格式化
     *
     * @param amount
     * @return
     */
    public static String formatIntegerAmount(String amount) {
        if (TextUtils.isEmpty(amount)) return amount;
        String formatAmount;
        try {
            BigDecimal str = new BigDecimal(amount);
            DecimalFormat decimalFormat = new DecimalFormat(",###");
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.CHINESE);
            decimalFormat.setDecimalFormatSymbols(symbols);
            formatAmount = decimalFormat.format(str);
        } catch (Exception ex) {
            LogUtil.printE(ex.getMessage());
            formatAmount = amount;
        }
        return formatAmount;
    }

    public static String trailingZeros(String val) {
        if (TextUtils.isEmpty(val))
            return val;
        BigDecimal str = new BigDecimal(val);
        return  str.stripTrailingZeros().toPlainString();
    }

    /**
     * 带小数点数字格式化
     * @param val
     * @return
     */
    public static String formatIntegerDecimal(String val) {
        if (TextUtils.isEmpty(val)) {
            return "";
        }
        String formatAmount;
        try {
            int posDot = val.indexOf(".");
            if (posDot <= 0) {
                return formatIntegerAmount(val);
            }
            String integerData = val.subSequence(0, posDot).toString();
            String posData = val.subSequence(posDot, val.length()).toString();
            String formatIntegerData = formatIntegerAmount(integerData);
            formatAmount = formatIntegerData + posData;
        } catch (Exception ex) {
            LogUtil.printE(ex.getMessage());
            formatAmount = val;
        }
        return formatAmount;
    }

    public static String getObgToString(Object obj){
        try{
            if (obj != null && obj instanceof Number){
                double value = ((Number) obj).doubleValue();
                DecimalFormat df = new DecimalFormat("#.##########"); // 设置小数点后最多显示10位
                return df.format(value);
            }
            return "0";
        }catch (Exception ex){
            ex.printStackTrace();
        }
        return "0";
    }


    public static String processAmount(String sAmount){
        if (TextUtils.isEmpty(sAmount))
            return sAmount;
        BigDecimal bAmount = new BigDecimal(sAmount);
        String v1 = "0.00";
        if(bAmount.compareTo(BigDecimal.ZERO) >= 0){
            v1 = bAmount.setScale(7, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
        }

        if(bAmount.compareTo(new BigDecimal(10)) >= 0){
            v1 = bAmount.setScale(6, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
        }
        if(bAmount.compareTo(new BigDecimal(100)) >= 0){
            v1 = bAmount.setScale(5, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
        }
        // 1100 将以 1.1k显示（千计数）
        if(bAmount.compareTo(new BigDecimal(1000)) >= 0){
            v1 = bAmount.setScale(4, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
        }
        if(bAmount.compareTo(new BigDecimal(10000)) >= 0){
            v1 = bAmount.setScale(3, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
        }
        if(bAmount.compareTo(new BigDecimal(100000)) >= 0){
            v1 = bAmount.setScale(2, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
        }
        // 1100000 将以 1.1m显示（百万计数）
        if(bAmount.compareTo(new BigDecimal(1000000)) >= 0){
            v1 = bAmount.divide(new BigDecimal(1000000)).setScale(2, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString() + "m";
        }
        // 1100000000 将以 1.1b显示（十亿计数）
        if(bAmount.compareTo(new BigDecimal(1000000000)) >= 0){
            v1 = bAmount.divide(new BigDecimal(1000000000)).setScale(2, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString() + "b";
        }
        return v1;
    }

}
