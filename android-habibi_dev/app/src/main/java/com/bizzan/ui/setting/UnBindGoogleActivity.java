package com.bizzan.ui.setting;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bizzan.utils.EventBusMsgType;
import com.bizzan.utils.MessageEvent;
import com.bizzan.utils.WonderfulLogUtils;
import com.gyf.immersionbar.ImmersionBar;

import com.bizzan.R;
import com.bizzan.databinding.ActivityUnbindGoogleBinding;
import com.bizzan.app.Injection;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.setting.presenter.UnbindGoogleContract;
import com.bizzan.ui.setting.presenter.UnbindGooglePresenter;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulToastUtils;

import org.greenrobot.eventbus.EventBus;

public class UnBindGoogleActivity extends BaseActivity implements UnbindGoogleContract.View {

    private UnbindGoogleContract.Presenter presenter;
    private ActivityUnbindGoogleBinding binding;

    private boolean isYan = true;


    public static void actionStart(Context context) {
        Intent intent = new Intent(context, UnBindGoogleActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_unbind_google;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityUnbindGoogleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        new UnbindGooglePresenter(Injection.provideTasksRepository(getApplicationContext()), this);
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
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
                    // 显示
                    binding.etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    binding.yan.setImageDrawable(no);
                } else {
                    binding.etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    binding.yan.setImageDrawable(yes);
                }
            }
        });
        binding.tvOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                unBindGoole();
            }
        });
    }

    private void unBindGoole() {
        String googleCode = binding.etGoogleCode.getText().toString().trim();
        String passsword = binding.etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(passsword)) {
            WonderfulToastUtils.showToast(getString(R.string.please_enter_your_password));
            return;
        }

        if (TextUtils.isEmpty(googleCode)) {
            WonderfulToastUtils.showToast(getString(R.string.string_input_google_code));
            return;
        }
        presenter.unbindgoogle(getToken(), googleCode, passsword);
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
    public void unbindgoogleSuccess(String string) {
        // 关闭页面并发送通知
        WonderfulToastUtils.showToast(getString(R.string.unbind_successfully));
        EventBus.getDefault().post(new MessageEvent(EventBusMsgType.EVENT_UPDATE_GOOGLE_BIND));
        finish();
    }

    @Override
    public void unbindgoogleFail(Integer code, String toastMessage) {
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
    public void setPresenter(UnbindGoogleContract.Presenter presenter) {
        this.presenter = presenter;
    }

    //    AlertDialog codeDialog;
    //    TextView tvSendCode;

    //    private void showSmsDialog() {
    //        View payWayView = getLayoutInflater().inflate(R.layout.dialog_send_sms, null);
    //        ImageView ivClose = payWayView.findViewById(R.id.iv_close);
    //        TextView tvEmail = payWayView.findViewById(R.id.tv_email);
    //        final EditText etCode = payWayView.findViewById(R.id.et_code);
    //        tvSendCode = payWayView.findViewById(R.id.tv_send_code);
    //        TextView tvSubmit = payWayView.findViewById(R.id.tvSubmit);
    //        codeDialog = new AlertDialog.Builder(this, R.style.custom_dialog).setView(payWayView).create();
    //        codeDialog.show();
    //
    //        tvEmail.setText(MyApplication.getApp().getCurrentUser().getUsername());
    //
    //        ivClose.setOnClickListener(new View.OnClickListener() {
    //            @Override
    //            public void onClick(View view) {
    //                codeDialog.dismiss();
    //            }
    //        });
    //
    //        tvSendCode.setOnClickListener(new View.OnClickListener() {
    //            @Override
    //            public void onClick(View view) {
    ////                presenter.sendActivityCode();
    //                WonderfulToastUtils.showToast("发送验证码");
    //            }
    //        });
    //
    //        tvSubmit.setOnClickListener(new View.OnClickListener() {
    //            @Override
    //            public void onClick(View view) {
    //                if (TextUtils.isEmpty(etCode.getText().toString().trim())) {
    ////                    WonderfulToastUtils.showToast(getResources().getString(R.string.please_enter_verification_code));
    //                    WonderfulToastUtils.showToast("请输入验证码");
    //                    return;
    //                }
    ////                presenter.activityAttend(etNum.getText().toString().trim(),contentBean.getId()+"",etCode.getText().toString().trim(),MyApplication.getApp().getCurrentUser().getUsername());
    //                WonderfulToastUtils.showToast("验证一下");
    //            }
    //        });
    //    }
}