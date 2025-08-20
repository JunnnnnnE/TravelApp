package com.travelapp.kata.utils;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.Vibrator;

import java.util.ArrayList;
import java.util.Map;


public class User_Value
{

    public final static int LEFT   = 1;
    public final static int CENTER = 0;
    public final static int RIGHT  = 2;

    public static String DIALOG_TAG_NAME = "";

    public static Double version      = 1.0;  // 버전, 미사용

    public static String VERSION      = "";  // 버전 (단말기에 설치된 앱 버전)
    public static String APP_VERSION  = "";  // 앱 최신 버전

    public static String LOGIN_NM       = ""; // 로그인 이름

    public static String TAG          = "AppReg";  // 태그 (로그 등 출력시 태그)
    public static String ALL_USER          = "ALL_USER";
    public static String TOKEN          = "TOKEN";
    public static String TOKEN_CHANGED          = "TOKEN_CHANGED";
    public static String FIRST_LOGIN          = "FIRST_LOGIN";


    public static Context _context = null;

    public static Activity m_ActActivity = null;

    public static Application m_Application = null;

    public static int m_httpTimeout = 30000;

    public static boolean m_authentication = false;     // 로그인 인증 여부 확인

    public static String DB_TODAY       = "";   // 오늘 DB 날짜


    public static boolean appUpdate = false;        // 앱 업데이트 최신 확인
    public static boolean appUpdateCheck = false;   // 앱 업데이트 여부 확인 (업데이트 확인 했는지)

    public static AlertDialog m_alertDialog = null;

    public static ProgressDialog m_progressDialog = null;

    public static ProgressDialog m_progressFormShowDialog = null;

    //진동
    public static Vibrator m_Vibrator = null;

    public static String DEVICE_ID   = null;  // 디바이스 아이디 (안드로이드 아이디)
    public static String HP_NO       = null;  // 핸드폰 번호
    public static String DEVICE_TYPE = String.valueOf(1001);  // 디바이스 타입

    public static int width  = 480;
    public static int height = 800;

    public static String MSG    = "";

    public static boolean bClose = false;

    //사용자정보
    public static class UserInfo
    {
        public static String COMP_CODE  = "";  // 회사 코드
        public static String COMP_NAME  = "";  // 회사 이름
        public static String USER_NM    = "";  // 사용자 이름
        public static String USER_ID    = "";  // 사용자 아이디
        public static String USER_MB    = "";  // 사용자 모바일번호
        public static String ADMIN_FLAG = "";  // 관리자 모드 (관리자 : Y, 일반 : N)
        public static String EMPL_LEVEL = "";  // 직원 등급 (사원, 알바, 등등)
        public static String EMP_NO  = "";  // 직원일 경우 사원 번호
    }

    public static ArrayList<Map<String, String>> TEMP_CODE_ARR        = new ArrayList<Map<String, String>>();     // TEMP 코드 리스트
    public static ArrayList<Map<String, String>> USE_YN_ARR   = new ArrayList<Map<String, String>>();           // 사용 미사용 리스트

    public static void setProgressDismiss() {
        if (m_progressDialog != null) {
            m_progressDialog.dismiss();
        }
    }

    public static int deviceheight;

    // 단말기 정보
    public static class ModelInfo
    {
        public static String APP_GB     = "W";      // 어플 구분 W : WMS, P : POS
        public static String SERIAL_KEY = "";       // 단말기 고유키
        public static String MODEL      = "";       // 단말기 모델명
        public static String SERIAL     = "";       // 단말기 시리얼
        public static String PHONE_NO   = "";       // 단말기 핸드폰 번호
    }

}
