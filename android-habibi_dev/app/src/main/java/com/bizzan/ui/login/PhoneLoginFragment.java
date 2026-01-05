package com.bizzan.ui.login;

import static android.app.Activity.RESULT_OK;

import android.app.AlertDialog;
import android.content.Intent;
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
import com.bizzan.app.Injection;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseFragment;
import com.bizzan.databinding.DialogFragmentEntrustConstractBinding;
import com.bizzan.entity.Captcha;
import com.bizzan.entity.Country;
import com.bizzan.entity.User;
import com.bizzan.ui.country.CountryActivity;
import com.bizzan.ui.forgot_pwd.ForgotPwdActivity;
import com.bizzan.ui.home.MainActivity;
import com.bizzan.ui.signup.PhoneSignUpFragment;
import com.bizzan.ui.signup.SignUpActivity;
import com.bizzan.utils.EncryUtils;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulCommonUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bumptech.glide.Glide;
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

import com.bizzan.databinding.FragmentPhoneLoginBinding; // 添加 ViewBinding 导入
import com.bizzan.databinding.DialogFragmentPasswordBinding; // 添加对话框的 ViewBinding

public class PhoneLoginFragment extends BaseFragment implements LoginContract.View {

    private FragmentPhoneLoginBinding binding;

    private boolean isYan = false;
    private LoginContract.Presenter presenter;
    private Handler handler;

    private String username = "";
    private String password = "";

    private String countryUrl = "";
    private String countryCode = "";
    private String countryName = "";

    private GT3GeetestUtils gt3GeetestUtils;
    private AlertDialog confirmDialog; // 添加对话框引用

    public static PhoneLoginFragment getInstance() {
        PhoneLoginFragment fragment = new PhoneLoginFragment();
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_phone_login;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentPhoneLoginBinding.bind(rootView);
        handler = new Handler();
        gt3GeetestUtils = new GT3GeetestUtils(getActivity());
        new LoginPresenter(Injection.provideTasksRepository(getmActivity()), this);

        // 更新所有视图引用
        binding.tvToRegist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SignUpActivity.actionStart(getmActivity());
            }
        });

        binding.tvForgetPas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ForgotPwdActivity.actionStart(getmActivity());
            }
        });

        binding.tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                login();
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
                    binding.etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    binding.yan.setImageDrawable(no);
                } else {
                    binding.etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    binding.yan.setImageDrawable(yes);
                }
            }
        });

        binding.ivCountryImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CountryActivity.actionStart(getmActivity());
            }
        });

        binding.tvCountryCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CountryActivity.actionStart(getmActivity());
            }
        });

        presenter.country();
    }

    private void login() {
        username = binding.etUsername.getText().toString();
        password = binding.etPassword.getText().toString();
        if (WonderfulStringUtils.isEmpty(username, password)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(getActivity(), R.string.input_account_password));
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
            gt3GeetestUtils.dismissGeetestDialog();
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
                presenter.login(username, password, challenge, validate, seccode, "", countryName);
            }
        });
        gt3GeetestUtils.init(gt3ConfigBean);
        // 开启验证
        gt3GeetestUtils.startCustomFlow();
        //继续验证
        gt3GeetestUtils.getGeetest();
    }

    @Override
    public void captchFail(Integer code, String toastMessage) {

    }

    @Override
    public void countrySuccess(List<Country> obj) {
        if (obj.size() > 0) {
            Country country = obj.get(0);
            countryUrl = country.getCountryImageUrl();
            countryCode = country.getAreaCode();
            countryName = country.getZhName();
            Glide.with(getmActivity()).load(countryUrl).into(binding.ivCountryImage);
            binding.tvCountryCode.setText("+" + countryCode);
        }
    }

    @Override
    public void countryFail(Integer code, String toastMessage) {

    }

    public void setCountryInfo(Country country) {
        countryUrl = country.getCountryImageUrl();
        countryCode = country.getAreaCode();
        countryName = country.getZhName();

        Glide.with(getmActivity()).load(countryUrl).into(binding.ivCountryImage);
        binding.tvCountryCode.setText("+" + countryCode);
    }

    private void showConfirmDialog() {
        // 如果对话框已经显示，先关闭
        if (confirmDialog != null && confirmDialog.isShowing()) {
            confirmDialog.dismiss();
        }

        // 使用 ViewBinding 初始化对话框布局
        DialogFragmentPasswordBinding dialogBinding = DialogFragmentPasswordBinding.inflate(getLayoutInflater());

        LinearLayout llCode = dialogBinding.llCode;
        LinearLayout llGoogleCode = dialogBinding.llGoogleCode;
        TextView tvCancle = dialogBinding.tvCancle;
        TextView tvExtract = dialogBinding.tvExtract;

        TextView tvAmountPassword = dialogBinding.tvAmountPassword;
        EditText etPassword = dialogBinding.etPassword;
        EditText etGoogleCode = dialogBinding.etGoogleCode;

        confirmDialog = new AlertDialog.Builder(getActivity()).setView(dialogBinding.getRoot()).create();
        confirmDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        confirmDialog.setCanceledOnTouchOutside(false);
//        dialog.show();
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
                presenter.login(username, password, "", "", "", googleCode, countryName);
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