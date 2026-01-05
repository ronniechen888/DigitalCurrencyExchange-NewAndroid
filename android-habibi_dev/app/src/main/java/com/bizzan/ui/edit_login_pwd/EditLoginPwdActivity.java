package com.bizzan.ui.edit_login_pwd;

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
import com.bizzan.databinding.ActivityEditLoginPwdBinding;
import com.bizzan.ui.home.MainActivity;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.User;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;

import com.bizzan.app.Injection;

public class EditLoginPwdActivity extends BaseActivity implements EditLoginPwdContract.View {

    private ActivityEditLoginPwdBinding binding; // 添加 ViewBinding 变量

    private EditLoginPwdContract.Presenter presenter;
    private String phone;
    private int bindType; //1--绑定邮箱 2--绑定手机
    private CountDownTimer timer;

    private boolean isYan = false;
    private boolean isYan1 = false;
    private boolean isYan2 = false;

    public static void actionStart(Context context, int bindType,String phone) {
        Intent intent = new Intent(context, EditLoginPwdActivity.class);
        intent.putExtra("bindType", bindType);
        intent.putExtra("phone", phone);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_edit_login_pwd;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 使用 ViewBinding 初始化视图
        binding = ActivityEditLoginPwdBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new EditLoginPwdPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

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

//        binding.ibForgotPwd.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                ForgotPwdActivity.actionStart(EditLoginPwdActivity.this);
//            }
//        });

        binding.tvConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editPwd();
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
                    binding.etOldPwd.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    binding.yan.setImageDrawable(no);
                } else {
                    binding.etOldPwd.setTransformationMethod(PasswordTransformationMethod.getInstance());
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
                    binding.etNewPwd.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    binding.yan1.setImageDrawable(no);
                } else {
                    binding.etNewPwd.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    binding.yan1.setImageDrawable(yes);
                }
            }
        });

        binding.yan2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isYan2 = !isYan2;
                Drawable no = getResources().getDrawable(R.drawable.yan_no);
                Drawable yes = getResources().getDrawable(R.drawable.yan_yes);
                if (isYan2) {
                    //显示
                    binding.etRepeatPwd.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    binding.yan2.setImageDrawable(no);
                } else {
                    binding.etRepeatPwd.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    binding.yan2.setImageDrawable(yes);
                }
            }
        });
    }

    private void sendCode() {
        binding.tvSend.setEnabled(false);
        presenter.sendEditLoginPwdCode(bindType,getToken());
    }

    private void editPwd() {
        String oldPassword = binding.etOldPwd.getText().toString();
        String newPassword = binding.etNewPwd.getText().toString();
        String repeatePwd = binding.etRepeatPwd.getText().toString();
        String code = binding.etCode.getText().toString();
        if (WonderfulStringUtils.isEmpty(oldPassword, newPassword, repeatePwd, code)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.Incomplete_information) + "！");
            return;
        }
        if (!newPassword.equals(repeatePwd)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.pwd_diff));
            return;
        }
        presenter.editPwd(getToken(),bindType, oldPassword, newPassword, code);
    }

    @Override
    protected void obtainData() {
        phone = getIntent().getStringExtra("phone");
        bindType = getIntent().getIntExtra("bindType",1);
    }

    @Override
    protected void fillWidget() {
//        binding.tvNumber.setText(WonderfulToastUtils.getString(this, R.string.changeLoginPasswordTip1) +
//                phone.substring(0, 3) + "****" + phone.substring(7));
        binding.etCode.setHint(bindType==1?R.string.email_code:R.string.phone_code);
        binding.tvOPTTitle.setTextColor(bindType==1?R.string.email_code:R.string.phone_code);

    }

    @Override
    protected void loadData() {

    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle); // 修改为使用 binding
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
    public void setPresenter(EditLoginPwdContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void sendEditLoginPwdCodeSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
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
                binding.tvSend.setText(WonderfulToastUtils.getString(EditLoginPwdActivity.this, R.string.re_send) + "(" + millisUntilFinished / 1000 + "s)");
            }

            @Override
            public void onFinish() {
                binding.tvSend.setText(WonderfulToastUtils.getString(EditLoginPwdActivity.this, R.string.send_code));
                binding.tvSend.setEnabled(true);
                timer.cancel();
                timer = null;
            }
        };
        timer.start();
    }

    @Override
    public void sendEditLoginPwdCodeFail(Integer code, String toastMessage) {
        binding.tvSend.setEnabled(true);
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void editPwdSuccess(String obj) {
        WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.changeLoginPasswordTip2));
        finish();
        MyApplication.getApp().setCurrentUser(new User());
        MainActivity.actionStart(this);
//        LoginActivity.actionStart(this);
    }

    @Override
    public void editPwdFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }
}