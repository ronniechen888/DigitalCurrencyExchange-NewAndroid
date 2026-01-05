package com.bizzan.ui.account_pwd;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.app.Injection;
import com.bizzan.databinding.ActivityAccountPwdBinding; // 添加 ViewBinding 导入

public class AccountPwdActivity extends BaseActivity implements com.bizzan.ui.account_pwd.AccountPwdContract.View {
    private ActivityAccountPwdBinding binding;

    private boolean isYan = true;
    private boolean isYan1 = true;
    private AccountPwdContract.Presenter presenter;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, AccountPwdActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_account_pwd;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityAccountPwdBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new AccountPwdPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

        // 使用 binding 访问视图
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

        binding.tvSet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                accountPwd();
            }
        });

        binding.yan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isYan = !isYan;
                Drawable no = getResources().getDrawable(R.drawable.yan_no);
                Drawable yes = getResources().getDrawable(R.drawable.yan_yes);
                if (isYan) {
                    // 显示
                    binding.etAccountPwd.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    binding.yan.setImageDrawable(no);
                } else {
                    binding.etAccountPwd.setTransformationMethod(PasswordTransformationMethod.getInstance());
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
                    // 显示
                    binding.etRepeatPwd.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    binding.yan1.setImageDrawable(no);
                } else {
                    binding.etRepeatPwd.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    binding.yan1.setImageDrawable(yes);
                }
            }
        });
    }

    private void accountPwd() {
        String jyPassword = binding.etAccountPwd.getText().toString();
        String repeatPWd = binding.etRepeatPwd.getText().toString();
        if (WonderfulStringUtils.isEmpty(jyPassword, repeatPWd)) return;
        if (!jyPassword.equals(repeatPWd)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.pwd_diff));
        } else {
            presenter.accountPwd(getToken(), jyPassword);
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
            // 使用 binding 访问标题布局
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }

    @Override
    public void setPresenter(AccountPwdContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void accountPwdSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        finish();
    }

    @Override
    public void accountPwdFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }
}