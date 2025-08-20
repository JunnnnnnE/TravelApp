package com.travelapp.kata.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharepreferenceUtils 
{
	
	public static SharepreferenceUtils instance;
	private Context mContext;
	
	public static SharepreferenceUtils getInstance(Context context)
	{
		if(instance == null)
		{
			instance = new SharepreferenceUtils(context);
		}
		return instance;
	}
	
	public SharepreferenceUtils(Context context)
	{
		mContext = context;	
		
	}
	
	public String getPreferences(){
        SharedPreferences pref = mContext.getSharedPreferences("pref", 0);
        String hady = pref.getString("HadyNum", "");
        return hady;
    }
     
    // 값 저장하기
	public void savePreferences(String hady){
        SharedPreferences pref = mContext.getSharedPreferences("pref", 0);
        SharedPreferences.Editor editor = pref.edit();
        editor.putString("HadyNum", hady);
        editor.commit();
    }
}
