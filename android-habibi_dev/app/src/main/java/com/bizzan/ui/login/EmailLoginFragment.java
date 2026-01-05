package com.bizzan.ui.login;

import static android.app.Activity.RESULT_OK;

import android.app.AlertDialog;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bizzan.R;
import com.bizzan.databinding.FragmentEmailLoginBinding;
import com.bizzan.app.Injection;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseFragment;
import com.bizzan.databinding.FragmentOneBinding;
import com.bizzan.entity.Captcha;
import com.bizzan.entity.Country;
import com.bizzan.entity.User;
import com.bizzan.ui.forgot_pwd.ForgotPwdActivity;
import com.bizzan.ui.home.MainActivity;
import com.bizzan.ui.signup.SignUpActivity;
import com.bizzan.utils.EncryUtils;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCommonUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.geetest.sdk.GT3ConfigBean;
import com.geetest.sdk.GT3ErrorBean;
import com.geetest.sdk.GT3GeetestUtils;
import com.geetest.sdk.GT3Listener;
import com.google.gson.Gson;

import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

public class EmailLoginFragment extends BaseFragment implements LoginContract.View {

    private FragmentEmailLoginBinding binding;
    private boolean isYan = false;
    private LoginContract.Presenter presenter;
    private Handler handler;

    private String username = "";
    private String password = "";

    private GT3GeetestUtils gt3GeetestUtils;
    private AlertDialog confirmDialog; // 添加对话框引用

    public static EmailLoginFragment getInstance() {
        EmailLoginFragment fragment = new EmailLoginFragment();
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_email_login;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentEmailLoginBinding.bind(rootView);
        handler = new Handler();
        gt3GeetestUtils = new GT3GeetestUtils(getActivity());
        new LoginPresenter(Injection.provideTasksRepository(getmActivity()), this);

        binding.tvToRegister.setOnClickListener(v -> SignUpActivity.actionStart(getmActivity()));

        binding.tvForgetPas.setOnClickListener(v -> ForgotPwdActivity.actionStart(getmActivity()));
        binding.tvLogin.setOnClickListener(v -> login());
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

    private void login() {
        username = binding.etUsername.getText().toString();
        password = binding.etPassword.getText().toString();
        if (WonderfulStringUtils.isEmpty(username, password)) {
            Toast.makeText(getmActivity(), getResources().getString(R.string.input_account_password), Toast.LENGTH_SHORT).show();
            return;
        }

        if (!username.contains("@")) {
            Toast.makeText(getmActivity(), getResources().getString(R.string.please_enter_the_correct_email_account), Toast.LENGTH_SHORT).show();
            return;
        }
        presenter.captch();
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
    public void setPresenter(LoginContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void loginFail(Integer code, String toastMessage) {
        if (code == 505) {
            showConfirmDialog();
        } else {
            Toast.makeText(getmActivity(), toastMessage, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void loginSuccess(User obj) {
        MyApplication.getApp().setCurrentUser(null);
        MainActivity.isAgain = true;
        String key = WonderfulCommonUtils.getSerialNumber() + binding.etUsername.getText().toString() + binding.etPassword.getText().toString();
        String md5Key = getMD5(key);
        SharedPreferenceInstance.getInstance().saveToken(EncryUtils.getInstance().encryptString(md5Key, MyApplication.getApp().getPackageName()));
        MyApplication.getApp().setLoginStatusChange(true);
        gt3GeetestUtils.showSuccessDialog();
        SharedPreferenceInstance.getInstance().saveLockPwd("");
        MyApplication.getApp().setCurrentUser(obj);
        SharedPreferenceInstance.getInstance().saveID(obj.getId());
        SharedPreferenceInstance.getInstance().saveTOKEN(obj.getToken());
        SharedPreferenceInstance.getInstance().saveaToken(EncryUtils.getInstance().decryptString(SharedPreferenceInstance.getInstance().getToken(), MyApplication.getApp().getPackageName()));
        getmActivity().setResult(RESULT_OK);
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                getActivity().finish();
            }
        }, 600);
    }

    public String getMD5(String info) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            md5.update(info.getBytes("UTF-8"));
            byte[] encryption = md5.digest();
            StringBuffer strBuf = new StringBuffer();
            for (int i = 0; i < encryption.length; i++) {
                if (Integer.toHexString(0xff & encryption[i]).length() == 1) {
                    strBuf.append("0").append(Integer.toHexString(0xff & encryption[i]));
                } else {
                    strBuf.append(Integer.toHexString(0xff & encryption[i]));
                }
            }
            return strBuf.toString();
        } catch (NoSuchAlgorithmException e) {
            return "";
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    @Override
    public void captchSuccess(JSONObject obj) {
        GT3ConfigBean gt3ConfigBean = new GT3ConfigBean();
        gt3ConfigBean.setPattern(1);
        // 设置点击灰色区域是否消失，默认不消失
        gt3ConfigBean.setCanceledOnTouchOutside(true);
        int code = SharedPreferenceInstance.getInstance().getLanguageCode();
        String language = "en";
        switch (code) {
            case -1:
                language = "zh-hk";
                break;
            case 1:
                language = "zh";
                break;
            case 3:
                language = "ja";
                break;
            case 4:
                language = "ko";
                break;
            case 5:
                language = "de";
                break;
            case 6:
                language = "fr";
                break;
        }
        gt3ConfigBean.setLang(language);
        gt3ConfigBean.setApi1Json(obj);
        gt3ConfigBean.setListener(new GT3Listener() {
            @Override
            public void onReceiveCaptchaCode(int i) {

            }

            @Override
            public void onStatistics(String result) {
                Log.d("chenxi", "onStatistics：" + result);
            }

            @Override
            public void onClosed(int i) {

            }

            @Override
            public void onSuccess(String result) {
                Log.d("chenxi", "onSuccess：" + result);
            }

            @Override
            public void onFailed(GT3ErrorBean gt3ErrorBean) {
                Log.d("chenxi", "onFailed：" + gt3ErrorBean.errorDesc);
            }

            @Override
            public void onButtonClick() {
                Log.d("chenxi", "button被点击，验证开始");
            }

            /**
             * 自定义api2回调
             * @param result，api2请求上传参数
             */
            @Override
            public void onDialogResult(String result) {
                Captcha captcha = new Gson().fromJson(result, Captcha.class);
                if (captcha == null) return;
                String challenge = captcha.getGeetest_challenge();
                String validate = captcha.getGeetest_validate();
                String seccode = captcha.getGeetest_seccode();
                WonderfulLogUtils.logi("LoginActivity", "challenge  " + challenge + "   validate   " + validate + "   seccode   " + seccode);
                String username = binding.etUsername.getText().toString();
                String password = binding.etPassword.getText().toString();
                presenter.login(username, password, challenge, validate, seccode, "", "");
            }
        });
        try {
            gt3GeetestUtils.init(gt3ConfigBean);
            // 开启验证
            gt3GeetestUtils.startCustomFlow();
            //继续验证
            gt3GeetestUtils.getGeetest();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void captchFail(Integer code, String toastMessage) {

    }

    @Override
    public void countrySuccess(List<Country> obj) {

    }

    @Override
    public void countryFail(Integer code, String toastMessage) {

    }

    private void showConfirmDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_fragment_password, null);
        LinearLayout llCode = view.findViewById(R.id.ll_code);
        LinearLayout llGoogleCode = view.findViewById(R.id.ll_google_code);
        TextView tvCancle = view.findViewById(R.id.tvCancle);
        TextView tvExtract = view.findViewById(R.id.tvExtract);

        TextView tvAmountPassword = view.findViewById(R.id.tv_amount_password);
        EditText etPassword = view.findViewById(R.id.etPassword);
        EditText etGoogleCode = view.findViewById(R.id.et_google_code);

        confirmDialog = new AlertDialog.Builder(getActivity()).setView(view).create();
        confirmDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        confirmDialog.setCanceledOnTouchOutside(false);
//        confirmDialog.show();
        // 检查 Fragment 是否还附加在 Activity 上
        if (isAdded() && !isDetached()) {
            confirmDialog.show();
        }

        llGoogleCode.setVisibility(View.VISIBLE);
        llCode.setVisibility(View.GONE);
        tvAmountPassword.setVisibility(View.GONE);
        etPassword.setVisibility(View.GONE);

        tvCancle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmDialog.dismiss();
            }
        });

        tvExtract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String googleCode = etGoogleCode.getText().toString().trim();
                if (TextUtils.isEmpty(googleCode)) {
                    WonderfulToastUtils.showToast(getString(R.string.string_input_google_code));
                    return;
                }
                confirmDialog.dismiss();
                username = binding.etUsername.getText().toString();
                password = binding.etPassword.getText().toString();
                presenter.login(username, password, "", "", "", googleCode, "");
            }
        });
    }

    @Override
    public void onDestroyView() {
        // 移除 Handler 的所有 callbacks
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
        // 关闭并清理对话框
        if (confirmDialog != null && confirmDialog.isShowing()) {
            confirmDialog.dismiss();
        }
        //  销毁 GT3GeetestUtils
        if (gt3GeetestUtils != null) {
            gt3GeetestUtils.destory();
        }
        // 清理 ViewBinding 引用
        binding = null;
        super.onDestroyView();
    }
}