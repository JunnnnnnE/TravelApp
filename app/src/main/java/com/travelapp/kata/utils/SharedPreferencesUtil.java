package com.travelapp.kata.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 *  이미지 다운로드 시 저장되는 파일 경로 저장에서 사용
 */
public class SharedPreferencesUtil {

	/**
	 * Gets the string.
	 *
	 * @param context the context
	 * @param sharedPreferencesName the shared preferences name
	 * @param key the key
	 * @return the string
	 */
	public static String getString(Context context, String sharedPreferencesName, String key) {
		SharedPreferences sp = context.getSharedPreferences(sharedPreferencesName, Context.MODE_PRIVATE);
		return sp.getString(key, "");
	}

	/**
	 * Put string.
	 *
	 * @param context the context
	 * @param sharedPreferencesName the shared preferences name
	 * @param key the key
	 * @param value the value
	 */
	public static void putString(Context context, String sharedPreferencesName, String key, String value) {
		SharedPreferences sp = context.getSharedPreferences(sharedPreferencesName, Context.MODE_PRIVATE);
		SharedPreferences.Editor editor = sp.edit();
		editor.putString(key, value);
		editor.commit();
	}

	/**
	 * Removes the.
	 *
	 * @param context the context
	 * @param sharedPreferencesName the shared preferences name
	 * @param key the key
	 */
	public static void remove(Context context, String sharedPreferencesName, String key) {
		SharedPreferences sp = context.getSharedPreferences(sharedPreferencesName, Context.MODE_PRIVATE);
		SharedPreferences.Editor editor = sp.edit();
		editor.remove(key);
		editor.commit();
	}

	/**
	 * Clear.
	 *
	 * @param context the context
	 * @param sharedPreferencesName the shared preferences name
	 */
	public static void clear(Context context, String sharedPreferencesName) {
		SharedPreferences sp = context.getSharedPreferences(sharedPreferencesName, Context.MODE_PRIVATE);
		SharedPreferences.Editor editor = sp.edit();
		editor.clear();
		editor.commit();
	}
}