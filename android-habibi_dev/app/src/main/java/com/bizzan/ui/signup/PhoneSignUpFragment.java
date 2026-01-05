package com.bizzan.ui.signup;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bizzan.ui.aboutus.AboutUsActivity;
import com.bizzan.ui.aboutus.AboutUsPSActivity;
import com.bumptech.glide.Glide;
import com.geetest.sdk.GT3GeetestUtils;
import com.gyf.immersionbar.ImmersionBar;
import com.tencent.captchasdk.TCaptchaDialog;
import com.tencent.captchasdk.TCaptchaVerifyListener;

import org.json.JSONException;
import org.json.JSONObject;
import com.bizzan.databinding.FragmentPhoneSignUpBinding;
import com.bizzan.R;
import com.bizzan.app.GlobalConstant;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseTransFragment;
import com.bizzan.entity.Country;
import com.bizzan.ui.country.CountryActivity;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.ui.message_detail.MessageHelpActivity;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;

import java.util.List;

/**
 * Created by Administrator on 2018/2/2.
 */

public class PhoneSignUpFragment extends BaseTransFragment implements SignUpContract.PhoneView {

    public static final String TAG = PhoneSignUpFragment.class.getSimpleName();
    public static String token = "";

    // 添加 ViewBinding
    private FragmentPhoneSignUpBinding binding;

    private boolean isYan = false;
    private boolean isYan1 = false;
    private Country country;
    private CountDownTimer timer;
    private SignUpContract.PhonePresenter presenter;
    private GT3GeetestUtils gt3GeetestUtils;

    private String challenge;
    private String validate;
    private String seccode;
    private String re_send = "ReSend";

    private String countryUrl = "";
    private String countryCode = "";

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (!(getActivity() instanceof BaseSignUpFragment.OperateCallback)) {
            throw new RuntimeException("The Activity which fragment is located must implement the OperateCallback interface!");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        gt3GeetestUtils.destory();
        // 移除 ButterKnife 解绑
        // unbinder.unbind();
    }

    public static PhoneSignUpFragment getInstance() {
        PhoneSignUpFragment phoneSignUpFragment = new PhoneSignUpFragment();
        return phoneSignUpFragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_phone_sign_up;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = FragmentPhoneSignUpBinding.bind(rootView);

        gt3GeetestUtils = new GT3GeetestUtils(getActivity());
        presenter = new PhoneSignUpPresenter(Injection.provideTasksRepository(getmActivity()), this);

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
                ((BaseSignUpFragment.OperateCallback) getActivity()).switchType(BaseSignUpFragment.Type.EMAIL);
            }
        });
        binding.tvPhoneRegister.setOnClickListener(view -> {
            changeRegisterType(BaseSignUpFragment.Type.PHONE);
        });
        binding.tvEmailRegister.setOnClickListener(view -> {
            changeRegisterType(BaseSignUpFragment.Type.EMAIL);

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
                signUpByPhone();
            }
        });
        binding.tvAreaCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CountryActivity.actionStart(PhoneSignUpFragment.this);
            }
        });

        binding.ivCountryImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CountryActivity.actionStart(PhoneSignUpFragment.this);
            }
        });
        binding.tvToRegist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NewLoginActivity.actionStart(getActivity());
            }
        });
        binding.textYonghu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //MessageHelpActivity.actionStart(getmActivity(), GlobalConstant.USER_AGREEMENT_ID);
                AboutUsActivity.actionStart(getmActivity(),2);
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
        presenter.country();
    }

    private void signUpByPhone() {
        String phone = binding.etPhone.getText().toString();
        String username = binding.etPhone.getText().toString();
        String code = binding.etCode.getText().toString();
        String password = binding.etPassword.getText().toString();
        String rePassword = binding.etRePassword.getText().toString();
        String country = "";
        String tuijianma = binding.tuijian.getText().toString().trim();
        if (this.country == null) country = "美国";
        else country = this.country.getZhName();
        if (WonderfulStringUtils.isEmpty(phone, code, username, password, rePassword, country)) {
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

        if(challenge == null){
            challenge = "";
        }
        if(validate == null){
            validate = "";
        }
        if(seccode == null){
            seccode = "";
        }
        presenter.signUpByPhone(phone, username, password, country, code, tuijianma, challenge, validate, seccode);
    }

    private String countryStr;
    private String phone;

    private void getCode() {
        countryStr = "";
        phone = "";
        if (country == null) countryStr = "美国";
        else countryStr = country.getZhName();
        phone = binding.etPhone.getText().toString();
        if (WonderfulStringUtils.isEmpty(phone) || phone.length() < 11) {
            int code = SharedPreferenceInstance.getInstance().getLanguageCode();
            String phone_not_correct = "The phone number is not correct";
            switch (code) {
                case -1:
                    phone_not_correct = "手機號碼不正確";
                    break;
                case 1:
                    phone_not_correct = "手机号码不正确";
                    break;
                case 3:
                    phone_not_correct = "電話番号が間違っている";
                    break;
                case 4:
                    phone_not_correct = "전화 번호가 잘못되었습니다";
                    break;
                case 5:
                    phone_not_correct = "Die Telefonnummer ist falsch";
                    break;
                case 6:
                    phone_not_correct = "le numéro de téléphone est incorrect";
                    break;
                case 7:
                    phone_not_correct = "il numero di telefono non è corretto";
                    break;
                case 8:
                    phone_not_correct = "el número de teléfono es incorrecto";
                    break;
            }
            Toast.makeText(getmActivity(), phone_not_correct, Toast.LENGTH_SHORT).show();
            return;
        }
        presenter.phoneCode(phone, countryStr);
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
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case CountryActivity.RETURN_COUNTRY:
                if (data == null) return;
                country = (Country) data.getSerializableExtra("country");
                countryUrl = country.getCountryImageUrl();
                countryCode = country.getAreaCode();
                binding.tvAreaCode.setText("+" + country.getAreaCode());
                Glide.with(getmActivity()).load(countryUrl).into(binding.ivCountryImage);
                break;
        }
    }

    @Override
    public void setPresenter(SignUpContract.PhonePresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void phoneCodeSuccess(String obj) {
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
                binding.tvGetCode.setText(re_send + "（" + millisUntilFinished / 1000 + "）");
            }

            @Override
            public void onFinish() {
                binding.tvGetCode.setText(R.string.send_code);
                binding.tvGetCode.setEnabled(true);
                timer.cancel();
                timer = null;
            }
        };
        timer.start();
    }

    @Override
    public void phoneCodeFail(Integer code, String toastMessage) {
        gt3GeetestUtils.dismissGeetestDialog();
        binding.tvGetCode.setEnabled(true);
        WonderfulCodeUtils.checkedErrorCode(getmActivity(), code, toastMessage);
    }

    @Override
    public void signUpByPhoneSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        finish();
    }

    @Override
    public void signUpByPhoneFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(getmActivity(), code, toastMessage);
    }

    @Override
    public void captchSuccess(JSONObject obj) {
        // 极验验证相关代码
    }

    @Override
    public void captchFail(Integer code, String toastMessage) {
        // do nothing
    }

    @Override
    public void countrySuccess(List<Country> obj) {
        if (obj.size() > 0) {
            Country country = obj.get(0);
            countryUrl = country.getCountryImageUrl();
            countryCode = country.getAreaCode();
            Glide.with(getmActivity()).load(countryUrl).into(binding.ivCountryImage);
            binding.tvAreaCode.setText("+" + countryCode);
        }
    }

    @Override
    public void countryFail(Integer code, String toastMessage) {

    }

    @Override
    protected String getmTag() {
        return TAG;
    }


    private void changeRegisterType(BaseSignUpFragment.Type type){
//        if (type== BaseSignUpFragment.Type.PHONE){
//            binding.tvPhoneRegister.setTextColor(getActivity().getColor(R.color.color_20));
//            binding.tvEmailRegister.setTextColor(getActivity().getColor(R.color.color_a0a0a0));
//        }else{
//            binding.tvPhoneRegister.setTextColor(getActivity().getColor(R.color.color_a0a0a0));
//            binding.tvEmailRegister.setTextColor(getActivity().getColor(R.color.color_20));
//        }
        ((BaseSignUpFragment.OperateCallback) getActivity()).switchType(type);
    }
}