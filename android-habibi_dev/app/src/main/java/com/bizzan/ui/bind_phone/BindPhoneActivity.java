package com.bizzan.ui.bind_phone;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.databinding.ActivityBindPhoneBinding; // 添加 ViewBinding 导入
import com.bizzan.ui.country.CountryActivity;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.Country;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;

import com.bizzan.app.Injection;

public class BindPhoneActivity extends BaseActivity implements BindPhoneContract.View {

    private ActivityBindPhoneBinding binding; // 添加 ViewBinding 变量
    private int type = -1;
    private boolean isYan = false;
    private Country country;
    private BindPhoneContract.Presenter presenter;
    private CountDownTimer timer;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, BindPhoneActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_bind_phone;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 使用 ViewBinding 初始化视图
        binding = ActivityBindPhoneBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new BindPhonePresenter(Injection.provideTasksRepository(getApplicationContext()), this);

        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.tvCountry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CountryActivity.actionStart(BindPhoneActivity.this);
            }
        });
        binding.tvAreaCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CountryActivity.actionStart(BindPhoneActivity.this);
            }
        });
        binding.ivCountryImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CountryActivity.actionStart(BindPhoneActivity.this);
            }
        });

        binding.tvSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendCode();
            }
        });

        binding.tvBind.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bindPhone();
            }
        });
        binding.yan.setOnClickListener(v -> {
            isYan = !isYan;
            Drawable no = getResources().getDrawable(R.drawable.yan_no);
            Drawable yes = getResources().getDrawable(R.drawable.yan_yes);
            if (isYan) {
                //显示
                binding.etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                binding.yan.setImageDrawable(no);
            } else {
                binding.etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                binding.yan.setImageDrawable(yes);
            }
        });
    }

    private void sendCode() {
        String phone = binding.etPhone.getText().toString();
        if (WonderfulStringUtils.isEmpty(phone)) return;
        presenter.sendCode(getToken(), /*binding.tvAreaCode.getText().toString() +*/ phone);
        binding.tvSend.setEnabled(false);
    }

    private void bindPhone() {
        String password = binding.etPassword.getText().toString();
        String phone = binding.etPhone.getText().toString();
        String code = binding.etCode.getText().toString();
        if (WonderfulStringUtils.isEmpty(password, phone, code)) return;
        if (null==country) return;
        presenter.bindPhone(getToken(),phone, code, password,country.getZhName(),country.getAreaCode());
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
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case CountryActivity.RETURN_COUNTRY:
                if (data == null) return;
                country = (Country) data.getSerializableExtra("country");
                if (SharedPreferenceInstance.getInstance().getLanguageCode() == 1) {
                    binding.tvCountry.setText(country.getZhName());
                } else {
                    binding.tvCountry.setText(country.getEnName());
                }
                binding.tvAreaCode.setText("+" + country.getAreaCode());
                Glide.with(BindPhoneActivity.this).load(country.getCountryImageUrl()).into(binding.ivCountryImage);
                break;
        }
    }

    @Override
    public void setPresenter(BindPhoneContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void bindPhoneSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        finish();
    }

    @Override
    public void bindPhoneFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void sendCodeSuccess(String obj) {
        fillCodeView(90L * 1000);
    }

    private void fillCodeView(long time) {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        timer = new CountDownTimer(time, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                binding.tvSend.setText(WonderfulToastUtils.getString(BindPhoneActivity.this, R.string.re_send) + "(" + millisUntilFinished / 1000 + "s)");
            }

            @Override
            public void onFinish() {
                binding.tvSend.setText(WonderfulToastUtils.getString(BindPhoneActivity.this, R.string.send_code));
                binding.tvSend.setEnabled(true);
                timer.cancel();
                timer = null;
            }
        };
        timer.start();
    }

    @Override
    public void sendCodeFail(Integer code, String toastMessage) {
        binding.tvSend.setEnabled(true);
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }
}