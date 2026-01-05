package com.bizzan.ui.bind_email;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;

import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.databinding.ActivityBindEmailBinding;
import com.bizzan.base.BaseActivity;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;

import com.bizzan.app.Injection;

public class BindEmailActivity extends BaseActivity implements BindEmailContract.View {

    private ActivityBindEmailBinding binding;
    private BindEmailContract.Presenter presenter;
    private CountDownTimer timer;
    private boolean isYan = true;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, BindEmailActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_bind_email;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityBindEmailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        new BindEmailPresenter(Injection.provideTasksRepository(getApplicationContext()), this);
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
        binding.tvSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendCode();
            }
        });
        binding.tvBind.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bindEmail();
            }
        });
        binding.yan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isYan = !isYan;
                Drawable no = getResources().getDrawable(R.drawable.yan_no);
                Drawable yes = getResources().getDrawable(R.drawable.yan_yes);
                if (isYan) {
                    //显示
                    binding.etPwd.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    binding.yan.setImageDrawable(no);
                } else {
                    binding.etPwd.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    binding.yan.setImageDrawable(yes);
                }
            }
        });
    }

    private void sendCode() {
        String email = binding.etEmail.getText().toString();
        if (WonderfulStringUtils.isEmpty(email)) return;
        presenter.sendEmailCode(getToken(), /*tvAreaCode.getText().toString() +*/ email);
        binding.tvSend.setEnabled(false);
    }

    private void bindEmail() {
        String password = binding.etPwd.getText().toString();
        String phone = binding.etEmail.getText().toString();
        String code = binding.etCode.getText().toString();
        if (WonderfulStringUtils.isEmpty(password, phone, code)) return;
        presenter.bindEmail(getToken(), /*tvAreaCode.getText().toString() + "" + */phone, code, password);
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
    public void setPresenter(BindEmailContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void bindEmailSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        finish();
    }

    @Override
    public void bindEmailFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void sendEmailCodeSuccess(String obj) {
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
                binding.tvSend.setText(WonderfulToastUtils.getString(BindEmailActivity.this, R.string.re_send) + "(" + millisUntilFinished / 1000 + "s)");
            }

            @Override
            public void onFinish() {
                binding.tvSend.setText(WonderfulToastUtils.getString(BindEmailActivity.this, R.string.send_code));
                binding.tvSend.setEnabled(true);
                timer.cancel();
                timer = null;
            }
        };
        timer.start();
    }

    @Override
    public void sendEmailCodeFail(Integer code, String toastMessage) {
        binding.tvSend.setEnabled(true);
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }
}