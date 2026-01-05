package com.bizzan.ui.setting;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bizzan.R;
import com.bizzan.utils.EventBusMsgType;
import com.bizzan.utils.MessageEvent;
import com.bizzan.widget.VerificationCodeInput;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.databinding.ActivityGoogleVerificareBinding; // 添加 ViewBinding 导入
import com.bizzan.app.Injection;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.setting.data.SendGoogleBean;
import com.bizzan.ui.setting.presenter.GoogleContract;
import com.bizzan.ui.setting.presenter.GooglePresenter;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulCommonUtils;
import com.bizzan.utils.WonderfulToastUtils;

import org.greenrobot.eventbus.EventBus;

public class GoogleVerificareActivity extends BaseActivity implements GoogleContract.View {
    public static final int RETURN_SUCCESS = 800;
    private ActivityGoogleVerificareBinding binding; // ViewBinding 实例
    private GoogleContract.Presenter presenter;
    private String secret;
    private String googleCode;

    public static void actionStart(Activity activity, String secret) {
        Intent intent = new Intent(activity, GoogleVerificareActivity.class);
        intent.putExtra("secret",secret);
        activity.startActivityForResult(intent,RETURN_SUCCESS);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_google_verificare;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityGoogleVerificareBinding.inflate(getLayoutInflater());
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
                bindGoogle();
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
                WonderfulCommonUtils.copyText(GoogleVerificareActivity.this, trim);
                WonderfulToastUtils.showToast(R.string.copy_success);
            }
        });
        binding.etVerification.setOnCompleteListener(new VerificationCodeInput.Listener() {
            @Override
            public void onComplete(String content) {
                binding.etVerification.setDefBg();
                googleCode = content;
            }
            @Override
            public void onUndone() { }
        });
        resetView();
    }

    private void bindGoogle(){
        //密钥
//        String secret = binding.tvCode.getText().toString().trim();
        //谷歌验证码
//        String code = binding.etCode.getText().toString().trim();

//        if (TextUtils.isEmpty(secret)){
//            WonderfulToastUtils.showToast(getString(R.string.key_is_empty));
//            return;
//        }

        if (TextUtils.isEmpty(googleCode)||googleCode.length()<6){
            WonderfulToastUtils.showToast(getString(R.string.string_input_google_code));
            return;
        }
        presenter.googleAuth(getToken(), googleCode, secret);
    }

    @Override
    protected void obtainData() {
        secret = getIntent().getStringExtra("secret");
    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
//        presenter.sendgoogle(getToken());
    }

    @Override
    public void sendgoogleSuccess(SendGoogleBean googleBean) {
        binding.tvCode.setText(googleBean.getSecret());
    }

    @Override
    public void sendgoogleFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void googleAuthSuccess(String string) {
        WonderfulToastUtils.showToast(getString(R.string.success));
        EventBus.getDefault().post(new MessageEvent(EventBusMsgType.EVENT_UPDATE_GOOGLE_BIND));
        setResult(RESULT_OK);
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

    /**
     * 重置view显示
     */
    private void resetView() {
        binding.etVerification.setEnabled(true);
        binding.etVerification.setDefBg();
        binding.etVerification.resetEditHint();
    }
}