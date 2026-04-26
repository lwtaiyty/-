package com.yunnan.employment.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期工具类
 */
public class DateUtil {
    
    private static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss";
    
    /**
     * 格式化日期
     */
    public static String format(Date date) {
        if (date == null) return "";
        return new SimpleDateFormat(DEFAULT_PATTERN).format(date);
    }
    
    /**
     * 格式化日期(自定义格式)
     */
    public static String format(Date date, String pattern) {
        if (date == null) return "";
        return new SimpleDateFormat(pattern).format(date);
    }
    
    /**
     * 获取当前日期字符串
     */
    public static String getCurrentDateStr() {
        return format(new Date());
    }
    
    /**
     * 获取当前年月字符串(例: 2026年4月)
     */
    public static String getCurrentYearMonth() {
        return format(new Date(), "yyyy年MM月");
    }
}
