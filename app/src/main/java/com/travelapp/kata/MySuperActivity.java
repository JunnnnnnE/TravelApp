package com.travelapp.kata;

import android.Manifest;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;


import com.travelapp.kata.utils.PermissionUtil;

import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public abstract class MySuperActivity extends AppCompatActivity {
    protected static final int REQUEST_PERMISSION_RESULT = 0x00F800;

    public Map<String, Integer> mRequiredPermissions = new HashMap<>();
    public Map<String, Integer> mRequiredCameraPermissions = new HashMap<>();   // 카메라 권한
    public Map<String, Integer> mRequiredNotiPermissions = new HashMap<>();
    public Map<String, Integer> mRequiredImagesPermissions = new HashMap<>();   // 카메라 권한

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if(Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            mRequiredCameraPermissions.put(Manifest.permission.WRITE_EXTERNAL_STORAGE, PackageManager.PERMISSION_DENIED);
        }
        mRequiredPermissions.put(Manifest.permission.ACCESS_FINE_LOCATION, PackageManager.PERMISSION_DENIED);
        mRequiredPermissions.put(Manifest.permission.READ_PHONE_STATE, PackageManager.PERMISSION_DENIED);
        mRequiredCameraPermissions.put(Manifest.permission.CAMERA, PackageManager.PERMISSION_DENIED);

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            mRequiredImagesPermissions.put(Manifest.permission.READ_MEDIA_IMAGES, PackageManager.PERMISSION_DENIED);
//            mRequiredNotiPermissions.put(Manifest.permission.READ_MEDIA_VIDEO, PackageManager.PERMISSION_DENIED);
            mRequiredNotiPermissions.put(Manifest.permission.POST_NOTIFICATIONS, PackageManager.PERMISSION_DENIED);
        }

    }

    /**
     * 카메라 퍼미션 확인 요청
     */
    public void checkCameraPermission() {
        PermissionUtil.requestDeniedPermissions(MySuperActivity.this, mRequiredCameraPermissions, PermissionUtil.REQUEST_CODE_CAMERA_PERMISSIONS);
    }

    /**
     * 알림 퍼미션 확인 요청
     */
//    public void checkNotiPermission() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            // TIRAMISU 이상일 때 권한 체크
//            String[] requiredPermissions = {
//                    Manifest.permission.POST_NOTIFICATIONS,
//                    Manifest.permission.CAMERA,
//                    Manifest.permission.READ_MEDIA_IMAGES
//            };
//
//            // 권한 체크
//            List<String> permissionsToRequest = new ArrayList<>();
//            for (String permission : requiredPermissions) {
//                if (ContextCompat.checkSelfPermission(MySuperActivity.this, permission) != PackageManager.PERMISSION_GRANTED) {
//                    // 권한이 없는 경우, 요청 목록에 추가
//                    permissionsToRequest.add(permission);
//                }
//            }
//
//            // 권한이 없는 경우에만 요청
//            if (!permissionsToRequest.isEmpty()) {
//                ActivityCompat.requestPermissions(
//                        MySuperActivity.this,
//                        permissionsToRequest.toArray(new String[0]),  // 리스트를 배열로 변환
//                        100  // 요청 코드
//                );
//            } else {
//                Log.d("Permissions", "모든 권한이 이미 허용됨.");
//            }
//
//        } else {
//            // TIRAMISU 미만일 때 권한 체크 (권한 요청은 필요 없을 수도 있음)
//            String[] requiredPermissions = {
//                    Manifest.permission.CAMERA,
//                    Manifest.permission.READ_EXTERNAL_STORAGE
//            };
//
//            // 권한 체크
//            List<String> permissionsToRequest = new ArrayList<>();
//            for (String permission : requiredPermissions) {
//                if (ContextCompat.checkSelfPermission(MySuperActivity.this, permission) != PackageManager.PERMISSION_GRANTED) {
//                    // 권한이 없는 경우, 요청 목록에 추가
//                    permissionsToRequest.add(permission);
//                }
//            }
//            // 권한이 없는 경우에만 요청
//            if (!permissionsToRequest.isEmpty()) {
//                ActivityCompat.requestPermissions(
//                        MySuperActivity.this,
//                        permissionsToRequest.toArray(new String[0]),  // 리스트를 배열로 변환
//                        100  // 요청 코드
//                );
//            } else {
//                Log.d("Permissions", "모든 권한이 이미 허용됨.");
//            }
//        }
//    }
//    public void checkNotiPermission() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            // TIRAMISU 이상일 때 권한 체크
//            String[] requiredPermissions = {
//                    Manifest.permission.POST_NOTIFICATIONS,
//                    Manifest.permission.CAMERA,
//                    Manifest.permission.READ_MEDIA_IMAGES
//            };
//
//            // 권한 체크
//            List<String> permissionsToRequest = new ArrayList<>();
//            for (String permission : requiredPermissions) {
//                if (ContextCompat.checkSelfPermission(MySuperActivity.this, permission) != PackageManager.PERMISSION_GRANTED) {
//                    // 권한이 없는 경우, 요청 목록에 추가
//                    permissionsToRequest.add(permission);
//                }
//            }
//
//            // 권한이 없는 경우에만 요청
//            if (!permissionsToRequest.isEmpty()) {
//                ActivityCompat.requestPermissions(
//                        MySuperActivity.this,
//                        permissionsToRequest.toArray(new String[0]),  // 리스트를 배열로 변환
//                        100  // 요청 코드
//                );
//            } else {
//                Log.d("Permissions", "모든 권한이 이미 허용됨.");
//            }
//
//        } else {
//            // TIRAMISU 미만일 때 권한 체크 (권한 요청은 필요 없을 수도 있음)
//            String[] requiredPermissions = {
//                    Manifest.permission.CAMERA,
//                    Manifest.permission.READ_EXTERNAL_STORAGE
//            };
//
//            // 권한 체크
//            List<String> permissionsToRequest = new ArrayList<>();
//            for (String permission : requiredPermissions) {
//                if (ContextCompat.checkSelfPermission(MySuperActivity.this, permission) != PackageManager.PERMISSION_GRANTED) {
//                    // 권한이 없는 경우, 요청 목록에 추가
//                    permissionsToRequest.add(permission);
//                }
//            }
//
//            // 권한이 없는 경우에만 요청
//            if (!permissionsToRequest.isEmpty()) {
//                ActivityCompat.requestPermissions(
//                        MySuperActivity.this,
//                        permissionsToRequest.toArray(new String[0]),  // 리스트를 배열로 변환
//                        100  // 요청 코드
//                );
//            } else {
//                Log.d("Permissions", "모든 권한이 이미 허용됨.");
//            }
//        }
//    }

    public void checkNotiPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // TIRAMISU 이상일 때 권한 체크
            String[] requiredPermissions = {
                    Manifest.permission.POST_NOTIFICATIONS,
                    Manifest.permission.CAMERA,
//                    Manifest.permission.READ_MEDIA_IMAGES
            };

            // 권한 체크
            List<String> permissionsToRequest = new ArrayList<>();
            for (String permission : requiredPermissions) {
                if (ContextCompat.checkSelfPermission(MySuperActivity.this, permission) != PackageManager.PERMISSION_GRANTED) {
                    // 권한이 없는 경우, 요청 목록에 추가
                    permissionsToRequest.add(permission);
                }
            }

            // 권한이 없는 경우에만 요청
            if (!permissionsToRequest.isEmpty()) {
                // 권한 요청 전에 사용자에게 안내하는 다이얼로그 표시
                new AlertDialog.Builder(this)
                        .setTitle("권한 요청")
//                        .setMessage("이 앱은 원활한 기능 제공을 위해 몇 가지 권한이 필요합니다. 아래의 권한을 허용해주시면, 더 나은 사용자 경험을 제공할 수 있습니다." +
//                                "\n\n1. **카메라 권한**: 이 앱은 사진을 촬영하거나 비디오를 녹화할 수 있도록 카메라 접근 권한이 필요합니다. 이 권한을 허용하면 카메라를 사용하여 사진을 찍거나, 촬영한 이미지를 앱 내에서 직접 처리할 수 있습니다." +
////                                "\n\n2. **저장소 접근 권한**: 이 앱은 여러분의 기기에서 이미지 및 파일을 읽고 저장할 수 있도록 저장소 접근 권한을 요청합니다. 이 권한을 허용하면 갤러리에서 이미지를 선택하거나, 앱에서 생성한 파일을 저장하고 불러올 수 있습니다." +
//                                "\n\n2. **푸시 알림 권한**: 이 앱은 중요한 알림을 사용자에게 전달하기 위해 푸시 알림을 보낼 수 있습니다. 푸시 알림을 허용하면, 앱 내에서 발생하는 중요한 이벤트나 업데이트, 새로운 소식을 실시간으로 받아볼 수 있습니다." +
//                                "\n\n위 권한을 허용해야만 앱의 기능이 정상적으로 작동합니다. 권한을 거부하시면 일부 기능이 제한될 수 있습니다." +
//                                "\n\n권한을 허용하시면 해당 기능을 즉시 사용할 수 있으며, 나중에 언제든지 설정에서 권한을 변경할 수 있습니다." +
//                                "\n\n계속 진행하려면 권한을 허용해 주세요.")
                        .setMessage("이 앱은 원활한 기능 제공을 위해 몇 가지 권한이 필요합니다. 아래의 권한을 허용해주시면, 더 나은 사용자 경험을 제공받을 수 있습니다." +
                                "\n\n1. **카메라 권한**: 이 앱은 사진을 촬영하거나 비디오를 녹화할 수 있도록 카메라 접근 권한이 필요합니다. 이 권한을 허용하면 카메라를 사용하여 사진을 찍거나, 촬영한 이미지를 앱 내에서 직접 처리할 수 있습니다." +
//                                "\n\n2. **저장소 접근 권한**: 이 앱은 여러분의 기기에서 이미지 및 파일을 읽고 저장할 수 있도록 저장소 접근 권한을 요청합니다. 이 권한을 허용하면 갤러리에서 이미지를 선택하거나, 앱에서 생성한 파일을 저장하고 불러올 수 있습니다. 또한, 사용자의 이미지 정보는 프로필 기능을 위해 수집됩니다." +
                                "\n\n3. **푸시 알림 권한**: 이 앱은 중요한 알림을 사용자에게 전달하기 위해 푸시 알림을 보낼 수 있습니다. 푸시 알림을 허용하면, 앱 내에서 발생하는 중요한 이벤트나 업데이트, 새로운 소식을 실시간으로 받아볼 수 있습니다." +
                                "\n\n위 권한을 허용해야만 앱의 기능이 정상적으로 작동합니다. 권한을 거부하시면 일부 기능이 제한될 수 있습니다." +
                                "\n\n권한을 허용하시면 해당 기능을 즉시 사용할 수 있으며, 나중에 언제든지 설정에서 권한을 변경할 수 있습니다." +
                                "\n\n여행샵은 사용자의 이미지 정보를 프로필 기능을 위해 수집합니다." +
                                "\n\n계속 진행하려면 권한을 허용해 주세요.")

                        .setPositiveButton("허용", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // 권한 요청
                                ActivityCompat.requestPermissions(
                                        MySuperActivity.this,
                                        permissionsToRequest.toArray(new String[0]),  // 리스트를 배열로 변환
                                        100  // 요청 코드
                                );
                            }
                        })
                        .setNegativeButton("취소", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // 권한 요청을 취소할 때 처리할 내용 (예: 앱 종료 또는 다른 처리)
                                dialog.dismiss();
                            }
                        })
                        .setCancelable(false) // 사용자가 뒤로가기 버튼을 눌러도 취소되지 않도록 설정
                        .show();

            } else {
                Log.d("Permissions", "모든 권한이 이미 허용됨.");
            }

        } else {
            // TIRAMISU 미만일 때 권한 체크 (권한 요청은 필요 없을 수도 있음)
            String[] requiredPermissions = {
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_EXTERNAL_STORAGE
            };

            // 권한 체크
            List<String> permissionsToRequest = new ArrayList<>();
            for (String permission : requiredPermissions) {
                if (ContextCompat.checkSelfPermission(MySuperActivity.this, permission) != PackageManager.PERMISSION_GRANTED) {
                    // 권한이 없는 경우, 요청 목록에 추가
                    permissionsToRequest.add(permission);
                }
            }

            // 권한이 없는 경우에만 요청
            if (!permissionsToRequest.isEmpty()) {
                // 권한 요청 전에 사용자에게 안내하는 다이얼로그 표시
                new AlertDialog.Builder(this)
                        .setTitle("권한 요청")
//                        .setMessage("이 앱은 원활한 기능 제공을 위해 카메라와 저장소 권한이 필요합니다. 권한을 허용해주시면 더 나은 사용자 경험을 제공할 수 있습니다." +
//                                "\n\n1. **카메라 권한**: 이 앱은 사진을 촬영하거나 비디오를 녹화할 수 있도록 카메라 접근 권한이 필요합니다. 이 권한을 허용하면, 사용자가 찍은 사진이나 비디오를 앱 내에서 처리하거나 저장할 수 있습니다. 이 권한은 개인적인 정보나 사진을 외부로 전송하지 않으며, 오직 앱 내에서만 사용됩니다." +
////                                "\n\n2. **저장소 권한**: 이 앱은 여러분의 기기에서 이미지 및 파일을 읽고 저장할 수 있도록 저장소 접근 권한을 요청합니다. 이 권한을 허용하면 갤러리에서 이미지를 선택하거나, 앱에서 생성한 파일을 저장하고 불러올 수 있습니다. 해당 파일은 앱 내에서만 사용되며, 다른 앱과 공유되지 않습니다." +
//                                "\n\n위 권한을 허용해야만 앱의 기능이 정상적으로 작동합니다. 권한을 거부하시면 일부 기능이 제한될 수 있습니다." +
//                                "\n\n권한을 허용하시면 해당 기능을 즉시 사용할 수 있으며, 나중에 언제든지 설정에서 권한을 변경할 수 있습니다." +
//                                "\n\n계속 진행하려면 권한을 허용해 주세요.")
                        .setMessage(
                                "\n\n이 앱은 원활한 기능 제공을 위해 카메라와 저장소 권한이 필요합니다. 권한을 허용하시면 더 나은 사용자 경험을 제공받을 수 있습니다." +
                                "\n\n1. **카메라 권한**: 이 앱은 사진 촬영 및 비디오 녹화를 위해 카메라 접근 권한이 필요합니다. 이 권한을 허용하면, 사용자가 찍은 사진이나 비디오를 앱 내에서 처리하거나 저장할 수 있습니다. 개인 정보나 사진은 외부로 전송되지 않으며, 오직 앱 내에서만 사용됩니다." +
//                                "\n\n2. **저장소 권한**: 이 앱은 기기에서 이미지 및 파일을 읽고 저장하기 위해 저장소 접근 권한을 요청합니다. 이 권한을 허용하면 갤러리에서 이미지를 선택하거나, 앱에서 생성한 파일을 저장하고 불러올 수 있습니다. 해당 파일은 앱 내에서만 사용되며, 다른 앱과 공유되지 않습니다." +
                                "\n\n위 권한을 허용해야 앱의 기능이 정상적으로 작동합니다. 권한을 거부하시면 일부 기능이 제한될 수 있습니다." +
                                "\n\n권한을 허용하시면 즉시 해당 기능을 사용할 수 있으며, 나중에 언제든지 설정에서 권한을 변경할 수 있습니다." +
                                "\n\n여행샵은 사용자의 이미지 정보를 프로필 기능을 위해 수집합니다." +
                                "\n\n계속 진행하려면 권한을 허용해 주세요.")

                        .setPositiveButton("허용", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // 권한 요청
                                ActivityCompat.requestPermissions(
                                        MySuperActivity.this,
                                        permissionsToRequest.toArray(new String[0]),  // 리스트를 배열로 변환
                                        100  // 요청 코드
                                );
                            }
                        })
                        .setNegativeButton("취소", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // 권한 요청을 취소할 때 처리할 내용 (예: 앱 종료 또는 다른 처리)
                                dialog.dismiss();
                            }
                        })
                        .setCancelable(false) // 사용자가 뒤로가기 버튼을 눌러도 취소되지 않도록 설정
                        .show();
            } else {
                Log.d("Permissions", "모든 권한이 이미 허용됨.");
            }
        }
    }


}
