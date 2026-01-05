package com.bizzan.ui.account_pwd;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;

import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.databinding.ActivityEditAccountPwdBinding; // 添加 ViewBinding 导入
import com.bizzan.base.BaseActivity;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;

import com.bizzan.app.Injection;

public class EditAccountPwdActivity extends BaseActivity implements AccountPwdContract.EditView {

    private ActivityEditAccountPwdBinding binding; // 添加 ViewBinding 变量

    private boolean isYan = false;
    private boolean isYan1 = false;
    private boolean isYan2 = false;
    private AccountPwdContract.EditPresenter presenter;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, EditAccountPwdActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
            if (requestCode == ResetAccountPwdActivity.RETURN_FROM_RESETACCOUNT_PWD) {
                finish();
            }
        }
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_edit_account_pwd;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 使用 ViewBinding 初始化视图
        binding = ActivityEditAccountPwdBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new EditPwdPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.tvEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editPwd();
            }
        });

        binding.tvForgot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toReset();
            }
        });

        binding.viewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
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
                    binding.etOld.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    binding.yan.setImageDrawable(no);
                } else {
                    binding.etOld.setTransformationMethod(PasswordTransformationMethod.getInstance());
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
                    binding.sellPrice.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    binding.yan1.setImageDrawable(no);
                } else {
                    binding.sellPrice.setTransformationMethod(PasswordTransformationMethod.getInstance());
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
                    binding.etRepeate.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    binding.yan2.setImageDrawable(no);
                } else {
                    binding.etRepeate.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    binding.yan2.setImageDrawable(yes);
                }
            }
        });
    }

    private void toReset() {
        ResetAccountPwdActivity.actionStart(this);
    }

    private void editPwd() {
        String newPassword = binding.sellPrice.getText().toString();
        String oldPassword = binding.etOld.getText().toString();
        String re = binding.etRepeate.getText().toString();
        if (WonderfulStringUtils.isEmpty(newPassword, oldPassword, re)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.Incomplete_information));
            return;
        }
        if (!re.equals(newPassword)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.pwd_diff));
            return;
        }
        presenter.editAccountPed(getToken(), newPassword, oldPassword);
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
    public void setPresenter(AccountPwdContract.EditPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void editAccountPedSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        finish();
    }

    @Override
    public void editAccountPedFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }
}