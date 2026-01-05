package com.bizzan.utils;

import android.util.Log;
/**
 * @version V1.0
 * @ClassName: LogUtil
 * @Description: 打印日志工具类
 * @author：Luo
 */
public class LogUtil {
	public static String APP_TAG = "Habibi:";
	public static boolean IS_DEBUG = true;

	public static void defLog(String content) {
		if (LogUtil.IS_DEBUG) {
			String log = getTraceInfo() + "  :  " + content;
			Log.i(LogUtil.APP_TAG, log);
		}
	}

	public static void printI( String content) {
		if (LogUtil.IS_DEBUG) {
			String log = getTraceInfo() + "  :  " + content;
			Log.i(APP_TAG, log);
		}
	}

	public static void printE(String content) {
		if (LogUtil.IS_DEBUG) {
			Log.e(APP_TAG, content);
		}
	}

	public static void printD(String tag, String content) {
		if (LogUtil.IS_DEBUG) {
			String log = getTraceInfo() + "  :  " + content;
			Log.d(tag, log);
		}
	}

	public static void printV(String tag, String content) {
		if (LogUtil.IS_DEBUG) {
			String log = getTraceInfo() + "  :  " + content;
			Log.v(tag, log);
		}
	}

	public static void syso(String content) {
		if (LogUtil.IS_DEBUG) {
			String log = getTraceInfo() + "  :  " + content;
			System.out.println(log);
		}
	}

	/**
	 * 获取堆栈信息
	 */
	private static String getTraceInfo() {
		StringBuilder sb = new StringBuilder();
		StackTraceElement[] stacks = new Throwable().getStackTrace();
		String className = stacks[2].getClassName();
		int index = className.lastIndexOf('.');
		if (index >= 0) {
			className = className.substring(index + 1, className.length());
		}
		String methodName = stacks[2].getMethodName();
		int lineNumber = stacks[2].getLineNumber();
		sb.append(className).append("->").append(methodName).append("()->").append(lineNumber);
		return sb.toString();
	}

}
