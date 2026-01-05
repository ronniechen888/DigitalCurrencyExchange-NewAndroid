package com.bizzan.ui.extract;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.app.MyApplication;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseActivity;
import com.bizzan.data.DataSource;
import com.bizzan.databinding.ActivityExtractBinding;
import com.bizzan.entity.CoinEntity;
import com.bizzan.entity.ExtractInfo;
import com.bizzan.entity.SafeSetting;
import com.bizzan.ui.wallet.SelectNetworkDialogFragment;
import com.bizzan.ui.wallet.WithdrawListActivity;
import com.bizzan.utils.BigDecimalUtil;
import com.bizzan.utils.LogUtil;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.TextUtil;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulMathUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.gyf.immersionbar.ImmersionBar;
import com.yzq.zxinglibrary.android.CaptureActivity;
import com.yzq.zxinglibrary.common.Constant;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.List;

import okhttp3.Request;

public class ExtractActivity extends BaseActivity implements ExtractContract.View,
        SelectNetworkDialogFragment.OperateCallback,
        PasswordDialogFragment.OperateCallback {

    private ActivityExtractBinding binding;
    private SafeSetting safeSetting;
    private CountDownTimer timer;
    private String balance = "0";
    private List<CoinEntity> coin;
    private ExtractInfo extractInfo;
    private ExtractContract.Presenter presenter;
    private CoinEntity mCurrentCoin;
    private DataSource dataRepository;
    private final String[] permissions = {
            Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
    };

    //验证码类型（1邮件 2手机 3Google）
    private int codeType = -1;

    public static void actionStart(Context context, List<CoinEntity> coin) {
        Intent intent = new Intent(context, ExtractActivity.class);
        intent.putExtra("coin", (Serializable) coin);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_extract;
    }

    @SuppressLint("SetTextI18n")
    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityExtractBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dataRepository = Injection.provideTasksRepository(getApplicationContext());
        new ExtractPresenter(dataRepository, this);
        this.coin = (List<CoinEntity>) getIntent().getSerializableExtra("coin");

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
        binding.ivInto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkPermissionAllGranted(permissions)) {
                    Intent intent = new Intent(ExtractActivity.this, CaptureActivity.class);
                    startActivityForResult(intent, 2000);
                } else {
                    ActivityCompat.requestPermissions(ExtractActivity.this, permissions, 0);
                }
            }
        });
        if (coin.size() > 0) {
            String name = coin.get(0).getCoinName();
            binding.tvTitle.setText(getString(R.string.withdraw_title, name));
        }
        binding.tvExtract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (safeSetting == null) return;
                showPasswordDialog();
            }
        });
        binding.tvAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.etCount.setText(balance);
            }
        });
        binding.llChangeNetwork.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SelectNetworkDialogFragment.getInstance(coin, ExtractActivity.this)
                        .show(getSupportFragmentManager(), "network_select");
            }
        });
        binding.tvUnit2.setText(getCoinName());
        binding.tvUnit1.setText(getCoinName());
        binding.unit1.setText(getCoinName());
        binding.unit2.setText(getCoinName());

        binding.etCount.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (binding.etCount.getText().toString().trim().startsWith(".")) {
                    binding.etCount.setText("");
                }
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                String countAmount = binding.etCount.getText().toString().trim();
                double num = 0;
                int scale = 6;
                double fee = 0;
                if (!TextUtils.isEmpty(countAmount)) {
                    num = Double.parseDouble(countAmount);
                    if (mCurrentCoin != null) {
                        fee = Math.max(mCurrentCoin.getWithdrawFee() * num, mCurrentCoin.getMinWithdrawFee());
                    }
                    binding.etServiceFee.setText(TextUtil.formatNum(fee, scale));
                    double receive = num - fee;
                    if (receive>0){
                        binding.tvFinalCount.setText(TextUtil.formatNum(num - fee, scale));
                    }else{
                        binding.tvFinalCount.setText("0");
                    }
                } else {
                    binding.etServiceFee.setText("0.0000");
                    binding.tvFinalCount.setText("0.0000");
                }
            }
        });
        binding.layHistory.setOnClickListener(view -> {
            WithdrawListActivity.actionStart(ExtractActivity.this);
        });

    }

    /**
     * 检查是否有指定的权限
     */
    private boolean checkPermissionAllGranted(String[] permissions) {
        for (String permission : permissions) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (getApplicationContext().checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {
        binding.tvUnit1.setText(getCoinName());
        binding.tvUnit2.setText(getCoinName());
        if (mCurrentCoin != null) {
            LogUtil.printE("可提现余额==>"+balance);
//            binding.tvCanUse.setText(new BigDecimal(balance).setScale(6,
//                    BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString() + "");
            binding.tvCanUse.setText(WonderfulMathUtils.formatIntegerDecimal(balance));
        } else {
            binding.tvCanUse.setText("0.0000");
        }
    }

    private String getCoinName() {
        if (coin.size() > 0) {
            return coin.get(0).getCoinName();
        }
        return "--";
    }

    @Override
    protected void loadData() {
        if (coin.size() > 0) {
            onCoinChange(coin.get(0));
        } else {
            onCoinChange(null);
        }

        if (getToken() == null) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.autonym3));
            return;
        }
        presenter.safeSetting(getToken());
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
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == 2000 && resultCode == RESULT_OK) {
            if (data != null) {
                String content = data.getStringExtra(Constant.CODED_CONTENT);
                binding.etAddress.setText(content);
            }
        }
    }

    @Override
    public void setPresenter(ExtractContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void extractinfoFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void extractinfoSuccess(List<ExtractInfo> obj) {
        if (obj == null) return;
        if (extractInfo == null) return;
        fillView();
    }

    @Override
    public void extractSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        finish();
    }

    @Override
    public void extractFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    private void fillView() {
        // 原有的填充视图逻辑
    }

    @Override
    public void onChange(CoinEntity entity) {
        onCoinChange(entity);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 0) {
            boolean isAllGranted = true;
            for (int grant : grantResults) {
                if (grant != PackageManager.PERMISSION_GRANTED) {
                    isAllGranted = false;
                    break;
                }
            }
            if (isAllGranted) {
                Intent intent = new Intent(ExtractActivity.this, CaptureActivity.class);
                startActivityForResult(intent, 2000);
            } else {
                new AlertDialog.Builder(this)
                        .setMessage(R.string.permission)
                        .setPositiveButton(R.string.souquan, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                Uri uri = Uri.fromParts("package", getApplicationContext().getPackageName(), null);
                                intent.setData(uri);
                                startActivity(intent);
                            }
                        })
                        .setNegativeButton(getString(R.string.cancle), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                            }
                        }).setOnCancelListener(new DialogInterface.OnCancelListener() {
                            @Override
                            public void onCancel(DialogInterface dialog) {
                            }
                        }).show();
            }
        }
    }

    private void onCoinChange(CoinEntity coin) {
        mCurrentCoin = coin;
        balance = "0";
        if (mCurrentCoin == null) {
            binding.tvNet.setText("");
            binding.llTip.setVisibility(View.GONE);
        } else {
            binding.tvNet.setText(coin.getProtocolName());
            binding.llTip.setVisibility(View.VISIBLE);
            binding.textDeposit.setText(getString(R.string.withdraw_tip_bottom,
                    TextUtil.formatNum(mCurrentCoin.getMinWithdraw(), 6) + mCurrentCoin.getCoinName()));

            displayLoadingPopup();
            dataRepository.coinBalance(getToken(), getCoinName(), new DataSource.DataCallback() {
                @Override
                public void onDataLoaded(Object obj) {
                    if (isDestroyed()) {
                        return;
                    }
                    hideLoadingPopup();
                    balance = WonderfulMathUtils.getObgToString(obj);
                    LogUtil.printE("获取余额====>"+obj);
                    binding.tvCanUse.setText(balance);
                }

                @Override
                public void onDataNotAvailable(Integer code, String toastMessage) {
                    if (isDestroyed()) {
                        return;
                    }
                    WonderfulToastUtils.showToast(getString(R.string.balance_get_erroe));
                    hideLoadingPopup();
                }
            });
        }
    }

    private void showPasswordDialog() {
        if (safeSetting.getAccountVerified() == 1) {
            codeType = 3;
        } else {
//            if (safeSetting.getPhoneVerified() == 1) {
//                codeType = 2;
//            } else {
//                codeType = 1;
//            }
            //更改 谷歌>邮箱>手机
            if (safeSetting.getEmailVerified() == 1) {
                codeType = 1;
            } else {
                codeType = 2;
            }
        }
        if (mCurrentCoin == null) {
            WonderfulToastUtils.showToast(getString(R.string.select_net_work));
            return;
        }
        String address = binding.etAddress.getText().toString();
        String amount = binding.etCount.getText().toString().trim();
        if (WonderfulStringUtils.isEmpty(address) ||
                WonderfulStringUtils.isEmpty(amount) ||
                mCurrentCoin == null) {
            WonderfulToastUtils.showToast(R.string.Incomplete_information);
            return;
        }

        double num = Double.parseDouble(amount);
        double fee = 0;
        fee = Math.max(mCurrentCoin.getWithdrawFee() * num, mCurrentCoin.getMinWithdrawFee());
        if (num - fee <= 0) {
            WonderfulToastUtils.showToast(getString(R.string.withdraw_error));
            return;
        }
        if (num < mCurrentCoin.getMinWithdraw()) {
            WonderfulToastUtils.showToast(getString(R.string.min_with_draw_num, TextUtil.formatNum(mCurrentCoin.getMinWithdraw(), 6)));
            return;
        }
        if (num > mCurrentCoin.getMaxWithdraw()) {
            WonderfulToastUtils.showToast(getString(R.string.max_withdraw_tip, TextUtil.formatNum(mCurrentCoin.getMaxWithdraw(), 6)));
            return;
        }

        if (BigDecimalUtil.compareTo(new BigDecimal(num), new BigDecimal(balance)) == 1) {
            WonderfulToastUtils.showToast(getString(R.string.balance_no_enough));
            return;
        }

        showConfirmDialog(codeType);
    }

    TextView tvSendCode = null;

    private void showConfirmDialog(int codeType) {
        View view = getLayoutInflater().inflate(R.layout.dialog_fragment_password, null);
        LinearLayout llCode = view.findViewById(R.id.ll_code);
        LinearLayout llGoogleCode = view.findViewById(R.id.ll_google_code);
        TextView tvCancle = view.findViewById(R.id.tvCancle);
        TextView tvExtract = view.findViewById(R.id.tvExtract);
        tvSendCode = view.findViewById(R.id.tv_send_code);

        TextView tvText = view.findViewById(R.id.tv_text);
        TextView tvEmail = view.findViewById(R.id.tv_email);

        EditText etPassword = view.findViewById(R.id.etPassword);
        EditText etGoogleCode = view.findViewById(R.id.et_google_code);
        EditText etCode = view.findViewById(R.id.et_code);

        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();

        if (codeType == 3) {
            llGoogleCode.setVisibility(View.VISIBLE);
            llCode.setVisibility(View.GONE);
        } else {
            llGoogleCode.setVisibility(View.GONE);
            llCode.setVisibility(View.VISIBLE);
            if (codeType == 2) {
                tvText.setText(getString(R.string.phone_number));
            } else {
                tvText.setText(getString(R.string.email));
            }
            tvEmail.setText(MyApplication.getApp().getCurrentUser().getUsername());
        }

        tvSendCode.setOnClickListener(view1 -> {
            if (codeType == 2) {
                sendSmsCode();
            } else {
                sendEmailCode();
            }
        });

        tvCancle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        tvExtract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Editable password = etPassword.getText();
                String googleCode = etGoogleCode.getText().toString().trim();
                String code = etCode.getText().toString().trim();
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
                    onFinish(password.toString(), googleCode, codeType + "");
                } else {
                    onFinish(password.toString(), code, codeType + "");
                }
                dialog.dismiss();
            }
        });
    }

    private void sendSmsCode() {
        tvSendCode.setEnabled(false);
        WonderfulOkhttpUtils.post().url(UrlFactory.getCode()).addHeader("x-auth-token", SharedPreferenceInstance.getInstance().getTOKEN()).build().execute(new StringCallback() {
            @Override
            public void onError(Request request, Exception e) {
                super.onError(request, e);
                WonderfulLogUtils.logi("发送提币出错", "发送提币出错：" + e.getMessage());
                tvSendCode.setEnabled(true);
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
                        tvSendCode.setEnabled(true);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    tvSendCode.setEnabled(true);
                }
            }
        });
    }

    private void sendEmailCode() {
        tvSendCode.setEnabled(false);
        WonderfulOkhttpUtils.post().url(UrlFactory.getEmailCode()).addHeader("x-auth-token", SharedPreferenceInstance.getInstance().getTOKEN()).build().execute(new StringCallback() {
            @Override
            public void onError(Request request, Exception e) {
                super.onError(request, e);
                WonderfulLogUtils.logi("发送提币出错", "发送提币出错：" + e.getMessage());
                tvSendCode.setEnabled(true);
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
                        tvSendCode.setEnabled(true);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    tvSendCode.setEnabled(true);
                }
            }
        });
    }

    @Override
    public void onFinish(String password, String code, String codeType) {
        String address = binding.etAddress.getText().toString();
        String amount = binding.etCount.getText().toString();
        displayLoadingPopup();
        dataRepository.withdraw(getToken(), getCoinName(), mCurrentCoin.getProtocol() + "",
                address, amount, password, code, codeType, new DataSource.DataCallback() {
                    @Override
                    public void onDataLoaded(Object obj) {
                        if (isDestroyed()) {
                            return;
                        }
                        hideLoadingPopup();
                        WonderfulToastUtils.showToast((String) obj);
                        onBackPressed();
                    }

                    @Override
                    public void onDataNotAvailable(Integer code, String toastMessage) {
                        if (isDestroyed()) {
                            return;
                        }
                        WonderfulToastUtils.showToast(toastMessage);
                        hideLoadingPopup();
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
                tvSendCode.setText(WonderfulToastUtils.getString(ExtractActivity.this, R.string.re_send) + "(" + millisUntilFinished / 1000 + "s)");
                tvSendCode.setEnabled(false);
            }

            @Override
            public void onFinish() {
                tvSendCode.setText(WonderfulToastUtils.getString(ExtractActivity.this, R.string.send_code));
                tvSendCode.setEnabled(true);
                timer.cancel();
                timer = null;
            }
        };
        timer.start();
    }

    @Override
    public void safeSettingSuccess(SafeSetting obj) {
        this.safeSetting = obj;
    }

    @Override
    public void safeSettingFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
}