package com.bizzan.ui.myinfo;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bizzan.R;
import com.bizzan.app.GlobalConstant;
import com.bizzan.app.Injection;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityMyInfoBinding;
import com.bizzan.entity.SafeSetting;
import com.bizzan.ui.account_pwd.AccountPwdActivity;
import com.bizzan.ui.account_pwd.EditAccountPwdActivity;
import com.bizzan.ui.bind_account.BindAccountActivity;
import com.bizzan.ui.bind_email.BindEmailActivity;
import com.bizzan.ui.bind_email.EmailActivity;
import com.bizzan.ui.bind_phone.BindPhoneActivity;
import com.bizzan.ui.bind_phone.PhoneActivity;
import com.bizzan.ui.credit.CreditInfoActivity;
import com.bizzan.ui.dialog.HeaderSelectDialogFragment;
import com.bizzan.ui.edit_login_pwd.EditLoginPwdActivity;
import com.bizzan.ui.set_lock.SetLockActivity;
import com.bizzan.ui.setting.GoogleVerificareTipActivity;
import com.bizzan.ui.setting.UnBindGoogleActivity;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulBitmapUtils;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulFileUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.WonderfulUriUtils;
import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MyInfoActivity extends BaseActivity implements MyInfoContract.View, HeaderSelectDialogFragment.OperateCallback {

    private ActivityMyInfoBinding binding;
    private File imageFile;
    private Uri imageUri;
    private String url;
    private MyInfoContract.Presenter presenter;
    private SafeSetting safeSetting;
    private HeaderSelectDialogFragment headerSelectDialogFragment;

    private final String filename = "header.jpg";
    private boolean isSetTitle = false;

    private final CompoundButton.OnCheckedChangeListener switchListener = new CompoundButton.OnCheckedChangeListener() {
        @Override
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
            SetLockActivity.actionStart(MyInfoActivity.this, isChecked ? 0 : 1);
        }
    };

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, MyInfoActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateSwitchState();
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_my_info;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityMyInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initPresenter();
        initImageFile();
        setupClickListeners();
        updateSwitchState();
    }

    private void initPresenter() {
        new MyInfoPresenter(Injection.provideTasksRepository(getApplicationContext()), this);
    }

    private void initImageFile() {
        imageFile = WonderfulFileUtils.getCacheSaveFile(this, filename);
    }

    private void setupClickListeners() {
        // 返回按钮
        View.OnClickListener backListener = v -> {
            displayLoadingPopup();
            finish();
        };
        binding.ibBack.setOnClickListener(backListener);
        binding.viewBack.setOnClickListener(backListener);

        // 头像点击
        View.OnClickListener headerListener = v -> showHeaderSelectDialog();
        binding.viewHeader.setOnClickListener(headerListener);
        binding.ivHeader.setOnClickListener(headerListener);

        // 菜单项点击
        binding.llPhone.setOnClickListener(v -> phoneClick());
        binding.llEmail.setOnClickListener(v -> emailClick());
        binding.llAccount.setOnClickListener(v -> accountClick());
        binding.llLoginPwd.setOnClickListener(v -> loginPwdClick());
        binding.llAccountPwd.setOnClickListener(v -> accountPwdClick());
        binding.llIdCard.setOnClickListener(v -> idCardClick());
        binding.llBindGoogle.setOnClickListener(v -> bindGoogleClick());

        binding.switchButton.setOnCheckedChangeListener(switchListener);
    }

    private void updateSwitchState() {
        binding.switchButton.setOnCheckedChangeListener(null);
        String password = SharedPreferenceInstance.getInstance().getLockPwd();
        binding.switchButton.setChecked(!WonderfulStringUtils.isEmpty(password));
        binding.switchButton.setOnCheckedChangeListener(switchListener);
    }

    private void bindGoogleClick() {
        if (safeSetting == null) return;
        if (safeSetting.getGoogleStatus() == 0) {
//            GoogleVerificareActivity.actionStart(this);
            GoogleVerificareTipActivity.actionStart(this);
        } else {
            UnBindGoogleActivity.actionStart(this);
        }
    }

    private void accountClick() {
        if (safeSetting == null) return;
        if (safeSetting.getRealVerified() == 1 && safeSetting.getFundsVerified() == 1) {
            BindAccountActivity.actionStart(this);
        } else {
            WonderfulToastUtils.showToast(getString(R.string.password_realname));
        }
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

    private void accountPwdClick() {
        if (safeSetting == null) return;
        if (safeSetting.getFundsVerified() == 0) {
            AccountPwdActivity.actionStart(this);
        } else {
            EditAccountPwdActivity.actionStart(this);
        }
    }

    private void loginPwdClick() {
        if (safeSetting == null) return;
//        if (safeSetting.getPhoneVerified() == 0) {
//            WonderfulToastUtils.showToast(getString(R.string.binding_phone_first));
//            return;
//        }
//        EditLoginPwdActivity.actionStart(this, safeSetting.getMobilePhone());
        //修改密码  判断优先邮箱
        if (safeSetting.getEmailVerified() == 1){
            EditLoginPwdActivity.actionStart(this,1, safeSetting.getEmail());
        }else {
            EditLoginPwdActivity.actionStart(this,2, safeSetting.getMobilePhone());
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

    private void phoneClick() {
        if (safeSetting == null) return;
        if (safeSetting.getPhoneVerified() == 0) {
            BindPhoneActivity.actionStart(this);
        } else {
            PhoneActivity.actionStart(this, safeSetting.getMobilePhone());
        }
    }

    private void showHeaderSelectDialog() {
        if (headerSelectDialogFragment == null) {
            headerSelectDialogFragment = HeaderSelectDialogFragment.getInstance(this);
        }
        headerSelectDialogFragment.show(getSupportFragmentManager(), "header_select");
    }

    @Override
    protected void obtainData() {
        // 数据获取
    }

    @Override
    protected void fillWidget() {
        // 控件填充
    }

    @Override
    protected void loadData() {
        if (getToken() == null) {
            WonderfulToastUtils.showToast(getString(R.string.autonym3));
            return;
        }
        presenter.safeSetting(getToken());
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
    public void setPresenter(MyInfoContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void safeSettingSuccess(SafeSetting obj) {
        this.safeSetting = obj;
        fillViews();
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

        // 手机
        setTextAndState(binding.tvPhone, safeSetting.getPhoneVerified() == 0 ? R.string.unbound : R.string.bound, safeSetting.getPhoneVerified() == 0);

        // 邮箱
        setTextAndState(binding.tvEmail, safeSetting.getEmailVerified() == 0 ? R.string.unbound : R.string.bound2, safeSetting.getEmailVerified() == 0);

        // 资金密码
        setTextAndState(binding.tvAcountPwd, safeSetting.getFundsVerified() == 0 ? R.string.not_set : R.string.had_set, safeSetting.getFundsVerified() == 0);

        // 账户
        setTextAndState(binding.tvAccount, safeSetting.getAccountVerified() == 0 ? R.string.not_set : R.string.had_set, safeSetting.getAccountVerified() == 0);

        // 登录密码
        binding.tvLoginPwd.setText(safeSetting.getLoginVerified() == 0 ? R.string.not_set : R.string.had_set);

        // 身份证
        setupIdCardView();

        // Google验证
        setTextAndState(binding.tvbindGoogle, safeSetting.getGoogleStatus() == 0 ? R.string.bind_google_verificare : R.string.unbind_google_verificare, safeSetting.getGoogleStatus() == 0);
    }

    private void setTextAndState(android.widget.TextView textView, int textRes, boolean enabled) {
        textView.setText(textRes);
        textView.setEnabled(enabled);
    }

    private void setupIdCardView() {
        if (safeSetting.getRealVerified() == 0) {
            if (safeSetting.getRealAuditing() == 1) {
                binding.tvIdCard.setText(R.string.creditting);
            } else {
                binding.tvIdCard.setText(safeSetting.getRealNameRejectReason() != null ?
                        R.string.creditfail : R.string.unverified);
            }
        } else {
            binding.tvIdCard.setText(R.string.verification);
        }
        binding.tvIdCard.setEnabled(safeSetting.getRealVerified() == 0);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case GlobalConstant.TAKE_PHOTO:
                takePhotoReturn(resultCode, data);
                break;
            case GlobalConstant.CHOOSE_ALBUM:
                choseAlbumReturn(resultCode, data);
                break;
            case SetLockActivity.RETURN_SET_LOCK:
                updateSwitchState();
                break;
        }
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

        Bitmap scaledBitmap = WonderfulBitmapUtils.zoomBitmap(originalBitmap,
                binding.ivHeader.getWidth(), binding.ivHeader.getHeight());
        String base64Image = "data:image/jpeg;base64," + WonderfulBitmapUtils.imgToBase64(scaledBitmap);

        presenter.uploadBase64Pic(getToken(), base64Image);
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
    public void safeSettingFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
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
        Glide.with(this).load(url).placeholder(R.mipmap.icon_default_header).into(binding.ivHeader);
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
}