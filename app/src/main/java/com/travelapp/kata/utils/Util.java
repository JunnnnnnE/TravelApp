package com.travelapp.kata.utils;

import android.app.Activity;
import android.content.Context;
import android.net.ParseException;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class Util {
	
	public static void DEBUG(String debug){
		Log.d("Hybrid",debug);
	}
	
	public static int getDPI(int size,Context context){
		try {
			Activity ac = (Activity)context;
			DisplayMetrics metrics	= new DisplayMetrics();
			ac.getWindowManager().getDefaultDisplay().getMetrics(metrics);
		    return (size * metrics.densityDpi) / DisplayMetrics.DENSITY_DEFAULT;
		} catch (Exception e) {
			// TODO: handle exception
			return 0;
			
		}     
	}
	
	public static int getDip(float dip,Context context){
		return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, (float) dip, context.getResources().getDisplayMetrics());
	}
	
	/**
	 * getCurrentDate 현재 날짜(yyyyMMddhhmmss)를 가져옴
	 * @param context
	 * @param strKey
	 * @param objData
	 * @return boolean
	 */
	public static String getCurrentDate()
	{
		String sDate			= "";
		
		Calendar calendar = Calendar.getInstance();
		int year = calendar.get(Calendar.YEAR);
		int month = calendar.get(Calendar.MONTH)+1;
		int date = calendar.get(Calendar.DATE);
		int hour = calendar.get(Calendar.HOUR_OF_DAY);
		int minute = calendar.get(Calendar.MINUTE);
		int second = calendar.get(Calendar.SECOND);
		
		sDate = String.format("%04d%02d%02d%02d%02d%02d",year,month,date,hour,minute,second);
		
		return sDate;
	}
	
	/**
	 * lastDayOfMonth 달말일
	 * @param strDate
	 * @param format
	 * @return String
	 */
	public static String lastDayOfMonth(String strDate, String format){
		try{
			SimpleDateFormat sd = new SimpleDateFormat(format);
			try { 
				sd.parse(strDate);
				Calendar cal = sd.getCalendar();
				String lastDay = ""+cal.getActualMaximum(Calendar.DAY_OF_MONTH);
				return lastDay;
			} catch (ParseException e) {
			      
			} 
		}catch(Exception e){
		}
		return "";
	}
	
	/**
	 * currentTimeStamp 현재 TimeStamp
	 * @return String
	 */
	public static String currentTimeStamp(){
		Calendar c = Calendar.getInstance();
	    long unixTimeStamp = (c.getTimeInMillis()/1000);
	    String strUnixTimeStamp = String.format("%d",unixTimeStamp);
	    return strUnixTimeStamp;
	}
    
    public static String currentNanoTime(){
	    long nanosec    = System.nanoTime();
	    StringBuffer strNano  = new StringBuffer();
	    strNano.append(nanosec);
	    return strNano.toString();
	}
    
    public static String nullString(String data, String str){
    	if(data==null)return str;
    	return data;
    }
    
    public static int parseInt(String str){
    	if(str==null)return 0;
    	int n	=	0;
    	try{
    		n	=	Integer.parseInt(str);
    	}catch(Exception e){
    		return 0;
    	}
    	return n;
    }
    
    public static float parseFloat(String str){
    	if(str==null)return 0;
    	float n	=	0;
    	try{
    		n	=	Float.parseFloat(str);
    	}catch(Exception e){
    		return 0f;
    	}
    	return n;
    }
    
    public static Double parseDouble(String str){
    	if(str==null)return (double) 0;
    	Double n	=	(double) 0;
    	try{
    		n	=	Double.parseDouble(str);
    	}catch(Exception e){
    		return (double) 0;
    	}
    	return n;
    }
    
    /**
	 * byteArrayToString 바이트를 스트링으로 변환
	 * @param byte[]
	 * @return String
	 */
	public static String byteArrayToString(byte[] b){
		if(b == null){
			return "";
		}
		String str = "";
		try{
			str = new String(b);
		}catch(Exception e){
			str = "";
		}
		return str;
	}
}
