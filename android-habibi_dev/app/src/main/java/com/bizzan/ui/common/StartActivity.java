package com.bizzan.ui.common;

import android.Manifest;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.bizzan.serivce.MyTextService_contract_Bi;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.serivce.MyTextService_contract;
import com.bizzan.ui.home.MainActivity;
import com.bizzan.ui.lock.LockActivity;
import com.bizzan.base.BaseActivity;
import com.bizzan.utils.PermissionUtil;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.serivce.MyTextService;
import com.bizzan.utils.WonderfulLogUtils;

import java.util.List;

public class StartActivity extends BaseActivity {

    private int duration = 0;

    // 新的权限相关字段
    private ActivityResultLauncher<String[]> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ImmersionBar.with(this).fullScreen(true).init();

        // 初始化权限申请器
        initPermissionLauncher();

        startService(new Intent(StartActivity.this, MyTextService.class));
        startService(new Intent(StartActivity.this, MyTextService_contract.class));
        startService(new Intent(StartActivity.this, MyTextService_contract_Bi.class));

        // 申请必要的权限
        requestNecessaryPermissions();

        ActivityManager mActivityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        int memoryClass = mActivityManager.getMemoryClass();
        int largeMemoryClass = mActivityManager.getLargeMemoryClass();
        WonderfulLogUtils.logi("miao", "多大" + memoryClass + "--" + largeMemoryClass);
    }

    /**
     * 初始化权限申请器
     */
    private void initPermissionLauncher() {
        permissionLauncher = PermissionUtil.initPermissionLauncher(this, new PermissionUtil.PermissionCallback() {
            @Override
            public void onAllGranted() {
                handlePermissionGranted();
            }

            @Override
            public void onDenied(List<String> grantedPermissions, List<String> deniedPermissions) {
                handlePermissionDenied(deniedPermissions);
            }

            @Override
            public void onPermanentlyDenied(List<String> permanentlyDeniedPermissions) {
                handlePermanentlyDenied(permanentlyDeniedPermissions);
            }
        });
    }

    /**
     * 申请必要的权限
     */
    private void requestNecessaryPermissions() {
        String[] permissions = getNecessaryPermissions();

        if (PermissionUtil.hasAllPermissions(this, permissions)) {
            handlePermissionGranted();
        } else {
            PermissionUtil.requestPermissions(permissionLauncher, permissions,
                    new PermissionUtil.PermissionCallback() {
                        @Override
                        public void onAllGranted() {
                            handlePermissionGranted();
                        }

                        @Override
                        public void onDenied(List<String> grantedPermissions, List<String> deniedPermissions) {
                            handlePermissionDenied(deniedPermissions);
                        }

                        @Override
                        public void onPermanentlyDenied(List<String> permanentlyDeniedPermissions) {
                            handlePermanentlyDenied(permanentlyDeniedPermissions);
                        }
                    });
        }
    }

    /**
     * 获取必要的权限数组
     */
    private String[] getNecessaryPermissions() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            return new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.REQUEST_INSTALL_PACKAGES
            };
        } else {
            return new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION
            };
        }
    }

    /**
     * 权限全部授予的处理
     */
    private void handlePermissionGranted() {
        WonderfulLogUtils.logi("StartActivity", "所有必要权限已授予");
        // 权限授予后继续正常流程
        proceedToMain();
    }

    /**
     * 权限被拒绝的处理
     */
    private void handlePermissionDenied(List<String> deniedPermissions) {
        WonderfulLogUtils.logi("StartActivity", "部分权限被拒绝: " + deniedPermissions);
        // 即使权限被拒绝，也继续正常流程，但记录日志
        proceedToMain();
    }

    /**
     * 权限被永久拒绝的处理
     */
    private void handlePermanentlyDenied(List<String> permanentlyDeniedPermissions) {
        WonderfulLogUtils.logi("StartActivity", "权限被永久拒绝: " + permanentlyDeniedPermissions);
        // 即使权限被永久拒绝，也继续正常流程
        // 可以在需要这些权限的功能处再提示用户
        proceedToMain();
    }

    /**
     * 继续主流程
     */
    private void proceedToMain() {
        if (!isNeedShowLockActivity()) {
            MainActivity.actionStart(StartActivity.this);
            finish();
        }
        // 如果需要显示锁屏界面，会在 fillWidget 中处理
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_start2;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 视图初始化
    }

    @Override
    protected void obtainData() {
        // 数据获取
    }

    @Override
    protected void fillWidget() {
        // 如果不需要显示锁屏界面，直接进入主界面
        // 注意：权限申请是异步的，所以这里可能权限还没申请完成
        // 但权限申请不会阻塞应用启动
        if (!isNeedShowLockActivity()) {
            // 这里不直接启动 MainActivity，因为权限申请可能还在进行中
            // 权限申请完成后会在 handlePermissionGranted 中处理
        }
    }

    @Override
    protected void loadData() {
        // 数据加载
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == LockActivity.RETURN_LOCK) {
            MainActivity.actionStart(StartActivity.this);
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        // 禁用返回键，防止用户在启动页退出应用
        // super.onBackPressed();
    }
}