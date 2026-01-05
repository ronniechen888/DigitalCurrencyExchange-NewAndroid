package com.bizzan.ui.ctc;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;

import java.text.ParseException;
import java.util.Date;
import java.text.SimpleDateFormat;

import com.bizzan.R;
import com.bizzan.databinding.ActivityCtcorderdetailBinding; // 添加 ViewBinding 导入
import com.bizzan.app.Injection;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.CTCOrder;
import com.bizzan.entity.CTCOrderDetail;
import com.bizzan.entity.CTCPrice;
import com.bizzan.entity.SafeSetting;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;

public class CTCOrderDetailActivity extends BaseActivity implements CTCContract.View {

    private ActivityCtcorderdetailBinding binding;

    private CTCOrderDetail detailOrder;
    private CTCContract.Presenter presenter;

    private CountDownTimer timer;
    private Long leftTime = Long.valueOf(0);

    public static void show(Context activity, CTCOrderDetail order) {
        Intent intent = new Intent(activity, CTCOrderDetailActivity.class);
        intent.putExtra("order", order);
        activity.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_ctcorderdetail;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityCtcorderdetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new CTCPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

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

        Intent intent = getIntent();
        if (intent == null) {
            finish();
        } else {
            detailOrder = (CTCOrderDetail) intent.getSerializableExtra("order");
        }

        binding.btnPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                presenter.ctcOrderPay(getToken(), detailOrder.getId());
            }
        });

        binding.btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                presenter.ctcOrderCancel(getToken(), detailOrder.getId());
            }
        });
    }

    @Override
    protected void obtainData() {
        binding.tvDirection.setText(detailOrder.getDirection() == 0 ? WonderfulToastUtils.getString(this,R.string.text_buy) : WonderfulToastUtils.getString(this,R.string.text_sale));
        binding.tvDirection.setTextColor(detailOrder.getDirection() == 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) : ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
        String temStatus = "";
        switch (detailOrder.getStatus()) {
            case 0:
                temStatus = "[" + WonderfulToastUtils.getString(this,R.string.tv_wait_order) + "] ";
                break;
            case 1:
                temStatus = "[" + WonderfulToastUtils.getString(this,R.string.tv_already_order) + "] ";
                break;
            case 2:
                temStatus = "[" + WonderfulToastUtils.getString(this,R.string.tv_payment) + "] ";
                break;
            case 3:
                temStatus = "[" + WonderfulToastUtils.getString(this,R.string.tv_succee) + "] ";
                break;
            case 4:
                temStatus = "[" + WonderfulToastUtils.getString(this,R.string.tv_cancel) + "] ";
                break;
        }
        binding.tvOrderSn.setText(detailOrder.getOrderSn());
        binding.tvAmount.setText(String.valueOf(detailOrder.getAmount()));
        binding.tvPrice.setText(String.valueOf(detailOrder.getPrice()));
        binding.tvMoney.setText(String.valueOf(detailOrder.getMoney()));
        binding.tvMoney.setTextColor(detailOrder.getDirection() == 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) : ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
        if (detailOrder.getStatus() == 3 || detailOrder.getStatus() == 4) {
            binding.tvRealName.setText("* * *");
        } else {
            binding.tvRealName.setText(detailOrder.getRealName());
        }
        binding.tvTime.setText(detailOrder.getCreateTime());
        if (detailOrder.getPayMode().equals("bank")) {
            binding.llBank.setVisibility(View.VISIBLE);
            binding.llAlipay.setVisibility(View.GONE);
            binding.llWechatpay.setVisibility(View.GONE);
            if (detailOrder.getStatus() == 3 || detailOrder.getStatus() == 4) {
                binding.tvBankName.setText("* * * *");
                binding.tvBankBranch.setText("* * * *");
                binding.tvBankCardNo.setText("* * * * * * * * * * * *");
            } else {
                binding.tvBankName.setText(detailOrder.getBankInfo().getBank());
                binding.tvBankBranch.setText(detailOrder.getBankInfo().getBranch());
                binding.tvBankCardNo.setText(detailOrder.getBankInfo().getCardNo());
            }
        }
        if (detailOrder.getPayMode().equals("alipay")) {
            binding.llBank.setVisibility(View.GONE);
            binding.llAlipay.setVisibility(View.VISIBLE);
            binding.llWechatpay.setVisibility(View.GONE);
            if (detailOrder.getStatus() == 3 || detailOrder.getStatus() == 4) {
                binding.tvAliNo.setText("* * * * * *");
                Glide.with(getApplicationContext()).load(R.mipmap.pay_zfb_default).into(binding.ivCodeImageAli);
            } else {
                binding.tvAliNo.setText(detailOrder.getAlipay().getAliNo());
                Glide.with(getApplicationContext()).load(WonderfulStringUtils.isEmpty(detailOrder.getAlipay().getQrCodeUrl()) ? R.mipmap.pay_zfb_default : detailOrder.getAlipay().getQrCodeUrl()).into(binding.ivCodeImageAli);
            }
        }
        if (detailOrder.getPayMode().equals("wechatpay")) {
            binding.llBank.setVisibility(View.GONE);
            binding.llAlipay.setVisibility(View.GONE);
            binding.llWechatpay.setVisibility(View.VISIBLE);
            if (detailOrder.getStatus() == 3 || detailOrder.getStatus() == 4) {
                binding.tvWechatNo.setText("* * * * * *");
                Glide.with(getApplicationContext()).load(R.mipmap.pay_wechat_default).into(binding.ivCodeImageWechat);
            } else {
                binding.tvWechatNo.setText(detailOrder.getWechatPay().getWechatNo());
                Glide.with(getApplicationContext()).load(WonderfulStringUtils.isEmpty(detailOrder.getWechatPay().getQrCodeUrl()) ? R.mipmap.pay_wechat_default : detailOrder.getWechatPay().getQrCodeUrl()).into(binding.ivCodeImageWechat);
            }
        }
        if (detailOrder.getDirection() == 0 && detailOrder.getStatus() == 0) {
            binding.tvTips.setText(temStatus + WonderfulToastUtils.getString(this,R.string.status_1));
        }
        if (detailOrder.getDirection() == 0 && detailOrder.getStatus() == 1) {
            binding.tvTips.setText(temStatus + WonderfulToastUtils.getString(this,R.string.status_2));
        }
        if (detailOrder.getDirection() == 0 && detailOrder.getStatus() == 2) {
            binding.tvTips.setText(temStatus + WonderfulToastUtils.getString(this,R.string.status_3));
        }
        if (detailOrder.getDirection() == 0 && detailOrder.getStatus() == 3) {
            binding.tvTips.setText(temStatus + WonderfulToastUtils.getString(this,R.string.status_4));
        }
        if (detailOrder.getDirection() == 0 && detailOrder.getStatus() == 4) {
            binding.tvTips.setText(temStatus + "(" + detailOrder.getCancelReason() + ")");
        }
        if (detailOrder.getDirection() == 0 && detailOrder.getStatus() == 0) {
            binding.tvTips.setText(temStatus + WonderfulToastUtils.getString(this,R.string.status_1));
        }
        if (detailOrder.getDirection() == 1 && detailOrder.getStatus() == 1) {
            binding.tvTips.setText(temStatus + WonderfulToastUtils.getString(this,R.string.status_5));
        }
        if (detailOrder.getDirection() == 1 && detailOrder.getStatus() == 2) {
            binding.tvTips.setText(temStatus + WonderfulToastUtils.getString(this,R.string.status_6));
        }
        if (detailOrder.getDirection() == 1 && detailOrder.getStatus() == 3) {
            binding.tvTips.setText(temStatus + WonderfulToastUtils.getString(this,R.string.status_4));
        }
        if (detailOrder.getDirection() == 1 && detailOrder.getStatus() == 4) {
            binding.tvTips.setText(temStatus + "(" + detailOrder.getCancelReason() + ")");
        }
        binding.tvMyAccountTitle.setText(detailOrder.getDirection() == 0 ? WonderfulToastUtils.getString(this,R.string.transfer_to_account) : WonderfulToastUtils.getString(this,R.string.receive));

        if ((detailOrder.getDirection() == 0 && detailOrder.getStatus() < 2) || (detailOrder.getDirection() == 1 && detailOrder.getStatus() == 0)) {
            binding.llBottom.setVisibility(View.VISIBLE);
            if ((detailOrder.getDirection() == 0 && detailOrder.getStatus() < 2) || (detailOrder.getDirection() == 1 && detailOrder.getStatus() == 0)) {
                binding.btnCancel.setVisibility(View.VISIBLE);
            } else {
                binding.btnCancel.setVisibility(View.GONE);
            }
            if (detailOrder.getDirection() == 0 && detailOrder.getStatus() == 1) {
                binding.btnPay.setVisibility(View.VISIBLE);
            } else {
                binding.btnPay.setVisibility(View.GONE);
            }
        } else {
            binding.llBottom.setVisibility(View.GONE);
        }
    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        presenter.ctcOrderDetail(getToken(), detailOrder.getId());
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
    public void setPresenter(CTCContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle); // 修改为使用 binding
            isSetTitle = true;
        }
    }

    private void startCounter() {
        binding.tvCountDown.setVisibility(View.GONE);
        if (detailOrder.getStatus() == 1 && detailOrder.getDirection() == 0) {
            // 30分钟内付款倒计时
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            try {
                Date currentDate = format.parse(detailOrder.getCurrentTime());
                Long current = currentDate.getTime();
                Date confirmDate = format.parse(detailOrder.getConfirmTime());
                Long confirm = confirmDate.getTime();

                if (current - confirm < 1800000) {
                    leftTime = 1800000 - (current - confirm);
                    // 启动计时器
                    binding.tvCountDown.setVisibility(View.VISIBLE);
                    startCountTimer(leftTime);
                } else {
                    if (timer != null) {
                        timer.cancel();
                        timer = null;
                        binding.tvCountDown.setVisibility(View.GONE);
                    }
                    binding.tvCountDown.setVisibility(View.VISIBLE);
                    binding.tvCountDown.setText(WonderfulToastUtils.getString(this,R.string.timed_out));
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        } else {
            if (timer != null) {
                timer.cancel();
                timer = null;
                binding.tvCountDown.setVisibility(View.GONE);
            }
        }
    }

    private void startCountTimer(long time) {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        timer = new CountDownTimer(time, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long m = (millisUntilFinished / 1000) / 60;
                long s = (millisUntilFinished / 1000) % 60;
                String minute = String.valueOf(m);
                if (m < 10) {
                    minute = "0" + minute;
                }
                String seconds = String.valueOf(s);
                if (s < 10) {
                    seconds = "0" + seconds;
                }
                binding.tvCountDown.setText(WonderfulToastUtils.getString(CTCOrderDetailActivity.this,R.string.time_remaining) + "" + minute + WonderfulToastUtils.getString(CTCOrderDetailActivity.this,R.string.fen) + seconds + WonderfulToastUtils.getString(CTCOrderDetailActivity.this,R.string.miao));
            }

            @Override
            public void onFinish() {
                binding.tvCountDown.setText(WonderfulToastUtils.getString(CTCOrderDetailActivity.this,R.string.timed_out));
                timer.cancel();
                timer = null;
            }
        };
        timer.start();
    }

    @Override
    public void safeSettingSuccess(SafeSetting obj) {

    }

    @Override
    public void safeSettingFail(Integer code, String toastMessage) {

    }

    @Override
    public void ctcOrderListFail(Integer code, String toastMessage) {

    }

    @Override
    public void ctcOrderListSuccess(CTCOrder obj) {

    }

    @Override
    public void ctcOrderDetailFail(Integer code, String toastMessage) {

    }

    @Override
    public void ctcOrderDetailSuccess(CTCOrderDetail obj) {
        detailOrder = obj;
        obtainData();
        startCounter();
    }

    @Override
    public void ctcOrderPayFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void ctcOrderPaySuccess(CTCOrderDetail obj) {
        detailOrder = obj;
        obtainData();
        startCounter();
    }

    @Override
    public void ctcOrderCancelFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void ctcOrderCancelSuccess(CTCOrderDetail obj) {
        detailOrder = obj;
        obtainData();
        startCounter();
    }

    @Override
    public void ctcPriceFail(Integer code, String toastMessage) {

    }

    @Override
    public void ctcPriceSuccess(CTCPrice obj) {

    }

    @Override
    public void ctcNewOrderFail(Integer code, String toastMessage) {

    }

    @Override
    public void ctcNewOrderSuccess(CTCOrderDetail obj) {

    }

    @Override
    public void ctcSendNewOrderPhoneCodeFail(Integer code, String toastMessage) {

    }

    @Override
    public void ctcSendNewOrderPhoneCodeSuccess(String obj) {

    }
}