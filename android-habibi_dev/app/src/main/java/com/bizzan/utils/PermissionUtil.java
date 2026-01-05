package com.bizzan.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 权限申请工具类 - 基于 AndroidX Activity Result API
 */
public class PermissionUtil {

    public interface PermissionCallback {
        /**
         * 所有权限都已授予
         */
        void onAllGranted();

        /**
         * 部分或全部权限被拒绝
         * @param grantedPermissions 已授予的权限列表
         * @param deniedPermissions 被拒绝的权限列表
         */
        void onDenied(List<String> grantedPermissions, List<String> deniedPermissions);

        /**
         * 权限被永久拒绝（用户选择了"不再询问"）
         * @param permanentlyDeniedPermissions 被永久拒绝的权限列表
         */
        void onPermanentlyDenied(List<String> permanentlyDeniedPermissions);
    }

    /**
     * 初始化权限申请器
     */
    public static ActivityResultLauncher<String[]> initPermissionLauncher(
            AppCompatActivity activity, PermissionCallback callback) {
        return activity.registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> handlePermissionResult(activity, result, callback)
        );
    }

    /**
     * 处理权限申请结果
     */
    private static void handlePermissionResult(
            AppCompatActivity activity, Map<String, Boolean> result, PermissionCallback callback) {

        List<String> grantedPermissions = new ArrayList<>();
        List<String> deniedPermissions = new ArrayList<>();
        List<String> permanentlyDeniedPermissions = new ArrayList<>();

        for (Map.Entry<String, Boolean> entry : result.entrySet()) {
            String permission = entry.getKey();
            Boolean granted = entry.getValue();

            if (granted != null && granted) {
                grantedPermissions.add(permission);
            } else {
                deniedPermissions.add(permission);
                // 检查是否被永久拒绝
                if (!activity.shouldShowRequestPermissionRationale(permission)) {
                    permanentlyDeniedPermissions.add(permission);
                }
            }
        }

        if (deniedPermissions.isEmpty()) {
            // 所有权限都已授予
            callback.onAllGranted();
        } else {
            if (!permanentlyDeniedPermissions.isEmpty()) {
                // 有权限被永久拒绝
                callback.onPermanentlyDenied(permanentlyDeniedPermissions);
            }
            // 有权限被拒绝
            callback.onDenied(grantedPermissions, deniedPermissions);
        }
    }

    /**
     * 申请权限
     */
    public static void requestPermissions(
            ActivityResultLauncher<String[]> permissionLauncher,
            String[] permissions,
            PermissionCallback callback) {

        permissionLauncher.launch(permissions);
    }

    /**
     * 检查是否已授予所有权限
     */
    public static boolean hasAllPermissions(Context context, String[] permissions) {
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    /**
     * 获取相机权限数组（根据 Android 版本）
     */
    public static String[] getCameraPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ 只需要相机权限
            return new String[]{android.Manifest.permission.CAMERA};
        } else {
            // Android 12 及以下需要相机和存储权限
            return new String[]{
                    android.Manifest.permission.CAMERA,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            };
        }
    }

    /**
     * 获取存储权限数组（根据 Android 版本）
     */
    public static String[] getStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ 只需要读取媒体文件权限
            return new String[]{android.Manifest.permission.READ_MEDIA_IMAGES};
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10-12 需要读取外部存储权限
            return new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE};
        } else {
            // Android 9 及以下需要读写外部存储权限
            return new String[]{
                    android.Manifest.permission.READ_EXTERNAL_STORAGE,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            };
        }
    }

    /**
     * 获取位置权限数组
     */
    public static String[] getLocationPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return new String[]{
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
            };
        } else {
            return new String[]{
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
            };
        }
    }

    /**
     * 获取录音权限数组
     */
    public static String[] getAudioPermissions() {
        return new String[]{android.Manifest.permission.RECORD_AUDIO};
    }

    /**
     * 获取联系人权限数组
     */
    public static String[] getContactPermissions() {
        return new String[]{android.Manifest.permission.READ_CONTACTS};
    }

    /**
     * 获取电话权限数组
     */
    public static String[] getPhonePermissions() {
        return new String[]{android.Manifest.permission.READ_PHONE_STATE};
    }

    /**
     * 跳转到应用设置页面
     */
    public static void openAppSettings(Activity activity) {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", activity.getPackageName(), null);
        intent.setData(uri);
        activity.startActivity(intent);
    }

    /**
     * 显示权限说明对话框（可选）
     */
    public static void showPermissionRationale(
            Activity activity, String message, Runnable onContinue) {
        // 这里可以显示一个自定义对话框
        // 例如使用 AlertDialog 或自定义 Dialog
        // 用户点击继续后执行 onContinue.run()

        new android.app.AlertDialog.Builder(activity)
                .setTitle("权限说明")
                .setMessage(message)
                .setPositiveButton("继续", (dialog, which) -> onContinue.run())
                .setNegativeButton("取消", null)
                .show();
    }
}