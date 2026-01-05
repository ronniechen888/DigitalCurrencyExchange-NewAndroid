package com.bizzan.ui.setting;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bizzan.R;
import com.bizzan.app.GlobalConstant;
import com.bizzan.app.Injection;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivitySettingBinding;
import com.bizzan.entity.SafeSetting;
import com.bizzan.entity.User;
import com.bizzan.entity.Vision;
import com.bizzan.ui.aboutus.AboutUsPSActivity;
import com.bizzan.ui.account_pwd.AccountPwdActivity;
import com.bizzan.ui.account_pwd.EditAccountPwdActivity;
import com.bizzan.ui.bind_email.BindEmailActivity;
import com.bizzan.ui.bind_email.EmailActivity;
import com.bizzan.ui.bind_phone.BindPhoneActivity;
import com.bizzan.ui.bind_phone.PhoneActivity;
import com.bizzan.ui.collection.PaymentMethodActivity;
import com.bizzan.ui.credit.CreditInfoActivity;
import com.bizzan.ui.dialog.CommonDialog;
import com.bizzan.ui.dialog.HeaderSelectDialogFragment;
import com.bizzan.ui.edit_login_pwd.EditLoginPwdActivity;
import com.bizzan.ui.feed.FeedbackActivity;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.utils.PermissionUtil;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulBitmapUtils;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulFileUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.WonderfulUriUtils;
import com.bizzan.utils.okhttp.FileCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Request;

public class SettingActivity extends BaseActivity implements SettingContact.View,HeaderSelectDialogFragment.OperateCallback  {

    private ActivitySettingBinding binding;
    private String oldVision;
    private SettingContact.Presenter presenter;
    private static String versionName;
    private ProgressDialog progressDialog;
    private SafeSetting safeSetting;

    private HeaderSelectDialogFragment headerSelectDialogFragment;
    // 新的权限相关字段
    private ActivityResultLauncher<String[]> permissionLauncher;

    private File imageFile;
    private Uri imageUri;
    private String url;
    private final String filename = "header.jpg";
    private Bitmap scaledBitmap;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, SettingActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_setting;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((keyCode == KeyEvent.KEYCODE_BACK)) {
            displayLoadingPopup();
            finish();
            return false;
        }else {
            return super.onKeyDown(keyCode, event);
        }
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivitySettingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        // 初始化权限申请器
        initPermissionLauncher();
        initProgressDialog();
        initImageFile();
        new SettingPresent(Injection.provideTasksRepository(getApplicationContext()), this);
        if (MyApplication.getApp().isLogin()) {
            binding.tvLogOut.setVisibility(View.VISIBLE);
        } else {
            binding.tvLogOut.setVisibility(View.GONE);
        }
        versionName = getAppVersionName(SettingActivity.this);
        User user = MyApplication.getApp().getCurrentUser();
        if (null!= user){
            binding.tvNickName.setText(user.getUsername());
        }

        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                displayLoadingPopup();
                finish();
            }
        });
        binding.viewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                displayLoadingPopup();
                finish();
            }
        });
        binding.llKyc.setOnClickListener(v -> idCardClick());
        binding.llLoginPwd.setOnClickListener(v -> loginPwdClick());
        binding.llGoogleVerificare.setOnClickListener(v -> bindGoogleClick());
        binding.llPhone.setOnClickListener(v -> phoneClick());
        binding.llEmail.setOnClickListener(v->emailClick());
        binding.llApi.setOnClickListener(v->apiClick());

        binding.llFeed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FeedbackActivity.actionStart(SettingActivity.this);
            }
        });
        binding.llLanguage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LanguageActivity.actionStart(SettingActivity.this);
            }
        });
        binding.llAboutUs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                AboutUsActivity.actionStart(SettingActivity.this);
                AboutUsPSActivity.actionStart(SettingActivity.this);
            }
        });
        binding.llVersion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkVersionUpdate();
            }
        });
        binding.tvVersionNumber.setText(versionName);
        binding.tvLogOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });

        binding.lineGonggao.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                GongGaoActivity.actionStart(SettingActivity.this);
            }
        });
        binding.lineBangzhu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HelpActivity.actionStart(SettingActivity.this);
            }
        });
        binding.layFundPassword.setOnClickListener(view -> {
            if (MyApplication.getApp().isLogin()) {
                displayLoadingPopup();
                jyPwdClick();
            } else {
                startActivityForResult(new Intent(SettingActivity.this, NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
            }
        });
        binding.layPayments.setOnClickListener(view -> {
            if (MyApplication.getApp().isLogin()) {
                displayLoadingPopup();
                accountClick();
            } else {
                startActivityForResult(new Intent(SettingActivity.this, NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
            }
        });

        // 头像点击
        View.OnClickListener headerListener = v -> showHeaderSelectDialog();
        binding.ivHeader.setOnClickListener(headerListener);
    }


    /**
     * 检查版本更新
     */
    private void checkVersionUpdate() {
        String[] permissions = PermissionUtil.getStoragePermissions();

        if (PermissionUtil.hasAllPermissions(this, permissions)) {
            checkVersionUpdateAfterPermission();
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
     * 权限授予后检查版本更新
     */
    private void checkVersionUpdateAfterPermission() {
        if (!TextUtils.isEmpty(getToken())){
            presenter.getNewVision(getToken());
        } else {
            presenter.getNewVision("");
        }
    }

    private void logout() {
        CommonDialog.getInstance(this, getResources().getString(R.string.logout_confirm), getResources().getString(R.string.confirm),
                getResources().getString(R.string.cancle), true, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        finish();
                        MyApplication.getApp().loginAgain(SettingActivity.this);
                        SharedPreferenceInstance.getInstance().saveaToken("");
                        SharedPreferenceInstance.getInstance().saveTOKEN("");
                    }
                });
    }

    private void initProgressDialog() {
        //创建进度条对话框
        progressDialog = new ProgressDialog(this);
        //设置标题
        progressDialog.setTitle(getString(R.string.versionUpdateTip4));
        //设置信息
        progressDialog.setMessage(getString(R.string.versionUpdateTip5));
        progressDialog.setProgress(0);
        //设置显示的格式
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
    }

    /**
     * 返回当前程序版本名
     */
    public static String getAppVersionName(Context context) {
        versionName = "";
        try {
            // ---get the package info---
            PackageManager pm = context.getPackageManager();
            PackageInfo pi = pm.getPackageInfo(context.getPackageName(), 0);
            versionName = pi.versionName;
            //versioncode = pi.versionCode;
            if (versionName == null || versionName.length() <= 0) {
                return "";
            }
        } catch (Exception e) {
            // 静默处理异常
        }
        return versionName;
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        if (MyApplication.getApp().isLogin()) {
            presenter.safeSetting(getToken());
        }
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }

    @Override
    public void getNewVisionSuccess(final Vision obj) {
        if (obj.getData() == null){
            WonderfulToastUtils.showToast(getString(R.string.versionUpdateTip));
            return;
        }
        if (versionName.equals(obj.getData().getVersion())) {
            WonderfulToastUtils.showToast(getString(R.string.versionUpdateTip));
        } else {
            new AlertDialog.Builder(SettingActivity.this,R.style.custom_dialog)
                    .setIcon(null)
                    .setTitle(getString(R.string.has_new_version) + "(" + obj.getData().getVersion() + ")")
                    .setMessage(getString(R.string.versionUpdateTip2))
                    .setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            if (obj.getData().getDownloadUrl() == null || "".equals(obj.getData().getDownloadUrl())) {
                                WonderfulToastUtils.showToast(getString(R.string.versionUpdateTip3));
                            }else{
                                Intent intent = new Intent();
                                intent.setData(Uri.parse(obj.getData().getDownloadUrl()));//Url 就是你要打开的网址
                                intent.setAction(Intent.ACTION_VIEW);
                                startActivity(intent); //启动浏览器
                            }
                        }
                    })
                    .setNegativeButton(getString(R.string.no), null)
                    .show();
        }
    }

    private void download(String url) {
        WonderfulOkhttpUtils.get().url(url).build().execute(new FileCallback(WonderfulFileUtils.getCacheSaveFile(this, "application.apk").getAbsolutePath()) {
            @Override
            public void inProgress(float progress) {
                progressDialog.show();
                progressDialog.setProgress((int) (progress * 100));
            }

            @Override
            public void onError(Request request, Exception e) {
                WonderfulLogUtils.logi("下载失败：", e.getMessage());
                progressDialog.dismiss();
                WonderfulCodeUtils.checkedErrorCode(SettingActivity.this, GlobalConstant.OKHTTP_ERROR, "null");
            }

            @Override
            public void onResponse(File response) {
                progressDialog.dismiss();
                installAPk(response);
            }
        });
    }

    //普通安装
    private void installAPk(File apkPath) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        Uri apkUri = WonderfulFileUtils.getUriForFile(this, apkPath);
        intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
        startActivity(intent);
    }

    @Override
    public void getNewVisionFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void safeSettingSuccess(SafeSetting obj) {
        if (obj == null) {
            return;
        }
        this.safeSetting = obj;
        MyApplication.number = safeSetting.getMobilePhone();
        fillViews();

    }

    @Override
    public void safeSettingFail(Integer code, String toastMessage) {
        if (code == 4000) {
            MyApplication.getApp().setCurrentUser(null);
            SharedPreferenceInstance.getInstance().saveaToken("");
            SharedPreferenceInstance.getInstance().saveTOKEN("");
        }
    }

    private void fillViews() {
        if (binding.ivHeader == null) return;
        // 头像
        String avatarUrl = WonderfulStringUtils.isEmpty(safeSetting.getAvatar()) ?
                null : safeSetting.getAvatar();
        Glide.with(this)
                .load(avatarUrl)
                .error(R.mipmap.icon_default_header)
                .into(binding.ivHeader);
        // kyc
        setupIdCardView();
        // 登录密码
        //binding.tvLoginPwd.setText(safeSetting.getLoginVerified() == 0 ? R.string.not_set : R.string.had_set);
        // 资金密码
        //binding.tvFundPwd.setText(safeSetting.getFundsVerified() == 0 ? R.string.not_set : R.string.had_set);
        // Google验证
        setTextAndState(binding.tvbindGoogle, safeSetting.getGoogleStatus() == 0 ? R.string.bind_google_verificare : R.string.unbind_google_verificare, safeSetting.getGoogleStatus() == 0);
        // 手机
        setTextAndState(binding.tvPhone, safeSetting.getPhoneVerified() == 0 ? R.string.unbound : R.string.bound, safeSetting.getPhoneVerified() == 0);
         //邮箱
        setTextAndState(binding.tvEmail, safeSetting.getEmailVerified() == 0 ? R.string.unbound : R.string.bound2, safeSetting.getEmailVerified() == 0);


    }

    private void setTextAndState(android.widget.TextView textView, int textRes, boolean enabled) {
        textView.setText(textRes);
        textView.setEnabled(enabled);
        textView.setTextColor(enabled?getResources().getColor(R.color.color_a0a0a0):getResources().getColor(R.color.color_17B852));
    }


    @Override
    public void setPresenter(SettingContact.Presenter presenter) {
        this.presenter = presenter;
    }



    public void jyPwdClick() {
        if (safeSetting == null) return;
        hideLoadingPopup();
        if (safeSetting.getFundsVerified() == 0) AccountPwdActivity.actionStart(SettingActivity.this);
        else if (safeSetting.getFundsVerified() == 1)
            EditAccountPwdActivity.actionStart(SettingActivity.this);
    }

    private void accountClick() {
        if (safeSetting == null) {
            return;
        }
        hideLoadingPopup();
        if (safeSetting.getRealVerified() == 1 && safeSetting.getFundsVerified() == 1) {
            PaymentMethodActivity.actionStart(SettingActivity.this);
        } else {
            WonderfulToastUtils.showToast(getResources().getText(R.string.password_realname) + "");
        }
    }

    private void setupIdCardView() {
        if (safeSetting.getRealVerified() == 0) {
            if (safeSetting.getRealAuditing() == 1) {
                binding.tvIdCard.setText(R.string.creditting);
            } else {
                if(safeSetting.getRealNameRejectReason() != null){
                    binding.tvIdCard.setText(R.string.creditfail);
                    binding.tvIdCard.setTextColor(getResources().getColor(R.color.color_f5494c));
                }else{
                    binding.tvIdCard.setText(R.string.unverified);
                    binding.tvIdCard.setTextColor(getResources().getColor(R.color.color_777));
                }
            }
        } else {
            binding.tvIdCard.setText(R.string.verification);
            binding.tvIdCard.setTextColor(getResources().getColor(R.color.color_17B852));

        }
        binding.tvIdCard.setEnabled(safeSetting.getRealVerified() == 0);
    }

    private void idCardClick() {
        if (safeSetting == null) return;
        try {
            if (safeSetting.getRealVerified() == 0) {
                if (safeSetting.getRealAuditing() == 1) {
                    WonderfulToastUtils.showToast(getString(R.string.autonym1));
                } else {
                    String reason = safeSetting.getRealNameRejectReason();
                    int type = reason != null ? CreditInfoActivity.AUDITING_FILED : CreditInfoActivity.UNAUDITING;
                    CreditInfoActivity.actionStart(this, type, reason);
                }
            } else {
                WonderfulToastUtils.showToast(getString(R.string.autonym2));
            }
        } catch (Exception e) {
            // 异常处理
        }
    }

    private void loginPwdClick() {
        if (safeSetting == null) return;
        //修改密码  判断优先邮箱
        if (safeSetting.getEmailVerified() == 1){
            EditLoginPwdActivity.actionStart(this,1, safeSetting.getEmail());
        }else {
            EditLoginPwdActivity.actionStart(this,2, safeSetting.getMobilePhone());
        }
    }

    private void bindGoogleClick() {
        if (safeSetting == null) return;
        if (safeSetting.getGoogleStatus() == 0) {
            GoogleVerificareTipActivity.actionStart(this);
        } else {
            UnBindGoogleActivity.actionStart(this);
        }
    }

    private void emailClick() {
        if (safeSetting == null) return;
        if (safeSetting.getEmailVerified() == 0) {
            BindEmailActivity.actionStart(this);
        } else {
            EmailActivity.actionStart(this, safeSetting.getEmail());
        }
    }
    private void apiClick() {
        if(MyApplication.getApp().isLogin()) {
            ApiManagerActivity.actionStart(SettingActivity.this);
        }

    }

    private void phoneClick() {
        if (safeSetting == null) return;
        if (safeSetting.getPhoneVerified() == 0) {
            BindPhoneActivity.actionStart(this);
        } else {
            PhoneActivity.actionStart(this, safeSetting.getMobilePhone());
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case NewLoginActivity.RETURN_LOGIN:
                if (resultCode == Activity.RESULT_OK && MyApplication.getApp().isLogin()) {
                    presenter.safeSetting(getToken());
                    binding.tvLogOut.setVisibility(View.VISIBLE);
                }
                break;
            case GlobalConstant.TAKE_PHOTO:
                takePhotoReturn(resultCode, data);
                break;
            case GlobalConstant.CHOOSE_ALBUM:
                choseAlbumReturn(resultCode, data);
                break;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void showHeaderSelectDialog() {
        if (headerSelectDialogFragment == null) {
            headerSelectDialogFragment = HeaderSelectDialogFragment.getInstance(this);
        }
        headerSelectDialogFragment.show(getSupportFragmentManager(), "header_select");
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
     * 权限全部授予的处理
     */
    private void handlePermissionGranted() {
        // 权限授予后检查版本更新
        checkVersionUpdateAfterPermission();
    }

    /**
     * 权限被拒绝的处理
     */
    private void handlePermissionDenied(List<String> deniedPermissions) {
        WonderfulToastUtils.showToast(getString(R.string.storage_permission_denied));
    }

    /**
     * 权限被永久拒绝的处理
     */
    private void handlePermanentlyDenied(List<String> permanentlyDeniedPermissions) {
        String message = getString(R.string.storage_permission_permanently_denied);
        showPermissionRationaleDialog(message);
    }

    /**
     * 显示权限说明对话框
     */
    private void showPermissionRationaleDialog(String message) {
        PermissionUtil.showPermissionRationale(this, message, () -> {
            PermissionUtil.openAppSettings(this);
        });
    }

    private void initImageFile() {
        imageFile = WonderfulFileUtils.getCacheSaveFile(this, filename);
    }
    private void choseAlbumReturn(int resultCode, Intent data) {
        if (resultCode != RESULT_OK) return;

        imageUri = data.getData();
        imageFile = Build.VERSION.SDK_INT >= 19 ?
                WonderfulUriUtils.getUriFromKitKat(this, imageUri) :
                WonderfulUriUtils.getUriBeforeKitKat(this, imageUri);

        if (imageFile == null) {
            WonderfulToastUtils.showToast(getString(R.string.library_file_exception));
            return;
        }

        processAndUploadImage();
    }
    private void takePhotoReturn(int resultCode, Intent data) {
        if (resultCode != RESULT_OK) return;
        processAndUploadImage();
    }

    private void processAndUploadImage() {
        if (imageFile == null) return;

        Bitmap originalBitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath());
        if (originalBitmap == null) return;

        scaledBitmap = WonderfulBitmapUtils.zoomBitmap(originalBitmap,
                binding.ivHeader.getWidth(), binding.ivHeader.getHeight());
        String base64Image = "data:image/jpeg;base64," + WonderfulBitmapUtils.imgToBase64(scaledBitmap);

        presenter.uploadBase64Pic(getToken(), base64Image);
    }

    @Override
    public void uploadBase64PicSuccess(String obj) {
        url = obj;
        presenter.avatar(getToken(), obj);
    }

    @Override
    public void uploadBase64PicFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void avatarSuccess(String obj) {
//        WonderfulToastUtils.showToast(obj);
        MyApplication.getApp().getCurrentUser().setAvatar(url);
        MyApplication.getApp().saveCurrentUser();
        Glide.with(this).load(url).error(R.mipmap.icon_default_header).into(binding.ivHeader);
//        Glide.with(getApplicationContext()).load(MyApplication.getApp().getCurrentUser().getAvatar()).error(R.mipmap.icon_default_header).into(binding.ivHeader);

    }

    @Override
    public void avatarFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void toTakePhoto() {
        String[] permissions = {android.Manifest.permission.CAMERA};
        if (!checkPermissions(permissions, GlobalConstant.PERMISSION_CAMERA)) {
            return;
        }
        startCamera();
    }

    @Override
    public void toChooseFromAlbum() {
        String[] permissions;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions = new String[]{android.Manifest.permission.READ_MEDIA_IMAGES};
        } else {
            permissions = new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE};
        }

        if (!checkPermissions(permissions, GlobalConstant.PERMISSION_STORAGE)) {
            return;
        }
        chooseFromAlbum();
    }

    private void startCamera() {
        if (imageFile == null) {
            WonderfulToastUtils.showToast(getString(R.string.unknown_error));
            return;
        }

        imageUri = WonderfulFileUtils.getUriForFile(this, imageFile);
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
        startActivityForResult(intent, GlobalConstant.TAKE_PHOTO);
    }

    private void chooseFromAlbum() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, GlobalConstant.CHOOSE_ALBUM);
    }

    // 检查权限
    private boolean checkPermissions(String[] permissions, int requestCode) {
        List<String> deniedPermissions = new ArrayList<>();

        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                deniedPermissions.add(permission);
            }
        }

        if (deniedPermissions.isEmpty()) {
            return true;
        } else {
            ActivityCompat.requestPermissions(this,
                    deniedPermissions.toArray(new String[0]), requestCode);
            return false;
        }
    }

    // 处理权限请求结果
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        boolean allGranted = true;
        for (int result : grantResults) {
            if (result != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }

        if (allGranted) {
            handlePermissionGranted(requestCode);
        } else {
            handlePermissionDenied(requestCode);
        }
    }

    private void handlePermissionGranted(int requestCode) {
        switch (requestCode) {
            case GlobalConstant.PERMISSION_CAMERA:
                startCamera();
                break;
            case GlobalConstant.PERMISSION_STORAGE:
                chooseFromAlbum();
                break;
        }
    }

    private void handlePermissionDenied(int requestCode) {
        String message = "";
        switch (requestCode) {
            case GlobalConstant.PERMISSION_CAMERA:
                message = getString(R.string.camera_permission);
                break;
            case GlobalConstant.PERMISSION_STORAGE:
                message = getString(R.string.storage_permission);
                break;
        }
        WonderfulToastUtils.showToast(message);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (MyApplication.getApp().isLogin()) {
            presenter.safeSetting(getToken());
        }
    }

}


