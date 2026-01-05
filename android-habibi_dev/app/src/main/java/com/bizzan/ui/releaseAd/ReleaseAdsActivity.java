package com.bizzan.ui.releaseAd;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bizzan.ui.collection.model.PaymentMethodBean;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.databinding.ActivityReleaseAdsBinding; // 添加 ViewBinding 导入
import com.bizzan.ui.country.CountryActivity;
import com.bizzan.ui.my_ads.AdsActivity;
import com.bizzan.adapter.DialogCoinInfoAdapter;
import com.bizzan.adapter.DialogTimeLimitAdapter;
import com.bizzan.adapter.PayWayAdapter;
import com.bizzan.adapter.TextWatcher;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.Ads;
import com.bizzan.entity.CoinInfo;
import com.bizzan.entity.Country;
import com.bizzan.entity.PayWay;
import com.bizzan.entity.TimeLimitBean;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulMathUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import com.bizzan.app.Injection;
import com.umeng.commonsdk.debug.I;

public class ReleaseAdsActivity extends BaseActivity implements ReleaseAdContract.View {
    public static final int REQUEST_COUNTRY = 0;

    private ActivityReleaseAdsBinding binding;

    private String advertiseType = "";
    private CoinInfo coinInfo;
    private double minSellCount;
    private double minBuyCount;
    private View coinInfoView;
    private View timeLimitView;
    private List<CoinInfo> coinInfos = new ArrayList<>();

    private View payWayView;
//    private List<PayWay> payWays;

    private ReleaseAdContract.Presenter presenter;

    private RecyclerView rvCoinInfo;
    private DialogCoinInfoAdapter adapter;

    private RecyclerView rvpayWay;
    private PayWayAdapter payWayAdapter;
    private AlertDialog payWayDialog;
    private AlertDialog dialog;
    private AlertDialog timedialog;

    private Country country;
    private Ads ads;
    private RecyclerView rvTimeList;
    private DialogTimeLimitAdapter timeadapter;
    private List<TimeLimitBean> timeLimit = new ArrayList<>();
    private String[] list;

    private String localCurrency = "CNY";

    private List<PaymentMethodBean> paymentList  = new ArrayList<>();

    public static void actionStart(Context context, String type, Ads ads) {
        Intent intent = new Intent(context, ReleaseAdsActivity.class);
        intent.putExtra("type", type);
        if (ads != null) intent.putExtra("ads", ads);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_release_ads;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 使用 ViewBinding 初始化视图
        binding = ActivityReleaseAdsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new ReleasePresenter(Injection.provideTasksRepository(getApplicationContext()), this);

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

        binding.llCoin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCoinInfoDialog();
            }
        });

        binding.llCountry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ReleaseAdsActivity.this.startActivityForResult(new Intent(ReleaseAdsActivity.this, CountryActivity.class), REQUEST_COUNTRY);
            }
        });

        binding.llPayWay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPayWayDialog();
            }
        });

        binding.tvRelease.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                releaseOrEditAd();
            }
        });

        binding.rgPriceType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                priceTypeChange(checkedId);
            }
        });

        binding.rgReply.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                replyChanged(checkedId);
            }
        });

        binding.tvOverflow.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                overFlowTextChange();
            }
        });

        binding.etMin.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                minChange();
            }
        });

        binding.etMax.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                maxChange();
            }
        });

        list = getResources().getStringArray(R.array.timeLimit);
        WonderfulLogUtils.logi("ReleaseAdsActivity", "  list.length   " + list.length);
        for (int i = 0; i < list.length; i++) {
            TimeLimitBean limitBean = new TimeLimitBean();
            limitBean.setTime(list[i]);
            //limitBean.setSelected(false);
            timeLimit.add(limitBean);
        }

        binding.tvPayTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimeLimitDialog();
            }
        });
        fix();
        binding.etReplyContent.setEnabled(false);
    }

    private void maxChange() {
        String maxLimit = binding.etMax.getText().toString();
        String price = binding.etjyPrice.getText().toString();
        String number = binding.etCount.getText().toString();
        if (!WonderfulStringUtils.isEmpty(maxLimit, price, number)) {
            Double max = Double.valueOf(price) * Double.valueOf(number);
            if (Double.valueOf(maxLimit) > max) {
                WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this,R.string.maxLimitTip) + max + "CNY");
            }
        }
    }

    private void minChange() {
        String minLimit = binding.etMin.getText().toString();
        if (!WonderfulStringUtils.isEmpty(minLimit)) {
            if (Double.valueOf(minLimit) < 100) {
                WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this,R.string.minLimitTip));
            }
        }

    }

    private void showTimeLimitDialog() {
        if (timeLimitView == null) {
            timeLimitView = getLayoutInflater().inflate(R.layout.dialog_timelimit_view, null);
            rvTimeList = timeLimitView.findViewById(R.id.rvTimeList);
            LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
            rvTimeList.setLayoutManager(manager);
            WonderfulLogUtils.logi("ReleaseAdsActivity", "  timeLimit.size()   " + timeLimit.size());
            timeadapter = new DialogTimeLimitAdapter(R.layout.adapter_dialog_coininfo, timeLimit);
            timeadapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    timeLimitItemClick(position);
                }
            });
            rvTimeList.setAdapter(timeadapter);
            timedialog = new AlertDialog.Builder(this, R.style.custom_dialog).setTitle(WonderfulToastUtils.getString(this,R.string.text_ad_fu_time)).setView(timeLimitView)
                    .setPositiveButton(WonderfulToastUtils.getString(this,R.string.dialog_sure), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            timeConfirm();
                        }
                    }).setNegativeButton(WonderfulToastUtils.getString(this,R.string.dialog_one_cancel), null).create();
        }
        timedialog.show();
    }

    private void timeConfirm() {
        for (TimeLimitBean limitBean : timeLimit) {
            if (limitBean.isSelected()) {
                binding.tvPayTime.setText(limitBean.getTime());
                //WonderfulToastUtils.showToast(binding.tvPayTime.getText().toString().split(" ")[0]);
                break;
            }
        }
    }

    private void timeLimitItemClick(int position) {
        for (int i = 0, len = timeLimit.size(); i < len; i++) {
            timeLimit.get(i).setSelected(false);
        }
        timeLimit.get(position).setSelected(true);

        timeadapter.notifyDataSetChanged();
    }

    private void replyChanged(int checkedId) {
        if (checkedId == binding.rbYes.getId()) {
            binding.etReplyContent.setEnabled(true);
        } else if (checkedId == binding.rbNo.getId()) {
            binding.etReplyContent.setEnabled(false);
        }
    }

    private void overFlowTextChange() {
        String priceStr = binding.tvPrice.getText().toString();
        String overStr = binding.tvOverflow.getText().toString();
        if (WonderfulStringUtils.isEmpty(priceStr, overStr)) return;
        double price = Double.parseDouble(priceStr);
        double over = Double.parseDouble(overStr);
        double finalPrice = price * (1 + 0.01 * over);
        binding.etjyPrice.setText(WonderfulMathUtils.getRundNumber(finalPrice, 2, null));
    }

    private void priceTypeChange(int checkedId) {
        if (checkedId == binding.rbFixed.getId()) {
            fix();
        } else if (checkedId == binding.rbChange.getId()) {
            change();
        }
    }

    private void change() {
        binding.tvOverflow.setEnabled(true);
        binding.tvOverflow.setHint(WonderfulToastUtils.getString(this,R.string.text_ad_yi_two));
        binding.etjyPrice.setText("");
        binding.etjyPrice.setHint(WonderfulToastUtils.getString(this,R.string.text_ad_jiao_two));
        binding.etjyPrice.setEnabled(false);
    }

    private void fix() {
        binding.tvOverflow.setText("");
        binding.tvOverflow.setHint(WonderfulToastUtils.getString(this,R.string.text_ad_yi_one));
        binding.tvOverflow.setEnabled(false);
        binding.etjyPrice.setText("");
        binding.etjyPrice.setHint(WonderfulToastUtils.getString(this,R.string.text_ad_jiao_one));
        binding.etjyPrice.setEnabled(true);
    }

    private void releaseOrEditAd() {
        String price = binding.etjyPrice.getText().toString();
        String coinId = "";
        if (coinInfo == null && ads == null) return;
        if (coinInfo != null) coinId = coinInfo.getId();
        else coinId = ads.getCoinId() + "";
        String minLimit = binding.etMin.getText().toString();
        String maxLimit = binding.etMax.getText().toString();
        String timeLimit = binding.tvPayTime.getText().toString().split(" ")[0];
        String countryZhName = country.getZhName();
        String priceType = binding.rbFixed.isChecked() ? "0" : "1";
        String premiseRate = "0";
        if (priceType.equals("1")) premiseRate = binding.tvOverflow.getText().toString();
        String remark = binding.etMessage.getText().toString();
        String number = binding.etCount.getText().toString();
        String pay = binding.tvPayWay.getText().toString();
        String jyPassword = binding.etPassword.getText().toString();
        String auto = binding.rbYes.isChecked() ? "1" : "0";
        String autoword = binding.etReplyContent.getText().toString();
        if (WonderfulStringUtils.isEmpty(price, coinId, minLimit, maxLimit, timeLimit, countryZhName,
                priceType, premiseRate, number, pay, jyPassword)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this,R.string.text_ad_entity));
//            WonderfulToastUtils.showToast("advertiseType=" + advertiseType + "  auto=" + auto + "  autoword=" + autoword);
            return;
        }

        if (Double.valueOf(maxLimit) < 100) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this,R.string.minLimitTip));
            return;
        }

        Double max = Double.valueOf(price) * Double.valueOf(number);
        if (Double.valueOf(maxLimit) > max) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this,R.string.maxLimitTip) + max + "CNY");
            return;
        }
        if (ads == null) {
            WonderfulLogUtils.logi("releaseOrEditAd", "timeLimit   " + timeLimit);
            presenter.create(getToken(), price, advertiseType, coinId, minLimit, maxLimit, Integer.valueOf(timeLimit), countryZhName
                    , priceType, premiseRate, remark, number, pay, jyPassword, auto, autoword);
        } else
            presenter.updateAd(getToken(), ads.getId(), price, advertiseType, coinId, minLimit, maxLimit, Integer.valueOf(timeLimit), countryZhName
                    , priceType, premiseRate, remark, number, pay, jyPassword, auto, autoword);
    }

    private void showPayWayDialog() {
        if (payWayView == null) {
            payWayView = getLayoutInflater().inflate(R.layout.dialog_coins_view, null);
            rvpayWay = payWayView.findViewById(R.id.rvCoinList);
            LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
            rvpayWay.setLayoutManager(manager);
            payWayAdapter = new PayWayAdapter(R.layout.adapter_dialog_coininfo, paymentList);
            payWayAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    payWayItemClick(position);
                }
            });
            rvpayWay.setAdapter(payWayAdapter);
            payWayDialog = new AlertDialog.Builder(this, R.style.custom_dialog).setTitle(WonderfulToastUtils.getString(this,R.string.text_ad_fu_kuan)).setView(payWayView)
                    .setPositiveButton(WonderfulToastUtils.getString(this,R.string.dialog_sure), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            payWayConfirm();
                        }
                    }).setNegativeButton(WonderfulToastUtils.getString(this,R.string.dialog_one_cancel), null).create();
        }
        payWayDialog.show();
    }
    private void showCoinInfoDialog() {
        if (coinInfoView == null) {
            coinInfoView = getLayoutInflater().inflate(R.layout.dialog_coins_view, null);
            rvCoinInfo = coinInfoView.findViewById(R.id.rvCoinList);
            LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
            rvCoinInfo.setLayoutManager(manager);
            adapter = new DialogCoinInfoAdapter(R.layout.adapter_dialog_coininfo, coinInfos);
            adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    coinInfoItemClick(position);
                }
            });
            rvCoinInfo.setAdapter(adapter);
            dialog = new AlertDialog.Builder(this, R.style.custom_dialog).setTitle(WonderfulToastUtils.getString(this,R.string.text_ad_bi)).setView(coinInfoView)
                    .setPositiveButton(WonderfulToastUtils.getString(this,R.string.dialog_sure), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            coinInfoConfirm();
                        }
                    }).setNegativeButton(WonderfulToastUtils.getString(this,R.string.dialog_one_cancel), null).create();
        }
        dialog.show();
    }
    private void payWayConfirm() {
        String content = "";
        for (PaymentMethodBean payWay : paymentList) {
            if (payWay.isSelect()) content = content + "," + payWay.getTypeName();
        }
        if (WonderfulStringUtils.isEmpty(content)) binding.tvPayWay.setText("");
        else
            binding.tvPayWay.setText(content.length() > 1 ? content.substring(content.indexOf(",") + 1) : content);
    }

    private void payWayItemClick(int position) {
        paymentList.get(position).setSelect(!paymentList.get(position).isSelect());
        payWayAdapter.notifyDataSetChanged();
    }



    private void coinInfoItemClick(int position) {
        for (int i = 0, len = coinInfos.size(); i < len; i++) {
            coinInfos.get(i).setSelected(false);
        }
        coinInfos.get(position).setSelected(true);
        adapter.notifyDataSetChanged();
    }

    private void coinInfoConfirm() {
        for (CoinInfo coinInfo : coinInfos) {
            if (coinInfo.isSelected()) {
                this.coinInfo = coinInfo;
                binding.tvCoin.setText(coinInfo.getUnit());
                binding.tvPrice.setText(coinInfo.getMarketPrice());
                break;
            }
        }
    }

    @Override
    protected void obtainData() {
        advertiseType = getIntent().getStringExtra("type");
        ads = (Ads) getIntent().getSerializableExtra("ads");
    }

    @Override
    protected void fillWidget() {
        if ("0".equals(advertiseType)) {
            binding.tvTitle.setText(WonderfulToastUtils.getString(this,R.string.text_ad_title));
            binding.tvCountText.setText(WonderfulToastUtils.getString(this,R.string.text_ad_buy_num));
        } else {
            binding.tvTitle.setText(WonderfulToastUtils.getString(this,R.string.text_ad_titles));
            binding.tvCountText.setText(WonderfulToastUtils.getString(this,R.string.text_ad_sell_num));
        }
        if (ads == null) {
            binding.tvRelease.setText(WonderfulToastUtils.getString(this,R.string.text_fa_bu));
        } else {
            binding.tvTitle.setText(WonderfulToastUtils.getString(this,R.string.text_ad_change));
            binding.tvRelease.setText(WonderfulToastUtils.getString(this,R.string.text_change));
        }
    }

    private void fillViews(Ads ads) {
        binding.tvCoin.setText(ads.getCoinUnit());
        country = ads.getCountry();
        binding.tvCountry.setText(country.getZhName());
        binding.tvCoinKind.setText(country.getLocalCurrency());
        binding.tvPrice.setText(ads.getMarketPrice() + "");
        binding.rbFixed.setChecked(ads.getPriceType() == 0);
        binding.rbChange.setChecked(ads.getPriceType() != 0);
        binding.tvOverflow.setText(ads.getPremiseRate() + "");
        binding.etjyPrice.setText(ads.getPrice() + "");
        binding.etMin.setText(ads.getMinLimit() + "");
        binding.etMax.setText(ads.getMaxLimit() + "");
        binding.etCount.setText(ads.getNumber() + "");
        binding.tvPayWay.setText(ads.getPayMode());
        binding.tvPayTime.setText(ads.getTimeLimit() + " " + WonderfulToastUtils.getString(this,R.string.text_ad_minu));
        binding.rbYes.setChecked(ads.getAuto() == 0);
        binding.rbNo.setChecked(ads.getAuto() != 0);
        binding.etReplyContent.setText(WonderfulStringUtils.isEmpty(ads.getAutoword()) ? "" : ads.getAutoword());
        binding.etMessage.setText(WonderfulStringUtils.isEmpty(ads.getRemark()) ? "" : ads.getRemark());
    }

    @Override
    protected void loadData() {
        presenter.all(localCurrency);
        presenter.getRecords(getToken());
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
        if (requestCode == REQUEST_COUNTRY) {
            if (resultCode == RESULT_OK) {
                Country country = (Country) data.getSerializableExtra("country");
                this.country = country;
                binding.tvCountry.setText(this.country.getZhName());
                binding.tvCoinKind.setText(this.country.getLocalCurrency());
                binding.tvCountryName.setText(this.country.getLocalCurrency());
                binding.tvJiaoYiJia.setText(this.country.getLocalCurrency());
                binding.tvZuiXiao.setText(this.country.getLocalCurrency());
                binding.tvZuiDa.setText(this.country.getLocalCurrency());
                localCurrency = this.country.getLocalCurrency();
                presenter.all(localCurrency);

            }
        }
    }

    @Override
    public void setPresenter(ReleaseAdContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void allSuccess(List<CoinInfo> obj) {
        if (obj == null) return;
        this.coinInfos.clear();
        this.coinInfos.addAll(obj);
        if (ads != null) presenter.adDetail(getToken(), ads.getId());
    }

    @Override
    public void allFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void createSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        AdsActivity.actionStart(ReleaseAdsActivity.this, MyApplication.getApp().getCurrentUser().getUsername(), MyApplication.getApp().getCurrentUser().getAvatar());
    }

    @Override
    public void createFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void adDetailSuccess(Ads obj) {
        if (obj == null) return;
        this.ads = obj;
        fillViews(ads);
    }

    @Override
    public void adDetailFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void updateSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        setResult(RESULT_OK);
        finish();
    }

    @Override
    public void updateFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void getRecordsSuccess(List<PaymentMethodBean> paymentMethodBeanList) {
        paymentList.clear();
        Set<String> types = new HashSet<>();
        for (PaymentMethodBean paymentMethodBean : paymentMethodBeanList) {
            if(!types.contains(paymentMethodBean.getTypeName())){
                paymentList.add(paymentMethodBean);
                types.add(paymentMethodBean.getTypeName());
            }
        }
    }

    @Override
    public void getRecordsFail(Integer code, String toastMessage) {

    }
}