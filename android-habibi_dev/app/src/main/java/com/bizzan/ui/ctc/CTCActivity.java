package com.bizzan.ui.ctc;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.SpannedString;
import android.text.style.AbsoluteSizeSpan;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bigkoo.pickerview.builder.OptionsPickerBuilder;
import com.bigkoo.pickerview.listener.OnOptionsSelectListener;
import com.bigkoo.pickerview.view.OptionsPickerView;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.bizzan.R;
import com.bizzan.adapter.CTCOrderAdapter;
import com.bizzan.app.GlobalConstant;
import com.bizzan.app.Injection;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.CTCOrder;
import com.bizzan.entity.CTCOrderDetail;
import com.bizzan.entity.CTCPayType;
import com.bizzan.entity.CTCPrice;
import com.bizzan.entity.SafeSetting;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.ui.message_detail.MessageHelpActivity;
import com.bizzan.utils.IMyTextChange;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.databinding.ActivityCtcBinding;

public class CTCActivity extends BaseActivity implements CTCContract.View {
    private ActivityCtcBinding binding;

    private List<CTCOrderDetail> orderDetailList = new ArrayList<>();
    private CTCOrderAdapter adapter;

    private CountDownTimer timer;

    private String[] payTypeArr;
    private List<String> payTypeList = new ArrayList<>();
    private int pageNo = 1;
    private int pageSize = 20;
    private String buyPayType = "bank";
    private String sellPayType = "bank";
    private int direction = 0;// 0:买入  1：卖出
    private String fundpwd = "";
    private String phoneCode = "";
    private int amount = 0;

    private String[] payTypeBankArr;
    private List<String> payTypeBankList = new ArrayList<>();

    private CTCContract.Presenter presenter;

    TextView tvSendCode = null;
    EditText etPhoneCode = null;
    EditText etAssetPwd = null;

    public static void show(Activity activity) {
        Intent intent = new Intent(activity, CTCActivity.class);
        activity.startActivity(intent);
    }

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, CTCActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_ctc;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityCtcBinding.inflate(getLayoutInflater());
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

        binding.llBuy.setVisibility(View.VISIBLE);
        binding.llSell.setVisibility(View.GONE);

        payTypeArr = getResources().getStringArray(R.array.ctc_payType);
        for (int i = 0; i < payTypeArr.length; i++) {
            CTCPayType name = new CTCPayType();
            name.setPayName(payTypeArr[i]);
            payTypeList.add(name.getPayName());
        }
        binding.llPayTypeBuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialogPayTypeBuy();
            }
        });

        payTypeBankArr = getResources().getStringArray(R.array.ctc_payTypeBank);
        for (int i = 0; i < payTypeBankArr.length; i++) {
            CTCPayType name = new CTCPayType();
            name.setPayName(payTypeBankArr[i]);
            payTypeBankList.add(name.getPayName());
        }
        binding.llPayTypeSell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialogPayTypeSell();
            }
        });

        // 初始化付款/收款方式
        binding.tvPayTypeBuy.setText(payTypeList.get(0));
        binding.tvPayTypeSell.setText(payTypeBankList.get(0));

        // Tab 切换
        binding.tabBuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchBuySell(0);
            }
        });
        binding.tabSell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchBuySell(1);
            }
        });

        // 设置Hint文字字体
        SpannableString ss = new SpannableString(WonderfulToastUtils.getString(this, R.string.ctc_amount_tips));
        AbsoluteSizeSpan ass = new AbsoluteSizeSpan(13, true);
        ss.setSpan(ass, 0, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        binding.buyAmount.setHint(new SpannedString(ss));
        binding.sellAmount.setHint(new SpannedString(ss));

        binding.btnBuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnBuyClick();
            }
        });

        binding.btnSell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnSellClick();
            }
        });

        binding.buyAmount.addTextChangedListener(new IMyTextChange() {
            @Override
            public void afterTextChanged(Editable editable) {
                super.afterTextChanged(editable);
                if (WonderfulStringUtils.isEmpty(binding.buyAmount.getText().toString())) {
                    binding.tvBuyTotal.setText("0.00");
                } else {
                    BigDecimal price = new BigDecimal(binding.buyPrice.getText().toString());
                    BigDecimal cAmount = new BigDecimal(binding.buyAmount.getText().toString());
                    binding.tvBuyTotal.setText(price.multiply(cAmount).setScale(2).toString());
                }
            }
        });

        binding.sellAmount.addTextChangedListener(new IMyTextChange() {
            @Override
            public void afterTextChanged(Editable editable) {
                super.afterTextChanged(editable);
                if (WonderfulStringUtils.isEmpty(binding.sellAmount.getText().toString())) {
                    binding.tvSellTotal.setText("0.00");
                } else {
                    BigDecimal price = new BigDecimal(binding.sellPrice.getText().toString());
                    BigDecimal cAmount = new BigDecimal(binding.sellAmount.getText().toString());
                    binding.tvSellTotal.setText(price.multiply(cAmount).setScale(2).toString());
                }
            }
        });

        // 交易须知
        binding.tvTradeKnow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MessageHelpActivity.actionStart(CTCActivity.this, GlobalConstant.CTC_TRADEARTICLE_ID);
            }
        });
    }

    private void refresh() {
        pageNo = 1;
        presenter.ctcOrderList(getToken(), pageNo, pageSize);
        adapter.setEnableLoadMore(false);
        adapter.loadMoreEnd(false);
    }

    /**
     * 买入按钮点击事件
     */
    private void btnBuyClick() {
        if (!MyApplication.getApp().isLogin()) {
            startActivityForResult(new Intent(this, NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
            return;
        }
        if (WonderfulStringUtils.isEmpty(binding.buyAmount.getText().toString())) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.ctc_buy_amount_tips));
            return;
        }
        BigDecimal cAmount = new BigDecimal(binding.buyAmount.getText().toString());
        if (cAmount.compareTo(BigDecimal.valueOf(50000)) > 0) {
            binding.buyAmount.setText("50000");
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.ctc_amount_tips));
            return;
        }
        if (cAmount.compareTo(BigDecimal.valueOf(50)) < 0) {
            binding.buyAmount.setText("50");
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.ctc_amount_tips));
            return;
        }

        amount = Integer.parseInt(binding.buyAmount.getText().toString());
        showConfirmDialog();
    }

    /**
     * 卖出按钮点击事件
     */
    private void btnSellClick() {
        if (!MyApplication.getApp().isLogin()) {
            startActivityForResult(new Intent(this, NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
            return;
        }
        if (WonderfulStringUtils.isEmpty(binding.sellAmount.getText().toString())) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.ctc_sell_amount_tips));
            return;
        }
        BigDecimal cAmount = new BigDecimal(binding.sellAmount.getText().toString());
        if (cAmount.compareTo(BigDecimal.valueOf(50000)) > 0) {
            binding.sellAmount.setText("50000");
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.ctc_amount_tips));
            return;
        }
        if (cAmount.compareTo(BigDecimal.valueOf(50)) < 0) {
            binding.sellAmount.setText("50");
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.ctc_amount_tips));
            return;
        }
        amount = Integer.parseInt(binding.sellAmount.getText().toString());

        showConfirmDialog();
    }

    /**
     * 短信验证码与资金密码输入确认弹出框
     */
    private void showConfirmDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_assetpwd, null);
        TextView tvDialogYes = view.findViewById(R.id.tv_dialog_yes);
        TextView tvDialogNo = view.findViewById(R.id.tv_dialog_no);
        etPhoneCode = view.findViewById(R.id.etPhoneCode);
        etAssetPwd = view.findViewById(R.id.etAssetsPwd);
        tvSendCode = view.findViewById(R.id.tvSendCode);
        final AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        tvSendCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendCode();
            }
        });
        tvDialogYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fundpwd = etAssetPwd.getText().toString();
                phoneCode = etPhoneCode.getText().toString();
                if (WonderfulStringUtils.isEmpty(fundpwd)) {
                    WonderfulToastUtils.showToast(WonderfulToastUtils.getString(CTCActivity.this, R.string.paymentTip6));
                    return;
                }
                if (WonderfulStringUtils.isEmpty(phoneCode)) {
                    WonderfulToastUtils.showToast(WonderfulToastUtils.getString(CTCActivity.this, R.string.code_shuru));
                    return;
                }
                dialog.hide();
                newCtcOrder();
            }
        });
        tvDialogNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.hide();
            }
        });
    }

    @Override
    protected void obtainData() {

    }

    private void sendCode() {
        tvSendCode.setEnabled(false);
        presenter.ctcSendNewOrderPhoneCode(getToken());
    }

    @Override
    protected void fillWidget() {
        initRvDetail();
    }

    private void initRvDetail() {
        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.rvDetail.setLayoutManager(manager);
        adapter = new CTCOrderAdapter(orderDetailList);
        View emptyView = getLayoutInflater().inflate(R.layout.empty_no_order, null);
        ((TextView) emptyView.findViewById(R.id.tvMessage)).setText(WonderfulToastUtils.getString(this, R.string.detailTableViewTip));
        adapter.bindToRecyclerView(binding.rvDetail);
        adapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                loadMore();
            }
        }, binding.rvDetail);
        adapter.setEmptyView(emptyView);
    }

    private void loadMore() {
        if (!MyApplication.getApp().isLogin()) {
            return;
        }
        binding.refreshLayout.setEnabled(false);
        pageNo++;
        presenter.ctcOrderList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
    }

    @Override
    protected void loadData() {
        if (MyApplication.getApp().isLogin()) {
            loginingViewText();
        } else {
            notLoginViewText();
        }
        // 获取买卖价
        presenter.ctcPrice();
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
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case NewLoginActivity.RETURN_LOGIN:
                if (resultCode == Activity.RESULT_OK && MyApplication.getApp().isLogin()) {
                    loginingViewText();
                } else if (resultCode == Activity.RESULT_CANCELED) {
                    notLoginViewText();
                }
                break;
            default:
        }
    }

    private void notLoginViewText() {
        binding.btnBuy.setText(WonderfulToastUtils.getString(this, R.string.text_xian_login));
        binding.btnSell.setText(WonderfulToastUtils.getString(this, R.string.text_xian_login));

        adapter.setEnableLoadMore(false);
        binding.refreshLayout.setEnabled(false);
    }

    private void loginingViewText() {
        binding.btnBuy.setText(WonderfulToastUtils.getString(this, R.string.text_buy_coin) + "USDT");
        binding.btnSell.setText(WonderfulToastUtils.getString(this, R.string.text_sale_coin) + "USDT");

        // 加载数据
        presenter.safeSetting(getToken()); // 用户安全设定
        //  加载用户订单数据
        presenter.ctcOrderList(getToken(), pageNo, pageSize);

        // 设置下拉刷新事件
        binding.refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                refresh();
            }
        });
    }

    private void newCtcOrder() {
        BigDecimal nPrice = direction == 0 ? new BigDecimal(binding.buyPrice.getText().toString()) : new BigDecimal(binding.sellPrice.getText().toString());
        BigDecimal nAmount = direction == 0 ? new BigDecimal(binding.buyAmount.getText().toString()) : new BigDecimal(binding.sellAmount.getText().toString());
        String nPayType = direction == 0 ? buyPayType : sellPayType;
        presenter.ctcNewOrder(getToken(), nPrice, nAmount, nPayType, direction, "USDT", fundpwd, phoneCode);
    }

    private void switchBuySell(int side) {
        if (side == 0) {
            direction = 0;
            binding.llBuy.setVisibility(View.VISIBLE);
            binding.llSell.setVisibility(View.GONE);
            binding.tvBuyTab.setSelected(true);
            binding.buyTabUnderline.setVisibility(View.VISIBLE);

            binding.tvSellTab.setSelected(false);
            binding.sellTabUnderline.setVisibility(View.GONE);
        } else {
            direction = 1;
            binding.llBuy.setVisibility(View.GONE);
            binding.llSell.setVisibility(View.VISIBLE);
            binding.tvBuyTab.setSelected(false);
            binding.buyTabUnderline.setVisibility(View.GONE);

            binding.tvSellTab.setSelected(true);
            binding.sellTabUnderline.setVisibility(View.VISIBLE);
        }
    }

    /**
     * 选择买入时的付款方式
     */
    private void showDialogPayTypeBuy() {
        OptionsPickerView pvOptions = new OptionsPickerBuilder(CTCActivity.this, new OnOptionsSelectListener() {
            @Override
            public void onOptionsSelect(int options1, int option2, int options3, View v) {
                binding.tvPayTypeBuy.setText(payTypeList.get(options1));
                if (options1 == 0) {
                    buyPayType = "bank";
                }
                if (options1 == 1) {
                    buyPayType = "alipay";
                }
                if (options1 == 2) {
                    buyPayType = "wechatpay";
                }
            }
        }).setSubmitColor(Color.parseColor("#f0a70a"))
                .setTitleText(WonderfulToastUtils.getString(this, R.string.text_ad_fu_kuan)).setTitleColor(Color.WHITE)
                .setCancelColor(Color.parseColor("#666666"))
                .setTextColorCenter(Color.parseColor("#f0a70a"))
                .setTitleBgColor(getResources().getColor(R.color.primaryBackNormal))
                .setBgColor(getResources().getColor(R.color.primaryBackNormal))
                .build();
        pvOptions.setPicker(payTypeList);
        pvOptions.show();
    }

    /**
     * 选择卖出时的收款方式
     */
    private void showDialogPayTypeSell() {
        OptionsPickerView pvOptions = new OptionsPickerBuilder(CTCActivity.this, new OnOptionsSelectListener() {
            @Override
            public void onOptionsSelect(int options1, int option2, int options3, View v) {
                binding.tvPayTypeSell.setText(payTypeBankList.get(options1));
                if (options1 == 0) {
                    sellPayType = "bank";
                }
                if (options1 == 1) {
                    sellPayType = "alipay";
                }
                if (options1 == 2) {
                    sellPayType = "wechatpay";
                }
            }
        }).setSubmitColor(Color.parseColor("#f0a70a"))
                .setTitleText(WonderfulToastUtils.getString(this, R.string.text_clear_fu_kuan)).setTitleColor(Color.WHITE)
                .setCancelColor(Color.parseColor("#666666"))
                .setTextColorCenter(Color.parseColor("#f0a70a"))
                .setTitleBgColor(getResources().getColor(R.color.primaryBackNormal))
                .setBgColor(getResources().getColor(R.color.primaryBackNormal))
                .build();
        pvOptions.setPicker(payTypeBankList);
        pvOptions.show();
    }

    @Override
    public void setPresenter(CTCContract.Presenter presenter) {
        this.presenter = presenter;
    }

    private void fillCodeView(long time) {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        timer = new CountDownTimer(time, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvSendCode.setText(WonderfulToastUtils.getString(CTCActivity.this, R.string.re_send) + "(" + millisUntilFinished / 1000 + "s)");
                tvSendCode.setEnabled(false);
            }

            @Override
            public void onFinish() {
                tvSendCode.setText(WonderfulToastUtils.getString(CTCActivity.this, R.string.send_code));
                tvSendCode.setEnabled(true);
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
    public void ctcOrderListSuccess(CTCOrder obj) {
        if (binding.refreshLayout == null) {
            return;
        }
        adapter.setEnableLoadMore(true);
        adapter.loadMoreComplete();
        binding.refreshLayout.setEnabled(true);
        binding.refreshLayout.setRefreshing(false);
        if (obj == null) {
            return;
        }
        if (pageNo == 1) {
            this.orderDetailList.clear();
        } else if (obj.getContent().size() == 0) {
            adapter.loadMoreEnd();
        }
        this.orderDetailList.addAll(obj.getContent());
        adapter.notifyDataSetChanged();
        adapter.disableLoadMoreIfNotFullPage();

        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                CTCOrderDetailActivity.show(CTCActivity.this, orderDetailList.get(position));
            }
        });
    }

    @Override
    public void ctcOrderDetailSuccess(CTCOrderDetail obj) {

    }

    @Override
    public void ctcOrderPaySuccess(CTCOrderDetail obj) {

    }

    @Override
    public void ctcOrderCancelSuccess(CTCOrderDetail obj) {

    }

    @Override
    public void ctcPriceSuccess(CTCPrice obj) {
        binding.buyPrice.setText(obj.getBuy().setScale(2).toString());
        binding.sellPrice.setText(obj.getSell().setScale(2).toString());
    }

    @Override
    public void ctcNewOrderSuccess(CTCOrderDetail obj) {
        pageNo = 1;
        presenter.ctcOrderList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
        CTCOrderDetailActivity.show(CTCActivity.this, obj);
    }

    @Override
    public void ctcSendNewOrderPhoneCodeSuccess(String obj) {
        fillCodeView(90L * 1000);
    }

    // 错误处理
    @Override
    public void ctcSendNewOrderPhoneCodeFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
        tvSendCode.setEnabled(true);
    }

    @Override
    public void ctcNewOrderFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void ctcPriceFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void ctcOrderCancelFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void ctcOrderPayFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void ctcOrderDetailFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void ctcOrderListFail(Integer code, String toastMessage) {
        if (binding.refreshLayout == null) {
            return;
        }
        adapter.setEnableLoadMore(true);
        binding.refreshLayout.setEnabled(true);
        binding.refreshLayout.setRefreshing(false);
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void safeSettingFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }
}