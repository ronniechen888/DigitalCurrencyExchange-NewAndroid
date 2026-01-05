package com.bizzan.ui.signup;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Toast;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseFragment;
import com.bizzan.base.BaseTransFragment;
import com.bizzan.databinding.FragmentEmailSignUpBinding;
import com.bizzan.entity.Country;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.geetest.sdk.GT3GeetestUtils;
import com.gyf.immersionbar.ImmersionBar;

import org.json.JSONObject;

/**
 * Created by Administrator on 2018/2/2.
 */

public class EmailSignUpFragment extends BaseTransFragment implements SignUpContract.EmailView {
    public static final String TAG = EmailSignUpFragment.class.getSimpleName();

    private FragmentEmailSignUpBinding binding;

    private SignUpContract.EmailPresenter presenter;
    private GT3GeetestUtils gt3GeetestUtils;
    private boolean isYan = false;
    private boolean isYan1 = false;

    private Country country;
    private CountDownTimer timer;

    private String challenge;
    private String validate;
    private String seccode;
    private String re_send = "ReSend";

    public static EmailSignUpFragment getInstance() {
        EmailSignUpFragment emailSignUpFragment = new EmailSignUpFragment();
        return emailSignUpFragment;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (!(getActivity() instanceof BaseSignUpFragment.OperateCallback)) {
            throw new RuntimeException("The Activity which this fragment is located must implement the OperateCallback interface!");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        gt3GeetestUtils.destory();
        // 删除 unbinder.unbind();
        binding = null; // 在 onDestroyView 中释放绑定
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_email_sign_up;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentEmailSignUpBinding.bind(rootView);
        gt3GeetestUtils = new GT3GeetestUtils(getActivity());
        new EmailSignUpPresenter(Injection.provideTasksRepository(getActivity().getApplicationContext()), this);

        // 修改所有视图引用：ibBack -> binding.ibBack
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        binding.tvBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        binding.tvChangeType.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((BaseSignUpFragment.OperateCallback) getActivity()).switchType(BaseSignUpFragment.Type.PHONE);
            }
        });
        binding.tvEmailRegister.setOnClickListener(view -> {
            changeRegisterType(BaseSignUpFragment.Type.EMAIL);
        });

        binding.tvPhoneRegister.setOnClickListener(view -> {
            changeRegisterType(BaseSignUpFragment.Type.PHONE);
        });

        binding.tvToRegist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NewLoginActivity.actionStart(getActivity());
            }
        });
        binding.tvGetCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getCode();
            }
        });
        binding.tvSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signUpByEmail();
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
        binding.yan1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isYan1 = !isYan1;
                Drawable no = getResources().getDrawable(R.drawable.yan_no);
                Drawable yes = getResources().getDrawable(R.drawable.yan_yes);
                if (isYan1) {
                    //显示
                    binding.etRePassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    binding.yan1.setImageDrawable(no);

                } else {
                    binding.etRePassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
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

    private void signUpByEmail() {
        String email = binding.etEmail.getText().toString();
        String password = binding.etPassword.getText().toString();
        String code = binding.etCode.getText().toString();
        String rePassword = binding.etRePassword.getText().toString();
        String tuijian2 = binding.tuijian.getText().toString();
        if (WonderfulStringUtils.isEmpty(email, code, password, rePassword) || !email.contains("@")) {
            Toast.makeText(getActivity(), getResources().getString(R.string.Incomplete_information), Toast.LENGTH_SHORT).show();
            return;
        }
        if (!binding.checkbox.isChecked()) {
            Toast.makeText(getActivity(), getResources().getString(R.string.xieyi), Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(rePassword)) {
            Toast.makeText(getActivity(), getResources().getString(R.string.pwd_diff), Toast.LENGTH_SHORT).show();
            return;
        }

        presenter.signUpByEmail(email, password, tuijian2, "美国", code, "", "");
    }

    private String countryStr;
    private String email;

    private void getCode() {
        countryStr = "";
        email = "";
        if (country == null)
            countryStr = WonderfulToastUtils.getString(getActivity(), R.string.china);
        else countryStr = country.getZhName();
        email = binding.etEmail.getText().toString();
        if (WonderfulStringUtils.isEmpty(email) || !email.contains("@")) {
            WonderfulToastUtils.showToast(R.string.phone_not_correct_email);
            return;
        }

        presenter.EmailCode(email);
        binding.tvGetCode.setEnabled(false);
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
            ImmersionBar.setTitleBar(getActivity(), binding.llTitle);
            isSetTitle = true;
        }
    }

    @Override
    public void setPresenter(SignUpContract.EmailPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void emailCodeSuccess(String obj) {
        gt3GeetestUtils.showSuccessDialog();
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
                try {
                    if (getActivity() != null) {
                        binding.tvGetCode.setText(re_send + "（" + millisUntilFinished / 1000 + "）");
                    }
                } catch (Resources.NotFoundException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFinish() {
                try {
                    binding.tvGetCode.setText(R.string.send_code);
                    binding.tvGetCode.setEnabled(true);
                    timer.cancel();
                    timer = null;
                } catch (Exception e) {
                   e.printStackTrace();
                }
            }
        };
        timer.start();
    }

    @Override
    public void emailCodeFail(Integer code, String toastMessage) {
        gt3GeetestUtils.dismissGeetestDialog();
        binding.tvGetCode.setEnabled(true);
        WonderfulCodeUtils.checkedErrorCode(getmActivity(), code, toastMessage);
    }

    @Override
    public void signUpByEmailSuccess(String obj) {
        gt3GeetestUtils.dismissGeetestDialog();
        WonderfulToastUtils.showToast(obj);
        finish();
    }

    @Override
    public void signUpByEmailFail(Integer code, String toastMessage) {
        gt3GeetestUtils.dismissGeetestDialog();
        WonderfulCodeUtils.checkedErrorCode(getmActivity(), code, toastMessage);
    }

    @Override
    public void captchSuccess(JSONObject obj) {
        // 保持原有代码不变
    }

    @Override
    public void captchFail(Integer code, String toastMessage) {
        gt3GeetestUtils.dismissGeetestDialog();
    }

    @Override
    protected String getmTag() {
        return TAG;
    }


    private void changeRegisterType(BaseSignUpFragment.Type type){
        ((BaseSignUpFragment.OperateCallback) getActivity()).switchType(type);
    }
}