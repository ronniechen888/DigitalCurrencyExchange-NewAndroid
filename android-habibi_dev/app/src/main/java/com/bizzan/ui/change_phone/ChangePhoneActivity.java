package com.bizzan.ui.change_phone;

import static com.bizzan.app.GlobalConstant.JSON_ERROR;
import static com.bizzan.app.GlobalConstant.OKHTTP_ERROR;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;

import androidx.annotation.Nullable;

import com.bizzan.app.UrlFactory;
import com.bizzan.entity.Country;
import com.bizzan.ui.country.CountryActivity;
import com.bizzan.utils.LogUtil;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.bumptech.glide.Glide;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.ui.myinfo.MyInfoActivity;
import com.bizzan.base.BaseActivity;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.app.Injection;
import com.bizzan.databinding.ActivityChangePhoneBinding; // 添加 ViewBinding 导入

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

import okhttp3.Request;

public class ChangePhoneActivity extends BaseActivity implements ChangePhoneContract.View {
    private ActivityChangePhoneBinding binding;

    private CountDownTimer timer;
    private ChangePhoneContract.Presenter presenter;
    private String phone;
    private String re_send = "ReSend";
    private boolean isYan = true;

    private String countryUrl = "";
    private String countryCode = "";
    private String countryName = "";

    public static void actionStart(Context context, String phone) {
        Intent intent = new Intent(context, ChangePhoneActivity.class);
        intent.putExtra("phone", phone);
        context.startActivity(intent);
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
        return R.layout.activity_change_phone;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityChangePhoneBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new ChangePhonePresenter(Injection.provideTasksRepository(getApplicationContext()), this);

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
        binding.tvSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submit();
            }
        });
        binding.ivCountryImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CountryActivity.actionStart(ChangePhoneActivity.this);
            }
        });

        binding.tvCountryCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CountryActivity.actionStart(ChangePhoneActivity.this);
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

    private void submit() {
        String password = binding.etPwd.getText().toString();
        String phone = binding.etPhone.getText().toString();
        String code = binding.etCode.getText().toString();
        if (WonderfulStringUtils.isEmpty(password, phone, code,countryCode)) return;
        presenter.changePhone(getToken(), password, phone, code,countryName,countryCode);
    }

    private void sendCode() {
        presenter.sendChangePhoneCode(getToken());
    }

    @Override
    protected void obtainData() {
        phone = getIntent().getStringExtra("phone");
        binding.tvPhone.setText(WonderfulToastUtils.getString(this, R.string.handsetTailNumber) +
                phone.substring(phone.length() - 4) +
                WonderfulToastUtils.getString(this, R.string.receiveMessageCode));
    }

    @Override
    protected void fillWidget() {
        initLoadCountry();
    }

    @Override
    protected void loadData() {

    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            isSetTitle = true;
            // 使用 binding 访问标题布局
            ImmersionBar.setTitleBar(this, binding.llTitle);
        }
    }

    @Override
    public void setPresenter(ChangePhoneContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void sendChangePhoneCodeSuccess(String obj) {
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
                binding.tvSend.setEnabled(false);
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
    public void sendChangePhoneCodeFail(Integer code, String toastMessage) {
        binding.tvSend.setEnabled(true);
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void changePhoneSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        MyInfoActivity.actionStart(this);
    }

    @Override
    public void changePhoneFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    private void  initLoadCountry(){
        WonderfulOkhttpUtils.post().url(UrlFactory.getCountryUrl()).build().execute(new StringCallback() {
            @Override
            public void onError(Request request, Exception e) {
                super.onError(request, e);
                LogUtil.printE( "获取所有国家出错：" + e.getMessage());
            }

            @Override
            public void onResponse(String response) {
                LogUtil.printE( "获取所有国家回执==>" + response);
                try {
                    JSONObject object = new JSONObject(response);
                    if (object.optInt("code") == 0) {
                        List<Country> objs = gson.fromJson(object.getJSONArray("data").toString(), new TypeToken<List<Country>>() {}.getType());
                        if (!objs.isEmpty()) {
                            setCountryInfo(objs.get(0));
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CountryActivity.RETURN_COUNTRY && resultCode == RESULT_OK){
            Country country = (Country) data.getSerializableExtra("country");
            setCountryInfo(country);
        }
    }

    public void setCountryInfo(Country country) {
        if (null!= country){
            countryUrl = country.getCountryImageUrl();
            countryCode = country.getAreaCode();
            countryName = country.getZhName();
            Glide.with(ChangePhoneActivity.this).load(countryUrl).into(binding.ivCountryImage);
            binding.tvCountryCode.setText("+" + countryCode);
        }


    }
}