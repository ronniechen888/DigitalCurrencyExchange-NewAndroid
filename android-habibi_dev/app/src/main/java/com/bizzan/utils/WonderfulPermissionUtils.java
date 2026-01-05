package com.bizzan.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Camera;
import android.os.Build;
import android.os.Environment;

import androidx.core.content.ContextCompat;
/**
 * Created by Administrator on 2018/3/5.
 */

public class WonderfulPermissionUtils {

    /**
     * 检查相机权限和硬件可用性
     */
    public static boolean isCanUseCamera(Context context) {
        // 检查权限
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        // 检查硬件
        return checkCameraHardware(context);
    }


    private static boolean checkCameraHardware(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // 使用 Camera2 API 检查
            try {
                android.hardware.camera2.CameraManager manager =
                        (android.hardware.camera2.CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
                String[] cameraIds = manager.getCameraIdList();
                for (String cameraId : cameraIds) {
                    android.hardware.camera2.CameraCharacteristics characteristics =
                            manager.getCameraCharacteristics(cameraId);
                    Integer facing = characteristics.get(android.hardware.camera2.CameraCharacteristics.LENS_FACING);
                    if (facing != null && facing == android.hardware.camera2.CameraCharacteristics.LENS_FACING_FRONT) {
                        return true;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            // 回退到旧 Camera API
            try {
                Camera.CameraInfo cameraInfo = new Camera.CameraInfo();
                for (int i = 0; i < Camera.getNumberOfCameras(); i++) {
                    Camera.getCameraInfo(i, cameraInfo);
                    if (cameraInfo.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
                        return true;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }


    /**
     * 检查存储权限
     */
    public static boolean isCanUseStorage(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ 使用所有文件访问权限或媒体存储权限
            return Environment.isExternalStorageManager() ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.MANAGE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10 分区存储，WRITE_EXTERNAL_STORAGE 权限在 Android 10 上被限制
            return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        } else {
            // Android 9 及以下
            return ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }

//    public static boolean isCanUseCamera(Context context) {
//        Camera camera = WonderfulCameraUtils.getCameraInstance(context, Camera.CameraInfo.CAMERA_FACING_FRONT);
//        if (camera == null) return false;
//        else {
//            camera.release();
//            return true;
//        }
//    }

//    public static boolean isCanUseStorage(Context context) {
//        byte[] buf = "hello world".getBytes();
//        File file = WonderfulFileUtils.getCommonPathFile(context, "/a.test");
//        if (file == null) return false;
//        FileOutputStream fos = null;
//        FileInputStream fis = null;
//        try {
//            fos = new FileOutputStream(file);
//            fis = new FileInputStream(file);
//            fos.write(buf);
//            fis.read();
//            return true;
//        } catch (IOException e) {
//            e.printStackTrace();
//            return false;
//        } finally {
//            try {
//                if (fos != null) fos.close();
//                if (fis != null) fis.close();
//                if (file != null) file.delete();
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//        }
//
//    }
}
