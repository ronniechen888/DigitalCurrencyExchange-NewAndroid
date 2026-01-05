package com.bizzan.ui.seller;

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
import android.widget.AdapterView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;

import com.bizzan.utils.LogUtils;
import com.google.gson.Gson;
import com.bizzan.R;
import com.bizzan.databinding.ActivitySellerApplyCommitBinding;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.app.GlobalConstant;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.dialog.HeaderSelectDialogFragment;
import com.bizzan.entity.DepositInfo;
import com.bizzan.entity.SellerApply;
import com.bizzan.utils.PermissionUtil;
import com.bizzan.utils.WonderfulBitmapUtils;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulFileUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.WonderfulUriUtils;
import com.gyf.immersionbar.ImmersionBar;
import org.angmarch.views.NiceSpinner;
import org.angmarch.views.OnSpinnerItemSelectedListener;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.bizzan.app.Injection;

public class SellerApplyCommitActivity extends BaseActivity implements SellerApplyCommitContract.View, View.OnClickListener, HeaderSelectDialogFragment.OperateCallback {

    private ActivitySellerApplyCommitBinding binding;

    public static final int TYPE_ASSET = 1;
    public static final int TYPE_EXCHANGE = 2;
    private String assetFileName = "asset.jpg";
    private String exchangeFileName = "exchange.jpg";
    private String assetImagePath = "";
    private String exchangeImagePath = "";
    private File imageFile;
    int type;
    private HeaderSelectDialogFragment headerSelectDialogFragment;
    private SellerApplyCommitContract.Presenter presenter;
    private Uri imageUri;
    private String phone;
    private String wechat;
    private String qq;
    private String coinType;
    private String coinAmount;
    private String coinId;

    // 新的权限相关字段
    private ActivityResultLauncher<String[]> permissionLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> albumLauncher;
    private int currentPermissionRequestCode = 0;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, SellerApplyCommitActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_seller_apply_commit;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivitySellerApplyCommitBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 初始化权限申请器
        initPermissionLaunchers();

        new SellerApplyCommitPresent(Injection.provideTasksRepository(getApplicationContext()), this);
        binding.tvCommit.setOnClickListener(this);
        binding.tvSellerExchangeImage.setOnClickListener(this);
        binding.tvSellerAssetImage.setOnClickListener(this);
        binding.ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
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

        // 检查是否已经拥有所有权限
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

    @Override
    protected void obtainData() {
        presenter.getDepositList(getToken());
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
    protected void fillWidget() {
        // ViewBinding 已经在 initViews 中初始化，这里可以添加其他控件初始化
    }

    @Override
    protected void loadData() {

    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.tv_commit) {
            if (checkInput()) {
                SellerApply sellerApply = new SellerApply(phone, wechat, qq, coinType, Integer.parseInt(coinAmount), assetImagePath, exchangeImagePath);
                String sellerApplyString = new Gson().toJson(sellerApply);
                presenter.commitSellerApply(getToken(), coinId, sellerApplyString);
            }
        } else if (viewId == R.id.tv_seller_asset_image) {
            imageFile = createImageFile(assetFileName);
            toCamera(TYPE_ASSET);
        } else if (viewId == R.id.tv_seller_exchange_image) {
            imageFile = createImageFile(exchangeFileName);
            toCamera(TYPE_EXCHANGE);
        }
    }

    /**
     * 创建图片文件
     */
    private File createImageFile(String fileName) {
        try {
            // 创建唯一的文件名
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String imageFileName = "JPEG_" + timeStamp + "_" + fileName;
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);

            if (storageDir != null && !storageDir.exists()) {
                storageDir.mkdirs();
            }

            return new File(storageDir, imageFileName);
        } catch (Exception e) {
            e.printStackTrace();
            return WonderfulFileUtils.getCacheSaveFile(this, fileName);
        }
    }

    private boolean checkInput() {
        phone = binding.etSellerPhone.getText().toString();
        wechat = binding.etSellerWechat.getText().toString();
        qq = binding.etSellerQq.getText().toString();
        coinAmount = binding.tvSellerCoinAmount.getText().toString();
        if (WonderfulStringUtils.isEmpty(phone, wechat, qq, coinType, coinAmount, assetImagePath, exchangeImagePath)) {
            WonderfulToastUtils.showToast(getString(R.string.up_picture));
            return false;
        }
        return true;
    }

    private void showHeaderSelectDialog() {
        try {
            if (headerSelectDialogFragment == null) {
                headerSelectDialogFragment = HeaderSelectDialogFragment.getInstance(SellerApplyCommitActivity.this);
            }
            headerSelectDialogFragment.show(getSupportFragmentManager(), "header_select");
        } catch (Exception e) {
            e.printStackTrace();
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
            // 检查是否有应用可以处理拍照意图
//            if (intent.resolveActivity(getPackageManager()) != null) {
//                cameraLauncher.launch(intent);
//            } else {
//                WonderfulToastUtils.showToast(getString(R.string.no_camera_app));
//            }
            //拍照更新  不管意图
            cameraLauncher.launch(intent);
        } catch (Exception e) {
            e.printStackTrace();
            WonderfulToastUtils.showToast(getString(R.string.camera_start_failed));
        }
    }

    private Uri getCameraUri() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ 使用 MediaStore
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.Images.Media.DISPLAY_NAME, "seller_" + System.currentTimeMillis() + ".jpg");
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

        // 明确指定 MIME 类型，提高兼容性
        String[] mimeTypes = {"image/jpeg", "image/png", "image/gif", "image/webp"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);

        albumLauncher.launch(intent);
    }

    @Override
    public void setPresenter(SellerApplyCommitContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void commitSellerApplySuccess(String message) {
        WonderfulToastUtils.showToast(message);
        finish();
    }

    @Override
    public void commitSellerApplyFail(String message) {
        WonderfulToastUtils.showToast(message);
    }

    @Override
    public void uploadBase64PicFail(int code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void uploadBase64PicSuccess(String imagePath, int type) {
        if (WonderfulStringUtils.isEmpty(imagePath)) {
            WonderfulToastUtils.showToast(getString(R.string.empty_address));
            return;
        }
        WonderfulToastUtils.showToast(getString(R.string.Upload_success));
        switch (type) {
            case TYPE_ASSET:
                assetImagePath = imagePath;
                binding.tvSellerAssetImage.setText(getString(R.string.tv_uploading));
                break;
            case TYPE_EXCHANGE:
                exchangeImagePath = imagePath;
                binding.tvSellerExchangeImage.setText(getString(R.string.tv_uploading));
                break;
            default:
        }
    }

    private void toCamera(int type) {
        this.type = type;
        String[] permissions = PermissionUtil.getCameraPermissions();
        requestPermissions(GlobalConstant.PERMISSION_CAMERA, permissions);
    }

    @Override
    public void getDepositListSuccess(final List<DepositInfo> depositInfoList) {
        if(depositInfoList==null||depositInfoList.size()==0){
            return;
        }
        binding.tvSellerCoinAmount.setText(depositInfoList.get(0).getAmount() + "");
        coinId = depositInfoList.get(0).getId() + "";
        if (depositInfoList.size() == 1) {
            binding.tvSellerCoinType.setText(depositInfoList.get(0).getCoin().getUnit());
            coinType = binding.tvSellerCoinType.getText().toString();
        } else if (depositInfoList.size() > 1) {
            binding.spCoinType.setVisibility(View.VISIBLE);
            binding.tvSellerCoinAmount.setText(depositInfoList.get(0).getAmount() + "");
            coinId = depositInfoList.get(0).getId() + "";
            coinType= depositInfoList.get(0).getCoin().getUnit();
            ArrayList<String> typeList = new ArrayList<>();
            for (DepositInfo depositInfo : depositInfoList) {
                DepositInfo.CoinBean coinBean = depositInfo.getCoin();
                if (null!= coinBean){
                    typeList.add(coinBean.getUnit());
                }
            }
            binding.spCoinType.attachDataSource(typeList);
            binding.spCoinType.setOnSpinnerItemSelectedListener((parent, view, position, id) -> {
                DepositInfo depositInfo = depositInfoList.get(position);
                binding.tvSellerCoinAmount.setText(depositInfo.getAmount()+"");
                coinId =depositInfo.getId() + "";
                coinType = depositInfo.getCoin().getUnit();
            });

            /*binding.spCoinType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    DepositInfo depositInfo = depositInfoList.get(position);
                    binding.tvSellerCoinAmount.setText(depositInfo.getAmount()+"");
                    coinId =depositInfo.getId() + "";
                    coinType = depositInfo.getCoin().getUnit();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }
            });*/
        }
    }

    @Override
    public void getDepositListFail(String message) {
        WonderfulToastUtils.showToast(message);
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

        // 对于 Android 10+，我们需要从 URI 读取图片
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

        if (imageFile.length() == 0) {
            WonderfulToastUtils.showToast(getString(R.string.photo_file_empty));
            return;
        }

        try {
            Bitmap bitmap = WonderfulBitmapUtils.loadBitmap(new FileInputStream(imageFile), 800, 500);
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
            // 对于 Android 10+，直接使用 URI
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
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

                Bitmap bm = WonderfulBitmapUtils.zoomBitmap(BitmapFactory.decodeFile(imageFile.getAbsolutePath()), 800, 500);
                uploadImage(bm);
            }
        } catch (Exception e) {
            e.printStackTrace();
            WonderfulToastUtils.showToast(getString(R.string.library_file_exception));
        }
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
        // 清理资源
        if (presenter != null) {
            // 如果有取消网络请求的方法，在这里调用
        }
        binding = null;
    }
}