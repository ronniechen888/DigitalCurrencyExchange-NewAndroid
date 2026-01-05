package com.bizzan.ui.setting;

import android.annotation.SuppressLint;
import android.app.ComponentCaller;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityGoogleTipVerificareBinding;
import com.bizzan.databinding.ActivityGoogleVerificareBinding;
import com.bizzan.entity.Country;
import com.bizzan.ui.bind_phone.BindPhoneActivity;
import com.bizzan.ui.country.CountryActivity;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.ui.setting.data.SendGoogleBean;
import com.bizzan.ui.setting.presenter.GoogleContract;
import com.bizzan.ui.setting.presenter.GooglePresenter;
import com.bizzan.utils.EventBusMsgType;
import com.bizzan.utils.LogUtil;
import com.bizzan.utils.MessageEvent;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulCommonUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bumptech.glide.Glide;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;

import java.util.Hashtable;

public class GoogleVerificareTipActivity extends BaseActivity implements GoogleContract.View {
    private ActivityGoogleTipVerificareBinding binding; // ViewBinding 实例
    private GoogleContract.Presenter presenter;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, GoogleVerificareTipActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_google_tip_verificare;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityGoogleTipVerificareBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new GooglePresenter(Injection.provideTasksRepository(getApplicationContext()), this);

        // 更新所有视图引用
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.tvOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                GoogleVerificareActivity.actionStart(GoogleVerificareTipActivity.this,binding.tvCode.getText().toString());
            }
        });
        binding.ivCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String trim = binding.tvCode.getText().toString().trim();
                if (TextUtils.isEmpty(trim)){
                    WonderfulToastUtils.showToast(getString(R.string.key_is_empty));
                    return;
                }
                WonderfulCommonUtils.copyText(GoogleVerificareTipActivity.this, trim);
                WonderfulToastUtils.showToast(R.string.copy_success);
            }
        });
    }


    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        presenter.sendgoogle(getToken());
    }

    @Override
    public void sendgoogleSuccess(SendGoogleBean googleBean) {
        String googleCode = googleBean.getSecret();
        binding.tvCode.setText(googleCode);
        binding.imgQrcode.post(new Runnable() {
            @SuppressLint("CheckResult")
            @Override
            public void run() {
                Bitmap saveBitmap = createQRCode(googleCode, Math.min(binding.imgQrcode.getWidth(), binding.imgQrcode.getHeight()));
                binding.imgQrcode.setImageBitmap(saveBitmap);
            }
        });
    }

    @Override
    public void sendgoogleFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void googleAuthSuccess(String string) {
        WonderfulToastUtils.showToast(getString(R.string.success));
        EventBus.getDefault().post(new MessageEvent(EventBusMsgType.EVENT_UPDATE_GOOGLE_BIND));
        finish();
    }

    @Override
    public void googleAuthFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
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
    public void setPresenter(GoogleContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 清理 ViewBinding 引用
        binding = null;
    }

    public Bitmap createQRCode(String text, int size) {
        try {
            Hashtable<EncodeHintType, Object> hints = new Hashtable<>();
            hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
            hints.put(EncodeHintType.MARGIN, 2);   //设置白边大小 取值为 0- 4 越大白边越大
            BitMatrix bitMatrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size, hints);
            int[] pixels = new int[size * size];
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    if (bitMatrix.get(x, y)) {
                        pixels[y * size + x] = 0xff000000;
                    } else {
                        pixels[y * size + x] = 0xffffffff;
                    }
                }
            }
            Bitmap bitmap = Bitmap.createBitmap(size, size,Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, size, 0, 0, size, size);
            return bitmap;
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GoogleVerificareActivity.RETURN_SUCCESS) {
            if (resultCode == RESULT_OK) {
                finish();
            }
        }
    }


}