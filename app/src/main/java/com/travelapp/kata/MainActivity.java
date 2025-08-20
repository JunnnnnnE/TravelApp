package com.travelapp.kata;


import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.splashscreen.SplashScreen;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.DownloadManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.os.Parcelable;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.webkit.DownloadListener;
import android.webkit.JavascriptInterface;
import android.webkit.JsResult;
import android.webkit.MimeTypeMap;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.travelapp.kata.utils.BackPressCloseHandler;
import com.travelapp.kata.utils.PermissionUtil;
import com.travelapp.kata.utils.SharedPreferencesUtil;
import com.travelapp.kata.utils.User_Util;
import com.travelapp.kata.utils.User_Value;
import com.travelapp.kata.utils.Util;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class MainActivity extends MySuperActivity {

    private Activity mMainActivity = null;
    private WebView webview;
    private WebView mWebViewPop;
    View introView = null;
    RelativeLayout rl_main = null;
    final static String TAG = "TravelApp";
    private String START_URL = "https://www.yeohangshop.com"; // 운영 서버
    //https://www.yeohangshop.com/user/signin

//    private String START_URL = "https://dev.yeohangshop.com"; // 개발 서버

    private String MAIN_PAGE = "/display/mall/main/form";
    private String LOGIN_PAGE = "login";
    private Context mContext;
    private final Handler handler = new Handler();
    private BackPressCloseHandler backPressCloseHandler;

    private String mCameraPhotoPath;
    public ValueCallback<Uri> filePathCallbackNormal;
    public ValueCallback<Uri[]> filePathCallbackLollipop;
    public final static int FILECHOOSER_NORMAL_REQ_CODE = 2001;
    private Uri cameraImageUri = null;

    private static final String TYPE_IMAGE = "image/*";
    private static final int INPUT_FILE_REQUEST_CODE = 1;
    private static final String MY_BUILD_TYPE = "release";    // TODO,    배포시는 release 로 변경, 개발시는 debug

    private LinearLayout ll_header;
    private EditText edt_url;
    private Button btn_go;
    private Button btn_hide;


    @SuppressLint("JavascriptInterface")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mMainActivity = this;
        User_Value.m_ActActivity = mMainActivity;

        setContentView(R.layout.activity_main);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        mContext = this;
        backPressCloseHandler = new BackPressCloseHandler(this);
//        boolean isMarketing = User_Util.USharedPreference.getBooleanSharedPreference(mContext, "IS_MARKETING");

        rl_main = (RelativeLayout) findViewById(R.id.rl_main);
        ll_header = (LinearLayout) findViewById(R.id.ll_header);
//        ll_header.setVisibility(View.VISIBLE);  // TODO 나중에 커멘트

        edt_url = (EditText) findViewById(R.id.edt_url);
        btn_go = (Button) findViewById(R.id.btn_go);
        btn_hide = (Button) findViewById(R.id.btn_hide);
        btn_go.setOnClickListener(mClickListener);
        btn_hide.setOnClickListener(mClickListener);
        PackageInfo pinfo = null;
        try {
            pinfo = getPackageManager().getPackageInfo(this.getPackageName(), 0);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        String versionNm = pinfo.versionName;

        //webview = (WebView)findViewByd(R.id.myWebView);
        webview = findViewById(R.id.myWebView);

//        checkVerify();
        WebSettings webSettings = webview.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setAllowUniversalAccessFromFileURLs(true);
        webSettings.setDomStorageEnabled(true); // 웹뷰 로컬 스토리지 설정
        webSettings.setBuiltInZoomControls(false);
        webSettings.setSaveFormData(true);
        webSettings.setAllowFileAccess(true);  // 교차 앱 스크립팅 취약점 문제 해결하기
        webSettings.setAllowContentAccess(true);
        webSettings.setSupportMultipleWindows(true); // 새창띄우기 허용
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        // JavaScript 인터페이스 추가
        webview.addJavascriptInterface(new WebAppInterface(), "Android");

        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.ICE_CREAM_SANDWICH) {
            webSettings.setTextZoom(100);   // 핸드폰 설정된 폰트 크기에 상관없이 100 고정
        }
        //setup cache : Nicepay 설정 필수
        /*
         * WebView에서 캐시사용 관련 Default 설정은 WebSettings.LOAD_DEFAULT 입니다.
         * ex) mWebView.getSettings().setCacheMode(WebSettings.LOAD_DEFAULT);
         * 가급적 캐시 사용 설정을 변경하지 않을것을 권고 드립니다.
         * @중요 : 'WebSettings.LOAD_CACHE_ELSE_NETWORK' 로 변경금지.
         * @중요 : Do not change the setting to 'WebSettings.LOAD_CACHE_ELSE_NETWORK'
         */
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
        //setup cookie
        if( android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP ) {    //Android 5.0 이상
            webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
            CookieManager cookieManager = CookieManager.getInstance();
            cookieManager.setAcceptCookie(true);
            cookieManager.setAcceptThirdPartyCookies(webview, true);
        } else {
            CookieManager cookieManager = CookieManager.getInstance();
            cookieManager.setAcceptCookie(true);
        }


//        webSettings.setBuiltInZoomControls(false);
//        webSettings.setSupportZoom(true);
        String userAgent = webSettings.getUserAgentString();
        webSettings.setUserAgentString(userAgent+" androidtravelapp");    // 앱 인지 여부 UserAgent에 추가
        goLink();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            webview.setWebContentsDebuggingEnabled(true);
        }
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
        {// https 이미지.
            webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }

        webview.setDownloadListener(new DownloadListener() {
            // 웹뷰내 다운로드가 가능한 파일이 있다면 여기서 처리해도 됨, https://g-y-e-o-m.tistory.com/28
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition, String mimetype, long contentLength) {

            }
        });
        webview.addJavascriptInterface(new AndroidBridge(), "HybridApp");
        webview.setWebViewClient(new WebClient()); // 응용프로그램에서 직접 url 처리
        webview.setWebChromeClient(new MyWebChromeClient());

        Log.e(TAG, "START MainActivity ");
//        if(savedInstanceState==null){
//        }else{
//            introView = new View(this);
//        }
        if(MY_BUILD_TYPE.equals("debug")) {
            Toast.makeText(mContext, MY_BUILD_TYPE, Toast.LENGTH_SHORT).show();
        }

//        readQRCode("ddd 아아아아 타이틀"); // QR 스캔 시작
//        readQRCode(); // QR 스캔 시작

//        deleteCookie();

//        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            checkNotiPermission();  // 알림 권한 요청, 사용자가 2번 허용안함을 하면 더이상 뜨지 않음.
//            checkCameraPermission();
//        }else{
//            // 카메라 권한 확인 요청
//            if (PermissionUtil.checkGrantedAllPermissions(MainActivity.this, mRequiredCameraPermissions)) {
//                // 카메라 권한이 있는 경우
//            } else {
//                String isFirstRun = SharedPreferencesUtil.getString(mContext, "MyAppStatus", "isFirstRun");
//                if(TextUtils.isEmpty(isFirstRun) || !"N".equals(isFirstRun)){
//                    // 최초 1회만 카메라 권한 확인 요청
//                    //Toast.makeText(getApplicationContext(),"카메라를 사용하기 위해서는 관련 권한 요청을 허용해 주셔야 이용이 가능합니다.",Toast.LENGTH_LONG).show();
//                    checkCameraPermission();  // 카메라 권한 재요청
//                }
//                SharedPreferencesUtil.putString(mContext, "MyAppStatus", "isFirstRun", "N");
//            }
//        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13 이상: 알림 및 카메라 권한 요청
            checkNotiPermission();
//            checkCameraPermission();
//            checkGalleryPermission();
        } else {
            // Android 13 미만: 카메라 권한 확인 및 요청
            if (!PermissionUtil.checkGrantedAllPermissions(MainActivity.this, mRequiredCameraPermissions)) {
                // SharedPreferences에서 플래그 확인
                String isFirstRun = SharedPreferencesUtil.getString(mContext, "MyAppStatus", "isFirstRun");
                if (TextUtils.isEmpty(isFirstRun) || !"N".equals(isFirstRun)) {
                    // 최초 실행 시 카메라 권한 요청
                    checkCameraPermission();
//                    checkGalleryPermission();
                    // 최초 실행 여부 저장
                    SharedPreferencesUtil.putString(mContext, "MyAppStatus", "isFirstRun", "N");
                }
            }
        }

    }

    Handler mHandler = new Handler() {
        public void handleMessage(Message msg) { // 실행이 끝난후 확인 가능
            //User_Util.UToast.showToast("token : "+ mToken);
        }
    };

    private void deleteCookie(){
        // 처음 시작시 캐시 및 쿠키 삭제
        webview.clearCache(true);
        webview.clearHistory();
        // 자동완성은 8.0부터는 내장되어 아래 함수 안먹음
        webview.clearFormData();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            CookieSyncManager cookieSyncMngr=CookieSyncManager.createInstance(MainActivity.this);
            cookieSyncMngr.startSync();
            CookieManager cookieManager=CookieManager.getInstance();
            cookieManager.removeAllCookie();
            cookieManager.removeSessionCookie();
            cookieSyncMngr.stopSync();
            cookieSyncMngr.sync();
        }else {
            CookieManager cookieManager = CookieManager.getInstance();
            cookieManager.removeAllCookies(new ValueCallback() {
                @Override
                public void onReceiveValue(Object value) {
                    Log.d("onReceiveValue", value.toString());
                }
            });
            cookieManager.getInstance().flush();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        START_URL = "https://www.yeohangshop.com";
//        deleteCookie();

    }

    @Override
    protected void onResume() {
        super.onResume();
        createIntroView();

        // youtube 백그라운드 실행 중지 적용
        try {
            Class.forName("android.webkit.WebView")
                    .getMethod("onResume", (Class[]) null)
                    .invoke(webview, (Object[]) null);
        } catch(Exception e) {
            e.printStackTrace();
        }

        if(MY_BUILD_TYPE.equals("debug")){

        }
    }
    private void createIntroView()
    {
        if(introView!=null) return;

        if (android.os.Build.VERSION.SDK_INT == Build.VERSION_CODES.O){     // SDK 26
            return;
        }

        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);

        introView = this.getLayoutInflater().inflate(R.layout.intro_icon, null);
//        ImageView imageViewIntro = (ImageView)introView.findViewById(R.id.imageViewIntro);
//        Random random = new Random();
//        int rnd = random.nextInt(2);
//        if(rnd == 1){
//            imageViewIntro.setBackgroundResource(R.drawable.intro_image1);
//        }else{
//            imageViewIntro.setBackgroundResource(R.drawable.intro_image2);
//        }

        introView.setLayoutParams(new ViewGroup.LayoutParams(dm.widthPixels,dm.heightPixels));

        rl_main.addView(introView);
        introView.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View arg0) {
                hideIntroView();
            }
        });
//        Utilities.showSpinner(mContext);
        Handler h = new Handler();
        h.postDelayed(new Runnable(){
            @Override
            public void run() {
                hideIntroView();
            }
        }, 1000);
    }
    private void hideIntroView()
    {
        if(introView!=null){
            rl_main.removeView(introView);
            Util.DEBUG("hideIntroView !!! ");
//            Utilities.hideSpinner();
        }
    }
    private void goLink(){
        // https://support.google.com/faqs/answer/9084685
        // https://developer111.tistory.com/29
        // 푸시 메시지 링크가 있는 경우 처리
        String target_link = "";
        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if( bundle != null){
            if(bundle.getString("link") != null && !bundle.getString("link").equalsIgnoreCase("")) {
                target_link = bundle.getString("link");
                Log.e("TAS", "link: "+target_link);
                START_URL = target_link;
            }else{  // 링크값이 없는 경우

            }
        }
        Log.d(TAG,"START_URL: "+START_URL);
        webview.loadUrl(START_URL);
//        webview.loadUrl("file:///android_asset/sample.html");
    }

    View.OnClickListener mClickListener = new View.OnClickListener(){

        @Override
        public void onClick(View v) {
//            switch(v.getId()) {
//                case R.id.btn_go:
//                    String START_URL_INPUT = "https://"+edt_url.getText().toString();
//                    webview.loadUrl(START_URL_INPUT);
//                    webview.setWebViewClient(new WebClient()); // 응용프로그램에서 직접 url 처리
//                    ll_header.setVisibility(View.GONE);
//                    break;
//                case R.id.btn_hide:
//                    ll_header.setVisibility(View.GONE);
////                    readQRCode(); // QR 스캔 시작  TODO 임시 테스트
//                    break;
//
//            }
        }
    };

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch(keyCode)
        {
            case KeyEvent.KEYCODE_BACK:
                break;

            case KeyEvent.KEYCODE_VOLUME_UP:
                if(MY_BUILD_TYPE.equals("debug")){
//                    User_Util.UToast.showShortToast("KEYCODE_VOLUME_UP");
//                    ll_header.setVisibility(View.GONE); // TODO 삭제할것
//                    return true;    // TODO 삭제할것
                }

            case KeyEvent.KEYCODE_VOLUME_DOWN:
                if(MY_BUILD_TYPE.equals("debug")) {
//                    User_Util.UToast.showShortToast("KEYCODE_VOLUME_DOWN");
//                    ll_header.setVisibility(View.VISIBLE);  // TODO 삭제할것
//                    return true;    // TODO 삭제할것
                }
        }
        return super.onKeyDown(keyCode, event);
    }

    @SuppressLint("MissingSuperCall")
//    @Override
//    public void onBackPressed() {
//        if(webview.canGoBack()){
//
//            if(webview.getUrl().equals(START_URL)) {    //뒤로버튼 누를때 메인화면이면
////                AlertDialog.Builder builder = new AlertDialog.Builder(this);     // 여기서 this는 Activity의 this
////                // 여기서 부터는 알림창의 속성 설정
////                builder.setTitle("타이틀")        // 제목 설정
////                        .setMessage("앱을 종료 하시 겠습니까?")        // 메세지 설정
////                        .setCancelable(false)        // 뒤로 버튼 클릭시 취소 가능 설정
////                        .setNegativeButton("취소", new DialogInterface.OnClickListener(){	// 취소 버튼 클릭시 설정
////                            public void onClick(DialogInterface dialog, int whichButton){
////                                dialog.cancel();
////                            }
////                        })
////                        .setPositiveButton("확인", new DialogInterface.OnClickListener(){       // 확인 버튼 클릭시 설정
////                            public void onClick(DialogInterface dialog, int whichButton){
////                                finish();
////                            }
////                        });
////
////                AlertDialog dialog = builder.create();    // 알림창 객체 생성
////                dialog.show();    // 알림창 띄우기
//                backPressCloseHandler.onBackPressed();
//            }else if(webview.getUrl().contains(LOGIN_PAGE)){	//뒤로버튼 누를때 로그인화면이면
//                backPressCloseHandler.onBackPressed();
//            }else{
//                webview.goBack();
//            }
//            return;
//        }else{
////            AlertDialog.Builder builder = new AlertDialog.Builder(this);     // 여기서 this는 Activity의 this
////            // 여기서 부터는 알림창의 속성 설정
////            builder.setTitle("타이틀")        // 제목 설정
////                    .setMessage("앱을 종료 하시 겠습니까?")        // 메세지 설정
////                    .setCancelable(false)        // 뒤로 버튼 클릭시 취소 가능 설정
////                    .setNegativeButton("취소", new DialogInterface.OnClickListener(){	// 취소 버튼 클릭시 설정
////                        public void onClick(DialogInterface dialog, int whichButton){
////                            dialog.cancel();
////                        }
////                    })
////                    .setPositiveButton("확인", new DialogInterface.OnClickListener(){       // 확인 버튼 클릭시 설정
////                        public void onClick(DialogInterface dialog, int whichButton){
////                            finish();
////                        }
////                    });
////            AlertDialog dialog = builder.create();    // 알림창 객체 생성
////            dialog.show();    // 알림창 띄우기
//            backPressCloseHandler.onBackPressed();
//            return;
//        }
//        //super.onBackPressed();
//    }
    public void onBackPressed() {
        Log.d("YourActivity", "onBackPressed: Back button pressed");

        if (mWebViewPop != null && mWebViewPop.canGoBack()) {
            Log.d("YourActivity", "onBackPressed: Going back in popup WebView");
            mWebViewPop.goBack();
        } else if (mWebViewPop != null && !mWebViewPop.canGoBack()) {
            // 팝업 WebView가 존재하지만 뒤로 갈 수 없는 경우 팝업 창 닫기
            Log.d("YourActivity", "onBackPressed: Closing popup WebView since cannot go back");
            // 팝업 창을 닫는 코드 추가
            ViewGroup parentLayout = (ViewGroup) mWebViewPop.getParent();
            if (parentLayout != null) {
                parentLayout.removeView(mWebViewPop);
                mWebViewPop = null;  // 팝업 WebView를 null로 설정
            }
        }  else if (webview.canGoBack()) {
            Log.d("YourActivity", "onBackPressed: Going back in main WebView");
            String currentUrl = webview.getUrl();

            if (currentUrl.equals(START_URL)) {  // 메인 화면
                backPressCloseHandler.onBackPressed();
            } else if (currentUrl.contains(LOGIN_PAGE)) {  // 로그인 화면
                backPressCloseHandler.onBackPressed();
            } else {
                // 새창 웹뷰가 열린 경우
                if (isNewWebViewOpened(currentUrl)) {
                    // 새창인 경우 뒤로 가기
                    webview.goBack();
                } else {
                    // 일반 웹뷰 뒤로 가기
                    webview.goBack();
                }
            }
            return;
        } else {
            // WebView에서 더 이상 뒤로 갈 수 없다면 앱 종료 확인 창
            backPressCloseHandler.onBackPressed();
            return;
        }
    }

    private boolean isNewWebViewOpened(String url) {
        // 새창을 여는 특정 URL 패턴을 검증
        return url.startsWith("myapp://");  // 예시로 특정 URL scheme을 사용
    }

    private Uri getResultUri(Intent data) {
        Uri result = null;
        if (data == null || TextUtils.isEmpty(data.getDataString())) {
            // If there is not data, then we may have taken a photo
            if (mCameraPhotoPath != null) {
                result = Uri.parse(mCameraPhotoPath);
            }
        } else {
            String filePath = "";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                filePath = data.getDataString();
            } else {
                filePath = "file:" + RealPathUtil.getRealPath(this, data.getData());
            }
            result = Uri.parse(filePath);
        }

        return result;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "===> onActivityResult requestCode :: " + requestCode + ", resultCode :: " + resultCode);
        try {
            if (requestCode == FILECHOOSER_NORMAL_REQ_CODE && resultCode == RESULT_OK) {    // 갤러리 등
                Log.d(TAG, "onActivityResult requestCode :: 갤러리 등 ?? " + requestCode + ", resultCode :: " + resultCode);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    if (filePathCallbackLollipop == null) {
                        super.onActivityResult(requestCode, resultCode, data);
                        return;
                    }
                    Uri[] results = new Uri[]{getResultUri(data)};

                    filePathCallbackLollipop.onReceiveValue(results);
                    filePathCallbackLollipop = null;
                } else {
                    if (filePathCallbackNormal == null) {
                        super.onActivityResult(requestCode, resultCode, data);
                        return;
                    }
                    Uri result = getResultUri(data);

                    Log.d(getClass().getName(), "openFileChooser : " + result);
                    filePathCallbackNormal.onReceiveValue(result);
                    filePathCallbackNormal = null;
                }
            } else {    // 카메라
                Log.d(TAG, "onActivityResult requestCode :: 카메라 ?? " + requestCode + ", resultCode :: " + resultCode);
                if (filePathCallbackLollipop != null) filePathCallbackLollipop.onReceiveValue(null);
                if (filePathCallbackNormal != null) filePathCallbackNormal.onReceiveValue(null);
                filePathCallbackLollipop = null;
                filePathCallbackNormal = null;
                super.onActivityResult(requestCode, resultCode, data);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

//    @Override
//    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
//        // 권한요청에 대한 결과 처리, android 13 이전 버전은 이리로 오지 않음
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
//        Util.DEBUG("requestCode: "+ requestCode);
//        Util.DEBUG("permissions: "+ permissions);
//        Util.DEBUG("grantResults: "+ grantResults);
//
//// 디버그 로그 추가
//        Log.d("requestCode", String.valueOf(requestCode));
//        Log.d("permissions", Arrays.toString(permissions));
//        Log.d("grantResults", Arrays.toString(grantResults));
//
//        switch (requestCode){
//            case 100 :
//
//                if (permissions[0].equals(Manifest.permission.CAMERA)) {
////                if(permissions[0].equals("android.permission.CAMERA ")){  // 알림(noti) 결과
//                    // 카메라 권한 확인 요청
//                    if (PermissionUtil.checkGrantedAllPermissions(MainActivity.this, mRequiredCameraPermissions)) {
//                        // 카메라 권한이 있는 경우
//                    } else {
//                        //Toast.makeText(getApplicationContext(),"카메라를 사용하기 위해서는 관련 권한 요청을 허용해 주셔야 이용이 가능합니다.",Toast.LENGTH_LONG).show();
//                        checkCameraPermission();  // 카메라 권한 재요청
//                    }
//                }
//                break;
//        }
//    }

@Override
public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);

    if (requestCode == 100) {
        if (grantResults.length > 0) {
            boolean cameraPermissionGranted = false;
            boolean storagePermissionGranted = false;
            boolean readMediaImagesPermissionGranted = false;

            // Check permissions safely to prevent ArrayIndexOutOfBoundsException
            if (permissions.length > 0 && grantResults.length > 0) {
                // Camera permission
                cameraPermissionGranted = grantResults[0] == PackageManager.PERMISSION_GRANTED;

                // Storage permission (if applicable)
                if (permissions.length > 1 && grantResults.length > 1) {
                    storagePermissionGranted = grantResults[1] == PackageManager.PERMISSION_GRANTED;
                }

                // Media Images permission (if applicable)
                if (permissions.length > 2 && grantResults.length > 2) {
                    readMediaImagesPermissionGranted = grantResults[2] == PackageManager.PERMISSION_GRANTED;
                }
            }

            Log.d("Permissions", "카메라 권한: " + (cameraPermissionGranted ? "허용" : "거부"));
            Log.d("Permissions", "저장소 권한: " + (storagePermissionGranted ? "허용" : "거부"));
            Log.d("Permissions", "미디어 이미지 권한: " + (readMediaImagesPermissionGranted ? "허용" : "거부"));

            // 권한에 따른 처리
            if (cameraPermissionGranted && storagePermissionGranted && readMediaImagesPermissionGranted) {
                // 모든 권한이 허용된 경우
                Log.d("Permissions", "모든 권한이 허용됨.");
                // 권한이 허용되었을 때 필요한 동작을 실행
            } else {
                // 하나라도 거부된 경우
                Log.d("Permissions", "권한이 거부됨.");
                // 권한이 거부되었을 때 처리할 로직 추가
                // 예: 사용자에게 권한을 허용하라는 메시지 표시
                //Toast.makeText(this, "모든 권한을 허용해야 앱을 정상적으로 사용할 수 있습니다.", Toast.LENGTH_LONG).show();
                // 필요한 경우 권한을 다시 요청하거나 앱의 기능을 제한할 수 있습니다.
            }
        }
    }
}


//public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
//    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
//
//    if (requestCode == 100) {
//        if (grantResults.length > 0) {
//            boolean cameraPermissionGranted = grantResults[0] == PackageManager.PERMISSION_GRANTED;
//            boolean storagePermissionGranted = grantResults[1] == PackageManager.PERMISSION_GRANTED;
//
//            Log.d("Permissions", "카메라 권한: " + (cameraPermissionGranted ? "허용" : "거부"));
//            Log.d("Permissions", "저장소 권한: " + (storagePermissionGranted ? "허용" : "거부"));
//
//            // 권한에 따른 처리
//            if (cameraPermissionGranted && storagePermissionGranted) {
//                // 권한 허용된 경우
//            } else {
//                // 권한 거부된 경우
//            }
//        }
//    }
//}

//private void requestPermissions() {
//    // Android 13 이상과 미만 권한 요청 분기
//    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//        String[] requiredPermissions = {
//                Manifest.permission.CAMERA,
//                Manifest.permission.READ_MEDIA_IMAGES  // 안드로이드 13 이상에서 사용하는 권한
//        };
//
//        // 권한이 없는 경우 권한 요청
//        if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
//                ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
//            ActivityCompat.requestPermissions(MainActivity.this, requiredPermissions, 100); // 요청 코드 100
//        } else {
//            // 권한이 이미 허용된 경우 카메라 실행
//            runCamera(true);
//        }
//
//    } else {
//        String[] requiredPermissions = {
//                Manifest.permission.CAMERA,
//                Manifest.permission.READ_EXTERNAL_STORAGE  // 안드로이드 13 미만에서 사용하는 권한
//        };
//
//        // 권한이 없는 경우 권한 요청
//        if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
//                ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
//            ActivityCompat.requestPermissions(MainActivity.this, requiredPermissions, 100); // 요청 코드 100
//        } else {
//            // 권한이 이미 허용된 경우 카메라 실행
//            runCamera(true);
//        }
//    }
//}
//
//    @Override
//    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
//
//        if (requestCode == 100) {
//            boolean cameraPermissionGranted = false;
////            boolean storagePermissionGranted = false;
//
//            // 권한 요청에 대한 결과 처리
//            for (int i = 0; i < permissions.length; i++) {
//                if (permissions[i].equals(Manifest.permission.CAMERA)) {
//                    cameraPermissionGranted = grantResults[i] == PackageManager.PERMISSION_GRANTED;
//                }
////                else if (permissions[i].equals(Manifest.permission.READ_EXTERNAL_STORAGE) ||
////                        permissions[i].equals(Manifest.permission.READ_MEDIA_IMAGES)) {
////                    storagePermissionGranted = grantResults[i] == PackageManager.PERMISSION_GRANTED;
////                }
//            }
//
//
//            if (cameraPermissionGranted) {
//                // 권한이 모두 허용된 경우
//                Log.d("onRequestPermissionsResult", "모든 권한 허용됨");
//                Toast.makeText(MainActivity.this, "모든 권한 허용됨", Toast.LENGTH_SHORT).show();
//                runCamera(true);
//            } else {
//                // 권한이 거부된 경우
//                Log.d("onRequestPermissionsResult", "권한 거부됨");
//                Toast.makeText(MainActivity.this, "카메라 및 저장소 권한이 필요합니다.", Toast.LENGTH_SHORT).show();
//            }
//        }
//    }







    private class WebClient extends WebViewClient {
        final static String TAG = "TravelApp";
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            Util.DEBUG("url: "+ url);

            try {
                if(url.toLowerCase().endsWith(".pdf") || url.toLowerCase().endsWith(".hwp") || url.toLowerCase().endsWith(".doc") || url.toLowerCase().endsWith(".docx") || url.toLowerCase().endsWith(".xls") || url.toLowerCase().endsWith(".xlsx") || url.toLowerCase().endsWith(".ppt") || url.toLowerCase().endsWith(".pptx") ) {
                    DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
                    request.allowScanningByMediaScanner();
                    request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    // 마지막 구분자를 파일명으로 지정. 확장자를 포함하여야 내 파일에서 열린다.
                    String filename[] = url.split("/");
                    String myFilename = filename[filename.length - 1];

                    MimeTypeMap mtm = MimeTypeMap.getSingleton();
                    String fileExtension = myFilename.substring(myFilename.lastIndexOf(".") + 1, myFilename.length()).toLowerCase();
                    String mimeType = mtm.getMimeTypeFromExtension(fileExtension);
                    request.setMimeType(mimeType);
                    Log.e(TAG, "myFilename: " + myFilename);
                    Log.e(TAG, "mimeType: " + mimeType);
                    request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, filename[filename.length - 1]); //
                    DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                    dm.enqueue(request);
                }else if (url.startsWith("mailto:") || url.startsWith("tel:")) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                }else if (url.startsWith("myandroidpop://")) {  // 새창 띄우기
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW);
                    browserIntent.setData(Uri.parse(url.replace("myandroidpop://", "")));
                    startActivity(browserIntent);

                    // Nicepay 모듈 기능 추가
                }else if(url != null && (url.startsWith("intent:")
                        || url.contains("market://")
                        || url.contains("vguard")
                        || url.contains("droidxantivirus")
                        || url.contains("v3mobile")
                        || url.contains(".apk")
                        || url.contains("mvaccine")
                        || url.contains("smartwall://")
                        || url.contains("nidlogin://")
                        || url.contains("http://m.ahnlab.com/kr/site/download")) ) {
                    Intent intent = null;

                    try {
                        intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                    } catch (URISyntaxException ex) {
                        Log.e(TAG,"[error] Bad request uri format : [" + url + "] =" + ex.getMessage());
                        return false;
                    }

                    if( getPackageManager().resolveActivity(intent,0) == null ) {
                        String pkgName = intent.getPackage();
                        if( pkgName != null ) {
                            Uri uri = Uri.parse("market://search?q=pname:" + pkgName);
                            intent = new Intent(Intent.ACTION_VIEW, uri);
                            startActivity(intent);
                        }
                    } else {
                        Uri uri = Uri.parse(intent.getDataString());
                        intent = new Intent(Intent.ACTION_VIEW, uri);
                        startActivity(intent);
                    }

                }else if(url.startsWith("market://")){
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW);
                    browserIntent.setData(Uri.parse(url));
                    startActivity(browserIntent);
                } else if (url.startsWith("intent:")) {
                    try {
                        Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                        Intent existPackage = getPackageManager().getLaunchIntentForPackage(intent.getPackage());
                        if (existPackage != null) {
                            startActivity(intent);
                        } else {
                            Intent marketIntent = new Intent(Intent.ACTION_VIEW);
                            marketIntent.setData(Uri.parse("market://details?id=" + intent.getPackage()));
                            startActivity(marketIntent);
                        }
                        return true;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }else if(!url.startsWith("http")){  // ex) vguardend://
                    try {
                        Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                        Intent existPackage = getPackageManager().getLaunchIntentForPackage(intent.getPackage());
                        if (existPackage != null) {
                            startActivity(intent);
                        } else {
                            Intent marketIntent = new Intent(Intent.ACTION_VIEW);
                            marketIntent.setData(Uri.parse("market://details?id=" + intent.getPackage()));
                            startActivity(marketIntent);
                        }
                        return true;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }else{
                    view.loadUrl(url);
                }
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
            return true;
        }
        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            // TODO Auto-generated method stub
            //super.onPageStarted(view, url, favicon);
//            Utilities.showSpinner(mContext);

        }

        @Override
        public void onPageFinished(WebView view, String url) {
            //Log.d(TAG, "onPageFinished " + url);
//            if(introView!=null){
//                hideIntroView();
//                introView=null;
//            }
//            Utilities.hideSpinner();
        }

    }

    private File createImageFile() throws IOException {
        try{
            // Create an image file name
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String imageFileName = "JPEG_" + timeStamp + "_";
            Log.d(TAG,"imageFileName =====>"+imageFileName);

            File storageDir = null;
            if(Environment.getExternalStorageState().equals(Environment.DIRECTORY_PICTURES)){
                Log.d(TAG,"Environment.DIRECTORY_PICTURES =====> true ");
                storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
            }else{
                Log.d(TAG,"Environment.DIRECTORY_PICTURES =====> false ????? ");
                storageDir = this.getExternalFilesDir(null);
            }
            Log.d(TAG,"storageDir =====>"+storageDir);

            File imageFile = File.createTempFile(
                    imageFileName,  /* prefix */
                    ".jpg",         /* suffix */
                    storageDir      /* directory */
            );
            Log.d(TAG,"imageFile =====>"+imageFile);
            return imageFile;
        } catch (Exception e) {
            Log.e(TAG,"===> createImageFile() error !!!!!!");
            e.printStackTrace();
            return null;
        }
    }

    // 카메라 기능 구현
//    private void runCamera(boolean _isCapture)
//    {
//
//        Intent intentCamera = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
//        //intentCamera.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//        //            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
//        Log.d("runCamera", "000000");
//        if (intentCamera.resolveActivity(getPackageManager()) != null) {
//            Log.d("runCamera", "1111111");
//
//            // Create the File where the photo should go
//            File photoFile = null;
//            try {
//                Log.d("runCamera", "22222222");
//                photoFile = createImageFile();
//                intentCamera.putExtra("PhotoPath", mCameraPhotoPath);
//            } catch (IOException ex) {
//                // Error occurred while creating the File
//                Log.e(getClass().getName(), "Unable to create Image File", ex);
//            }
//
//            // Continue only if the File was successfully created
//            if (photoFile != null) {
//                Log.d("runCamera", "33333333");
//                mCameraPhotoPath = "file:" + photoFile.getAbsolutePath();
//                intentCamera.putExtra(MediaStore.EXTRA_OUTPUT,
//                        Uri.fromFile(photoFile));
//            } else {
//                Log.d("runCamera", "444444444");
//                intentCamera = null;
//            }
//
//            try{
//                Log.d("runCamera", "55555555");
//                //        // File 객체의 URI 를 얻는다.
//                if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
//                {
//                    Log.d("runCamera", "66666666666");
//                    String strpa = getApplicationContext().getPackageName();
//                    Log.d(TAG,"strpa =====>"+strpa);
//                    Log.d(TAG,"photoFile =====>"+photoFile);
//                    // AndroidManifest.xml에 meta-data android.support.FILE_PROVIDER_PATHS 추가 필요
//                    cameraImageUri = FileProvider.getUriForFile(this, strpa + ".fileprovider", photoFile);
//                }
//                else
//                {
//                    Log.d("runCamera", "7777777777");
//                    cameraImageUri = Uri.fromFile(photoFile);
//                }
//                intentCamera.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
//            }catch (Exception e){
//                Log.e(TAG,"error =====>"+ e.getMessage());
//            }
//
//            Log.d("runCamera", "88888888");
//            if (!_isCapture)
//            { // 선택팝업 카메라, 갤러리 둘다 띄우고 싶을 때
//                Log.d("runCamera", "9999999999");
//                Intent pickIntent = new Intent(Intent.ACTION_PICK);
//                pickIntent.setType(MediaStore.Images.Media.CONTENT_TYPE);
//                pickIntent.setData(MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
//
//                String pickTitle = "사진 가져올 방법을 선택하세요.";
//                Intent chooserIntent = Intent.createChooser(pickIntent, pickTitle);
//
//                // 카메라 intent 포함시키기..
//                chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Parcelable[]{intentCamera});
//                //            startActivityForResult(chooserIntent, FILECHOOSER_LOLLIPOP_REQ_CODE);
//                startActivityForResult(chooserIntent, FILECHOOSER_NORMAL_REQ_CODE);
//            }
//            else
//            {// 바로 카메라 실행..
//                Log.d("runCamera", "101010101010101010");
//                //            startActivityForResult(intentCamera, FILECHOOSER_LOLLIPOP_REQ_CODE);
//                startActivityForResult(intentCamera, FILECHOOSER_NORMAL_REQ_CODE);
//            }
//
//        }
//    }
    private void runCamera(boolean _isCapture) {

        // 권한 확인
        if (!PermissionUtil.checkGrantedAllPermissions(this, mRequiredCameraPermissions)) {
            // 권한이 없으면 요청
            PermissionUtil.requestDeniedPermissions(this, mRequiredCameraPermissions, PermissionUtil.REQUEST_CODE_CAMERA_PERMISSIONS);
            return; // 권한 요청 후 반환
        }

        Intent intentCamera = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (intentCamera.resolveActivity(getPackageManager()) != null) {

            // Create the File where the photo should go
            File photoFile = null;
            try {
                photoFile = createImageFile(); // createImageFile() 메서드에서 파일을 생성
                intentCamera.putExtra("PhotoPath", mCameraPhotoPath);
            } catch (IOException ex) {
                Log.e(getClass().getName(), "Unable to create Image File", ex);
            }

            // Continue only if the File was successfully created
            if (photoFile != null) {
                mCameraPhotoPath = "file:" + photoFile.getAbsolutePath();
                intentCamera.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(photoFile));
            } else {
                intentCamera = null;
            }

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    String strpa = getApplicationContext().getPackageName();
                    Log.d(TAG,"strpa =====>"+strpa);
                    Log.d(TAG,"photoFile =====>"+photoFile);
                    // AndroidManifest.xml에 meta-data android.support.FILE_PROVIDER_PATHS 추가 필요
                    cameraImageUri = FileProvider.getUriForFile(this, strpa + ".fileprovider", photoFile);
                } else {
                    cameraImageUri = Uri.fromFile(photoFile);
                }
                intentCamera.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
            } catch (Exception e) {
                Log.e(TAG, "error =====>" + e.getMessage());
            }

            if (!_isCapture) {

                if (PermissionUtil.checkGrantedAllPermissions(this, mRequiredImagesPermissions)) {
                    Intent pickIntent = new Intent(Intent.ACTION_PICK);
//                    pickIntent.setType(MediaStore.Images.Media.CONTENT_TYPE);
//                    pickIntent.setData(MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    pickIntent.setType("image/*"); // 이미지 파일만 선택 가능
                    pickIntent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false); // 여러 사진 선택을 허용하려면 true로 설정


                    String pickTitle = "사진 가져올 방법을 선택하세요.";
                    Intent chooserIntent = Intent.createChooser(pickIntent, pickTitle);


                    // 권한이 있는 경우에만 카메라 Intent 추가
                    if (PermissionUtil.checkGrantedAllPermissions(this, mRequiredCameraPermissions)) {
                        chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Parcelable[]{intentCamera});
                    }

                    startActivityForResult(chooserIntent, FILECHOOSER_NORMAL_REQ_CODE);
                }

            } else {
                startActivityForResult(intentCamera, FILECHOOSER_NORMAL_REQ_CODE);
            }
        }
    }


    private class MyWebChromeClient extends WebChromeClient {

//        @Override
//        public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
//
//            try{
//                Log.e(TAG, "MyWebChromeClient - onCreateWindow " + view.getUrl() + ", " + view.getSettings());
//
//                // android WebView에서 target="_blank" 속성을 가진 a 태그에 대해서 처리
//                // https://wellsw.tistory.com/37
//                // 사용자가 웹뷰에서 클릭한 정보를 획득
//                WebView.HitTestResult result = view.getHitTestResult();
//
//                // url 획득
//                String data = result.getExtra();
//                Log.d(TAG,"Uri data : " + data);
//
//                // url을 open
//                Context context = view.getContext();
//                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(data));
//                context.startActivity(browserIntent);
//                return false;
//            }catch (Exception e){
//                e.printStackTrace();
//                return false;
//            }
//
//
//        } // end onCreateWindow
//@Override
//public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
//    WebView mWebViewPop = new WebView(view.getContext());
//
//    // WebView 설정
//    mWebViewPop.getSettings().setJavaScriptEnabled(true); // JavaScript 활성화
//    mWebViewPop.getSettings().setUserAgentString("Mozilla/5.0 (Linux; Android 12; SM-S901N Build/SP1A.210812.016; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Mobile Safari/537.36"); // 사용자 에이전트 변경
//
//    mWebViewPop.setWebViewClient(new WebViewClient() {
//        @Override
//        public void onPageStarted(WebView view, String url, Bitmap favicon) {
//            super.onPageStarted(view, url, favicon);
//            Log.d("WebView", "Page started: " + url);
//        }
//
//        @Override
//        public void onPageFinished(WebView view, String url) {
//            super.onPageFinished(view, url);
//            Log.d("WebView", "Page finished: " + url);
//        }
//    });
//
//    // WebViewClient 설정
//    mWebViewPop.setWebChromeClient(new WebChromeClient());
//
//    // 새로운 WebView를 Message 객체에 설정
//    WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
//    transport.setWebView(mWebViewPop);
//    resultMsg.sendToTarget();
//
//    // 새로운 레이아웃 생성 (WebView와 닫기 버튼을 포함)
//    LinearLayout layout = new LinearLayout(view.getContext());
//    layout.setOrientation(LinearLayout.VERTICAL);
//
//    // WebView와 닫기 버튼을 레이아웃에 추가
//    layout.addView(mWebViewPop);
//
//    // WebView 크기 조정 (화면 크기에 맞게 설정)
//    LinearLayout.LayoutParams webViewLayoutParams = new LinearLayout.LayoutParams(
//            LinearLayout.LayoutParams.MATCH_PARENT, // 너비는 화면에 맞게
//            0, // 높이는 상대적으로 설정
//            1f  // 비율을 1:1로 설정
//    );
//    mWebViewPop.setLayoutParams(webViewLayoutParams);
//
//    // WebView를 기존 레이아웃에 추가
//    ViewGroup parentLayout = (ViewGroup) findViewById(android.R.id.content);
//    parentLayout.addView(layout);
//
//    // 뒤로가기 버튼 눌렀을 때 팝업 닫기 처리
//    mWebViewPop.setOnKeyListener(new View.OnKeyListener() {
//        @Override
//        public boolean onKey(View v, int keyCode, KeyEvent event) {
//            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
//                // 뒤로가기 버튼 눌렀을 때 WebView가 뒤로 갈 수 있으면 뒤로 가고, 그렇지 않으면 닫기
//                if (mWebViewPop.canGoBack()) {
//                    mWebViewPop.goBack();
//                } else {
//                    // WebView 닫기
//                    ViewGroup parent = (ViewGroup) layout.getParent();
//                    if (parent != null) {
//                        parent.removeView(layout);
//                    }
//                }
//                return true;
//            }
//            return false;
//        }
//    });
//
//    return true;
//}

        @Override
        public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
            mWebViewPop = new WebView(view.getContext());

            // WebView 설정
            mWebViewPop.getSettings().setJavaScriptEnabled(true); // JavaScript 활성화
            mWebViewPop.getSettings().setUserAgentString("Mozilla/5.0 (Linux; Android 12; SM-S901N Build/SP1A.210812.016; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Mobile Safari/537.36"); // 사용자 에이전트 변경

            mWebViewPop.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageStarted(WebView view, String url, Bitmap favicon) {
                    super.onPageStarted(view, url, favicon);
                    Log.d("WebView", "Page started: " + url);
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    Log.d("WebView", "Page finished: " + url);
                }
            });

            mWebViewPop.setWebChromeClient(new WebChromeClient() {
                @Override
                public void onCloseWindow(WebView window) {
                    super.onCloseWindow(window);
                    // 팝업 창을 닫는 동작을 처리
                    // 여기에 WebView를 포함한 레이아웃을 제거하는 코드 추가
                    ViewGroup parentLayout = (ViewGroup) window.getParent();
                    if (parentLayout != null) {
                        parentLayout.removeView(window);
                    }
                }
            });

            // 새로운 WebView를 Message 객체에 설정
            WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
            transport.setWebView(mWebViewPop);
            resultMsg.sendToTarget();

            // 새로운 레이아웃 생성 (WebView와 닫기 버튼을 포함)
            LinearLayout layout = new LinearLayout(view.getContext());
            layout.setOrientation(LinearLayout.VERTICAL);

            // WebView와 닫기 버튼을 레이아웃에 추가
            layout.addView(mWebViewPop);

            // WebView 크기 조정 (화면 크기에 맞게 설정)
            LinearLayout.LayoutParams webViewLayoutParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, // 너비는 화면에 맞게
                    0, // 높이는 상대적으로 설정
                    1f  // 비율을 1:1로 설정
            );
            mWebViewPop.setLayoutParams(webViewLayoutParams);

            // WebView를 기존 레이아웃에 추가
            ViewGroup parentLayout = (ViewGroup) findViewById(android.R.id.content);
            parentLayout.addView(layout);

            return true;
        }

//        @Override
//        public void onBackPressed() {
//            // 뒤로가기가 눌렸을 때 WebView 팝업을 닫기 처리
//            ViewGroup parentLayout = (ViewGroup) findViewById(android.R.id.content);
//            if (parentLayout != null) {
//                // 현재 레이아웃에 포함된 WebView가 있다면 제거
//                for (int i = 0; i < parentLayout.getChildCount(); i++) {
//                    View child = parentLayout.getChildAt(i);
//                    if (child instanceof LinearLayout) {
//                        LinearLayout layout = (LinearLayout) child;
//                        if (layout.getChildCount() > 0 && layout.getChildAt(0) instanceof WebView) {
//                            // WebView를 포함하는 레이아웃을 찾았다면 제거
//                            parentLayout.removeView(layout);
//                            return; // WebView 팝업 닫기 완료
//                        }
//                    }
//                }
//            }
//
//            super.onBackPressed(); // 기본 뒤로가기 동작 호출
//        }


//        @Override
//        public void onBackPressed() {
//            // 만약 WebView 팝업이 열려 있다면 뒤로가기 동작을 WebView에서 처리하거나 팝업을 닫는다.
//            WebView mWebViewPop = findViewById(R.id.your_webview_id); // WebView를 찾기
//            if (mWebViewPop != null && mWebViewPop.canGoBack()) {
//                mWebViewPop.goBack();
//            } else {
//                // WebView가 뒤로 갈 수 없다면 부모 레이아웃에서 WebView를 제거
//                ViewGroup layout = findViewById(R.id.webview_layout_id); // 해당 WebView를 감싸는 Layout
//                if (layout != null) {
//                    layout.removeView(mWebViewPop);
//                }
//                super.onBackPressed(); // 기본 뒤로가기 동작 호출
//            }
//        }



        @Override
        public boolean onJsAlert(WebView view, String url, String message, final JsResult result) {
            AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
            builder.setMessage(message)
                    .setPositiveButton("확인", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            result.confirm();
                        }
                    })
                    .setCancelable(false)
                    .create()
                    .show();
            return true;
        }

        @Override
        public boolean onJsConfirm(WebView view, String url, String message, final JsResult result){
            AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
            builder.setMessage(message)
                    .setPositiveButton("확인", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            result.confirm();
                        }
                    })
                    .setNegativeButton("취소", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            result.cancel();
                        }
                    })
                    .setCancelable(false)
                    .create()
                    .show();
            return true;
        }

        // For Android 5.0+ 카메라 - input type="file" 태그를 선택했을 때 반응, 20220418
//        @SuppressLint("ObsoleteSdkInt")
//        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
//        public boolean onShowFileChooser(
//                WebView webView, ValueCallback<Uri[]> filePathCallback,
//                FileChooserParams fileChooserParams) {
//            Log.d("onShowFileChooser", "5.0+");
//
//            // Callback 초기화
//            if (filePathCallbackLollipop != null) {
//                filePathCallbackLollipop.onReceiveValue(null);
//                filePathCallbackLollipop = null;
//            }
//            filePathCallbackLollipop = filePathCallback;
//
//            boolean isCapture = fileChooserParams.isCaptureEnabled();
//            Log.d("onShowFileChooser", "Capture enabled: " + isCapture);
//
//            // Context를 안전하게 캐스팅
//            Context context = webView.getContext();
//            if (context instanceof Activity) {
//                Activity activity = (Activity) context;
//
//                // 카메라 권한 확인
//                if (ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA)
//                        != PackageManager.PERMISSION_GRANTED) {
//                    // 권한이 없을 경우 권한 요청
//                    ActivityCompat.requestPermissions(
//                            activity,
//                            new String[]{Manifest.permission.CAMERA},
//                            100 // 요청 코드
//                    );
//                    return false; // 권한 요청 후 결과 처리 대기
//                } else {
//                    // 권한이 있을 경우 카메라 실행
//                    runCamera(isCapture);
//                    return true;
//                }
//            } else {
//                Log.e("onShowFileChooser", "Context is not an instance of Activity");
//                return false;
//            }
//        }

        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        public boolean onShowFileChooser(
                WebView webView, ValueCallback<Uri[]> filePathCallback,
                FileChooserParams fileChooserParams) {
            Log.d("onShowFileChooser", "5.0+");

            //카메라 권한 체크
//            checkCameraPermission();

            // Callback 초기화 (중요!)
            if (filePathCallbackLollipop != null) {
                filePathCallbackLollipop.onReceiveValue(null);
                filePathCallbackLollipop = null;
            }
            filePathCallbackLollipop = filePathCallback;

            // 카메라와 갤러리 실행 여부 확인
            boolean isCapture = fileChooserParams.isCaptureEnabled();
            Log.d("onShowFileChooser : ", String.valueOf(isCapture));
            // 카메라 실행
            runCamera(isCapture);

            return true;
        }

//        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
//        public boolean onShowFileChooser(
//                WebView webView, ValueCallback<Uri[]> filePathCallback,
//                FileChooserParams fileChooserParams) {
//            Log.d("onShowFileChooser", "5.0+");
//
//            // Callback 초기화 (중요!)
//            if (filePathCallbackLollipop != null) {
//                filePathCallbackLollipop.onReceiveValue(null);
//                filePathCallbackLollipop = null;
//            }
//            filePathCallbackLollipop = filePathCallback;
//
//            boolean isCapture = fileChooserParams.isCaptureEnabled();
//
//            Log.d("onShowFileChooser : " , String.valueOf(isCapture));
//            runCamera(isCapture);  // 카메라 기능 구현
//            return true;
//        }

    }

    private class AndroidBridge {

        @JavascriptInterface
        public void getDeviceInfo(String temp) { // must be final,   폰 고유값 전달
            handler.post(new Runnable() {
                public void run() {
                    String DeviceId = Settings.Secure.getString(mContext.getContentResolver(), Settings.Secure.ANDROID_ID);
                    String PackageName = mContext.getPackageName();
                    PackageInfo pInfo = null;
                    try {
                        pInfo = mContext.getPackageManager().getPackageInfo(mContext.getPackageName(), 0);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    String versionName = pInfo.versionName;//Version Name

                    webview.loadUrl("javascript:callDeviceInfo('"+versionName+"','android','"+Build.VERSION.SDK_INT+"','"+DeviceId+"','"+PackageName+"');");
                    if(MY_BUILD_TYPE.equals("debug")) {
                        Toast.makeText(mContext, "getDeviceInfo: " + versionName + "','android','" + Build.VERSION.SDK_INT + "','" + DeviceId + "','" + PackageName, Toast.LENGTH_SHORT).show();
                    }

                }
            });
        }

        @JavascriptInterface
        public void getTokenInfo(String temp) { // must be final,   토큰값 전달
            handler.post(new Runnable() {
                public void run() {



                }
            });
        }

        @JavascriptInterface
        public void goWebUrl(final String url) { // must be final,   기본 브라우져 호출
            handler.post(new Runnable() {
                public void run() {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW);
                    browserIntent.setData(Uri.parse(url));
                    if(MY_BUILD_TYPE.equals("debug")) {
                        Toast.makeText(mContext, "goWebUrl: " + url, Toast.LENGTH_SHORT).show();
                    }
                    try{
                        startActivity(browserIntent);
                    }catch (Exception e){

                    }

                }
            });
        }
        @JavascriptInterface
        public void goAppUpdate(final String arg) { // must be final,   앱 업데이트
            handler.post(new Runnable() {
                public void run() {
                    //Toast.makeText(mContext,"sendAndroidLatestVersion: "+arg,Toast.LENGTH_LONG).show();
                    Log.e(TAG,"최신안드로이드 앱버전 : "+ arg);
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("market://details?id="+getPackageName()));
                    startActivity(intent);
                    if(MY_BUILD_TYPE.equals("debug")) {
                        Toast.makeText(mContext, "goAppUpdate: " + arg, Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
        @JavascriptInterface
        public void goAppMarket(final String arg) { // must be final,   앱 마켓 이동
            handler.post(new Runnable() {
                public void run() {
                    //Toast.makeText(mContext,"sendAndroidLatestVersion: "+arg,Toast.LENGTH_LONG).show();
                    Log.e(TAG,"앱 패키지명 : "+ arg);
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("market://details?id="+arg));
                    startActivity(intent);
                    if(MY_BUILD_TYPE.equals("debug")) {
                        Toast.makeText(mContext, "goAppMarket: " + arg, Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
        @JavascriptInterface
        public void putUserData(final String userKey, final String userData) { // must be final,   사용자 정보 저장
            handler.post(new Runnable() {
                public void run() {
                    Log.e(TAG,"[save]userKey : "+ userKey+", userData : "+ userData);
                    if(!userKey.isEmpty() && userData != null){
                        if(MY_BUILD_TYPE.equals("debug")) {
                            Toast.makeText(mContext, "putUserData: " + userKey + ", " + userData, Toast.LENGTH_SHORT).show();
                        }
                        User_Util.USharedPreference.putSharedPreference(mContext,userKey,userData);
                    }
                }
            });
        }
        @JavascriptInterface
        public void getUserData(final String userKey) { // must be final,   사용자 정보 불러오기
            handler.post(new Runnable() {
                public void run() {
                    if(!userKey.isEmpty()){
                        //Toast.makeText(mContext,"getUserData: "+userKey,Toast.LENGTH_SHORT).show();
                        String userData = User_Util.USharedPreference.getSharedPreference(mContext,userKey);
                        Log.e(TAG,"[load]userKey : "+ userKey+", userData : "+ userData);
                        webview.loadUrl("javascript:callUserData('"+userKey+"','"+userData+"');");
                        if(MY_BUILD_TYPE.equals("debug")) {
                            Toast.makeText(mContext, "callUserData: " + userKey + "','" + userData + "');", Toast.LENGTH_SHORT).show();
                        }

                    }
                }
            });
        }
        @JavascriptInterface
        public void sendBadaroEvent(final String eventNm) { // must be final,   사용자 이벤트 전달
            handler.post(new Runnable() {
                public void run() {
                    if(!eventNm.isEmpty()){
                        Log.e(TAG,"sendBadaroEvent : "+ eventNm);
                        if(MY_BUILD_TYPE.equals("debug")) {
                            Toast.makeText(mContext, "sendBadaroEvent: " + eventNm + "');", Toast.LENGTH_SHORT).show();
                        }

                    }
                }
            });
        }
        @JavascriptInterface
        public void requestCameraPermission(String temp) { // must be final,   카메라 권한 요청
            handler.post(new Runnable() {
                public void run() {
                    Log.e(TAG,"requestCameraPermission");
                    // 카메라 권한 확인 요청
                    if (PermissionUtil.checkGrantedAllPermissions(MainActivity.this, mRequiredCameraPermissions)) {

                    } else {
                        //Toast.makeText(getApplicationContext(),"카메라를 사용하기 위해서는 관련 권한 요청을 허용해 주셔야 이용이 가능합니다.",Toast.LENGTH_LONG).show();
                        checkCameraPermission();  // 카메라 권한 재요청
                    }
                }
            });
        }
        @JavascriptInterface
        public void getCameraPermission(String temp) { // must be final,   카메라 권한 정보 얻기
            handler.post(new Runnable() {
                public void run() {
                    Boolean bCameraPermission = ActivityCompat.checkSelfPermission(MainActivity.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_DENIED;

                    Log.e(TAG,"[getCameraPermission] ");

                    if(MY_BUILD_TYPE.equals("debug")) {
                        Toast.makeText(mContext, "callCameraPermission: " + bCameraPermission, Toast.LENGTH_SHORT).show();
                    }
                    if(bCameraPermission == true){  //  카메라 권한 있음
                        webview.loadUrl("javascript:callCameraPermission('Y');");
                    }else{  // 카메라 권한 없음
                        webview.loadUrl("javascript:callCameraPermission('N');");
                    }

                }
            });
        }
    }

    // Declare the launcher at the top of your Activity/Fragment:
    // 여기 사용안함
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    // FCM SDK (and your app) can post notifications.
//                    Toast.makeText(this, "알림 권한 허용됨",Toast.LENGTH_SHORT).show();
                } else {
                    // TODO: Inform user that that your app will not show notifications.
//                    Toast.makeText(this, "알림 권한 거절됨", Toast.LENGTH_LONG).show();
                }
            });

    private void askNotificationPermission() {
        // 여기 사용안함
        // This is only necessary for API level >= 33 (TIRAMISU)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED) {
                // FCM SDK (and your app) can post notifications.
                // 이미 알림 권한이 허용된 상태
                Log.d(TAG,"이미 알림 권한이 허용된 상태");
            } else if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                // TODO: display an educational UI explaining to the user the features that will be enabled
                //       by them granting the POST_NOTIFICATION permission. This UI should provide the user
                //       "OK" and "No thanks" buttons. If the user selects "OK," directly request the permission.
                //       If the user selects "No thanks," allow the user to continue without notifications.
                Log.d(TAG,"사용자에게 알림 권한 선택하게");
            } else {
                // Directly ask for the permission
                // 사용자에게 알림 권한 요청
                Log.d(TAG,"사용자에게 알림 권한 요청");
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    public class WebAppInterface {
        @JavascriptInterface
        public void share(String url) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, url);
            startActivity(Intent.createChooser(shareIntent, "공유하기"));
        }
    }

}