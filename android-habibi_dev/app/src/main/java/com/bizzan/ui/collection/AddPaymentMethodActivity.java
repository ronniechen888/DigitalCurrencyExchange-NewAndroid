package com.bizzan.ui.collection;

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
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.app.GlobalConstant;
import com.bizzan.app.Injection;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.collection.adapter.AddPaymentMethodAdapter;
import com.bizzan.ui.collection.model.AddPaymentBean;
import com.bizzan.ui.collection.model.PaymentMethodBean;
import com.bizzan.ui.collection.presenter.AddPaymentContract;
import com.bizzan.ui.collection.presenter.AddPaymentPresenter;
import com.bizzan.ui.dialog.HeaderSelectDialogFragment;
import com.bizzan.utils.EventBusMsgType;
import com.bizzan.utils.MessageEvent;
import com.bizzan.utils.PermissionUtil;
import com.bizzan.utils.WonderfulBitmapUtils;
import com.bizzan.utils.WonderfulFileUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.WonderfulUriUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.bizzan.databinding.ActivityAddPaymentMethodBinding;

public class AddPaymentMethodActivity extends BaseActivity implements AddPaymentContract.View, HeaderSelectDialogFragment.OperateCallback {

    private AddPaymentContract.Presenter presenter;
    private ActivityAddPaymentMethodBinding binding;
    private AddPaymentMethodAdapter addPaymentMethodAdapter;
    private List<AddPaymentBean> list = new ArrayList<>();

    //收款方式类型id
    private String typeId = "";
    private String typeName = "";

    // 创建为null，编辑则有值
    private String updatedPaymentId = "";

    private String field_1 = "";
    private String field_2 = "";
    private String field_3 = "";
    private String field_4 = "";
    private String field_5 = "";
    private String field_6 = "";
    private String field_7 = "";

    //来源类型  1.创建  2.编辑
    private int soureType = 0;

    private PaymentMethodBean paymentMethodBean;

    private HeaderSelectDialogFragment headerSelectDialogFragment;
    private File imageFile;
    private Uri imageUri;
    private String filename = "header.jpg";
    private String upLoadurl = "";

    //重新上传item的fieldName  如field_1或field_2 等
    private String upLoadFieldName = "";
    private int upLoadPosition = -1;

    // 新的权限相关字段
    private ActivityResultLauncher<String[]> permissionLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> albumLauncher;
    private int currentPermissionRequestCode = 0;

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_add_payment_method;
    }

    public static void actionStart(Context context, String id, String typeName, int soureType) {
        Intent intent = new Intent(context, AddPaymentMethodActivity.class);
        intent.putExtra("id", id);
        intent.putExtra("soureType", soureType);
        intent.putExtra("typeName", typeName);
        context.startActivity(intent);
    }

    public static void actionStartTwo(Context context, String id, int soureType, PaymentMethodBean paymentMethodBean) {
        Intent intent = new Intent(context, AddPaymentMethodActivity.class);
        intent.putExtra("id", id);
        intent.putExtra("soureType", soureType);
        intent.putExtra("paymentMethodBean", (Serializable) paymentMethodBean);
        context.startActivity(intent);
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityAddPaymentMethodBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 初始化权限申请器
        initPermissionLaunchers();

        presenter = new AddPaymentPresenter(Injection.provideTasksRepository(getApplicationContext()), this);
        typeId = getIntent().getStringExtra("id");
        soureType = getIntent().getIntExtra("soureType", 0);
        if (soureType == 2) {
            paymentMethodBean = (PaymentMethodBean) getIntent().getSerializableExtra("paymentMethodBean");
            updatedPaymentId = paymentMethodBean.getId();
            typeName = paymentMethodBean.getTypeName();
            binding.tvTitle.setText(getString(R.string.update_bank, typeName));
            binding.ivDelete.setVisibility(View.VISIBLE);
        } else {
            typeName = getIntent().getStringExtra("typeName");
            binding.tvTitle.setText(getString(R.string.add_bank, typeName));
        }

        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.ivDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                presenter.delRecordById(getToken(), paymentMethodBean.getId());
            }
        });
        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.recycleView.setLayoutManager(manager);
        addPaymentMethodAdapter = new AddPaymentMethodAdapter(R.layout.adapter_add_payment_method, list, soureType);
        binding.recycleView.setAdapter(addPaymentMethodAdapter);
        if (soureType == 2) {
            addPaymentMethodAdapter.setPaymentMethodBean(paymentMethodBean);
        }

        addPaymentMethodAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                if (view.getId() == R.id.tv_re_upload) {
                    showHeaderSelectDialog();
                    upLoadPosition = position;
                    upLoadFieldName = list.get(position).getFieldName();
                }
            }
        });

        binding.tvConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                for (int i = 0; i < list.size(); i++) {
                    if (list.get(i).isRequire()) {
                        String inputInfo = list.get(i).getInputInfo();
                        if (TextUtils.isEmpty(inputInfo)) {
                            Toast.makeText(AddPaymentMethodActivity.this, list.get(i).getPlaceholder(), Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                }

                field_1 = "";
                field_2 = "";
                field_3 = "";
                field_4 = "";
                field_5 = "";
                field_6 = "";
                field_7 = "";
                for (int i = 0; i < list.size(); i++) {
                    if ("input".equals(list.get(i).getType())) {
                        String inputInfo = list.get(i).getInputInfo();
                        if (!TextUtils.isEmpty(inputInfo)) {
                            switch (list.get(i).getFieldName()) {
                                case "field_1":
                                    field_1 = inputInfo;
                                    break;
                                case "field_2":
                                    field_2 = inputInfo;
                                    break;
                                case "field_3":
                                    field_3 = inputInfo;
                                    break;
                                case "field_4":
                                    field_4 = inputInfo;
                                    break;
                                case "field_5":
                                    field_5 = inputInfo;
                                    break;
                                case "field_6":
                                    field_6 = inputInfo;
                                    break;
                                case "field_7":
                                    field_7 = inputInfo;
                                    break;
                            }

                        }
                    } else if ("image".equals(list.get(i).getType())) {
                        if (!TextUtils.isEmpty(upLoadurl) && !TextUtils.isEmpty(upLoadFieldName)) {
                            switch (upLoadFieldName) {
                                case "field_1":
                                    field_1 = upLoadurl;
                                    break;
                                case "field_2":
                                    field_2 = upLoadurl;
                                    break;
                                case "field_3":
                                    field_3 = upLoadurl;
                                    break;
                                case "field_4":
                                    field_4 = upLoadurl;
                                    break;
                                case "field_5":
                                    field_5 = upLoadurl;
                                    break;
                                case "field_6":
                                    field_6 = upLoadurl;
                                    break;
                                case "field_7":
                                    field_7 = upLoadurl;
                                    break;
                            }
                        }
                    }
                }
                presenter.saveOrUpdate(getToken(), updatedPaymentId, soureType + "", field_1, field_2, field_3, field_4, field_5, field_6, field_7);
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

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        presenter.findPaymentTypeConfigById(getToken(), typeId);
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
    public void findPaymentTypeConfigByIdSuccess(List<AddPaymentBean> addPaymentBeanList) {
        list.clear();
        list.addAll(addPaymentBeanList);
        addPaymentMethodAdapter.setNewData(list);
    }

    @Override
    public void findPaymentTypeConfigByIdFail(Integer code, String toastMessage) {

    }

    @Override
    public void saveOrUpdateSuccess(String string) {
        Toast.makeText(mContext, string, Toast.LENGTH_SHORT).show();
        EventBus.getDefault().post(new MessageEvent(EventBusMsgType.ADD_PAYMENT_METHOD_SUCCESS));
        finish();
    }

    @Override
    public void saveOrUpdateFail(Integer code, String toastMessage) {

    }

    @Override
    public void delRecordByIdSuccess(String string) {
        Toast.makeText(mContext, string, Toast.LENGTH_SHORT).show();
        EventBus.getDefault().post(new MessageEvent(EventBusMsgType.ADD_PAYMENT_METHOD_SUCCESS));
        finish();
    }

    @Override
    public void delRecordByIdFail(Integer code, String toastMessage) {

    }

    @Override
    public void setPresenter(AddPaymentContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void uploadBase64PicFail(Integer code, String toastMessage) {

    }

    @Override
    public void uploadBase64PicSuccess(String obj) {
        if (WonderfulStringUtils.isEmpty(obj)) {
            WonderfulToastUtils.showToast(getString(R.string.empty_address));
            return;
        }
        WonderfulToastUtils.showToast(getString(R.string.Upload_success));
        upLoadurl = obj;
        list.get(upLoadPosition).setImageCodeUrl(upLoadurl);
        addPaymentMethodAdapter.setNewData(list);
    }

    private void showHeaderSelectDialog() {
        if (headerSelectDialogFragment == null)
            headerSelectDialogFragment = HeaderSelectDialogFragment.getInstance(AddPaymentMethodActivity.this);
        headerSelectDialogFragment.show(getSupportFragmentManager(), "header_select");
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
        String imageFileName = "payment_" + timeStamp + ".jpg";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);

        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }

        return new File(storageDir, imageFileName);
    }

    private Uri getCameraUri() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.Images.Media.DISPLAY_NAME, "payment_" + System.currentTimeMillis() + ".jpg");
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
            Bitmap bitmap = decodeImageFromUri(imageUri, 100, 100);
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
            Bitmap bitmap = WonderfulBitmapUtils.zoomBitmap(
                    BitmapFactory.decodeFile(imageFile.getAbsolutePath()), 100, 100);
            uploadImage(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
            WonderfulToastUtils.showToast(getString(R.string.process_photo_error));
        }
    }

    /**
     * 从 URI 解码图片
     */
    private Bitmap decodeImageFromUri(Uri uri, int width, int height) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(inputStream, null, options);

            // 计算采样率
            options.inSampleSize = calculateInSampleSize(options, width, height);
            options.inJustDecodeBounds = false;

            // 重新获取输入流
            inputStream.close();
            inputStream = getContentResolver().openInputStream(uri);

            Bitmap bitmap = BitmapFactory.decodeStream(inputStream, null, options);
            inputStream.close();

            return WonderfulBitmapUtils.zoomBitmap(bitmap, width, height);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 计算采样率
     */
    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int width = options.outWidth;
        final int height = options.outHeight;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return Math.max(1, inSampleSize);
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
                Bitmap bitmap = decodeImageFromUri(imageUri, 100, 100);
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
                        BitmapFactory.decodeFile(imageFile.getAbsolutePath()), 100, 100);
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

            presenter.uploadBase64Pic(getToken(), "data:image/jpeg;base64," + base64Data);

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