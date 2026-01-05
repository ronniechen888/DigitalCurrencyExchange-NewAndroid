package com.bizzan.ui.exchange;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;

import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityFlashExchangeBinding;
import com.bizzan.entity.SymbolPrice;
import com.bizzan.ui.exchange.data.ConvertCoinsBean;
import com.bizzan.ui.exchange.presenter.FlashExchangeContract;
import com.bizzan.ui.exchange.presenter.FlashExchangePresenter;
import com.bizzan.ui.exchange.view.ConfirmExchangeDialog;
import com.bizzan.utils.EventBusMsgType;
import com.bizzan.utils.LogUtil;
import com.bizzan.utils.MessageEvent;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulMathUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.WonderfulUriUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.bumptech.glide.Glide;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.Request;

/**
 * 闪兑页面
 */
public class FlashExchangeActivity extends BaseActivity implements FlashExchangeContract.View {

    // 添加 ViewBinding
    private ActivityFlashExchangeBinding binding;

    private FlashExchangeContract.Presenter presenter;

    private List<ConvertCoinsBean.DataBean> currencyListAll = new ArrayList<>();
    private List<ConvertCoinsBean.DataBean> currencyListTwo = new ArrayList<>();
    private Map<String,Double> priceMap;
    private String coinUnitFrom = "";
    private double fromPrice = 0;
    private String fromSymbolUrl = "";
    private String coinUnitTo = "";
    private double toPrice=0;
    private String toSymbolUrl = "";
    //币种余额
    private String coinBalance = "";
    private String duiHuanPrice = "";

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_flash_exchange;
    }

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, FlashExchangeActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityFlashExchangeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        presenter = new FlashExchangePresenter(Injection.provideTasksRepository(getApplicationContext()), this);
        EventBus.getDefault().register(this);
        // 设置点击监听器
        setClickListeners();
        priceMap = new HashMap<>();
        getAssetPrice();
    }

    private void setClickListeners() {
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.ivFromLogo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectFromCurrency();
            }
        });

        binding.tvFromName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectFromCurrency();
            }
        });

        binding.ivToLogo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectToCurrency();
            }
        });

        binding.tvToName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectToCurrency();
            }
        });

        binding.tvAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                useAllBalance();
            }
        });

        binding.tvPreview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                previewExchange();
            }
        });

        binding.ibDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToHistory();
            }
        });
        binding.etFromCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable editable) {
                calculateCovert(editable.toString());
            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }
        });
        binding.imgSwap.setOnClickListener(view -> {
            if (!TextUtils.isEmpty(coinUnitFrom) && !TextUtils.isEmpty(coinUnitTo)) {
                exchangeSymbol(coinUnitTo, coinUnitFrom);
            }
        });
    }

    private void selectFromCurrency() {
        Intent intent = new Intent(FlashExchangeActivity.this, SelectCurrencyActivity.class);
        intent.putExtra("currencyList", (Serializable) currencyListAll);
        startActivityForResult(intent, 100);
    }

    private void selectToCurrency() {
        Intent intent1 = new Intent(FlashExchangeActivity.this, SelectCurrencyActivity.class);
        intent1.putExtra("currencyList", (Serializable) currencyListTwo);
        startActivityForResult(intent1, 200);
    }

    private void useAllBalance() {
        binding.etFromCount.setText(coinBalance);
    }

    private void previewExchange() {
        if (TextUtils.isEmpty(coinUnitFrom)) {
            WonderfulToastUtils.showToast(getResources().getString(R.string.please_select_exchange_currency));
            return;
        }
        if (TextUtils.isEmpty(coinUnitTo)) {
            WonderfulToastUtils.showToast(getResources().getString(R.string.please_select_the_currency_to_be_converted));
            return;
        }
        String fromNum = binding.etFromCount.getText().toString().trim();
        if (TextUtils.isEmpty(fromNum)) {
            WonderfulToastUtils.showToast(getResources().getString(R.string.please_enter_the_exchange_amount_new));
            return;
        }
        if (WonderfulMathUtils.compareTo(fromNum,coinBalance)){
            WonderfulToastUtils.showToast(getResources().getString(R.string.insufficient_balance));
            return;
        }

        if (TextUtils.isEmpty(duiHuanPrice)) {
            WonderfulToastUtils.showToast(getResources().getString(R.string.failed_to_get_exchange_rate));
            presenter.getPrice(getToken(), coinUnitFrom, coinUnitTo);
            return;
        }


        ConfirmExchangeDialog.Companion.newInstance().showIt(getSupportFragmentManager(), FlashExchangeActivity.this, coinUnitFrom, coinUnitTo, fromNum, duiHuanPrice);
    }

    private void goToHistory() {
        ExchangeHistoryActivity.Companion.goExchangeHistoryActivity(FlashExchangeActivity.this);
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        presenter.getCoins(getToken());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == 101) {
            if (data != null) {
                String fromSymbol = data.getStringExtra("coinSymbol");
                setFromData(fromSymbol);
            }
        } else if (requestCode == 200 && resultCode == 101) {
            if (data != null) {
                String toSymbol = data.getStringExtra("coinSymbol");
                setToData(toSymbol);
            }
        }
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
    public void setPresenter(FlashExchangeContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void getCoinsSuccess(ConvertCoinsBean obj) {
        currencyListAll.clear();
        currencyListAll.addAll(obj.getData());
        if (!currencyListAll.isEmpty()) {
            ConvertCoinsBean.DataBean dataBean = currencyListAll.get(0);
            setFromData(dataBean.getCoinUnit());
        }
    }

    @Override
    public void getCoinsFail(Integer code, String toastMessage) {

    }

    @Override
    public void getCoinsByUnitSuccess(ConvertCoinsBean obj) {
        currencyListTwo.clear();
        currencyListTwo.addAll(obj.getData());
    }

    @Override
    public void getCoinsByUnitFail(Integer code, String toastMessage) {

    }

    @Override
    public void getCoinBalanceSuccess(String obj) {
        //币种余额
        coinBalance = obj;
//        binding.tvAvailableAssets.setText(getResources().getString(R.string.available_assets)+coinBalance+" "+coinUnitFrom);
        binding.tvAvailableAssets.setText(coinBalance + " " + coinUnitFrom);
    }

    @Override
    public void getCoinBalanceFail(Integer code, String toastMessage) {
        coinBalance = "";
        binding.tvAvailableAssets.setText("--");
    }

    @Override
    public void getPriceSuccess(String obj) {
        hideLoadingPopup();
        //兑换价格
        duiHuanPrice = obj;
        calculateCovert(binding.etFromCount.getText().toString());
    }

    @Override
    public void getPriceFail(Integer code, String toastMessage) {
        hideLoadingPopup();
        //兑换价格获取失败后 重置数据
        coinUnitTo = null;
        binding.tvToName.setText("");
    }

    private void refreshStatus() {
        binding.etFromCount.setText("");
        presenter.getCoins(getToken());
    }


    private void setFromData(String fromSymbol) {
        this.coinUnitFrom = fromSymbol;
        this.fromSymbolUrl = WonderfulUriUtils.getSymbolS3Url(fromSymbol);
        binding.tvFromName.setText(coinUnitFrom);
        Glide.with(FlashExchangeActivity.this).load(fromSymbolUrl).into(binding.ivFromLogo);
        binding.tvToName.setText("");
        binding.etFromCount.setText("");
        binding.ivToLogo.setImageResource(R.drawable.bg_f3f5f7);
        presenter.getCoinsByUnit(getToken(), coinUnitFrom);
        presenter.getCoinBalance(getToken(), coinUnitFrom);
        try {
            if (!priceMap.isEmpty()&&priceMap.containsKey(fromSymbol)){
                this.fromPrice = priceMap.get(fromSymbol);
            }
        }catch (Exception ex){
            ex.printStackTrace();
        }
    }

    private void setToData(String toSymbol) {
        this.coinUnitTo = toSymbol;
        this.toSymbolUrl = WonderfulUriUtils.getSymbolS3Url(toSymbol);
        binding.tvToName.setText(coinUnitTo);
        Glide.with(FlashExchangeActivity.this).load(toSymbolUrl).into(binding.ivToLogo);
        displayLoadingPopup();
        presenter.getPrice(getToken(), coinUnitFrom, coinUnitTo);
        try {
            if (!priceMap.isEmpty()&&priceMap.containsKey(toSymbol)){
                this.toPrice = priceMap.get(toSymbol);
            }
        }catch (Exception ex){
            ex.printStackTrace();
        }
    }

    private void exchangeSymbol(String fromSymbol, String toSymbol) {
        this.coinUnitFrom = fromSymbol;
        this.fromSymbolUrl = WonderfulUriUtils.getSymbolS3Url(fromSymbol);
        binding.tvFromName.setText(coinUnitFrom);
        Glide.with(FlashExchangeActivity.this).load(fromSymbolUrl).into(binding.ivFromLogo);
        presenter.getCoinBalance(getToken(), coinUnitFrom);


        this.coinUnitTo = toSymbol;
        this.toSymbolUrl = WonderfulUriUtils.getSymbolS3Url(toSymbol);
        binding.tvToName.setText(coinUnitTo);
        Glide.with(FlashExchangeActivity.this).load(toSymbolUrl).into(binding.ivToLogo);

        this.duiHuanPrice = WonderfulMathUtils.getDivideBigDecimal("1",this.duiHuanPrice);
        binding.etFromCount.setText("");

        try {
            this.fromPrice = priceMap.get(fromSymbol);
            this.toPrice = priceMap.get(toSymbol);
        }catch (Exception ex){
            ex.printStackTrace();
        }

    }

    private void calculateCovert(String fromAmount) {
        String fromU =  WonderfulMathUtils.getMultiplyBigDecimal(fromAmount,String.valueOf(fromPrice),4);
        binding.tvFromCovertValue.setText("$"+WonderfulMathUtils.formatAmount(fromU));
        if (!TextUtils.isEmpty(coinUnitTo)){
            String covertAmount = WonderfulMathUtils.getMultiplyBigDecimal(fromAmount, this.duiHuanPrice, 8);
            binding.tvToCount.setText(covertAmount);
            String toU  =  WonderfulMathUtils.getMultiplyBigDecimal(covertAmount,String.valueOf(toPrice),4);
            binding.tvToCovertValue.setText("$"+WonderfulMathUtils.formatAmount(toU));
        }else{
            binding.tvToCount.setText("");
            binding.tvToCovertValue.setText("$0");
        }

    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(MessageEvent event) {
        if (event.getEventType() == EventBusMsgType.EVENT_REFRESH_DUIHUAN_PAGE) {
            //刷新状态
            refreshStatus();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    private void getAssetPrice(){
        WonderfulOkhttpUtils.get().url(UrlFactory.getAssetsPrice()).addHeader("x-auth-token", getToken()).build().execute(new StringCallback() {
            @Override
            public void onError(Request request, Exception e) {
                super.onError(request, e);
                LogUtil.printE("getAssetsPrice==>"+e.getMessage());
            }

            @Override
            public void onResponse(String response) {
                LogUtil.printE("getAssetsPrice==>" + response);
                try {
                    JSONObject object = new JSONObject(response);
                    if (object.optInt("code") == 0) {
                        JsonObject jsonObject = new JsonParser().parse(response).getAsJsonObject();
                        JsonArray array = jsonObject.getAsJsonArray("data").getAsJsonArray();
                        List<SymbolPrice> objs = gson.fromJson(array, new TypeToken<List<SymbolPrice>>() {}.getType());
                        if (null==priceMap){
                            priceMap = new HashMap<>();
                        }
                        for (SymbolPrice symbolPrice:objs){
                            priceMap.put(symbolPrice.getName(),symbolPrice.getUsdRate());
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }

}