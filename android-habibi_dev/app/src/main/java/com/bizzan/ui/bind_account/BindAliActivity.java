package com.bizzan.ui.bind_account;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.databinding.ActivityBindAliBinding;
import com.bizzan.R;
import com.bizzan.app.GlobalConstant;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.dialog.HeaderSelectDialogFragment;
import com.bizzan.entity.AccountSetting;
import com.bizzan.utils.PermissionUtil;
import com.bizzan.utils.WonderfulBitmapUtils;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulFileUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.WonderfulUriUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.bizzan.app.Injection;

/**
 * Created by Administrator on 2018/5/2 0002.
 */

public class BindAliActivity extends BaseActivity implements BindAccountContact.AliView, HeaderSelectDialogFragment.OperateCallback {

    private ActivityBindAliBinding binding;
    private BindAccountContact.AliPresenter presenter;
    private AccountSetting setting;
    private HeaderSelectDialogFragment headerSelectDialogFragment;
    private File imageFile;
    private Uri imageUri;
    private String filename = "header.jpg";
    private String url = "";

    // 新的权限相关字段
    private ActivityResultLauncher<String[]> permissionLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> albumLauncher;
    private int currentPermissionRequestCode = 0;

    public static void actionStart(Context context, AccountSetting accountSetting) {
        Intent intent = new Intent(context, BindAliActivity.class);
        Bundle bundle = new Bundle();
        bundle.putSerializable("accountSetting", accountSetting);
        intent.putExtras(bundle);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_bind_ali;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityBindAliBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 初始化权限申请器
        initPermissionLaunchers();

        new BindAliPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.viewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        setting = (AccountSetting) getIntent().getSerializableExtra("accountSetting");
        binding.etName.setText(setting.getRealName());
        binding.etName.setEnabled(false);

        if (setting.getAliVerified() == 1) {
            binding.etAccount.setText(setting.getAlipay().getAliNo());
            binding.tvTitle.setText(getString(R.string.text_change) + getString(R.string.ali_account));
        } else {
            binding.tvTitle.setText(getString(R.string.binding) + getString(R.string.ali_account));
        }

        binding.llQRCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showHeaderSelectDialog();
            }
        });

        binding.tvConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirm();
            }
        });
    }

    /**
     * 初始化权限申请器
     */
    private void initPermissionLaunchers() {
        // 权限申请回调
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

        // 相机拍照回调
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        takePhotoReturn(result.getResultCode(), result.getData());
                    } else {
                        WonderfulToastUtils.showToast(getString(R.string.take_photo_cancelled));
                    }
                }
        );

        // 相册选择回调
        albumLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        choseAlbumReturn(result.getResultCode(), result.getData());
                    } else {
                        WonderfulToastUtils.showToast(getString(R.string.select_image_cancelled));
                    }
                }
        );
    }

    /**
     * 权限全部授予的处理
     */
    private void handlePermissionGranted() {
        switch (currentPermissionRequestCode) {
            case GlobalConstant.PERMISSION_CAMERA:
                startCamera();
                break;
            case GlobalConstant.PERMISSION_STORAGE:
                chooseFromAlbum();
                break;
        }
    }

    /**
     * 权限被拒绝的处理
     */
    private void handlePermissionDenied(List<String> deniedPermissions) {
        switch (currentPermissionRequestCode) {
            case GlobalConstant.PERMISSION_CAMERA:
                WonderfulToastUtils.showToast(getString(R.string.camera_permission_denied));
                break;
            case GlobalConstant.PERMISSION_STORAGE:
                WonderfulToastUtils.showToast(getString(R.string.storage_permission_denied));
                break;
        }
    }

    /**
     * 权限被永久拒绝的处理
     */
    private void handlePermanentlyDenied(List<String> permanentlyDeniedPermissions) {
        String message;
        switch (currentPermissionRequestCode) {
            case GlobalConstant.PERMISSION_CAMERA:
                message = getString(R.string.camera_permission_permanently_denied);
                break;
            case GlobalConstant.PERMISSION_STORAGE:
                message = getString(R.string.storage_permission_permanently_denied);
                break;
            default:
                message = getString(R.string.permission_permanently_denied);
        }

        // 显示引导用户去设置页面的对话框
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

    /**
     * 申请权限的统一方法
     */
    private void requestPermissions(int requestCode, String[] permissions) {
        currentPermissionRequestCode = requestCode;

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

    private void confirm() {
        String name = binding.etName.getText().toString();
        String account = binding.etAccount.getText().toString();
        String pwd = binding.etNewPwd.getText().toString();
        if (!WonderfulStringUtils.isEmpty(name, account, pwd, url)) {
            if (setting.getAliVerified() == 1) {
                presenter.getUpdateAli(getToken(), account, pwd, name, url);
            } else {
                presenter.getBindAli(getToken(), account, pwd, name, url);
            }
        } else {
            WonderfulToastUtils.showToast(getString(R.string.Incomplete_information));
        }
        WonderfulLogUtils.logi("BindAliActivity", "confirm");
    }

    private void showHeaderSelectDialog() {
        if (headerSelectDialogFragment == null)
            headerSelectDialogFragment = HeaderSelectDialogFragment.getInstance(BindAliActivity.this);
        headerSelectDialogFragment.show(getSupportFragmentManager(), "header_select");
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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
    public void setPresenter(BindAccountContact.AliPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void getBindAliSuccess(String obj) {
        WonderfulToastUtils.showToast(getString(R.string.Upload_success));
        finish();
    }

    @Override
    public void getBindAliFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void getUpdateAliSuccess(String obj) {
        WonderfulToastUtils.showToast(getString(R.string.Upload_success));
        finish();
    }

    @Override
    public void getUpdateAliFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void uploadBase64PicFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void uploadBase64PicSuccess(String obj) {
        if (WonderfulStringUtils.isEmpty(obj)) {
            WonderfulToastUtils.showToast(getString(R.string.empty_address));
            return;
        }
        WonderfulToastUtils.showToast(getString(R.string.Upload_success));
        url = obj;
    }

    @Override
    public void toTakePhoto() {
        String[] permissions = PermissionUtil.getCameraPermissions();
        requestPermissions(GlobalConstant.PERMISSION_CAMERA, permissions);
    }

    @Override
    public void toChooseFromAlbum() {
        String[] permissions = PermissionUtil.getStoragePermissions();
        requestPermissions(GlobalConstant.PERMISSION_STORAGE, permissions);
    }

    private void startCamera() {
        try {
            // 创建图片文件
            imageFile = createImageFile();
            imageUri = getCameraUri();

            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            }

            intent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);

            if (intent.resolveActivity(getPackageManager()) != null) {
                cameraLauncher.launch(intent);
            } else {
                WonderfulToastUtils.showToast(getString(R.string.no_camera_app));
            }
        } catch (IOException e) {
            e.printStackTrace();
            WonderfulToastUtils.showToast(getString(R.string.create_photo_file_error));
        } catch (Exception e) {
            e.printStackTrace();
            WonderfulToastUtils.showToast(getString(R.string.camera_start_failed));
        }
    }

    /**
     * 创建图片文件
     */
    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "alipay_" + timeStamp + ".jpg";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);

        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }

        return new File(storageDir, imageFileName);
    }

    private Uri getCameraUri() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ 使用 MediaStore
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.Images.Media.DISPLAY_NAME, "alipay_" + System.currentTimeMillis() + ".jpg");
            contentValues.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            contentValues.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES);

            return getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
        } else {
            // Android 9 及以下使用 FileProvider
            return FileProvider.getUriForFile(this,
                    getApplicationContext().getPackageName() + ".fileprovider",
                    imageFile);
        }
    }

    private void chooseFromAlbum() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");

        String[] mimeTypes = {"image/jpeg", "image/png", "image/gif", "image/webp"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);

        albumLauncher.launch(intent);
    }

    /**
     * 拍照返回处理
     */
    private void takePhotoReturn(int resultCode, Intent data) {
        if (resultCode != RESULT_OK) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            handleImageFromUri();
        } else {
            handleImageFromFile();
        }
    }

    /**
     * 处理从 URI 读取的图片 (Android 10+)
     */
    private void handleImageFromUri() {
        if (imageUri == null) {
            WonderfulToastUtils.showToast(getString(R.string.photo_file_not_found));
            return;
        }

        try {
            // 显示图片预览
            Glide.with(this).load(imageUri).override(binding.ivIdFace.getWidth(), binding.ivIdFace.getHeight())
                    .skipMemoryCache(true).diskCacheStrategy(DiskCacheStrategy.NONE).into(binding.ivIdFace);
            Glide.with(this).load(imageUri).override(binding.ivIdFace1.getWidth(), binding.ivIdFace1.getHeight())
                    .skipMemoryCache(true).diskCacheStrategy(DiskCacheStrategy.NONE).into(binding.ivIdFace1);

            // 处理图片上传
            Bitmap bitmap = decodeImageFromUri(imageUri);
            if (bitmap != null) {
                uploadImage(bitmap);
            } else {
                WonderfulToastUtils.showToast(getString(R.string.decode_photo_failed));
            }
        } catch (Exception e) {
            e.printStackTrace();
            WonderfulToastUtils.showToast(getString(R.string.process_photo_error));
        }
    }

    /**
     * 处理从文件读取的图片 (Android 9 及以下)
     */
    private void handleImageFromFile() {
        if (imageFile == null || !imageFile.exists() || !imageFile.canRead()) {
            WonderfulToastUtils.showToast(getString(R.string.photo_file_not_found));
            return;
        }

        try {
            // 显示图片预览
            Glide.with(this).load(imageFile).override(binding.ivIdFace.getWidth(), binding.ivIdFace.getHeight())
                    .skipMemoryCache(true).diskCacheStrategy(DiskCacheStrategy.NONE).into(binding.ivIdFace);
            Glide.with(this).load(imageFile).override(binding.ivIdFace1.getWidth(), binding.ivIdFace1.getHeight())
                    .skipMemoryCache(true).diskCacheStrategy(DiskCacheStrategy.NONE).into(binding.ivIdFace1);

            // 处理图片上传
            Bitmap bitmap = WonderfulBitmapUtils.zoomBitmap(
                    BitmapFactory.decodeFile(imageFile.getAbsolutePath()),
                    binding.ivIdFace.getWidth(),
                    binding.ivIdFace.getHeight()
            );
            uploadImage(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
            WonderfulToastUtils.showToast(getString(R.string.process_photo_error));
        }
    }

    /**
     * 从 URI 解码图片
     */
    private Bitmap decodeImageFromUri(Uri uri) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 2; // 降低采样率，减少内存使用

            return BitmapFactory.decodeStream(getContentResolver().openInputStream(uri), null, options);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 相册选择返回处理
     */
    private void choseAlbumReturn(int resultCode, Intent data) {
        if (resultCode != RESULT_OK || data == null) {
            WonderfulToastUtils.showToast(getString(R.string.select_image_failed));
            return;
        }

        imageUri = data.getData();
        if (imageUri == null) {
            WonderfulToastUtils.showToast(getString(R.string.invalid_image_uri));
            return;
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10+ 直接使用 URI
                Bitmap bitmap = decodeImageFromUri(imageUri);
                if (bitmap != null) {
                    // 显示图片预览
                    Bitmap resizedBitmap = WonderfulBitmapUtils.zoomBitmap(bitmap, binding.ivIdFace.getWidth(), binding.ivIdFace.getHeight());
                    Bitmap resizedBitmap1 = WonderfulBitmapUtils.zoomBitmap(bitmap, binding.ivIdFace1.getWidth(), binding.ivIdFace1.getHeight());

                    binding.ivIdFace.setImageBitmap(resizedBitmap);
                    binding.ivIdFace1.setImageBitmap(resizedBitmap1);

                    uploadImage(resizedBitmap);
                } else {
                    WonderfulToastUtils.showToast(getString(R.string.decode_image_failed));
                }
            } else {
                // Android 9 及以下，使用文件路径
                imageFile = WonderfulUriUtils.getUriFromKitKat(this, imageUri);
                if (imageFile == null) {
                    WonderfulToastUtils.showToast(getString(R.string.library_file_exception));
                    return;
                }

                Bitmap bm = WonderfulBitmapUtils.zoomBitmap(BitmapFactory.decodeFile(imageFile.getAbsolutePath()), binding.ivIdFace.getWidth(), binding.ivIdFace.getHeight());
                Bitmap bm1 = WonderfulBitmapUtils.zoomBitmap(BitmapFactory.decodeFile(imageFile.getAbsolutePath()), binding.ivIdFace1.getWidth(), binding.ivIdFace1.getHeight());

                binding.ivIdFace.setImageBitmap(bm);
                binding.ivIdFace1.setImageBitmap(bm1);
                uploadImage(bm);
            }
        } catch (Exception e) {
            e.printStackTrace();
            WonderfulToastUtils.showToast(getString(R.string.library_file_exception));
        }
    }

    /**
     * 统一处理图片上传
     */
    private void uploadImage(Bitmap bitmap) {
        if (bitmap == null) {
            WonderfulToastUtils.showToast(getString(R.string.invalid_bitmap));
            return;
        }

        try {
            String base64Data = WonderfulBitmapUtils.imgToBase64(bitmap);
            if (base64Data == null || base64Data.isEmpty()) {
                WonderfulToastUtils.showToast(getString(R.string.convert_image_failed));
                return;
            }

            String token = getToken();
            if (token == null) {
                token = MyApplication.getApp().getCurrentUser().getToken();
            }

            presenter.uploadBase64Pic(token, "data:image/jpeg;base64," + base64Data);

        } catch (Exception e) {
            e.printStackTrace();
            WonderfulToastUtils.showToast(getString(R.string.upload_image_error));
        } finally {
            if (bitmap != null && !bitmap.isRecycled()) {
                bitmap.recycle();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}