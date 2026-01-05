package com.bizzan.ui.credit;

import android.app.Dialog;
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
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bizzan.R;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.app.GlobalConstant;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.dialog.HeaderSelectDialogFragment;
import com.bizzan.entity.Credit;
import com.bizzan.utils.PermissionUtil;
import com.bizzan.utils.WonderfulBitmapUtils;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulFileUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.WonderfulUriUtils;
import com.gyf.immersionbar.ImmersionBar;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.bizzan.app.Injection;
import com.bizzan.databinding.ActivityCreditBinding;

public class CreditActivity extends BaseActivity implements CreditContract.View, HeaderSelectDialogFragment.OperateCallback {
    public static final int FACE = 1;
    public static final int BACK = 2;
    public static final int HOLD = 3;

    private ActivityCreditBinding binding;
    private int type;
    private ImageView currentImg;
    private File imageFile;
    private String filename = "idCard.jpg";
    private String idCardFront = "";
    private String idCardBack = "";
    private String handHeldIdCard = "";
    private Uri imageUri;
    private HeaderSelectDialogFragment headerSelectDialogFragment;
    private CreditContract.Presenter presenter;
    private Credit.DataBean dataBean;

    // 新的权限相关字段
    private ActivityResultLauncher<String[]> permissionLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> albumLauncher;
    private int currentPermissionRequestCode = 0;
    private int currentCameraType = 0;
    private ImageView currentImageView;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, CreditActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_credit;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityCreditBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 初始化权限申请器
        initPermissionLaunchers();

        new CreditPresenter(Injection.provideTasksRepository(CreditActivity.this), this);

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
        binding.ivIdFace.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toCamera(FACE, binding.ivIdFace);
            }
        });
        binding.ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toCamera(BACK, binding.ivBack);
            }
        });
        binding.ivHold.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toCamera(HOLD, binding.ivHold);
            }
        });
        binding.tvSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                save();
            }
        });
        binding.textShili.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPop();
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
                showHeaderSelectDialog();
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

    private void showPop() {
        AlertDialog.Builder builder = new AlertDialog.Builder(CreditActivity.this,R.style.custom_dialog_transparent);
        final Dialog dialog = builder.create();
        dialog.show();
        LayoutInflater inflater = LayoutInflater.from(CreditActivity.this);
        View v = inflater.inflate(R.layout.dialog_shili, null);
        dialog.getWindow().setContentView(v);
        WindowManager windowManager = getWindowManager();
        Display display = windowManager.getDefaultDisplay();
        WindowManager.LayoutParams layoutParams = dialog.getWindow().getAttributes();
        layoutParams.width = (int)(display.getWidth() * 0.7);
        dialog.getWindow().setAttributes(layoutParams);

        ImageView cha = v.findViewById(R.id.cha);
        cha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
    }

    private void save() {
        if(WonderfulStringUtils.isEmpty(idCardFront,idCardBack,handHeldIdCard)){
            WonderfulToastUtils.showToast(getString(R.string.tv_affirm_uploading_picture));
            return;
        }
        Intent intent = new Intent();
        intent.putExtra("idCardFront", idCardFront);
        intent.putExtra("idCardBack", idCardBack);
        intent.putExtra("handHeldIdCard", handHeldIdCard);
        setResult(CreditInfoActivity.REQUEST_CODE_UPLOAD_PHOTO, intent);
        finish();
    }

    private void showHeaderSelectDialog() {
        try {
            if (headerSelectDialogFragment == null) {
                headerSelectDialogFragment = HeaderSelectDialogFragment.getInstance(CreditActivity.this);
            }
            headerSelectDialogFragment.show(getSupportFragmentManager(), "header_select");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void toCamera(int type, ImageView ivImage) {
        this.type = type;
        this.currentImageView = ivImage;

        // 创建图片文件
        imageFile = createImageFile();

        String[] permissions = PermissionUtil.getCameraPermissions();
        requestPermissions(GlobalConstant.PERMISSION_CAMERA, permissions);
    }

    /**
     * 创建图片文件
     */
    private File createImageFile() {
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String imageFileName = "idCard_" + timeStamp + ".jpg";
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);

            if (storageDir != null && !storageDir.exists()) {
                storageDir.mkdirs();
            }

            return new File(storageDir, imageFileName);
        } catch (Exception e) {
            e.printStackTrace();
            return WonderfulFileUtils.getCacheSaveFile(this, filename);
        }
    }

    private void startCamera() {
        if (imageFile == null) {
            WonderfulToastUtils.showToast(getString(R.string.unknown_error));
            return;
        }

        try {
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
        } catch (Exception e) {
            e.printStackTrace();
            WonderfulToastUtils.showToast(getString(R.string.camera_start_failed));
        }
    }

    private Uri getCameraUri() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.Images.Media.DISPLAY_NAME, "idCard_" + System.currentTimeMillis() + ".jpg");
            contentValues.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            contentValues.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES);

            return getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
        } else {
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

    @Override
    protected void obtainData() {
    }

    @Override
    protected void fillWidget() {
        if (!MyApplication.getApp().isLogin()) {
            showToLoginView();
        } else {
            hideToLoginView();
        }
    }

    @Override
    protected void loadData() {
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
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case NewLoginActivity.RETURN_LOGIN:
                if (MyApplication.getApp().isLogin()) {
                    hideToLoginView();
                }
                break;
            default:
                // 其他 onActivityResult 逻辑已被新的 Activity Result API 替代
        }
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
            Glide.with(this).load(imageUri).override(currentImageView.getWidth(), currentImageView.getHeight())
                    .skipMemoryCache(true).diskCacheStrategy(DiskCacheStrategy.NONE).into(currentImageView);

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
            Glide.with(this).load(imageFile).override(currentImageView.getWidth(), currentImageView.getHeight())
                    .skipMemoryCache(true).diskCacheStrategy(DiskCacheStrategy.NONE).into(currentImageView);

            // 处理图片上传
            Bitmap bitmap = WonderfulBitmapUtils.loadBitmap(new FileInputStream(imageFile),
                    currentImageView.getWidth(), currentImageView.getHeight());
            WonderfulBitmapUtils.saveBitmapToFile(bitmap, imageFile, 100);
            uploadImage(bitmap);
        } catch (IOException e) {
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
                Glide.with(this).load(imageUri).override(currentImageView.getWidth(), currentImageView.getHeight())
                        .skipMemoryCache(true).diskCacheStrategy(DiskCacheStrategy.NONE).into(currentImageView);

                Bitmap bitmap = decodeImageFromUri(imageUri);
                if (bitmap != null) {
                    uploadImage(bitmap);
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

                Bitmap bm = WonderfulBitmapUtils.zoomBitmap(
                        BitmapFactory.decodeFile(imageFile.getAbsolutePath()),
                        currentImageView.getWidth(),
                        currentImageView.getHeight()
                );
                currentImageView.setImageBitmap(bm);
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

            presenter.uploadBase64Pic(getToken(), "data:image/jpeg;base64," + base64Data, type);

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
    public void setPresenter(CreditContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void uploadBase64PicFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void uploadBase64PicSuccess(String obj, int type) {
        if (WonderfulStringUtils.isEmpty(obj)) {
            WonderfulToastUtils.showToast(getString(R.string.empty_address));
            return;
        }
        WonderfulToastUtils.showToast(getString(R.string.Upload_success));
        switch (type) {
            case FACE:
                idCardFront = obj;
                break;
            case BACK:
                idCardBack = obj;
                break;
            case HOLD:
                handHeldIdCard = obj;
                break;
            default:
        }
    }

    @Override
    public void nameSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        finish();
    }

    @Override
    public void nameFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void getCreditInfoSuccess(Credit.DataBean obj) {

    }

    @Override
    public void getCreditInfoFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void toTakePhoto() {
        startCamera();
    }

    @Override
    public void toChooseFromAlbum() {
        String[] permissions = PermissionUtil.getStoragePermissions();
        requestPermissions(GlobalConstant.PERMISSION_STORAGE, permissions);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}