package com.bizzan.ui.buy_or_sell;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.view.View;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;

import com.bizzan.R;
import com.bizzan.databinding.ActivityC2CbuyBinding; // 添加 ViewBinding 导入
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.ui.my_order.MyOrderActivity;
import com.bizzan.adapter.TextWatcher;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.C2C;
import com.bizzan.entity.C2CExchangeInfo;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulMathUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;

import java.util.Arrays;
import java.util.List;

import com.bizzan.app.Injection;

public class C2CBuyOrSellActivity extends BaseActivity implements C2CBuyOrSellContract.View, OrderConfirmDialogFragment.OperateCallback {

    private ActivityC2CbuyBinding binding; // 添加 ViewBinding 变量

    private C2C.C2CBean c2cBean;
    private C2CExchangeInfo c2CExchangeInfo;
    private C2CBuyOrSellContract.Presenter presenter;
    private String mode = "0";
    private String localCurrency = "";

    private TextWatcher localChangeWatcher = new TextWatcher() {
        @Override
        public void afterTextChanged(Editable s) {
            localCoinChange();
        }
    };
    private TextWatcher otherChangeWatcher = new TextWatcher() {
        @Override
        public void afterTextChanged(Editable s) {
            otherCoinChange();
        }
    };

    public static void actionStart(Context context, C2C.C2CBean c2CBean, String localCurrency) {
        Intent intent = new Intent(context, C2CBuyOrSellActivity.class);
        intent.putExtra("c2cBean", c2CBean);
        intent.putExtra("localCurrency", localCurrency);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_c2_cbuy;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 使用 ViewBinding 初始化视图
        binding = ActivityC2CbuyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new C2CBuyOrSellPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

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

        binding.etLocalCoin.addTextChangedListener(localChangeWatcher);
        binding.etOtherCoin.addTextChangedListener(otherChangeWatcher);

        binding.tvBuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showConfirmDialog();
            }
        });

        binding.tvMyOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyOrderActivity.actionStart(C2CBuyOrSellActivity.this, 0);
            }
        });
    }

    private void showConfirmDialog() {
        WonderfulLogUtils.logi("C2CBuyOrSellActivity", "   mode    =   " + mode);
        if (!MyApplication.getApp().isLogin()) {
            startActivityForResult(new Intent(this, NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
            return;
        }
        String countStr = binding.etOtherCoin.getText().toString();
        if (WonderfulStringUtils.isEmpty(countStr)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.tv_fill_number));
            return;
        }
        double count = Double.parseDouble(countStr);
        String totalStr = binding.etLocalCoin.getText().toString();
        if (WonderfulStringUtils.isEmpty(totalStr)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.tv_fill_number));
            return;
        }
        double total = Double.parseDouble(totalStr);
        OrderConfirmDialogFragment orderConfirmDialogFragment = OrderConfirmDialogFragment.getInstance(c2cBean.getAdvertiseType(), c2CExchangeInfo.getUnit(), c2CExchangeInfo.getPrice(), count, total, localCurrency);
        orderConfirmDialogFragment.show(getSupportFragmentManager(), "orderConfirm");
    }

    @Override
    public void buyOrSell() {
        if (c2cBean == null || c2CExchangeInfo == null) return;
        String id = c2cBean.getAdvertiseId() + "";
        String coinId = c2CExchangeInfo.getOtcCoinId() + "";
        String price = c2CExchangeInfo.getPrice() + "";
        String money = binding.etLocalCoin.getText().toString();
        String amount = binding.etOtherCoin.getText().toString();
        String remark = "";
//        if ("0".equals(c2cBean.getAdvertiseType()))
//            presenter.c2cSell(getToken(), id, coinId, price, money, amount, remark, mode);
//        else presenter.c2cBuy(getToken(), id, coinId, price, money, amount, remark, mode);
        if ("SELL".equals(c2cBean.getAdvertiseType()))
            presenter.c2cSell(getToken(), id, coinId, price, money, amount, remark, mode);
        else presenter.c2cBuy(getToken(), id, coinId, price, money, amount, remark, mode);
    }

    private void otherCoinChange() {
        mode = "1";
        binding.etLocalCoin.removeTextChangedListener(localChangeWatcher);
        String otherStr = binding.etOtherCoin.getText().toString();
        if (WonderfulStringUtils.isEmpty(otherStr) || c2cBean.getPrice() == 0)
            binding.etLocalCoin.setText("0");
        else
            binding.etLocalCoin.setText(WonderfulMathUtils.getRundNumber(Double.parseDouble(otherStr) * c2CExchangeInfo.getPrice(), 2, null));
        binding.etLocalCoin.addTextChangedListener(localChangeWatcher);
    }

    private void localCoinChange() {
        if (c2CExchangeInfo == null) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.No_ads));
            presenter.c2cInfo(c2cBean.getAdvertiseId());
            return;
        }
        binding.etOtherCoin.removeTextChangedListener(otherChangeWatcher);
        String localStr = binding.etLocalCoin.getText().toString();
        mode = "0";
        if (WonderfulStringUtils.isEmpty(localStr) || c2cBean.getPrice() == 0)
            binding.etOtherCoin.setText("0");
        else
            binding.etOtherCoin.setText(WonderfulMathUtils.getRundNumber(Double.parseDouble(localStr) / c2CExchangeInfo.getPrice(), 8, null));
        binding.etOtherCoin.addTextChangedListener(otherChangeWatcher);
    }

    @Override
    protected void obtainData() {
        c2cBean = (C2C.C2CBean) getIntent().getSerializableExtra("c2cBean");
        localCurrency = getIntent().getStringExtra("localCurrency");
        binding.tvLocalCoinText.setText(localCurrency);
    }

    @Override
    protected void fillWidget() {
        if ("SELL".equals(c2cBean.getAdvertiseType())) {
            binding.tvTitle.setText(WonderfulToastUtils.getString(this, R.string.text_chu_sho) + c2cBean.getUnit());
            binding.tvInfo.setText(WonderfulToastUtils.getString(this, R.string.text_much_sale));
        } else {
            binding.tvTitle.setText(WonderfulToastUtils.getString(this, R.string.text_gou_mai) + c2cBean.getUnit());
            binding.tvInfo.setText(WonderfulToastUtils.getString(this, R.string.text_much_buy));
        }
        setButtonText();
    }

    private void setButtonText() {
        if ("SELL".equals(c2cBean.getAdvertiseType())) {
            if (MyApplication.getApp().isLogin()) {
                //binding.tvContact.setVisibility(View.VISIBLE);
                binding.tvBuy.setText(WonderfulToastUtils.getString(this, R.string.text_chu_sho));
            } else {
                //binding.tvContact.setVisibility(View.GONE);
                binding.tvBuy.setText(WonderfulToastUtils.getString(this, R.string.text_to_login));
            }
        } else {
            if (MyApplication.getApp().isLogin()) {
                //binding.tvContact.setVisibility(View.VISIBLE);
                binding.tvBuy.setText(WonderfulToastUtils.getString(this, R.string.text_gou_mai));
            } else {
                //binding.tvContact.setVisibility(View.GONE);
                binding.tvBuy.setText(WonderfulToastUtils.getString(this, R.string.text_to_login));
            }
        }
    }

    @Override
    protected void loadData() {
        presenter.c2cInfo(c2cBean.getAdvertiseId());
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle); // 修改为使用 binding
            isSetTitle = true;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case NewLoginActivity.RETURN_LOGIN:
                setButtonText();
                break;
            default:
        }
    }

    @Override
    public void setPresenter(C2CBuyOrSellContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void c2cInfoSuccess(C2CExchangeInfo obj) {
        if (obj == null) return;
        this.c2CExchangeInfo = obj;
        fillViews();
    }

    private void fillViews() {
        binding.tvLimit.setText(WonderfulToastUtils.getString(this, R.string.text_quota) + " " + c2CExchangeInfo.getMinLimit() + "~" + c2CExchangeInfo.getMaxLimit() + localCurrency);
        binding.tvOtherCoinText.setText(c2CExchangeInfo.getUnit());
        if (!WonderfulStringUtils.isEmpty(c2cBean.getAvatar()))
            Glide.with(this).load(c2cBean.getAvatar()).error(R.mipmap.icon_default_header).into(binding.ivHeader);
        else Glide.with(this).load(R.mipmap.icon_default_header).into(binding.ivHeader);
        binding.tvName.setText(c2CExchangeInfo.getUsername());
        binding.tvTradeAmount.setText(c2CExchangeInfo.getTransactions() + "");
        binding.tvPayMent.setText(c2CExchangeInfo.getPayMode());

        binding.tvPrice.setText(c2CExchangeInfo.getPrice() + localCurrency);
        binding.tvMessage.setText(c2CExchangeInfo.getRemark());
        binding.tvExchangeCount.setText(WonderfulToastUtils.getString(this, R.string.text_deal_num) + c2CExchangeInfo.getTransactions());
        binding.tvRemainAmount.setText(WonderfulToastUtils.getString(this, R.string.text_surplus_num) + " " + c2CExchangeInfo.getNumber());
    }

    @Override
    public void c2cInfoFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void c2cBuySuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        MyOrderActivity.actionStart(C2CBuyOrSellActivity.this, 0);
    }

    @Override
    public void c2cBuyFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void c2cSellSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        MyOrderActivity.actionStart(C2CBuyOrSellActivity.this, 0);
    }

    @Override
    public void c2cSellFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }
}