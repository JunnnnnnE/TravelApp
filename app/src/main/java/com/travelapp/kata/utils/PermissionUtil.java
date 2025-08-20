package com.travelapp.kata.utils;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;
import android.text.TextUtils;

import androidx.annotation.IntDef;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Map;

/**
 * Created by eunhyeok.lee on 2016-05-12.
 *
 * 어플리케이션 권한 존재 여부 체크
 */
public class PermissionUtil
{
    @Retention(RetentionPolicy.SOURCE)
    @IntDef({GRANTED, DENIED, BLOCKED})
    public @interface PermissionStatus {}

    public static final int GRANTED = 0;
    public static final int DENIED = 1;
    public static final int BLOCKED = 2;
    public static final int REQUEST_CODE_MULTIPLE_PERMISSIONS = 100;

    public static final int REQUEST_CODE_LOCATION_PERMISSIONS = 200;
    public static final int REQUEST_CODE_CAMERA_PERMISSIONS = 300;
    public static final int REQUEST_CODE_NOTI_PERMISSIONS = 400;

    @PermissionStatus
    public static int getStatus(Activity activity, String permission)
    {
        if (ContextCompat.checkSelfPermission(activity, permission) != PackageManager.PERMISSION_GRANTED)
        {
            String permissionStatus = SharedPreferencesUtil.getString(activity, "PermissionStatus", permission);
            if (!ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
            && !TextUtils.isEmpty(permissionStatus) && String.valueOf(DENIED).equals(permissionStatus))
            {
                return BLOCKED;
            }
            return DENIED;
        }
        SharedPreferencesUtil.putString(activity, "PermissionStatus", permission, String.valueOf(GRANTED));
        return GRANTED;
    }

    public static String[] getPermissionsThatNotGranted(Activity activity, Map<String, Integer> requiredPermissions)
    {
        ArrayList<String> deniedPermissions = new ArrayList<>();

        for (String permission : requiredPermissions.keySet())
        {
            int status = getStatus(activity, permission);
            if (status != GRANTED)
            {
                deniedPermissions.add(permission);
                requiredPermissions.put(permission, status);
            }
        }

        return deniedPermissions.toArray(new String[deniedPermissions.size()]);
    }

    // 허용 되지 않은 권한 요청 메소드
    public static void requestDeniedPermissions(Activity activity, Map<String, Integer> requiredPermissions, int requestCode)
    {
        String[] deniedPermissions = PermissionUtil.getPermissionsThatNotGranted(activity, requiredPermissions);
        for (String deniedPermission : deniedPermissions) {
            SharedPreferencesUtil.putString(activity, "PermissionStatus", deniedPermission, String.valueOf(DENIED));
        }

        if (0 < deniedPermissions.length) {
            ActivityCompat.requestPermissions(activity, deniedPermissions, requestCode);
        }
    }

    // 요청 권한 허가 여부 체크
    public static boolean checkGrantedAllPermissions(Activity activity, Map<String, Integer> requiredPermissions)
    {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            for (String key : requiredPermissions.keySet()) {
                requiredPermissions.put(key, getStatus(activity, key));
//                if (key.compareTo(Manifest.permission.ACCESS_FINE_LOCATION) == 0) continue;
                if (requiredPermissions.get(key) != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            }
        }

        return true;
    }

    // 필수 권한 허가 여부 체크
    public static boolean isGrantedAllPermissions(String[] permissions, int[] grantResults) {
        for (int i = 0; i < permissions.length; i++) {
//            if(permissions[i].compareTo(Manifest.permission.ACCESS_FINE_LOCATION) == 0) continue;
            if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }

        return true;
    }
}
