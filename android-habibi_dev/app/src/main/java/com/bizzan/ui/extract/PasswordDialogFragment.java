package com.bizzan.ui.extract;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import okhttp3.Request;

import com.bizzan.R;
import com.bizzan.app.MyApplication;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseDialogFragment;
import com.bizzan.databinding.DialogFragmentPasswordBinding;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;

/**
 * Created by Administrator on 2018/4/14 0014.
 */

public class PasswordDialogFragment extends BaseDialogFragment {

    private static Context context1;
    private int codeType;
    private DialogFragmentPasswordBinding binding;

    private CountDownTimer timer;

    public static PasswordDialogFragment getInstance(Context context, int codeType) {
        PasswordDialogFragment fragment = new PasswordDialogFragment();
        WonderfulLogUtils.logi("WalletDialogFragment  ", "getInstance");
        Bundle bundle = new Bundle();
        bundle.putInt("codeType", codeType);
        fragment.setArguments(bundle);
        context1 = context;
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        WonderfulLogUtils.logi("WalletDialogFragment  ", "getLayoutId");
        return R.layout.dialog_fragment_password;
    }

    @Override
    protected void initLayout() {
        window.setWindowAnimations(R.style.bottomDialog);
        window.setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.transparent)));

        WindowManager.LayoutParams params = window.getAttributes();
        params.gravity = Gravity.CENTER;
        params.width = ViewGroup.LayoutParams.MATCH_PARENT;
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        window.setAttributes(params);
    }

    @Override
    protected void initView() {
        binding.tvCancle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        binding.tvExtract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Editable password = binding.etPassword.getText();
                String googleCode = binding.etGoogleCode.getText().toString().trim();
                String code = binding.etCode.getText().toString().trim();

                if (TextUtils.isEmpty(password)) {
                    WonderfulToastUtils.showToast(getString(R.string.text_ad_money_hint));
                    return;
                }

                if (codeType == 3) {
                    if (TextUtils.isEmpty(googleCode)) {
                        WonderfulToastUtils.showToast(getString(R.string.string_input_google_code));
                        return;
                    }
                } else {
                    if (TextUtils.isEmpty(code)) {
                        WonderfulToastUtils.showToast(getString(R.string.input_code));
                        return;
                    }
                }

                if (codeType == 3) {
                    ((OperateCallback) getActivity()).onFinish(password.toString(), googleCode, codeType + "");
                } else {
                    ((OperateCallback) getActivity()).onFinish(password.toString(), code, codeType + "");
                }

                dismiss();
            }
        });

        binding.tvSendCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (codeType == 2) {
                    sendSmsCode();
                } else {
                    sendEmailCode();
                }
            }
        });
    }

    @Override
    public void onStop() {
        super.onStop();
    }

    @Override
    protected void fillWidget() {
        binding = DialogFragmentPasswordBinding.bind(rootView);
    }

    @Override
    protected void loadData() {
        codeType = getArguments().getInt("codeType");
        if (codeType == 3) {
            binding.llGoogleCode.setVisibility(View.VISIBLE);
            binding.llCode.setVisibility(View.GONE);
        } else {
            binding.llGoogleCode.setVisibility(View.GONE);
            binding.llCode.setVisibility(View.VISIBLE);
            if (codeType == 2) {
                binding.tvText.setText(getString(R.string.phone_number));
            } else {
                binding.tvText.setText(getString(R.string.email));
            }
            binding.tvEmail.setText(MyApplication.getApp().getCurrentUser().getUsername());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (binding != null) {
            binding = null;
        }
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    public interface OperateCallback {
        void onFinish(String password, String code, String codeType);
    }

    private void sendSmsCode() {
        binding.tvSendCode.setEnabled(false);
        WonderfulOkhttpUtils.post().url(UrlFactory.getCode()).addHeader("x-auth-token", SharedPreferenceInstance.getInstance().getTOKEN()).build().execute(new StringCallback() {
            @Override
            public void onError(Request request, Exception e) {
                super.onError(request, e);
                WonderfulLogUtils.logi("发送提币出错", "发送提币出错：" + e.getMessage());
                binding.tvSendCode.setEnabled(true);
            }

            @Override
            public void onResponse(String response) {
                WonderfulLogUtils.logi("发送提币回执：", "发送提币回执：" + response.toString());
                try {
                    JSONObject object = new JSONObject(response);
                    if (object.optInt("code") == 0) {
                        WonderfulToastUtils.showToast(getString(R.string.tv_send_ok));
                        fillCodeView(90 * 1000);
                    } else {
                        WonderfulToastUtils.showToast(getString(R.string.tv_send_fail));
                        binding.tvSendCode.setEnabled(true);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    binding.tvSendCode.setEnabled(true);
                }
            }
        });
    }

    private void sendEmailCode() {
        binding.tvSendCode.setEnabled(false);
        WonderfulOkhttpUtils.post().url(UrlFactory.getEmailCode()).addHeader("x-auth-token", SharedPreferenceInstance.getInstance().getTOKEN()).build().execute(new StringCallback() {
            @Override
            public void onError(Request request, Exception e) {
                super.onError(request, e);
                WonderfulLogUtils.logi("发送提币出错", "发送提币出错：" + e.getMessage());
                binding.tvSendCode.setEnabled(true);
            }

            @Override
            public void onResponse(String response) {
                WonderfulLogUtils.logi("发送提币回执：", "发送提币回执：" + response.toString());
                try {
                    JSONObject object = new JSONObject(response);
                    if (object.optInt("code") == 0) {
                        WonderfulToastUtils.showToast(getString(R.string.tv_send_ok));
                        fillCodeView(90 * 1000);
                    } else {
                        WonderfulToastUtils.showToast(getString(R.string.tv_send_fail));
                        binding.tvSendCode.setEnabled(true);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    binding.tvSendCode.setEnabled(true);
                }
            }
        });
    }

    private void fillCodeView(long time) {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        timer = new CountDownTimer(time, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (binding.tvSendCode != null) {
                    binding.tvSendCode.setText(getResources().getString(R.string.re_send) + "（" + millisUntilFinished / 1000 + "）");
                    binding.tvSendCode.setEnabled(false);
                }
            }

            @Override
            public void onFinish() {
                binding.tvSendCode.setText(R.string.send_code);
                binding.tvSendCode.setEnabled(true);
                timer.cancel();
                timer = null;
            }
        };
        timer.start();
    }
}