/*
 * Copyright (c)
 * BlackBoy,  All rights reserved.
 * Time: 2019-11-21
 */

package com.bizzan.utils;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.text.format.Time;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Created by lsy on 2017/5/20.
 * 日期相关工具类
 */

public class DateUtil {

    /**
     * 将时间戳统一转换为13位
     *
     * @param time 10或13位时间戳
     * @return 13位时间戳
     */
    public static long getTimeMillis(long time) {
        if (Math.abs(time) < 9999999999L) {
            //  转换为13位时间戳
            return time * 1000;
        }
        return time;
    }

    /**
     * 根据format格式化时间，自动识别10位和13位时间戳
     *
     * @param time   时间戳
     * @param format
     * @return
     */
    public static String format(long time, String format) {
        time = getTimeMillis(time);
        SimpleDateFormat df = new SimpleDateFormat(format);
        return df.format(new Date(time));
    }

    public static String format(Date date, String format) {
        return new SimpleDateFormat(format).format(date);
    }

    public static String formatyMdHms(String time) {
        if (time != null && (time.length() == 10 || time.length() == 13)) {
            long t = Long.parseLong(time);
            return format(t, "yyyy-MM-dd HH:mm:ss");
        }
        return "";
    }

    public static String formatyMdHms(long time) {
        return format(time, "yyyy-MM-dd HH:mm:ss");
    }

    public static String formatyMdHmsCh(long time) {
        String s = formatyMdHms(time);
        return s.substring(0, 4) + "年" + s.substring(5, 7) + "月" + s.substring(8, 10) + "日" + s.substring(10, s.length());
    }


    public static String formatyMdHm(long time) {
        return format(time, "yyyy-MM-dd HH:mm");
    }

    public static String formatyMdHmTwo(long time) {
        return format(time, "yyyy-MM-dd\nHH:mm");
    }

    public static String formatMdHms(long time) {
        return format(time, "MM-dd HH:mm:ss");
    }


    public static String formatHmEyMd(long time) {
        return format(time, "HH:mm E yyyy-MM-dd");
    }

    public static String formatMdHm(long time) {
        return format(time, "MM-dd HH:mm");
    }

    public static String formatMdH(long time) {
        return format(time, "MM-dd HH");
    }

    public static String formatyMd(long time) {
        return format(time, "yyyy-MM-dd");
    }

    public static String formatyMdCh(long time) {
        String s = formatyMd(time);
        return s.substring(0, 4) + "年" + s.substring(5, 7) + "月" + s.substring(8, 10) + "日";
    }

    public static String formatyM(long time) {
        return format(time, "yyyy-MM");
    }

    public static String formaty(long time) {
        return format(time, "yyyy");
    }

    public static String formatMd(long time) {
        return format(time, "MM-dd");
    }

    public static String formatHmsForD(long time) {
        long hour = time / (60 * 60);
        long m = (time % (60 * 60)) / 60;
        long s = (time % (60 * 60)) % 60;
        return getTwoStr(hour) + ":" + getTwoStr(m) + ":" + getTwoStr(s);
    }

    private static String getTwoStr(long num) {
        return (num < 10 ? "0" : "") + num;
    }

    public static String formatHms(long time) {
        return format(time, "HH:mm:ss");
    }

    public static String formatHmsZh(long time) {
        return format(time, "HH时mm分ss秒");
    }


    public static String formatHm(long time) {
        return format(time, "HH:mm");
    }

    public static String formatE(long time) {
        return format(time, "E");
    }

    public static String getDaysOfWeek(long time) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(time);

        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1;
        String[] weekOfDays = {"Sun", "Mon", "Tues", "Wed", "Thur", "Fri", "Sat"};
        return weekOfDays[dayOfWeek];
    }

    public static String getDaysOfWeekCH(long time) {
        Calendar calendar = Calendar.getInstance();
        //calendar.setTimeInMillis(time);
        Date date = new Date(getTimeMillis(time));
        calendar.setTime(date);
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1;
        String[] weekOfDays = {"周日", "周一", "周二", "周三", "周四", "周五", "周六"};
        return weekOfDays[dayOfWeek];
    }

    /**
     * string类型转换为date类型
     * strTime要转换的string类型的时间，formatType要转换的格式yyyy-MM-dd HH:mm:ss//yyyy年MM月dd日
     * HH时mm分ss秒，
     * strTime的时间格式必须要与formatType的时间格式相同
     */
    public static Date stringToDate(String strTime, String formatType)
            throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat(formatType);
        Date date = null;
        date = formatter.parse(strTime);
        return date;
    }

    /**
     * long转换为Date类型
     * currentTime要转换的long类型的时间
     * formatType要转换的时间格式yyyy-MM-dd HH:mm:ss//yyyy年MM月dd日 HH时mm分ss秒
     */
    public static Date longToDate(long currentTime, String formatType)
            throws ParseException {
        Date dateOld = new Date(currentTime); // 根据long类型的毫秒数生命一个date类型的时间
        String sDateTime = format(dateOld, formatType); // 把date类型的时间转换为string
        Date date = stringToDate(sDateTime, formatType); // 把String类型转换为Date类型
        return date;
    }

    /**
     * string类型转换为long类型
     * strTime要转换的String类型的时间
     * formatType时间格式
     * strTime的时间格式和formatType的时间格式必须相同
     */
    public static long stringToLong(String strTime, String formatType)
            throws ParseException {
        // String类型转成date类型
        Date date = stringToDate(strTime, formatType);
        if (date == null) {
            return 0;
        } else {
            // date类型转成long类型
            long currentTime = dateToLong(date);
            return currentTime;
        }
    }

    /**
     * date类型转换为long类型
     * date要转换的date类型的时间
     */
    public static long dateToLong(Date date) {
        return date.getTime();
    }


    public static String getTimeStamp() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        Date date = new Date(System.currentTimeMillis());
        return dateFormat.format(date);//时间戳
    }

    /**
     * @param time 2021-04-08T05:42:52.236Z
     * @return
     */
    @SuppressLint("SimpleDateFormat")
    public static Long formatTime(String time) {
        if (TextUtils.isEmpty(time)) {
            return 0L;
        }
        int index = time.indexOf(".");
        String strNew = time;
        if (index != -1) {
            strNew = time.substring(0, index) + " UTC";
        }
        if (strNew.endsWith("Z")) {
            strNew = strNew.replace("Z", " UTC");
        }

        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss Z");
        Date d = null;
        try {
            d = format.parse(strNew);
            return DateUtil.dateToLong(d);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0L;
    }


    public static String getTime(long time) {
        StringBuilder builder;
        builder = new StringBuilder();
        long sec = time / (3600 * 1000);
        builder.append(sec < 10 ? "0" : "").append(sec).append(":");
        time = time % (3600 * 1000);
        long min = time / (60 * 1000);
        builder.append(min < 10 ? "0" : "").append(min).append(":");
        time = time % (60 * 1000) / 1000;
        builder.append(time < 10 ? "0" : "").append(time);
        return builder.toString();
    }

    /**
     * @param time 当天已过分钟数
     * @return "11:21"
     */
    public static String getMinute(String time) {
        long t = (long) Float.parseFloat(time);
        t = t * 60000 + 57600000;
        return formatHm(new Date(t).getTime());
    }

    /**
     * 时间格式化
     *
     * @param time 连续数字表示的时间 20161023
     * @return -天-小时-分钟
     */
    public static String formatDay(long time) {
        return formatyMd(time);
    }

    public static String formatDay(String time) {
        return formatyMd(Long.parseLong(time));
    }

    public static String currentTime() {
        return String.valueOf(System.currentTimeMillis() / 1000);
    }

    /**
     * @return 年龄
     */
    public static int getAge(long time) {
        String[] now = formatyMd(System.currentTimeMillis()).split("-");
        String[] birthday = formatyMd(time).split("-");
        int year = Integer.parseInt(now[0]) - Integer.parseInt(birthday[0]);
        int month = Integer.parseInt(now[1]) - Integer.parseInt(birthday[1]);
        int day = Integer.parseInt(now[2]) - Integer.parseInt(birthday[2]);
        if (month < 0 || (month == 0 && day < 0)) {
            year = year - 1;
        }
        return year;
    }

    /**
     * 根据时间跨度格式化显示时间
     * 例如,
     * 11:15(今天)
     * 昨天 14:03(昨天)
     * 6月29日 16:12(今年)
     * 2016年6月11日 13:34(更早以前)
     *
     * @param time 需要格式化显示的过去时间点
     * @return 格式化显示的时间
     */
    public static String getRelativeTimeSpanString(long time) {
        time = getTimeMillis(time);
        boolean isToday = android.text.format.DateUtils.isToday(time);
        if (isToday) {
            // 今天
            return DateFormat.format("HH:mm", time).toString();
        }
        boolean isYesterday = android.text.format.DateUtils.isToday(time - 86400000);
        if (isYesterday) {
            // 昨天
            return "昨天 " + DateFormat.format("HH:mm", time).toString();
        }

        Time theTime = new Time();
        theTime.set(time);
        int thenYear = theTime.year;
        theTime.set(System.currentTimeMillis());
        if (thenYear == theTime.year) {
            // 今年
            return DateFormat.format("MM月dd日 HH:mm", time).toString();
        }
        return DateFormat.format("yyyy年MM月dd日 HH:mm", time).toString();
    }


    /**
     * 获取指定日期所在月份开始的时间戳
     *
     * @return
     */
    public static Long getMonthBegin(Date time) throws ParseException {
        Calendar c = Calendar.getInstance();
        c.setTime(time);

        //设置为1号,当前日期既为本月第一天
        c.set(Calendar.DAY_OF_MONTH, 1);
        //将小时至0
        c.set(Calendar.HOUR_OF_DAY, 0);
        //将分钟至0
        c.set(Calendar.MINUTE, 0);
        //将秒至0
        c.set(Calendar.SECOND, 0);
        //将毫秒至0
        c.set(Calendar.MILLISECOND, 0);
        // 获取本月第一天的时间戳
        return c.getTimeInMillis();
    }

    /**
     * 获取指定日期所在月份结束的时间戳
     *
     * @return
     */
    public static Long getMonthEnd(Date time) throws ParseException {

        Calendar c = Calendar.getInstance();
        c.setTime(time);

        //设置为当月最后一天
        c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        //将小时至23
        c.set(Calendar.HOUR_OF_DAY, 23);
        //将分钟至59
        c.set(Calendar.MINUTE, 59);
        //将秒至59
        c.set(Calendar.SECOND, 59);
        //将毫秒至999
        c.set(Calendar.MILLISECOND, 999);
        // 获取本月最后一天的时间戳
        return c.getTimeInMillis();

    }

    /**
     * 转换成时分秒格式
     * @param time
     * @return
     */
    public  static String formatTimeNew(long time) {
        long mt = time > 0 ? time : 0; //总秒数
        long s = mt % 60; //剩余秒数 00:00:xx
        long h = mt / 3600; //总小时数  xx:00:00
        long m = (mt - s - h * 3600) / 60; // 00:xx:00
        return (h > 9 ? h : "0" + h) + ":" + (m > 9 ? m : "0" + m) + ":"
                + (s > 9 ? s : "0" + s);
    }
}
