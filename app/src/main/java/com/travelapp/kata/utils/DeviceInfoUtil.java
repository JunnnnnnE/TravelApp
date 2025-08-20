package com.travelapp.kata.utils;


import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.WindowManager;


public class DeviceInfoUtil {


	public static int getWidth(Context context) {
		try {
			DisplayMetrics displayMetrics	= new DisplayMetrics();
			WindowManager windowManager		= (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);

			windowManager.getDefaultDisplay().getMetrics(displayMetrics);
			int width = displayMetrics.widthPixels;

			return width;
		} catch (Exception e) {
			// TODO: handle exception
			return 0;
		}
		
	}


	public static int getHeight(Context context) {
		try {
			DisplayMetrics displayMetrics	= new DisplayMetrics();
			WindowManager windowManager		= (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);

			windowManager.getDefaultDisplay().getMetrics(displayMetrics);
			int height = displayMetrics.heightPixels;

			return height;
		} catch (Exception e) {
			// TODO: handle exception
			return 0;
		}
		
	}


	/**
	 * 단말의 해상도 값을 리턴하는 함수
	 * 
	 * @param context
	 * @return
	 */
	public static float getDisplayMetricsDensity(Context context) {

		return context.getResources().getDisplayMetrics().density;
	}

	
	/**
	 * Pixel 값을 단말에 맞는 사이즈로 변경하여 리턴하는 함수
	 * 
	 * @param context
	 * @param p
	 * @return
	 */
	public static int getPixel(Context context, int p) {

		float den = getDisplayMetricsDensity(context);

		if(den != 1)
	    {
	        return (int)(p*den+0.5);
	    }

		return p;
	}


	public static String getOsName() {

		return System.getProperty("os.name");
	}

	public static String getOsArch() {

		return System.getProperty("os.arch");
	}

	public static String getOsVersion() {

		return System.getProperty("os.version");
	}

	public static String getAndroidOsVersion() {

		return Build.VERSION.RELEASE;
	}

	public static String getBrand() {

		return Build.BRAND;
	}

	public static String getModel() {

		return Build.MODEL;
	}


	public static boolean isNetworkState(Context context) {

		ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

		// 3G 를 사용하는지 확인힌다.
		boolean is3g = manager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).isConnected();

		// WIFI 를 사용하는지 확인한다.
		boolean isWifi = manager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).isConnected();

		if (is3g || isWifi)
			return true;
		else
			return false;
	}

	public static boolean isWifi(Context context) {

		ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

		// WIFI 를 사용하는지 확인한다.
		boolean isWifi = manager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).isConnected();

		return isWifi;
	}
	
	public static boolean is3G(Context context) {

		ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

		// 3G 를 사용하는지 확인힌다.
		boolean is3g = false;
		if (manager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE) != null)
		{
			is3g = manager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).isConnected();
		}

		return is3g;
	}

	public static boolean is4G(Context context) {

		ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

		// 4G 를 사용하는지 확인힌다.
		boolean is4g = false;
		if (manager.getNetworkInfo(ConnectivityManager.TYPE_WIMAX) != null)
		{
			is4g = manager.getNetworkInfo(ConnectivityManager.TYPE_WIMAX).isConnected();
		}

		return is4g;
	}
	

	public static String getNetwork(Context context) {

		ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

		NetworkInfo networkInfo = manager.getActiveNetworkInfo();

		return networkInfo.getTypeName();
	}

	/**
	 * 접속 망 상태를 얻어오는 메소드
	 * 
	 * @param cont
	 * @return "3G" / "WIFI"
	 */
	public static String getNetworkTypeName(Context cont) {

		// Android api return 값 구분 "WIFI" / "mobile"
		ConnectivityManager connectivityManager = (ConnectivityManager) cont.getSystemService(Context.CONNECTIVITY_SERVICE);

		// TODO. mobile 일 경우, 리턴 string
		if (connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE).isConnected())
			return "3G";
		else if (connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI).isConnected())
			return "WIFI";

		return null;
	}

	/**
	 * 비행기모드가 켜져있는지 확인 (비행기 모드가 켜져있으면 true)
	 * 
	 * @param context
	 * @return
	 */
	public static boolean isAirplaneMode(Context context) {

		boolean isResult = false;

		if (Settings.System.getInt(context.getContentResolver(), Settings.System.AIRPLANE_MODE_ON, 0) == 1)
		{
			isResult = true;
		}

		return isResult;
	}

}

