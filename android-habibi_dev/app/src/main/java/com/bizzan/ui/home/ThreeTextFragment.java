package com.bizzan.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bizzan.R;
import com.bizzan.adapter.SellAdapter;
import com.bizzan.adapter.TrustCurrentAdapter;
import com.bizzan.adapter.TrustHistoryAdapter;
import com.bizzan.app.MyApplication;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseTransFragment;
import com.bizzan.customview.TradeSelectPopup;
import com.bizzan.databinding.FrgmentTextThreeBinding;
import com.bizzan.entity.Currency;
import com.bizzan.entity.EntrustHistory;
import com.bizzan.entity.Exchange;
import com.bizzan.entity.Favorite;
import com.bizzan.entity.Money;
import com.bizzan.entity.TextItems;
import com.bizzan.serivce.SocketMessage;
import com.bizzan.serivce.SocketResponse;
import com.bizzan.socket.ISocket;
import com.bizzan.ui.dialog.BBConfirmDialogFragment;
import com.bizzan.ui.dialog.EntrustOperateDialogFragment;
import com.bizzan.ui.dialog.TradeTypeDialog;
import com.bizzan.ui.entrust.TrustListActivity;
import com.bizzan.ui.exchange.FlashExchangeActivity;
import com.bizzan.ui.home.presenter.ThreeTextImpl;
import com.bizzan.ui.kline.KlineActivity;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.utils.IMyTextChange;
import com.bizzan.utils.LoadDialog;
import com.bizzan.utils.LogUtil;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulMathUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.xw.repo.BubbleSeekBar;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import okhttp3.Request;

/**
 * @author: wuzongjie
 * time  : 2018/4/17 0017 15:20
 */


public class ThreeTextFragment extends BaseTransFragment implements com.bizzan.ui.home.MainContract.ThreeView, RadioGroup.OnCheckedChangeListener, IThreeTextContract.View, View.OnClickListener {
    public static final String TAG = ThreeTextFragment.class.getSimpleName();

    private FrgmentTextThreeBinding binding;

    private String maichu;
    int pageSize = 5;
    int currentPage = 1;
    int historyPage = 1;
    int startPage = 1;
    private List<Currency> currencies = new ArrayList<>();
    private Currency currency;
    private List<Exchange> mOne = new ArrayList<>();
    private List<Exchange> mTow = new ArrayList<>();
    private SellAdapter mOneAdapter; // 买入适配器
    private SellAdapter mTwoAdapter; // 卖出适配器
    private IThreeTextContract.Presenter mPresenter;
    private int oneAccuracy = 2; // 价格
    private int twoAccuracy = 2; // 数量
    private String oldSymbol; // 上个订阅的币种
    private Boolean isSeekBar = false; // 上个订阅的币种
    private boolean isFace = false;
    String buttonTextBuy = "";
    String buttonTextSell = "";
    private MainContract.ThreePresenter presenter;
    private TradeTypeDialog typeDialog;
    private List<Currency> currencyListAll = new ArrayList<>();
    private TradeSelectPopup tradeSelectPopup;


    public ThreeTextFragment() {
    }

    @Override
    public void getAccuracy(final int one, final int two) {
        twoAccuracy = one; // 数量
        oneAccuracy = two; // 价格
        if (mOneAdapter == null || mTwoAdapter == null) {
            return;
        }
        mOneAdapter.setText(new SellAdapter.myText() {
            @Override
            public int one() {
                return one;
            }

            @Override
            public int two() {
                return two;
            }
        });
        mOneAdapter.notifyDataSetChanged();
        mTwoAdapter.setText(new SellAdapter.myText() {
            @Override
            public int one() {
                return one;
            }

            @Override
            public int two() {
                return two;
            }
        });
        mTwoAdapter.notifyDataSetChanged();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.frgment_text_three;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FrgmentTextThreeBinding.bind(rootView);
        binding.tvCurrentTrust.setSelected(true);
        if (mPresenter == null) {
            mPresenter = new ThreeTextImpl(this);
        }
        mPresenter.allCurrency();
        // 打开左侧的滑动
        binding.ibOpen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((MainActivity) getActivity()).show_coins();
                ((MainActivity) getActivity()).getDlRoot().openDrawer(Gravity.LEFT);
            }
        });
        for (int i = 0; i < 5; i++) {
            mOne.add(new Exchange(5 - i, "--", "--"));
            mTow.add(new Exchange(i, "--", "--"));
        }
        final LinkedList<CharSequence> linkedList = new LinkedList<>(Arrays.asList(getActivity().getResources().getTextArray(R.array.text_type)));
        binding.niceSpinner.attachDataSource(linkedList);
        binding.niceSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                setTradeType(i);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        binding.tvTitle.setOnClickListener(this);
        binding.textToAll.setOnClickListener(this);
        binding.mRadioGroup.setOnCheckedChangeListener(this);
        binding.includeLayoutTextOne.mOneAdd.setOnClickListener(this);
        binding.includeLayoutTextOne.mOneSum.setOnClickListener(this);
        binding.includeLayoutTextTwo.mTwoAdd.setOnClickListener(this);
        binding.includeLayoutTextTwo.mTwoSub.setOnClickListener(this);
        binding.includeLayoutTextOne.btnOneBuy.setOnClickListener(this);
        binding.includeLayoutTextTwo.btnTwoPost.setOnClickListener(this);
        binding.ibMessage.setOnClickListener(this);
        binding.btnToLogin.setOnClickListener(this);
        binding.llCurrentTrust.setOnClickListener(this);
        binding.llHistoryTrust.setOnClickListener(this);
        binding.tvFlashExchange.setOnClickListener(this);
        binding.layTradeType.setOnClickListener(this);
        //iv_check_box_one.setOnClickListener(this);
        //iv_check_box_two.setOnClickListener(this);
        // 买入价格的变化
        binding.includeLayoutTextOne.mOnePrice.addTextChangedListener(new IMyTextChange() {
            @Override
            public void afterTextChanged(Editable editable) {
                super.afterTextChanged(editable);
                if (currency == null) return;
                try {
                    mOneTextPrice = Double.valueOf(binding.includeLayoutTextOne.mOnePrice.getText().toString());
                } catch (Exception e) {
                    mOneTextPrice = 0;
                }
                if (type.equals("LIMIT_PRICE")) { // 限价
                    if ("CNY".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                        mOneMyText = mOneText * mOneTextPrice;
                        binding.includeLayoutTextOne.mTvOneBuy.setText(String.valueOf("≈" + WonderfulMathUtils.getRundNumber(mOneTextPrice * 1,
                                2, null) + "CNY"));
                    } else {
                        mOneMyText = mOneText * mOneTextPrice * MainActivity.rate;
                        binding.includeLayoutTextOne.mTvOneBuy.setText(String.valueOf("≈" + WonderfulMathUtils.getRundNumber(mOneTextPrice * 1 * MainActivity.rate * currency.getBaseUsdRate(),
                                2, null) + "CNY"));
                    }
                    if (!TextUtils.isEmpty(binding.includeLayoutTextOne.mOneTCP.getText())) {
                        binding.includeLayoutTextOne.mOneDeal.setText(String.valueOf(WonderfulMathUtils.getRundNumber(mul(mOneTextPrice * mOneText, 1), 5, null)
                                + " " + currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length())));
                    }
                }
                String temp = editable.toString();
                int posDot = temp.indexOf(".");
                if (posDot <= 0) return;
                if (temp.length() - (posDot + 1) > oneAccuracy) {
                    editable.delete(posDot + 1 + oneAccuracy, posDot + 2 + oneAccuracy);
                }
            }
        });

        // 卖出价格的变化
        binding.includeLayoutTextTwo.mTwoPrice.addTextChangedListener(new IMyTextChange() {
            @Override
            public void afterTextChanged(Editable editable) {
                super.afterTextChanged(editable);
                if (currency == null) return;
                try {
                    mTwoTextPrice = Double.valueOf(binding.includeLayoutTextTwo.mTwoPrice.getText().toString());

                } catch (Exception e) {
                    mTwoTextPrice = 0;
                }
                if (type.equals("LIMIT_PRICE")) {
                    if ("CNY".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                        binding.includeLayoutTextTwo.mTvTwoBuy.setText(String.valueOf("≈" + WonderfulMathUtils.getRundNumber(mTwoTextPrice * 1,
                                2, null) + "CNY"));
                        mTwoMyText = mTwoText * mTwoTextPrice;
                    } else {
                        binding.includeLayoutTextTwo.mTvTwoBuy.setText(String.valueOf("≈" + WonderfulMathUtils.getRundNumber(mTwoTextPrice * 1 * MainActivity.rate * currency.getBaseUsdRate(),
                                2, null) + "CNY"));
                        mTwoMyText = mTwoText * mTwoTextPrice * MainActivity.rate;
                    }
                    if (!TextUtils.isEmpty(binding.includeLayoutTextTwo.mTwoTCP.getText())) {
                        binding.includeLayoutTextTwo.mTwoDeal.setText(String.valueOf(WonderfulMathUtils.getRundNumber(mul(mTwoText * mTwoTextPrice, 1), 5, null) + " " +
                                currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length())));
                    }
                }
                String temp = editable.toString();
                int posDot = temp.indexOf(".");
                if (posDot <= 0) return;
                if (temp.length() - (posDot + 1) > oneAccuracy) {
                    editable.delete(posDot + 1 + oneAccuracy, posDot + 2 + oneAccuracy);
                }
            }
        });
        // 买入数量的变化
        binding.includeLayoutTextOne.mOneTCP.addTextChangedListener(new IMyTextChange() {
            @Override
            public void afterTextChanged(Editable editable) {
                super.afterTextChanged(editable);
                if (currency == null) return;
                try {
                    if (TextUtils.isEmpty(binding.includeLayoutTextOne.mOneTCP.getText().toString().trim())) {
                        binding.includeLayoutTextOne.textOneKaishi.setText("0");
                    } else {
                        mOneText = Double.valueOf(binding.includeLayoutTextOne.mOneTCP.getText().toString());
                        if (mOneText <= 0) {
                            binding.includeLayoutTextOne.textOneKaishi.setText("0.00");
                        } else {
                            binding.includeLayoutTextOne.textOneKaishi.setText(binding.includeLayoutTextOne.mOneTCP.getText().toString());
                        }
                    }

                } catch (Exception e) {
                    mOneText = 0;
                }
                if (type.equals("LIMIT_PRICE")) { // 限价
                    if ("CNY".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                        mOneMyText = mOneText * mOneTextPrice * currency.getBaseUsdRate();
                    } else {
                        mOneMyText = mOneText * mOneTextPrice * MainActivity.rate * currency.getBaseUsdRate();
                    }
                    binding.includeLayoutTextOne.mOneDeal.setText(String.valueOf(WonderfulMathUtils.getRundNumber(mul(mOneTextPrice * mOneText, 1), 5, null)
                            + " " + currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length())));
                    if (!WonderfulStringUtils.isEmpty(binding.includeLayoutTextOne.mOneTCP.getText().toString()) && !WonderfulStringUtils.isEmpty(binding.includeLayoutTextOne.mOnePrice.getText().toString()) && binding.includeLayoutTextOne.mOneTCP.isFocused()) {
                        try {
                            Double d = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance, 5, null)) / Double.valueOf(binding.includeLayoutTextOne.mOnePrice.getText().toString());
                            Double d2 = Double.valueOf(binding.includeLayoutTextOne.mOneTCP.getText().toString());
                            Float aFloat = Float.valueOf(WonderfulMathUtils.getRundNumber(d2 / d, 2, null)) * 100;
                            if (aFloat < 0) {
                                aFloat = 0f;
                            }
                            isSeekBar = false;
                            if (aFloat > 100) {
                                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_big_buy) + "");
                            }
                            binding.includeLayoutTextOne.mOneSeekBar.setProgress(aFloat >= 100 ? 100 : aFloat);
                            binding.includeLayoutTextOne.textOneJieshu.setText(binding.includeLayoutTextOne.mOneSeekBar.getProgress() + "%");
                        } catch (Exception e) {

                        }

                    }
                } else {
                    binding.includeLayoutTextOne.mOneDeal.setText(String.valueOf("--"));
                    if (!WonderfulStringUtils.isEmpty(binding.includeLayoutTextOne.mOneTCP.getText().toString())) {
                        try {
                            Double d = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance, 5, null));
                            Double d2 = Double.valueOf(binding.includeLayoutTextOne.mOneTCP.getText().toString());
                            Float aFloat = Float.valueOf(WonderfulMathUtils.getRundNumber(d2 / d, 2, null)) * 100;
                            if (aFloat < 0) {
                                aFloat = 0f;
                            }
                            isSeekBar = false;
                            binding.includeLayoutTextOne.mOneSeekBar.setProgress(aFloat >= 100 ? 100 : aFloat);
                            binding.includeLayoutTextOne.textOneJieshu.setText(binding.includeLayoutTextOne.mOneSeekBar.getProgress() + "%");
                        } catch (Exception e) {

                        }

                    }
                }
                String temp = editable.toString();
                int posDot = temp.indexOf(".");
                if (posDot <= 0) return;
                if (temp.length() - (posDot + 1) > twoAccuracy) {
                    editable.delete(posDot + 1 + twoAccuracy, posDot + 2 + twoAccuracy);
                }
            }
        });

        //mOneSeekBar.requestFocus();
        binding.includeLayoutTextOne.mOneSeekBar.setOnProgressChangedListener(new BubbleSeekBar.OnProgressChangedListener() {
            @Override
            public void onProgressChanged(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat, boolean fromUser) {
//                WonderfulLogUtils.logi("ThreeTextFragment", "    onProgressChanged");
            }

            @Override
            public void getProgressOnActionUp(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat) {
                isSeekBar = true;
                if (currency != null) {
                    if (type.equals("LIMIT_PRICE")) {
                        if (!binding.includeLayoutTextOne.mOneTextType.getText().equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                            if (!WonderfulStringUtils.isEmpty(binding.includeLayoutTextOne.mOnePrice.getText().toString()) && isSeekBar) {
                                try {
                                    Double aDouble = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance, 5, null));
                                    aDouble = Double.valueOf(new BigDecimal(aDouble).setScale(5, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString());
                                    Double d = aDouble / Double.valueOf(binding.includeLayoutTextOne.mOnePrice.getText().toString());
                                    d = Double.valueOf(new BigDecimal(d).setScale(twoAccuracy, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString());
                                    if (aDouble <= 0) {
                                        return;
                                    }


                                    String s = WonderfulMathUtils.getRundNumber(d * progress / 100.3, twoAccuracy, null);
                                    if (twoAccuracy == 0) {
                                        s = s.substring(0, s.length() - 1);
                                        binding.includeLayoutTextOne.mOneTCP.setText(s);
                                    } else {
                                        binding.includeLayoutTextOne.mOneTCP.setText("" + new BigDecimal(d * progress / 100.5).setScale(twoAccuracy, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString());
                                    }
                                    binding.includeLayoutTextOne.mOneSeekBar.setProgress(progress);

                                    binding.includeLayoutTextOne.textOneJieshu.setText(progress + "%");
                                    WonderfulLogUtils.logi("ThreeTextFragment", "限价dddd3333   " + progress);
                                    WonderfulLogUtils.logi("ThreeTextFragment", "限价dddd3333   " + Double.valueOf(new BigDecimal(d * progress / 100.5).setScale(twoAccuracy, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString()));
                                } catch (Exception e) {

                                }

                            } else {
                                try {
                                    Double d = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance, 5, null));
                                    d = Double.valueOf(new BigDecimal(d).setScale(twoAccuracy, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString());
                                    binding.includeLayoutTextOne.mOneTCP.setText(new BigDecimal(d * progress / 100.5).setScale(twoAccuracy, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString() + "");
                                    binding.includeLayoutTextOne.textOneJieshu.setText(progress + "%");
                                    WonderfulLogUtils.logi("ThreeTextFragment", "限价dddd4444   " + String.valueOf(d));
                                } catch (Exception e) {

                                }

                            }
                        }
                    } else {
                        try {
                            Double d = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance, 5, null));
                            d = Double.valueOf(new BigDecimal(d).setScale(twoAccuracy, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString());
                            binding.includeLayoutTextOne.mOneTCP.setText(new BigDecimal(d * progress / 100.5).setScale(twoAccuracy, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString() + "");
                            binding.includeLayoutTextOne.textOneJieshu.setText(progress + "%");
                        } catch (Exception e) {

                        }

                        WonderfulLogUtils.logi("ThreeTextFragment", "    市价ddddd6666");
                    }
                    WonderfulLogUtils.logi("ThreeTextFragment", " currency != null");
                }
                WonderfulLogUtils.logi("ThreeTextFragment", "    getProgressOnActionUp");
            }

            @Override
            public void getProgressOnFinally(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat, boolean fromUser) {
//                WonderfulLogUtils.logi("ThreeTextFragment", "    getProgressOnFinally");
                //super.getProgressOnFinally(bubbleSeekBar, progress, progressFloat);
                /*if (currency != null) {
                    if (!WonderfulStringUtils.isEmpty(mOnePriceEdit.getText().toString()) && mOneSeekBar.isFocused()) {
                        if (!mOneTextType.getText().equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                            Double aDouble = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance, 5, null));
                            Double d = aDouble / Double.valueOf(mOnePriceEdit.getText().toString());
                            String s = WonderfulMathUtils.getRundNumber(d * progress / 100, 4, null);
                            mOneTcpEdit.setText(s);
                            WonderfulLogUtils.logi("ThreeTextFragment", "dddd3333   " +String.valueOf(d));
                        }else {
                            Double d = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance, 5, null));
                            mOneTcpEdit.setText(WonderfulMathUtils.getRundNumber(d * progress / 100, 4, null));
                            WonderfulLogUtils.logi("ThreeTextFragment", "dddd4444   " +String.valueOf(d));
                        }
                    }
                }*/
            }
        });

        // 卖出数量的变化
        binding.includeLayoutTextTwo.mTwoTCP.addTextChangedListener(new IMyTextChange() {
            @Override
            public void afterTextChanged(Editable editable) {
                super.afterTextChanged(editable);
                if (currency == null) return;
                try {
                    if (TextUtils.isEmpty(binding.includeLayoutTextTwo.mTwoTCP.getText().toString().trim())) {
                        binding.includeLayoutTextTwo.textTwoKaishi.setText("0");
                    } else {
                        mTwoText = Double.valueOf(binding.includeLayoutTextTwo.mTwoTCP.getText().toString());
                        if (mTwoText <= 0) {
                            binding.includeLayoutTextTwo.textTwoKaishi.setText("0.0");
                        } else {
                            binding.includeLayoutTextTwo.textTwoKaishi.setText(binding.includeLayoutTextTwo.mTwoTCP.getText().toString());
                        }
                    }
                } catch (Exception e) {
                    mTwoText = 0;
                }
                if (type.equals("LIMIT_PRICE")) {
                    if ("CNY".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                        mTwoMyText = mTwoText * mTwoTextPrice * currency.getBaseUsdRate();
                    } else {
                        mTwoMyText = mTwoText * mTwoTextPrice * MainActivity.rate * currency.getBaseUsdRate();
                    }
                    binding.includeLayoutTextTwo.mTwoDeal.setText(String.valueOf(WonderfulMathUtils.getRundNumber(mul(mTwoText * mTwoTextPrice, 1), 5, null)
                            +" "+currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length())));
                    if (!WonderfulStringUtils.isEmpty(binding.includeLayoutTextTwo.mTwoTCP.getText().toString()) && !WonderfulStringUtils.isEmpty(binding.includeLayoutTextTwo.mTwoPrice.getText().toString()) && binding.includeLayoutTextTwo.mTwoTCP.isFocused()) {
                        try {
                            Double d = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance, 5, null)) / Double.valueOf(binding.includeLayoutTextTwo.mTwoPrice.getText().toString());
                            Double d2 = Double.valueOf(binding.includeLayoutTextTwo.mTwoTCP.getText().toString());
//                            Float aFloat = Float.valueOf(WonderfulMathUtils.getRundNumber(d2 / d, 2, null)) * 100;
                            double v = Double.valueOf(new BigDecimal(d2).toPlainString().toString()) / Double.valueOf(new BigDecimal(maichu).toPlainString().toString());
                            Float aFloat = Float.valueOf(new BigDecimal(v).setScale(2, BigDecimal.ROUND_DOWN).toPlainString().toString()) * 100;
                            //String.valueOf(WonderfulMathUtils.getRundNumber(obj.getData().getBalance(), 8, null)
                            WonderfulLogUtils.logi("miao1", "aFloat:" + new BigDecimal(maichu).toPlainString().toString());
                            WonderfulLogUtils.logi("miao1", "aFloat2:" + new BigDecimal(v).setScale(2, BigDecimal.ROUND_DOWN).toPlainString().toString());
                            if (aFloat < 0) {
                                aFloat = 0f;
                            } else if (aFloat > 100) {
                                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_big_buy) + "");
                                aFloat = 100f;
                            }
                            isSeekBar = false;
                            binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(aFloat);
                            binding.includeLayoutTextTwo.textTwoJieshu.setText(binding.includeLayoutTextTwo.mTwoSeekBar.getProgress() + "%");
                            WonderfulLogUtils.logi("miao1", "mTwoSeekBar:" + binding.includeLayoutTextTwo.mTwoSeekBar.getProgress());
                        } catch (Exception e) {

                        }

                    }
                } else {
                    binding.includeLayoutTextTwo.mTwoDeal.setText(String.valueOf("--"));
                    if (!WonderfulStringUtils.isEmpty(binding.includeLayoutTextTwo.mTwoTCP.getText().toString())) {
                        try {
                            Double d = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance, 5, null));
                            Double d2 = Double.valueOf(binding.includeLayoutTextTwo.mTwoTCP.getText().toString());
                            Float aFloat = Float.valueOf(WonderfulMathUtils.getRundNumber(d2 / d, 2, null)) * 100;
                            if (aFloat < 0) {
                                aFloat = 0f;
                            }
                            isSeekBar = false;
                            binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(aFloat >= 100 ? 100 : aFloat);
                        } catch (Exception e) {

                        }

                    }
                }
                String temp = editable.toString();
                int posDot = temp.indexOf(".");
                if (posDot <= 0) return;
                if (temp.length() - (posDot + 1) > twoAccuracy) {
                    editable.delete(posDot + 1 + twoAccuracy, posDot + 2 + twoAccuracy);
                }
            }
        });

        binding.includeLayoutTextTwo.mTwoSeekBar.setOnProgressChangedListener(new BubbleSeekBar.OnProgressChangedListenerAdapter() {
            @Override
            public void onProgressChanged(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat, boolean fromUser) {
                WonderfulLogUtils.logi("ThreeTextFragment", "    progress" + progress);
            }

            @Override
            public void getProgressOnActionUp(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat) {
                isSeekBar = true;
                if (currency != null) {
                    if (type.equals("LIMIT_PRICE")) {
                        if (!binding.includeLayoutTextTwo.mTwoTextType.getText().equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                            if (!WonderfulStringUtils.isEmpty(binding.includeLayoutTextTwo.mTwoPrice.getText().toString()) && isSeekBar) {
                                try {
                                    Double aDouble = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance2, 5, null));
                                    Double d = aDouble / Double.valueOf(binding.includeLayoutTextTwo.mTwoPrice.getText().toString());
                                    if (aDouble <= 0) {
                                        binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(0f);
                                        return;
                                    }


                                    String s = WonderfulMathUtils.getRundNumber(aDouble * progress / 100, twoAccuracy, null);
                                    if (twoAccuracy == 0) {
                                        s = s.substring(0, s.length() - 1);
                                    }

                                    WonderfulLogUtils.logd("miao", new BigDecimal(aDouble * progress / 100).setScale(twoAccuracy, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString());
//                                    WonderfulLogUtils.logd("miao",Double.parseDouble(s.substring(0,s.indexOf(".")+twoAccuracy))+"---");
                                    binding.includeLayoutTextTwo.mTwoTCP.setText(new BigDecimal(aDouble * progress / 100).setScale(twoAccuracy, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString());
                                    binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(progress);
                                    binding.includeLayoutTextTwo.textTwoJieshu.setText(progress + "%");
                                } catch (Exception e) {

                                }
                            } else {
                                try {
                                    Double d = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance2, 5, null));
                                    binding.includeLayoutTextTwo.mTwoTCP.setText(WonderfulMathUtils.getRundNumber(d * progress / 100, twoAccuracy, null));
                                    binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(progress);
                                    binding.includeLayoutTextTwo.textTwoJieshu.setText(progress + "%");
                                } catch (Exception e) {

                                }
                            }
                        }
                    } else {
                        try {
                            Double d = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance2, 5, null));
                            binding.includeLayoutTextTwo.mTwoTCP.setText(WonderfulMathUtils.getRundNumber(d * progress / 100, twoAccuracy, null));
                            binding.includeLayoutTextTwo.textTwoJieshu.setText(progress + "%");
                            binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(progress);
                        } catch (Exception e) {

                        }


                    }

                }

            }

            @Override
            public void getProgressOnFinally(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat, boolean fromUser) {
//                WonderfulLogUtils.logi("ThreeTextFragment", "    getProgressOnFinally");
                //super.getProgressOnFinally(bubbleSeekBar, progress, progressFloat);
                /*if (currency != null) {
                    if (!WonderfulStringUtils.isEmpty(mOnePriceEdit.getText().toString()) && mOneSeekBar.isFocused()) {
                        if (!mOneTextType.getText().equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                            Double aDouble = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance, 5, null));
                            Double d = aDouble / Double.valueOf(mOnePriceEdit.getText().toString());
                            String s = WonderfulMathUtils.getRundNumber(d * progress / 100, 4, null);
                            mOneTcpEdit.setText(s);
                            WonderfulLogUtils.logi("ThreeTextFragment", "dddd3333   " +String.valueOf(d));
                        }else {
                            Double d = Double.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance, 5, null));
                            mOneTcpEdit.setText(WonderfulMathUtils.getRundNumber(d * progress / 100, 4, null));
                            WonderfulLogUtils.logi("ThreeTextFragment", "dddd4444   " +String.valueOf(d));
                        }
                    }
                }*/
            }
        });
        binding.mTvPanJia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (check == 0) {
                    binding.includeLayoutTextOne.mOnePrice.setText(binding.mTvPanJia.getText());
                } else {
                    binding.includeLayoutTextTwo.mTwoPrice.setText(binding.mTvPanJia.getText());
                }
            }
        });

        binding.ivCollect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MainActivity.isAgain = true;
                if (isFace) { // 已经收藏 则删除
                    delete(SharedPreferenceInstance.getInstance().getTOKEN(), currency.getSymbol());
                } else {
                    if (MyApplication.getApp().isConnect()) {
                        getCollect(SharedPreferenceInstance.getInstance().getTOKEN(), currency.getSymbol());
                    } else {

                    }

                }
            }
        });
        binding.mTabOne.setSelected(true);
        initRecyclerView();
        initPlate();
    }

    private List<EntrustHistory> mCurrentData = new ArrayList<>();
    private List<EntrustHistory> mHistoryData = new ArrayList<>();
    TrustCurrentAdapter trustCurrentAdapter = new TrustCurrentAdapter(mCurrentData);
    TrustHistoryAdapter trustHistoryAdapter = new TrustHistoryAdapter(mHistoryData);

    private void initRecyclerView() {
        binding.recyclerThree.setLayoutManager(new LinearLayoutManager(getActivity()));
        binding.recyclerThree.setAdapter(trustCurrentAdapter);
        binding.recyclerThree.setNestedScrollingEnabled(false);
        trustCurrentAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                showBottomFragment((EntrustHistory) adapter.getData().get(position));
            }
        });

    }

    private boolean addFace(String symbol) {
        for (Favorite favorite : MainActivity.mFavorte) {
            if (symbol.equals(favorite.getSymbol())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 删除收藏
     *
     * @param token
     * @param symbol
     */
    private void delete(String token, String symbol) {
        if (!MyApplication.getApp().isLogin()) {
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            return;
        }
        showDialog();
        WonderfulOkhttpUtils.post().url(UrlFactory.getDeleteUrl()).addHeader("x-auth-token", token)
                .addParams("symbol", symbol).build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        hideDialog();
                        WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_cancel_fail) + "");
                    }

                    @Override
                    public void onResponse(String response) {
                        hideDialog();
                        try {
                            JSONObject object = new JSONObject(response);
                            if (object.optInt("code") == 0) {
                                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_cancel_success) + "");
                                isFace = false;
                                binding.ivCollect.setSelected(isFace);
                                ((MainActivity) getmActivity()).Find();
                            } else {
                                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_cancel_fail) + "");
                            }
                        } catch (JSONException e) {
                            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_cancel_fail) + "");
                        }
                    }
                });
    }

    /**
     * 添加收藏
     *
     * @param token
     * @param symbol
     */
    private void getCollect(String token, String symbol) {
        if (!MyApplication.getApp().isLogin()) {
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            return;
        }
        showDialog();
        WonderfulOkhttpUtils.post().url(UrlFactory.getAddUrl()).addHeader("x-auth-token", token)
                .addParams("symbol", symbol).build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        hideDialog();
                        WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_add_fail) + "");
                    }

                    @Override
                    public void onResponse(String response) {
                        hideDialog();
                        try {
                            JSONObject object = new JSONObject(response);
                            WonderfulLogUtils.logi("jiejie", "  getCollect  " + response);
                            if (object.optInt("code") == 0) {
                                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_add_success) + "");
                                isFace = true;
                                binding.ivCollect.setSelected(isFace);
                                ((MainActivity) getmActivity()).Find();
                            } else {
                                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_add_fail) + "");
                            }
                        } catch (JSONException e) {
                            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_add_fail) + "");
                        }
                    }
                });
    }


    private void setPriceNull() {
        binding.includeLayoutTextOne.mOnePrice.setText(null);
        binding.includeLayoutTextTwo.mTwoPrice.setText(null);
        binding.includeLayoutTextOne.mOneTCP.setText(null);
        binding.includeLayoutTextTwo.mTwoTCP.setText(null);
        this.mOne.clear();
        this.mTow.clear();
        for (int i = 0; i < 5; i++) {
            mOne.add(new Exchange(5 - i, "--", "--"));
            mTow.add(new Exchange(i, "--", "--"));
        }
        mOneAdapter.setList(mOne);
        mOneAdapter.notifyDataSetChanged();

        mTwoAdapter.setList(mTow);
        mTwoAdapter.notifyDataSetChanged();
    }

    double mOneText, mTwoText, mOneTextPrice, mTwoTextPrice, mOneMyText, mTwoMyText;

    @Override
    protected void obtainData() {
        binding.recyclerOne.setLayoutManager(new LinearLayoutManager(getActivity()));
        binding.recyclerTwo.setLayoutManager(new LinearLayoutManager(getActivity()));
        mOneAdapter = new SellAdapter(mOne, 0);
        mTwoAdapter = new SellAdapter(mTow, 1);
        binding.recyclerOne.setAdapter(mOneAdapter);
        binding.recyclerTwo.setAdapter(mTwoAdapter);
        mOneAdapter.setOnItemClickListener(listenerOne);
        mTwoAdapter.setOnItemClickListener(listenerTwo);
    }

    // 第一个Item的点击事件
    BaseQuickAdapter.OnItemClickListener listenerOne = new BaseQuickAdapter.OnItemClickListener() {
        @Override
        public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
            Exchange e = (Exchange) adapter.getData().get(position);
            if (type.equals("LIMIT_PRICE")) {
                if (!"--".equals(e.getPrice())) {
                    if (check == 0) {
                        binding.includeLayoutTextOne.mOnePrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                    } else {
                        binding.includeLayoutTextTwo.mTwoPrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                    }
                }
            }
        }
    };
    // 第二个Item的点击事件
    BaseQuickAdapter.OnItemClickListener listenerTwo = new BaseQuickAdapter.OnItemClickListener() {
        @Override
        public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
            Exchange e = (Exchange) adapter.getData().get(position);
            if (type.equals("LIMIT_PRICE")) {
                if (!"--".equals(e.getPrice())) {
                    if (check == 0) {
                        binding.includeLayoutTextOne.mOnePrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                    } else {
                        binding.includeLayoutTextTwo.mTwoPrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                    }
                }
            }
        }
    };

    private void showBottomFragment(EntrustHistory entrust) {
        EntrustOperateDialogFragment entrustOperateFragment =
                EntrustOperateDialogFragment.getInstance(entrust);
        entrustOperateFragment.show(getActivity().getSupportFragmentManager(), "bottom");
        entrustOperateFragment.setCallback(new EntrustOperateDialogFragment.OperateCallback() {
            @Override
            public void cancleOrder(String orderId) {
                // 撤消
                if (mPresenter != null) {
                    displayLoadingPopup();
                    mPresenter.getCancelEntrust(SharedPreferenceInstance.getInstance().getTOKEN(), orderId);
                }
            }
        });
    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        if (MyApplication.getApp().isLogin() && TextUtils.isEmpty(SharedPreferenceInstance.getInstance().getTOKEN())) {
            MyApplication.getApp().loginAgain(this);
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_login_disabled) + "");
            return;
        }
        // 获取盘口的信息
        if (this.currency != null && !TextUtils.isEmpty(SharedPreferenceInstance.getInstance().getTOKEN())) {
            mPresenter.getExchange(currency.getSymbol());
            Log.i("Three", "获取钱包");
            mPresenter.getWallet(1, SharedPreferenceInstance.getInstance().getTOKEN(), this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
            mPresenter.getWallet(2, SharedPreferenceInstance.getInstance().getTOKEN(), currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()));
        }
        if (!MyApplication.getApp().isLogin()) {
            binding.btnToLogin.setVisibility(View.VISIBLE);
            //vpTrust.setVisibility(View.GONE);
            binding.recyclerThree.setVisibility(View.GONE);
            binding.mTvThree.setVisibility(View.GONE);
            SharedPreferenceInstance.getInstance().saveaToken("");
            SharedPreferenceInstance.getInstance().saveTOKEN("");
            binding.includeLayoutTextTwo.mTwoYuE.setText("0.000000");
            binding.includeLayoutTextOne.mOneYuE.setText("0.000000");
        } else {
            System.out.println("currency:" + this.currency);
            if (MyApplication.getApp().isLogin() && this.currency != null) {
                currentPage = startPage;
                historyPage = startPage;
                setCurrentSelected();
//                mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), startPage, pageSize, this.currency.getSymbol(), "", "", "", "");
//                mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), startPage, pageSize, this.currency.getSymbol(), "", "", "", "");
            } else {
                SharedPreferenceInstance.getInstance().saveaToken("");
                SharedPreferenceInstance.getInstance().saveTOKEN("");
            }
        }
        if (currency != null) {
            isFace = addFace(this.currency.getSymbol());
            binding.ivCollect.setSelected(isFace);
            String format = new DecimalFormat("#0.00000000").format(currency.getClose());
            BigDecimal bg = new BigDecimal(format);
            String v = bg.setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
            binding.includeLayoutTextOne.mOnePrice.setText(v);
            binding.includeLayoutTextTwo.mTwoPrice.setText(v);
            binding.tvTitle.setText(this.currency.getSymbol());
            binding.textTitleAmount.setText(getActivity().getResources().getText(R.string.number) + "\n" + "(" + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")) + ")");
            binding.textTitlePrice.setText(getActivity().getResources().getText(R.string.price) + "\n" + "(" + this.currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1) + ")");
            if ("LIMIT_PRICE".equals(type))
                binding.includeLayoutTextOne.mOneTextType.setText(this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
            binding.includeLayoutTextTwo.mTwoTextType.setText(this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
            buttonTextBuy = String.valueOf(getActivity().getResources().getText(R.string.text_buy) + "(" + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")) + ")");
            buttonTextSell = String.valueOf(getActivity().getResources().getText(R.string.text_sale) + "(" + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")) + ")");
            binding.includeLayoutTextOne.btnOneBuy.setText(buttonTextBuy);
            binding.includeLayoutTextTwo.btnTwoPost.setText(buttonTextSell);
        }
        if (currency != null) {
            String format = new DecimalFormat("#0.00000000").format(currency.getClose());

            BigDecimal bg = new BigDecimal(format);
            String v = bg.setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
            binding.mTvPanJia.setText(String.valueOf(v));
        }
        if (currency != null) {
            binding.mTvPanJia.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) :
                    ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
        }
        if (currency != null) {
            if ("CNY".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                binding.mTvMoney.setText(String.valueOf("≈ " + WonderfulMathUtils.getRundNumber(currency.getClose() * 1 * currency.getBaseUsdRate(),
                        2, null) + " CNY"));
            } else {
                binding.mTvMoney.setText(String.valueOf("≈ " + WonderfulMathUtils.getRundNumber(currency.getClose() * MainActivity.rate * currency.getBaseUsdRate(),
                        2, null) + " CNY"));
            }
        }
    }


    private double mul(double num1, double num2) {
        BigDecimal b1 = new BigDecimal(num1);
        BigDecimal b2 = new BigDecimal(num2);
        return b1.multiply(b2).doubleValue();
    }

    private JSONObject buildGetBodyJson(String symbol) {
        JSONObject obj = new JSONObject();
//        Log.i("miao","TCP："+symbol);
        try {
            obj.put("symbol", symbol);
            return obj;
        } catch (Exception ex) {
            return null;
        }
    }

    private JSONObject buildGetBodyJson(String symbol, int id) {
        JSONObject obj = new JSONObject();
        try {
            obj.put("symbol", symbol);
            obj.put("uid", id);
            return obj;
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 这里开始订阅某个币盘口的信息
     */
    private void startTCP(String symbol, int id) {
        if (id == 0) {
            // 不需要iD
            EventBus.getDefault().post(new SocketMessage(0, ISocket.CMD.SUBSCRIBE_EXCHANGE_TRADE,
                    buildGetBodyJson(symbol).toString().getBytes()));
        } else {
            // 需要ID
            EventBus.getDefault().post(new SocketMessage(0, ISocket.CMD.SUBSCRIBE_EXCHANGE_TRADE,
                    buildGetBodyJson(symbol, id).toString().getBytes()));
        }
        oldSymbol = symbol;
    }

    /**
     * 这里取消某个币盘口的信息
     */
    private void stop(String symbol, int id) {
        if (id == 0) {
            EventBus.getDefault().post(new SocketMessage(0, ISocket.CMD.UNSUBSCRIBE_EXCHANGE_TRADE,
                    buildGetBodyJson(symbol).toString().getBytes()));
        } else {
            EventBus.getDefault().post(new SocketMessage(0, ISocket.CMD.UNSUBSCRIBE_EXCHANGE_TRADE,
                    buildGetBodyJson(symbol, id).toString().getBytes()));
        }

    }

    @Override
    protected String getmTag() {
        return TAG;
    }


    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(getActivity(), binding.llTitle);
            isSetTitle = true;
        }
    }

    /**
     * 这个是从主界面(左滑动栏目)来的，表示选择了某个币种
     */
    public void resetSymbol(Currency currency) {
        this.currency = currency;
        Log.i("Three", "执行函数：resetSymbol" + this.currency.getSymbol());
        if (this.currency != null) {
            setCurrentSelected();
            binding.includeLayoutTextOne.textOneKaishi.setText("0.00");
            binding.includeLayoutTextOne.mOneDeal.setText("--");
            binding.includeLayoutTextOne.textOneJieshu.setText("0");
            binding.includeLayoutTextOne.mOneSeekBar.setProgress(0f);
            binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(0f);
            binding.includeLayoutTextTwo.textTwoKaishi.setText("0");
            binding.includeLayoutTextTwo.textTwoJieshu.setText("0");
            binding.includeLayoutTextTwo.mTwoDeal.setText("--");


            setPriceNull();
            String format2 = new DecimalFormat("#0.00000000").format(currency.getClose());
            BigDecimal bg2 = new BigDecimal(format2);
            String v2 = bg2.setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
            binding.includeLayoutTextOne.mOnePrice.setText(v2);
            binding.includeLayoutTextTwo.mTwoPrice.setText(v2);
            // 获取盘口信息
            mPresenter.getExchange(this.currency.getSymbol());
//            Log.i("miao","币种："+currency.getSymbol());
            // 获取当前币种精确度
            mPresenter.getSymbolInfo(this.currency.getSymbol());
            // 如果是登录状态
            if (!WonderfulStringUtils.isEmpty(SharedPreferenceInstance.getInstance().getTOKEN())) {
                // 获取这个币的多少
                mPresenter.getWallet(1, SharedPreferenceInstance.getInstance().getTOKEN(), this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
                // 这里请求USDT多少，但是不用每次都请求故取消了
                if (usdeBalance != -1 && "USDT".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                    // 如果是USDT的并且usdeBalance
                    mPresenter.getWallet(2, SharedPreferenceInstance.getInstance().getTOKEN(), this.currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, this.currency.getSymbol().length()));
//                    mOneYuE.setText(String.valueOf(WonderfulMathUtils.getRundNumber(usdeBalance, 8, null) + currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length())));
                    WonderfulLogUtils.logi("miao", "mOneYuE17" + binding.includeLayoutTextOne.mOneYuE.getText().toString());
//                    text_one_jieshu.setText(mOneYuE.getText().toString());
                } else {
                    WonderfulLogUtils.logi("miao", "mOneYuE6");
                    mPresenter.getWallet(2, SharedPreferenceInstance.getInstance().getTOKEN(), this.currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, this.currency.getSymbol().length()));
                }
                // 获取该币的委托信息
                currentPage = startPage;
                historyPage = startPage;
                mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), startPage, pageSize, this.currency.getSymbol(), "", "", "", "");
//                mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), startPage, pageSize, this.currency.getSymbol(), "", "", "", "");
            }
            // 修改标题
            isFace = addFace(this.currency.getSymbol());
            binding.ivCollect.setSelected(isFace);
            binding.tvTitle.setText(this.currency.getSymbol());
            binding.textTitleAmount.setText(getActivity().getResources().getText(R.string.number) + "\n" + "(" + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")) + ")");
            binding.textTitlePrice.setText(getActivity().getResources().getText(R.string.price) + "\n" + "(" + this.currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1) + ")");
            if ("LIMIT_PRICE".equals(type))
                binding.includeLayoutTextOne.mOneTextType.setText(this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
            binding.includeLayoutTextTwo.mTwoTextType.setText(this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
            buttonTextBuy = String.valueOf(getActivity().getResources().getText(R.string.text_buy) + "(" + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")) + ")");
            buttonTextSell = String.valueOf(getActivity().getResources().getText(R.string.text_sale) + "(" + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")) + ")");
            binding.includeLayoutTextOne.btnOneBuy.setText(buttonTextBuy);
            binding.includeLayoutTextTwo.btnTwoPost.setText(buttonTextSell);
            String format = new DecimalFormat("#0.00000000").format(currency.getClose());
            BigDecimal bg = new BigDecimal(format);
            String v = bg.setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
            binding.mTvPanJia.setText(String.valueOf(v));
//            mPanJia.setText(String.valueOf(currency.getClose()));
            binding.mTvPanJia.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) :
                    ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
            if ("CNY".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                binding.mTvMoney.setText(String.valueOf("≈" + WonderfulMathUtils.getRundNumber(currency.getClose() * 1 * currency.getBaseUsdRate(),
                        2, null) + "CNY"));
            } else {
                binding.mTvMoney.setText(String.valueOf("≈" + WonderfulMathUtils.getRundNumber(currency.getClose() * MainActivity.rate * currency.getBaseUsdRate(),
                        2, null) + "CNY"));
            }
            // 代表选择了哪个币种，需要重新订阅 应该先取消原来的再订阅现在的
            if (!TextUtils.isEmpty(oldSymbol)) {
                stop(oldSymbol, getmActivity().getId());
            }
            startTCP(currency.getSymbol(), getmActivity().getId());
        }
    }

    // K线页面跳转
    public void showPageFragment(String symbol, int pageNo) {
        if (this.currencies == null) {
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.find_error) + "");
            return;
        }

        // this.page = pageNo;
        for (Currency currency : currencies) {
            if (symbol.equals(currency.getSymbol())) {
                this.currency = currency;
                break;
            }
        }
        if (this.currency != null) {
            try {
                binding.tvTitle.setText(symbol);
                binding.textTitleAmount.setText(getActivity().getResources().getText(R.string.number) + "\n" + "(" + symbol.substring(0, symbol.indexOf("/")) + ")");
                binding.textTitlePrice.setText(getActivity().getResources().getText(R.string.price) + "\n" + "(" + symbol.substring(symbol.indexOf("/") + 1) + ")");
                if ("LIMIT_PRICE".equals(type))
                    binding.includeLayoutTextOne.mOneTextType.setText(symbol.substring(0, currency.getSymbol().indexOf("/")));
                binding.includeLayoutTextTwo.mTwoTextType.setText(symbol.substring(0, currency.getSymbol().indexOf("/")));

                binding.includeLayoutTextOne.mOneTCP.setText(null);
                binding.includeLayoutTextTwo.mTwoTCP.setText(null);
                binding.includeLayoutTextOne.mOneSeekBar.setProgress(0f);
                binding.includeLayoutTextOne.textOneJieshu.setText("0.00%");
                binding.includeLayoutTextOne.textOneKaishi.setText("0.00");

                binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(0f);
                binding.includeLayoutTextTwo.textTwoJieshu.setText("0.00%");
                binding.includeLayoutTextTwo.textTwoKaishi.setText("0.00");

                //btnBuy.setText(String.valueOf(getActivity().getResources().getText(R.string.text_buy) + symbol.substring(0, currency.getSymbol().indexOf("/"))));
                //btnSale.setText(String.valueOf(getActivity().getResources().getText(R.string.text_sale) + symbol.substring(0, currency.getSymbol().indexOf("/"))));
                // 获取盘口
                mPresenter.getExchange(this.currency.getSymbol());
                // 获取盘口精确度
                mPresenter.getSymbolInfo(this.currency.getSymbol());

                // 代表选择了哪个币种，需要重新订阅 应该先取消原来的再订阅现在的
                if (!TextUtils.isEmpty(oldSymbol)) {
                    stop(oldSymbol, getmActivity().getId());
                }
                startTCP(this.currency.getSymbol(), getmActivity().getId());
                if (pageNo == 0) { // 买入
                    binding.mRadioGroup.check(R.id.mTabOne);
                } else { //卖出
                    binding.mRadioGroup.check(R.id.mTabTwo);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
//        Log.i("Three", "执行结束：showPageFragement:"+this.currency.getSymbol());
//        vpExchange.setCurrentItem(pageNo);
    }

    public void setCurrencyInfo(List<Currency> currencies) {
        this.currencies.clear();
        this.currencies.addAll(currencies);
        this.currency = currencies.get(0);
    }

    /**
     * 这个是刚开始
     */
    public void initPlate() {
        if (this.currency != null) {
            // 获取盘口
            mPresenter.getExchange(this.currency.getSymbol());
            // 获取盘口精确度
            mPresenter.getSymbolInfo(this.currency.getSymbol());
            if (!TextUtils.isEmpty(oldSymbol)) stop(oldSymbol, getmActivity().getId());
            startTCP(currency.getSymbol(), getmActivity().getId());
        }
    }

    public void tcpNotify() {
        if (currency != null) {
            String format = new DecimalFormat("#0.00000000").format(currency.getClose());
            BigDecimal bg = new BigDecimal(format);
            String v = bg.setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
            if (binding.mTvPanJia != null) {
                binding.mTvPanJia.setText(String.valueOf(v));
//            mPanJia.setText(String.valueOf(currency.getClose()));
                binding.mTvPanJia.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) :
                        ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
            }
            if (binding.mTvMoney != null) {
                if ("CNY".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                    binding.mTvMoney.setText(String.valueOf("≈ " + WonderfulMathUtils.getRundNumber(currency.getClose() * 1 * currency.getBaseUsdRate(),
                            2, null) + " CNY"));
                } else {
                    binding.mTvMoney.setText(String.valueOf("≈ " + WonderfulMathUtils.getRundNumber(currency.getClose() * MainActivity.rate * currency.getBaseUsdRate(),
                            2, null) + " CNY"));
                }
            }
        }
    }

    private int check = 0;

    @Override
    public void onCheckedChanged(RadioGroup radioGroup, int i) {
        if (radioGroup.getCheckedRadioButtonId() == R.id.mTabOne) {// 点击买入
            check = 0;
            binding.includeLayoutTextOne.mOneLayout.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoLayout.setVisibility(View.GONE);
            binding.mTabOne.setSelected(true);
            binding.mTabTwo.setSelected(false);
        } else if (radioGroup.getCheckedRadioButtonId() == R.id.mTabTwo) {// 点击卖出
            check = 1;
            binding.includeLayoutTextOne.mOneLayout.setVisibility(View.GONE);
            binding.includeLayoutTextTwo.mTwoLayout.setVisibility(View.VISIBLE);
            binding.mTabOne.setSelected(false);
            binding.mTabTwo.setSelected(true);
        }
    }

    @Override
    public void errorMes(int e, String msg) {

        //mTvThree.setVisibility(View.INVISIBLE);
        if (e == 4000) {
            MyApplication.getApp().setCurrentUser(null);
            if (!MyApplication.getApp().isLogin()) {
                binding.btnToLogin.setVisibility(View.VISIBLE);
                //vpTrust.setVisibility(View.GONE);
                binding.recyclerThree.setVisibility(View.GONE);
                binding.mTvThree.setVisibility(View.GONE);
                binding.includeLayoutTextTwo.mTwoYuE.setText("0.000000");
                binding.includeLayoutTextOne.mOneYuE.setText("0.000000");
                SharedPreferenceInstance.getInstance().saveaToken("");
                SharedPreferenceInstance.getInstance().saveTOKEN("");

            } else {
                if (MyApplication.getApp().isLogin() && this.currency != null) {
                    currentPage = startPage;
                    historyPage = startPage;
                    mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), startPage, pageSize, this.currency.getSymbol(), "", "", "", "");
//                mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), startPage, pageSize, this.currency.getSymbol(), "", "", "", "");
                }
            }
        } else {
            WonderfulCodeUtils.checkedErrorCode(getmActivity(), e, msg);
        }

        //mTvThree.setVisibility(this.mHistoryData.size() == 0 ? View.VISIBLE : View.INVISIBLE);
    }

    /**
     * 提交委托后返回的信息(买入或者卖出成功)
     */
    @Override
    public void getDataLoad(int code, String message) {
        WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.put_list_ok) + "");
        if (code == 0) {
//            setPriceNull();
            binding.includeLayoutTextOne.mOneTCP.setText(null);
            binding.includeLayoutTextTwo.mTwoTCP.setText(null);
            binding.includeLayoutTextOne.mOneSeekBar.setProgress(0f);
            binding.includeLayoutTextOne.textOneJieshu.setText("0.00%");
            binding.includeLayoutTextOne.textOneKaishi.setText("0.00");

            binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(0f);
            binding.includeLayoutTextTwo.textTwoJieshu.setText("0.00%");
            binding.includeLayoutTextTwo.textTwoKaishi.setText("0.00");
            // 提交委托成功
            if (MyApplication.getApp().isLogin() && this.currency != null) {
                // 重新获取当前订单
                currentPage = startPage;
                historyPage = startPage;
                if (isCurrent) {
                    mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), currentPage, pageSize, this.currency.getSymbol(), "", "", "", "");
                } else {
                    mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), historyPage, pageSize, this.currency.getSymbol(), "", "", "", "");
                }

                // 重新刷新下盘口信息  也许是不用的
                mPresenter.getExchange(currency.getSymbol());
                // 应该还需要刷新下钱包的接口
                mPresenter.getWallet(1, SharedPreferenceInstance.getInstance().getTOKEN(), this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
                mPresenter.getWallet(2, SharedPreferenceInstance.getInstance().getTOKEN(), currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()));
            }
        }
    }

    private LoadDialog mDialog;

    @Override
    public void showDialog() {
        if (mDialog == null) {
            mDialog = new LoadDialog(getmActivity());
        }
        mDialog.show();
    }

    @Override
    public void hideDialog() {
        if (mDialog != null && mDialog.isShowing()) {
            mDialog.dismiss();
        }
    }

    @Override
    public void getCancelFail() {
        hideLoadingPopup();
    }

    @Override
    public void allCurrencySuccess(List<Currency> obj) {
        if (obj == null ||obj.isEmpty()) return;
        this.currencyListAll.clear();
        this.currencyListAll.addAll(obj);
    }

    @Override
    public void allCurrencyFail(Integer code, String toastMessage) {

    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        hideDialog();
        EventBus.getDefault().unregister(this);
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        EventBus.getDefault().register(this);
    }


    /**
     * 盘口的数据
     */
    @Override
    public void getSuccess(List<Exchange> ask, List<Exchange> bid) {
        this.mOne.clear();
        this.mTow.clear();
        for (int i = 0; i < 5; i++) {
            mOne.add(new Exchange(5 - i, "--", "--"));
            mTow.add(new Exchange(i, "--", "--"));
        }
        if (ask.size() >= 5) {
            for (int i = 0; i < 5; i++) {
                mOne.set(4 - i, new Exchange(i + 1, ask.get(i).getPrice(), ask.get(i).getAmount()));
            }
        } else {
            for (int i = 0; i < ask.size(); i++) {
                mOne.set(4 - i, new Exchange(i + 1, ask.get(i).getPrice(), ask.get(i).getAmount()));
            }
        }
        mOneAdapter.setList(mOne);
        mOneAdapter.notifyDataSetChanged();
        if (bid.size() >= 5) {
            for (int i = 0; i < 5; i++) {
                mTow.set(i, new Exchange(i, bid.get(i).getPrice(), bid.get(i).getAmount()));
            }
        } else {
            for (int i = 0; i < bid.size(); i++) {
                mTow.set(i, new Exchange(i, bid.get(i).getPrice(), bid.get(i).getAmount()));
            }
        }
        mTwoAdapter.setList(mTow);
        mTwoAdapter.notifyDataSetChanged();
    }

    static int TYPE_CURRENT = 1;
    static int TYPE_HISTORY = 2;

    /**
     * 当前委托
     */
    @Override
    public void getDataLoaded(List<EntrustHistory> entrusts) {
        binding.btnToLogin.setVisibility(View.GONE);
        if (entrusts == null) {
            return;
        }
        setListData(entrusts);
        WonderfulLogUtils.logd("jiejie", "--当前委托啊--" + entrusts.size());
        //trustFragments.get(0).setListData(TrustFragment.TRUST_TYPE_CURRENT, entrusts);
    }

    /**
     * 历史委托
     */
    @Override
    public void getHistorySuccess(List<EntrustHistory> entrustHistories) {
        if (entrustHistories == null) {
            return;
        }
        setListData(entrustHistories);
        //trustFragments.get(1).setListData(TrustFragment.TRUST_TYPE_HISTORY, entrustHistories);
    }

    public void setListData(List list) {
        if (list != null && list.size() > 0) {
            binding.recyclerThree.setVisibility(View.VISIBLE);
            binding.mTvThree.setVisibility(View.GONE);
            if (isCurrent) {
                mCurrentData.clear();
                mCurrentData.addAll(list);
                binding.recyclerThree.setAdapter(trustCurrentAdapter);
                trustCurrentAdapter.notifyDataSetChanged();
            } else {
                mHistoryData.clear();
                mHistoryData.addAll(list);
                binding.recyclerThree.setAdapter(trustHistoryAdapter);
                trustHistoryAdapter.notifyDataSetChanged();
            }
        } else {
            binding.recyclerThree.setVisibility(View.GONE);
            binding.mTvThree.setVisibility(View.VISIBLE);
        }
    }

    /**
     * 取消某个委托成功
     */
    @Override
    public void getCancelSuccess(String success) {
        WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.remove_entrust) + "");
        hideLoadingPopup();
        if (MyApplication.getApp().isLogin() && this.currency != null) {
            // 重新获取当前订单
            currentPage = startPage;
            historyPage = startPage;
            if (isCurrent) {
                mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), currentPage, pageSize, this.currency.getSymbol(), "", "", "", "");
            } else {
                mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), historyPage, pageSize, this.currency.getSymbol(), "", "", "", "");
            }
            // mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), currentPage, pageSize, this.currency.getSymbol(), "", "", "", "");
            // mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), historyPage, pageSize, this.currency.getSymbol(), "", "", "", "");
            // 重新刷新下盘口信息  也许是不用的
            // mPresenter.getExchange(currency.getSymbol());
            // 应该还需要刷新下钱包的接口
            mPresenter.getWallet(1, SharedPreferenceInstance.getInstance().getTOKEN(), this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
            mPresenter.getWallet(2, SharedPreferenceInstance.getInstance().getTOKEN(), currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()));
        }
    }

    /**
     * 获取钱包成功
     */
    @Override
    public void getWalletSuccess(Money obj, int type) {
//        Log.d("jiejie", type + "");
        switch (type) {
            case 1: // 可卖
                if (obj.getCode() == 0 && obj.getData() != null) {
                    Log.i("wallet", "获取可卖总数");
                    if (binding.includeLayoutTextTwo.mTwoYuE == null) {
                        Log.i("wallet", "mTwoYuE为空");
                        return;
                    }
                    usdeBalance2 = Double.valueOf(WonderfulMathUtils.getRundNumber(obj.getData().getBalance(), 5, null));
                    binding.includeLayoutTextTwo.mTwoYuE.setText(formatYue(BigDecimal.valueOf(obj.getData().getBalance())) +
                            this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
                    maichu = String.valueOf(WonderfulMathUtils.getRundNumber(obj.getData().getBalance(), 8, null));
//                    text_two_jieshu.setText(mTwoYuE.getText().toString());
                } else {
                    Log.i("wallet", "获取可卖总数失败");
                    binding.includeLayoutTextTwo.mTwoYuE.setText(String.valueOf("0.000000" +
                            this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/"))));
                    maichu = "0";
//                    text_two_jieshu.setText(mTwoYuE.getText().toString());
                }
                break;
            case 2: // 可用
                if (obj.getCode() == 0 && obj.getData() != null) {
                    Log.i("wallet", "获取可用总数");
//                    if ("USDT".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
//                        usdeBalance = obj.getData().getBalance();
//                    }
                    if (binding.includeLayoutTextOne.mOneYuE == null) {
                        Log.i("wallet", "mOneYuE为空");
                        return;
                    }
                    usdeBalance = Double.valueOf(WonderfulMathUtils.getRundNumber(obj.getData().getBalance(), 5, null));
                    binding.includeLayoutTextOne.mOneYuE.setText(formatYue(BigDecimal.valueOf(obj.getData().getBalance())) + currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()));
                    WonderfulLogUtils.logi("miao", "mOneYuE1" + binding.includeLayoutTextOne.mOneYuE.getText().toString());
//                    text_one_jieshu.setText(mOneYuE.getText().toString());
                } else {
                    Log.i("wallet", "获取可用总数失败");
                    binding.includeLayoutTextOne.mOneYuE.setText(String.valueOf("0.000000" + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/"))));
//                    text_one_jieshu.setText(mOneYuE.getText().toString());
                }
                break;
            case 3:
                if (binding.includeLayoutTextTwo.mTwoYuE == null) {
                    return;
                }
                binding.includeLayoutTextTwo.mTwoYuE.setText(String.valueOf("0.000000" +
                        this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/"))));
                binding.includeLayoutTextOne.mOneYuE.setText(String.valueOf("0.000000" + currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length())));
                WonderfulLogUtils.logi("miao", "mOneYuE3" + binding.includeLayoutTextOne.mOneYuE.getText().toString());
//                text_one_jieshu.setText(mOneYuE.getText().toString());
//                text_two_jieshu.setText(mTwoYuE.getText().toString());
//                SharedPreferenceInstance.getInstance().saveIsNeedShowLock(false);
//                SharedPreferenceInstance.getInstance().saveLockPwd("");
//                toLoginOrCenter();
//                Log.i("miao","断开登录");
                break;
            default:
        }
    }

    // 格式化余额及可卖显示数据
    private String formatYue(BigDecimal bYuE) {
        String tem = bYuE.toPlainString();
        if (tem.length() > 8) {
            if (bYuE.compareTo(BigDecimal.valueOf(1000000)) >= 0) {
                return bYuE.setScale(0, BigDecimal.ROUND_DOWN).toPlainString();
            }
            if (bYuE.compareTo(BigDecimal.valueOf(100000)) >= 0) {
                return bYuE.setScale(1, BigDecimal.ROUND_DOWN).toPlainString();
            }
            if (bYuE.compareTo(BigDecimal.valueOf(10000)) >= 0) {
                return bYuE.setScale(2, BigDecimal.ROUND_DOWN).toPlainString();
            }
            if (bYuE.compareTo(BigDecimal.valueOf(1000)) >= 0) {
                return bYuE.setScale(3, BigDecimal.ROUND_DOWN).toPlainString();
            }
            if (bYuE.compareTo(BigDecimal.valueOf(100)) >= 0) {
                return bYuE.setScale(4, BigDecimal.ROUND_DOWN).toPlainString();
            }
            if (bYuE.compareTo(BigDecimal.valueOf(10)) >= 0) {
                return bYuE.setScale(5, BigDecimal.ROUND_DOWN).toPlainString();
            }
            if (bYuE.compareTo(BigDecimal.valueOf(1)) >= 0) {
                return bYuE.setScale(6, BigDecimal.ROUND_DOWN).toPlainString();
            }
            return bYuE.setScale(7, BigDecimal.ROUND_DOWN).toPlainString();
        } else {
            return tem;
        }
    }

    private double usdeBalance = -1;
    private double usdeBalance2 = -1;

    private void toLoginOrCenter() {
        startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
    }

    @Override
    public void onClick(View view) {
        int viewId = view.getId();
        if (viewId == R.id.ll_current_trust) {
            setCurrentSelected();
            if (MyApplication.getApp().isLogin()) {
                binding.btnToLogin.setVisibility(View.GONE);
                binding.recyclerThree.setVisibility(View.VISIBLE);
                currentPage = startPage;
                mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), currentPage, pageSize, this.currency.getSymbol(), "", "", "", "");
            } else {
                binding.recyclerThree.setVisibility(View.GONE);
                binding.btnToLogin.setVisibility(View.VISIBLE);
                // 通过根布局查找包含的视图
                TextView mTwoYuE = binding.getRoot().findViewById(R.id.mTwoYuE);
                TextView mOneYuE = binding.getRoot().findViewById(R.id.mOneYuE);
                if (mTwoYuE != null) mTwoYuE.setText("0.000000");
                if (mOneYuE != null) mOneYuE.setText("0.000000");
                SharedPreferenceInstance.getInstance().saveaToken("");
                SharedPreferenceInstance.getInstance().saveTOKEN("");
            }
        } else if (viewId == R.id.ll_history_trust) {
            setHistorySelected();
            if (MyApplication.getApp().isLogin()) {
                binding.btnToLogin.setVisibility(View.GONE);
                binding.recyclerThree.setVisibility(View.VISIBLE);
                historyPage = startPage;
                mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), historyPage, pageSize, this.currency.getSymbol(), "", "", "", "");
            } else {
                binding.recyclerThree.setVisibility(View.GONE);
                binding.btnToLogin.setVisibility(View.VISIBLE);
                // 通过根布局查找包含的视图
                TextView mTwoYuE = binding.getRoot().findViewById(R.id.mTwoYuE);
                TextView mOneYuE = binding.getRoot().findViewById(R.id.mOneYuE);
                if (mTwoYuE != null) mTwoYuE.setText("0.000000");
                if (mOneYuE != null) mOneYuE.setText("0.000000");
                SharedPreferenceInstance.getInstance().saveaToken("");
                SharedPreferenceInstance.getInstance().saveTOKEN("");
            }
        } else if (viewId == R.id.ibMessage) {
            if (this.currency != null)
                KlineActivity.actionStart(getActivity(), this.currency.getSymbol(), "1");
        } else if (viewId == R.id.btn_toLogin) {
            toLoginOrCenter();
        } else if (viewId == R.id.mOneAdd) {
            try {
                // 通过根布局查找包含的视图
                EditText mOnePrice = binding.getRoot().findViewById(R.id.mOnePrice);
                if (mOnePrice != null) {
                    double num = Double.valueOf(mOnePrice.getText().toString());
                    mOnePrice.setText(String.valueOf(new DecimalFormat("#0.000").format(num + 0.01)));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (viewId == R.id.mOneSum) {
            try {
                // 通过根布局查找包含的视图
                EditText mOnePrice = binding.getRoot().findViewById(R.id.mOnePrice);
                if (mOnePrice != null) {
                    double num1 = Double.valueOf(mOnePrice.getText().toString());
                    if ((num1 - 0.01) > 0) {
                        mOnePrice.setText(String.valueOf(new DecimalFormat("#0.000").format(num1 - 0.01)));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (viewId == R.id.mTwoAdd) {
            try {
                // 通过根布局查找包含的视图
                EditText mTwoPrice = binding.getRoot().findViewById(R.id.mTwoPrice);
                if (mTwoPrice != null) {
                    double num1 = Double.valueOf(mTwoPrice.getText().toString());
                    mTwoPrice.setText(String.valueOf(new DecimalFormat("#0.000").format(num1 + 0.01)));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (viewId == R.id.mTwoSub) {
            try {
                // 通过根布局查找包含的视图
                EditText mTwoPrice = binding.getRoot().findViewById(R.id.mTwoPrice);
                if (mTwoPrice != null) {
                    double num1 = Double.valueOf(mTwoPrice.getText().toString());
                    if ((num1 - 0.01) > 0) {
                        mTwoPrice.setText(String.valueOf(new DecimalFormat("#0.000").format(num1 - 0.01)));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (viewId == R.id.text_to_all) {
            if (MyApplication.getApp().isLogin()) {
                TrustListActivity.show(getActivity(),1);
            } else {
                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            }
        } else if (viewId == R.id.btnOneBuy) {
            Buy();
        } else if (viewId == R.id.btnTwoPost) {
            Sale();
        } else if (viewId == R.id.tvFlashExchange) {
            if (MyApplication.getApp().isLogin()) {
                FlashExchangeActivity.actionStart(getActivity());
            } else {
                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            }
        } else if (viewId == R.id.layTradeType) {
            if (typeDialog == null)
                typeDialog = new TradeTypeDialog();
            typeDialog.setCallBackSelect(type -> setTradeType(type));
            typeDialog.show(getActivity().getSupportFragmentManager(), "bottom");
        }else if (viewId == R.id.tvTitle){
                if (null==tradeSelectPopup){
                    tradeSelectPopup = new TradeSelectPopup(getmActivity());
                }
                tradeSelectPopup.setData(currencyListAll);
                tradeSelectPopup.showPopup(binding.tvTitle);
                tradeSelectPopup.setCallBackListener(item -> resetSymbol(item));
        }
    }

    private void setTradeType(int i ){
        if (i == 0) { // 限价
            type = "LIMIT_PRICE";
            binding.tvModel.setText(R.string.text_limit_entrust);
            binding.includeLayoutTextOne.mOneXian.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoXian.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoShi.setVisibility(View.GONE);
            binding.includeLayoutTextOne.mOneShi.setVisibility(View.GONE);
            binding.includeLayoutTextOne.mOneJiaoYi.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoJiaoYi.setVisibility(View.VISIBLE);
            if (currency != null)
                binding.includeLayoutTextOne.mOneTextType.setText(currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
            binding.includeLayoutTextTwo.mTwoTCP.setHint(getActivity().getResources().getText(R.string.text_number));
            binding.includeLayoutTextOne.mOneTCP.setHint(getActivity().getResources().getText(R.string.text_number));
            //隐藏CNY 2025-11-09
//                    binding.includeLayoutTextOne.mTvOneBuy.setVisibility(View.VISIBLE);
//                    binding.includeLayoutTextTwo.mTvTwoBuy.setVisibility(View.VISIBLE);
        } else { // 市价
            type = "MARKET_PRICE";
            binding.tvModel.setText(R.string.marketPrice);
            binding.includeLayoutTextOne.mOneXian.setVisibility(View.GONE);
            binding.includeLayoutTextTwo.mTwoXian.setVisibility(View.GONE);
            binding.includeLayoutTextTwo.mTwoShi.setVisibility(View.VISIBLE);
            binding.includeLayoutTextOne.mOneShi.setVisibility(View.VISIBLE);
            binding.includeLayoutTextOne.mOneJiaoYi.setVisibility(View.INVISIBLE);
            binding.includeLayoutTextTwo.mTwoJiaoYi.setVisibility(View.INVISIBLE);
            if (currency != null)
                binding.includeLayoutTextOne.mOneTextType.setText(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()));
            binding.includeLayoutTextTwo.mTwoTCP.setHint(getActivity().getResources().getText(R.string.text_number));
            binding.includeLayoutTextOne.mOneTCP.setHint(getActivity().getResources().getText(R.string.text_entrust));
            //隐藏CNY 2025-11-09
//                    binding.includeLayoutTextOne.mTvOneBuy.setVisibility(View.INVISIBLE);
//                    binding.includeLayoutTextTwo.mTvTwoBuy.setVisibility(View.INVISIBLE);
        }
    }

    boolean isCurrent = true;

    private void setHistorySelected() {
        if (MyApplication.getApp().isLogin()) {
            binding.mTvThree.setVisibility(View.GONE);
            isCurrent = false;
            binding.tvCurrentTrust.setSelected(false);
            binding.tvHistoryTrust.setSelected(true);
            binding.currentTrustUnderline.setVisibility(View.GONE);
            binding.historyTrustUnderline.setVisibility(View.VISIBLE);
            historyPage = startPage;

            mHistoryData.clear();
            binding.recyclerThree.setAdapter(trustHistoryAdapter);
            trustHistoryAdapter.notifyDataSetChanged();

            mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), historyPage, pageSize, this.currency.getSymbol(), "", "", "", "");
        } else {
//            WonderfulToastUtils.showToast("请去登录");
//            MyApplication.getApp().loginAgain(getmActivity());
            binding.includeLayoutTextTwo.mTwoYuE.setText("0.000000");
            binding.includeLayoutTextOne.mOneYuE.setText("0.000000");
            SharedPreferenceInstance.getInstance().saveaToken("");
            SharedPreferenceInstance.getInstance().saveTOKEN("");
        }

    }

    private void setCurrentSelected() {
        if (MyApplication.getApp().isLogin()) {
            binding.mTvThree.setVisibility(View.GONE);
            isCurrent = true;
            binding.tvCurrentTrust.setSelected(true);
            binding.tvHistoryTrust.setSelected(false);
            binding.currentTrustUnderline.setVisibility(View.VISIBLE);
            binding.historyTrustUnderline.setVisibility(View.GONE);
            currentPage = startPage;

            mCurrentData.clear();
            binding.recyclerThree.setAdapter(trustCurrentAdapter);
            trustCurrentAdapter.notifyDataSetChanged();

            mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), currentPage, pageSize, this.currency.getSymbol(), "", "", "", "");
        } else {
//            WonderfulToastUtils.showToast("请去登录");
//            MyApplication.getApp().loginAgain(getmActivity());
            binding.includeLayoutTextTwo.mTwoYuE.setText("0.000000");
            binding.includeLayoutTextOne.mOneYuE.setText("0.000000");
            SharedPreferenceInstance.getInstance().saveaToken("");
            SharedPreferenceInstance.getInstance().saveTOKEN("");
        }

    }

    private String price; // 买入的价格
    private String amout; // 卖出的价格
    private String type = "LIMIT_PRICE";

    private void Buy() {
        if (currency == null) {
            return;
        }
        if (!MyApplication.getApp().isLogin()) {
            binding.includeLayoutTextTwo.mTwoYuE.setText("0.000000");
            binding.includeLayoutTextOne.mOneYuE.setText("0.000000");
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            return;
        }

        BBConfirmDialogFragment fragment = null;
        switch (type) {
            case "LIMIT_PRICE":
                price = binding.includeLayoutTextOne.mOnePrice.getText().toString();
                amout = binding.includeLayoutTextOne.mOneTCP.getText().toString();
                if (WonderfulStringUtils.isEmpty(price, amout)) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_price_number) + "");
                    return;
                }
                if (new BigDecimal(amout).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_ok_buy_number) + "");
                    return;
                }
                if (new BigDecimal(price).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_ok_buy_price) + "");
                    return;
                }
                fragment = BBConfirmDialogFragment.getInstance(new BigDecimal(price).setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString() + " " + currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length())
                        , new BigDecimal(amout).setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString() + " " + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")),
                        String.valueOf(binding.includeLayoutTextOne.mOneDeal.getText().toString()), "BUY");
                break;
            case "MARKET_PRICE":
                price = "0.0";
                amout = binding.includeLayoutTextOne.mOneTCP.getText().toString();
                if (WonderfulStringUtils.isEmpty(price, amout)) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_price_number) + "");
                    return;
                }
                if (new BigDecimal(amout).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_ok_buy_sum) + "");
                    return;
                }
//                fragment = BBConfirmDialogFragment.getInstance(getActivity().getResources().getText(R.string.text_best_prices) + "", "--" + " " + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/"))
//                        , new BigDecimal(amout).setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString() + " " + currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()), "BUY");

                //成交量 使用盘口价约等于
                String aboutVolume = WonderfulMathUtils.getDivideBigDecimal(amout,binding.mTvPanJia.getText().toString());
                LogUtil.printE("aboutVolume===>"+aboutVolume);
                fragment = BBConfirmDialogFragment.getInstance(getActivity().getResources().getText(R.string.text_best_prices) + "", "≈ "+aboutVolume + " " + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/"))
                        , new BigDecimal(amout).setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString() + " " + currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()), "BUY");
                break;
            default:
        }
        //if (mPresenter != null) mPresenter.getAddOrder(getmActivity().getToken(), currency.getSymbol(), price, amout, "BUY", type);
        fragment.show(getFragmentManager(), "bb_exchange");
        fragment.setTargetFragment(this, Integer.MAX_VALUE);
        fragment.setCallback(new BBConfirmDialogFragment.OperateCallback() {
            @Override
            public void confirm() {
                // 买入
                if (mPresenter != null) {
                    mPresenter.getAddOrder(SharedPreferenceInstance.getInstance().getTOKEN(), currency.getSymbol(), price, amout, "BUY", type, binding.includeLayoutTextOne.ivCheckBoxOne.isSelected() ? "1" : "0");
                }
            }
        });
    }

    private void Sale() {
        if (currency == null) return;
        if (!MyApplication.getApp().isLogin()) {
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            binding.includeLayoutTextTwo.mTwoYuE.setText("0.000000");
            binding.includeLayoutTextOne.mOneYuE.setText("0.000000");
            return;
        }
        /*
        if (MyApplication.realVerified != 1) {//1是已实名认证
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.realname));
            return;
        }
         */
        BBConfirmDialogFragment fragment = null;
        switch (type) {
            case "LIMIT_PRICE":
                price = binding.includeLayoutTextTwo.mTwoPrice.getText().toString();
                amout = binding.includeLayoutTextTwo.mTwoTCP.getText().toString();
                if (WonderfulStringUtils.isEmpty(price, amout)) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_price_number) + "");
                    return;
                }
                if (new BigDecimal(amout).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_ok_sell_number) + "");
                    return;
                }
                if (new BigDecimal(price).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_ok_sell_price) + "");
                    return;
                }
                fragment = BBConfirmDialogFragment.getInstance(price + " " + currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()),
                        amout + " " + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")),
                        String.valueOf(binding.includeLayoutTextTwo.mTwoDeal.getText().toString()), "SELL");
                break;
            case "MARKET_PRICE":
                price = "0.0";
                amout = binding.includeLayoutTextTwo.mTwoTCP.getText().toString();
                if (WonderfulStringUtils.isEmpty(price, amout)) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_price_number) + "");
                    return;
                }
                if (new BigDecimal(amout).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_ok_sell_number) + "");
                    return;
                }
                //成交量 使用盘口价约等于
                String aboutVolume = WonderfulMathUtils.getMultiplyBigDecimal(amout,binding.mTvPanJia.getText().toString());
                LogUtil.printE("aboutVolume===>"+aboutVolume);

//                fragment = BBConfirmDialogFragment.getInstance(getActivity().getResources().getText(R.string.text_best_prices) + "", amout + " " + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")),
//                        "--" + " " + currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()), "SELL");
                fragment = BBConfirmDialogFragment.getInstance(getActivity().getResources().getText(R.string.text_best_prices) + "", amout + " " + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")),
                        "≈ "+aboutVolume + " " + currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()), "SELL");
                break;
            default:
        }
        // 卖出
        //if (mPresenter != null) mPresenter.getAddOrder(getmActivity().getToken(), currency.getSymbol(), price, amout, "SELL", type);
        fragment.show(getActivity().getSupportFragmentManager(), "bb_exchange");
        fragment.setTargetFragment(this, Integer.MAX_VALUE);
        fragment.setCallback(new BBConfirmDialogFragment.OperateCallback() {
            @Override
            public void confirm() {
                // 卖出
                if (mPresenter != null) {
                    mPresenter.getAddOrder(SharedPreferenceInstance.getInstance().getTOKEN(), currency.getSymbol(), price, amout, "SELL", type, binding.includeLayoutTextTwo.ivCheckBoxTwo.isSelected() ? "1" : "0");
                }
            }
        });
    }

    /**
     * 盘口信息的返回 和 当前委托的返回
     *
     * @param response SocketResponse
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onGetMessage(SocketResponse response) {
        if (response.getCmd() == null) return;
        switch (response.getCmd()) {
            case PUSH_EXCHANGE_TRADE:
                WonderfulLogUtils.logd("jiejie", " 盘口变化的" + response.getResponse());
                try {
                    setResponse(response.getResponse());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case PUSH_EXCHANGE_ORDER_CANCELED:
            case PUSH_EXCHANGE_ORDER_COMPLETED:
            case PUSH_EXCHANGE_ORDER_TRADE:
                if (MyApplication.getApp().isLogin() && this.currency != null) {
                    currentPage = startPage;
                    historyPage = startPage;
                    if (isCurrent) {
                        mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), currentPage, pageSize, this.currency.getSymbol(), "", "", "", "");
                    } else {
                        mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), historyPage, pageSize, this.currency.getSymbol(), "", "", "", "");
                    }
                    mPresenter.getWallet(1, SharedPreferenceInstance.getInstance().getTOKEN(), this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
                    mPresenter.getWallet(2, SharedPreferenceInstance.getInstance().getTOKEN(), currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()));
                }
                break;
            default:
                break;
        }
    }

    /**
     * 更新盘口买卖数据列表
     */
    private void setResponse(String response) {
        if (TextUtils.isEmpty(response)) return;
        TextItems items = new Gson().fromJson(response, TextItems.class);
        if (currency.getSymbol().equals(items.getSymbol())) {

        } else {
            return;
        }
//        Log.d("jiejie", "---" + items.getDirection() + " " + items.getItems().size());
        if ("SELL".equals(items.getDirection())) { // 卖
            this.mOne.clear();
            for (int i = 0; i < 5; i++) {
                mOne.add(new Exchange(5 - i, "--", "--"));
            }
            List<Exchange> ask = items.getItems();
            if (ask.size() >= 5) {
                for (int i = 0; i < 5; i++) {
                    mOne.set(4 - i, new Exchange(i + 1, ask.get(i).getPrice(), ask.get(i).getAmount()));
                }
            } else {
                for (int i = 0; i < ask.size(); i++) {
                    mOne.set(4 - i, new Exchange(i + 1, ask.get(i).getPrice(), ask.get(i).getAmount()));
                }
            }
            mOneAdapter.setList(mOne);
            mOneAdapter.notifyDataSetChanged();
        } else { // 买
            this.mTow.clear();
            for (int i = 0; i < 5; i++) {
                mTow.add(new Exchange(5 - i, "--", "--"));
            }
            List<Exchange> bid = items.getItems();
            if (bid.size() >= 5) {
                for (int i = 0; i < 5; i++) {
                    mTow.set(i, new Exchange(i, bid.get(i).getPrice(), bid.get(i).getAmount()));
                }
            } else {
                for (int i = 0; i < bid.size(); i++) {
                    mTow.set(i, new Exchange(i, bid.get(i).getPrice(), bid.get(i).getAmount()));
                }
            }
            if (mTwoAdapter != null) {
                mTwoAdapter.setList(mTow);
                mTwoAdapter.notifyDataSetChanged();
            }
        }
    }

    @Override
    public void setPresenter(MainContract.ThreePresenter presenter) {
        this.presenter = presenter;
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
