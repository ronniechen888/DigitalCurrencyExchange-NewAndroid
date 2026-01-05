package com.bizzan.ui.account_pwd;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;

import com.bizzan.utils.SharedPreferenceInstance;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.databinding.ActivityResetAccountPwdBinding; // 添加 ViewBinding 导入
import com.bizzan.base.BaseActivity;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;

import com.bizzan.app.Injection;

public class ResetAccountPwdActivity extends BaseActivity implements AccountPwdContract.ResetView {
    public static final int RETURN_FROM_RESETACCOUNT_PWD = 0;

    private ActivityResetAccountPwdBinding binding; // 添加 ViewBinding 变量

    private boolean isYan = true;
    private boolean isYan1 = true;
    private String re_send = "ReSend";
    private CountDownTimer timer;
    private AccountPwdContract.ResetPresenter presenter;

    public static void actionStart(Activity activity) {
        Intent intent = new Intent(activity, ResetAccountPwdActivity.class);
        activity.startActivityForResult(intent, RETURN_FROM_RESETACCOUNT_PWD);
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
    protected int getActivityLayoutId() {
        return R.layout.activity_reset_account_pwd;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 使用 ViewBinding 初始化视图
        binding = ActivityResetAccountPwdBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new ResetAccountPwdPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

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

        binding.tvEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reset();
            }
        });

        binding.tvSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendCode();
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

        binding.yan1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isYan1 = !isYan1;
                Drawable no = getResources().getDrawable(R.drawable.yan_no);
                Drawable yes = getResources().getDrawable(R.drawable.yan_yes);
                if (isYan1) {
                    //显示
                    binding.etRepeatePwd.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    binding.yan1.setImageDrawable(no);
                } else {
                    binding.etRepeatePwd.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    binding.yan1.setImageDrawable(yes);
                }
            }
        });

        int code = SharedPreferenceInstance.getInstance().getLanguageCode();
        switch (code) {
            case -1:
                re_send = "重新獲取";
                break;
            case 1:
                re_send = "重新获取";
                break;
            case 3:
                re_send = "再取得";
                break;
            case 4:
                re_send = "재 획득";
                break;
            case 5:
                re_send = "Erneut erwerben";
                break;
            case 6:
                re_send = "Réacquérir";
                break;
            case 7:
                re_send = "Riacquistare";
                break;
            case 8:
                re_send = "Volver a adquirir";
                break;
        }
    }

    private void sendCode() {
        presenter.resetAccountPwdCode(getToken());
    }

    private void reset() {
        String newPassword = binding.etPwd.getText().toString();
        String re = binding.etRepeatePwd.getText().toString();
        String code = binding.etCode.getText().toString();
        if (WonderfulStringUtils.isEmpty(newPassword, re, code)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.Incomplete_information));
            return;
        }
        if (!re.equals(newPassword)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.pwd_diff));
        } else {
            presenter.resetAccountPwd(getToken(), newPassword, code);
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

    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            isSetTitle = true;
            ImmersionBar.setTitleBar(this, binding.llTitle); // 修改为使用 binding
        }
    }

    @Override
    public void setPresenter(AccountPwdContract.ResetPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void resetAccountPwdSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        setResult(RESULT_OK);
        finish();
    }

    @Override
    public void resetAccountPwdFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void resetAccountPwdCodeSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        fillCodeView(90 * 1000);
    }

    private void fillCodeView(long time) {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        timer = new CountDownTimer(time, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                binding.tvSend.setText(re_send + "（" + millisUntilFinished / 1000 + "）");
            }

            @Override
            public void onFinish() {
                binding.tvSend.setText(R.string.send_code);
                binding.tvSend.setEnabled(true);
                timer.cancel();
                timer = null;
            }
        };
        timer.start();
    }

    @Override
    public void resetAccountPwdCodeFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }
}