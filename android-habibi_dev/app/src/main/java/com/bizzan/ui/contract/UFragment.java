package com.bizzan.ui.contract;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextUtils;
import android.util.Log;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bizzan.R;
import com.bizzan.adapter.CurrentEntrustAdapter;
import com.bizzan.adapter.SellAdapter;
import com.bizzan.app.MyApplication;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseFragment;
import com.bizzan.databinding.FragmentContractBinding;
import com.bizzan.databinding.FragmentContractUBinding;
import com.bizzan.entity.Currency;
import com.bizzan.entity.CurrentEntrust;
import com.bizzan.entity.Detail;
import com.bizzan.entity.Exchange;
import com.bizzan.entity.Favorite;
import com.bizzan.entity.PositionDetail;
import com.bizzan.entity.SixInfo;
import com.bizzan.entity.TextItems;
import com.bizzan.entity.modifyleverage;
import com.bizzan.entity.switchpattern;
import com.bizzan.serivce.SocketMessage;
import com.bizzan.serivce.SocketResponse;
import com.bizzan.socket.ISocket;
import com.bizzan.ui.dialog.EntrustConstractDialogFragment;
import com.bizzan.ui.entrust.TrustListConstractActivity;
import com.bizzan.ui.home.ConstractFragment;
import com.bizzan.ui.home.ISixContract;
import com.bizzan.ui.home.MainActivity;
import com.bizzan.ui.home.MainContract;
import com.bizzan.ui.home.MarketBaseFragment;
import com.bizzan.ui.home.presenter.SixImpl;
import com.bizzan.ui.kline.KlineActivity;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.utils.BigDecimalUtil;
import com.bizzan.utils.DateUtil;
import com.bizzan.utils.IMyTextChange;
import com.bizzan.utils.LoadDialog;
import com.bizzan.utils.NewBigDecimalUtils;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulMathUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.bizzan.widget.SixPopEntrustView;
import com.bizzan.widget.SixPopFlat;
import com.bizzan.widget.SixPopModelView;
import com.bizzan.widget.SixPopMultiplesView;
import com.bizzan.widget.SixPopMultiplesView2;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.xw.repo.BubbleSeekBar;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import okhttp3.Request;

public class UFragment extends MarketBaseFragment implements MainContract.SixView, RadioGroup.OnCheckedChangeListener, ISixContract.View, View.OnClickListener {
    public static final String TAG = UFragment.class.getSimpleName();
    private FragmentContractUBinding binding;
    private String[] tabs;


    private String maichu;
    int pageSize = 5;
    int currentPage = 1;
    int historyPage = 1;
    int startPage = 1;
    private List<Currency> currencies = new ArrayList<>();
    private List<BaseFragment> menusFragments = new ArrayList<>();
    private List<Currency> currencyListAll = new ArrayList<>();
    private Currency currency;
    private List<Exchange> mOne = new ArrayList<>();
    private List<Exchange> mTow = new ArrayList<>();
    private SellAdapter mOneAdapter; // 买入适配器
    private SellAdapter mTwoAdapter; // 卖出适配器
    private ISixContract.Presenter mPresenter;
    private int oneAccuracy = 2; // 价格
    private int twoAccuracy = 2; // 数量
    private String oldSymbol; // 上个订阅的币种
    private boolean isFace = false;
    private String buyprogres = "1"; //多仓倍数
    private String sellprogres = "1"; //开仓倍数

    String buttonTextBuy = "";
    String buttonTextSell = "";

    private MainContract.SixPresenter presenter;
    private SixPopModelView sixpopmodelView;
    private SixPopEntrustView sixPopEntrustView;
    private SixPopMultiplesView sixPopMultiplesView;
    private SixPopMultiplesView2 sixPopMultiplesView2;
    private ConstractFragment constractframent;
    private Gson gson = new Gson();
    private SixInfo sixinfo;
    private String targetPattern = "0"; //全仓  0  逐仓   1
    private int mtabtype = 0;//  开仓  平仓
    private Detail.DataBean data;
    private int isinput = 0;
    private int entrusttype;
    private String multiples;
    private int zhangs = 0;
    private int now = 0; // 0 为当前持仓  1  为当前委托
    private SixPopFlat sixPopFlat;


    private CountDownTimer timer;

    public static UFragment getInstance(int type, List<Currency> uList) {
        UFragment uFragment = new UFragment();
        Bundle bundle = new Bundle();
        bundle.putInt("type", type);
        bundle.putSerializable("uList", (Serializable) uList);
        uFragment.setArguments(bundle);
        return uFragment;
    }


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_contract_u;
    }


    @Override
    public void getAccuracy(int one, int two, SixInfo info) {
        String feePercent = info.getFeePercent();
        String string = BigDecimalUtil.multiply(new BigDecimal(feePercent), new BigDecimal("100"), 10).stripTrailingZeros().toPlainString();
        long leftTime = info.getLeftTime();
        binding.tvFundingRate.setText(string + "%/");
        fillCodeView(leftTime * 1000);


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

        if (info != null) {
            sixinfo = info;

            //仓  一张多少usdt
            binding.includeLayoutTextOne.mOneYuE.setText(sixinfo.getShareNumber() + " " + sixinfo.getCoinSymbol());
            binding.includeLayoutTextTwo.mTwoYuE.setText(sixinfo.getShareNumber() + " " + sixinfo.getCoinSymbol());

            //获取全仓还是逐仓
            if (MyApplication.getApp().isLogin()) {
                System.out.println(sixinfo.getId() + "");
                System.out.println(getmActivity().getToken());
                mPresenter.getDetail(sixinfo.getId() + "", getmActivity().getToken());
            }
        }
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentContractUBinding.bind(rootView);
        tabs = getResources().getStringArray(R.array.home_six_top_tab);
        List<Currency> uList = (List<Currency>) getArguments().getSerializable("uList");
        if (uList.size() > 0) {
            setCurrencyInfo(uList);
        }
        binding.tvCurrentTrust.setSelected(true);
        if (mPresenter == null) {
            mPresenter = new SixImpl(this);
        }
        if (constractframent == null) {
            int type = MarketBaseFragment.MarketOperateCallback.TYPE_SWITCH_SYMBOL;
            menusFragments.add(constractframent = ConstractFragment.getInstance(type));
        }
        // 打开左侧的滑动
        binding.ibOpen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((MainActivity) getActivity()).show_constract();
                ((MainActivity) getActivity()).getDlRoot().openDrawer(Gravity.LEFT);
            }
        });
        for (int i = 0; i < 5; i++) {
            mOne.add(new Exchange(5 - i, "--", "--"));
            mTow.add(new Exchange(i, "--", "--"));
        }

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
        binding.rlModelSpinner.setOnClickListener(this);
        binding.rlEntrustSpinner.setOnClickListener(this);
        binding.rlMultiplesSpinner.setOnClickListener(this);
        binding.tvFlat1.setOnClickListener(this);
        binding.tvFlat2.setOnClickListener(this);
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
                        mTwoMyText = mTwoText * mTwoTextPrice;
                    } else {
                        mTwoMyText = mTwoText * mTwoTextPrice * MainActivity.rate;
                    }
                    if (!TextUtils.isEmpty(binding.includeLayoutTextTwo.mTwoTCP.getText())) {
                        binding.includeLayoutTextTwo.mTwoDeal.setText(String.valueOf(WonderfulMathUtils.getRundNumber(mul(mTwoText * mTwoTextPrice, 1), 5, null) + " " + currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length())));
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
            }
        });
        binding.includeLayoutTextOne.mOneTCP.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    // 此处为得到焦点时的处理内容
                    if (binding.includeLayoutTextOne.mOneTCP.getText().toString().contains("%")) {
                        isinput = 1;
                        binding.includeLayoutTextOne.mOneTCP.setText("");
                        binding.includeLayoutTextOne.mOneSeekBar.setProgress(0);
                    }
                } else {
                    // 此处为失去焦点时的处理内容
                    isinput = 0;
                }
            }
        });
        binding.includeLayoutTextOne.mOneSeekBar.setOnProgressChangedListener(new BubbleSeekBar.OnProgressChangedListenerAdapter() {
            @Override
            public void onProgressChanged(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat, boolean fromUser) {
                if (fromUser) {  //是否用户设置progress
                    binding.includeLayoutTextOne.mOneTCP.setText(progress + "%");
                    binding.includeLayoutTextOne.mOneTCP.clearFocus();
                }
            }

            @Override
            public void getProgressOnActionUp(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat) {
            }

            @Override
            public void getProgressOnFinally(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat, boolean fromUser) {
            }
        });

        binding.includeLayoutTextOne.mOneSeekBar.setCustomSectionTextArray(new BubbleSeekBar.CustomSectionTextArray() {
            @NonNull
            @Override
            public SparseArray<String> onCustomize(int sectionCount, @NonNull SparseArray<String> array) {
                array.clear();
                array.put(0, "0%");
                array.put(1, "25%");
                array.put(2, "50%");
                array.put(3, "75%");
                array.put(4, "100%");
                return array;
            }
        });
        // 卖出数量的变化
        binding.includeLayoutTextTwo.mTwoTCP.addTextChangedListener(new IMyTextChange() {
            @Override
            public void afterTextChanged(Editable editable) {
                super.afterTextChanged(editable);
                if (currency == null) return;
            }
        });
        binding.includeLayoutTextTwo.mTwoTCP.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    // 此处为得到焦点时的处理内容
                    if (binding.includeLayoutTextTwo.mTwoTCP.getText().toString().contains("%")) {
                        isinput = 1;
                        binding.includeLayoutTextTwo.mTwoTCP.setText("");
                        binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(0);
                    }
                } else {
                    // 此处为失去焦点时的处理内容
//                    Toast.makeText(getActivity(), "shiqu", Toast.LENGTH_SHORT).show();
                    isinput = 0;
                }
            }
        });
        binding.includeLayoutTextTwo.mTwoSeekBar.setOnProgressChangedListener(new BubbleSeekBar.OnProgressChangedListenerAdapter() {
            @Override
            public void onProgressChanged(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat, boolean fromUser) {
                if (fromUser) {  //是否用户设置progress
                    binding.includeLayoutTextTwo.mTwoTCP.setText(progress + "%");
                    binding.includeLayoutTextTwo.mTwoTCP.clearFocus();
                }
            }

            @Override
            public void getProgressOnActionUp(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat) {
            }

            @Override
            public void getProgressOnFinally(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat, boolean fromUser) {
            }
        });
        binding.includeLayoutTextTwo.mTwoSeekBar.setCustomSectionTextArray(new BubbleSeekBar.CustomSectionTextArray() {
            @NonNull
            @Override
            public SparseArray<String> onCustomize(int sectionCount, @NonNull SparseArray<String> array) {
                array.clear();
                array.put(0, "0%");
                array.put(1, "25%");
                array.put(2, "50%");
                array.put(3, "75%");
                array.put(4, "100%");
                return array;
            }
        });
        binding.mTvPanJia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (check == 0) {
                    if (mtabtype == 0) {
                        binding.includeLayoutTextOne.mOnePrice.setText(binding.mTvPanJia.getText());
                    } else {
                        binding.includeLayoutTextTwo.mTwoPrice.setText(binding.mTvPanJia.getText());
                    }
                } else {
                    if (mtabtype == 0) {
                        binding.includeLayoutTextTwo.mTwoPrice.setText(binding.mTvPanJia.getText());
                    } else {
                        binding.includeLayoutTextOne.mOnePrice.setText(binding.mTvPanJia.getText());
                    }
                }
            }
        });

        binding.ivCollect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MainActivity.isAgain = true;
                if (isFace) { // 已经收藏 则删除
                    delete(getmActivity().getToken(), currency.getSymbol());
                } else {
                    if (MyApplication.getApp().isConnect()) {
                        getCollect(getmActivity().getToken(), currency.getSymbol());
                    } else {

                    }

                }
            }
        });
        List<String> tabs = Arrays.asList(this.tabs);
        binding.tab.addTab(binding.tab.newTab().setText(tabs.get(0)));
        binding.tab.addTab(binding.tab.newTab().setText(tabs.get(1)));
        binding.tab.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {  //开仓
                    mtabtype = 0;
                    binding.mTabOne.setText(R.string.text_open_many);
                    binding.mTabTwo.setText(R.string.text_open_null);
                    binding.includeLayoutTextOne.btnOneBuy.setText(R.string.buyOpenmore);
                    binding.includeLayoutTextTwo.btnTwoPost.setText(R.string.sellOpennull);
                    binding.includeLayoutTextOne.tvZhangColor.setText(R.string.Openmore);
                    binding.includeLayoutTextTwo.tvZhangColor2.setText(R.string.Opennull);
                    binding.includeLayoutTextOne.mOnetriggerPrice.setText("");
                    binding.includeLayoutTextTwo.mTwotriggerPrice2.setText("");
                    if (check == 0) {
                        binding.includeLayoutTextOne.mOneLayout.setVisibility(View.VISIBLE);
                        binding.includeLayoutTextTwo.mTwoLayout.setVisibility(View.GONE);
                        binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.typeGreen));
                        binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                    } else {
                        binding.includeLayoutTextOne.mOneLayout.setVisibility(View.GONE);
                        binding.includeLayoutTextTwo.mTwoLayout.setVisibility(View.VISIBLE);
                        binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                        binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.typeRed));
                    }

                    binding.mTabOne.setBackgroundResource(R.drawable.selector_left_buy_background);
                    binding.mTabTwo.setBackgroundResource(R.drawable.selector_right_buy_background);
                    if (MyApplication.getApp().isLogin()) {
                        binding.includeLayoutTextOne.Zhang.setText(avaOpenBuy() + "" + getActivity().getResources().getText(R.string.zhang));
                        binding.includeLayoutTextTwo.Zhang2.setText(avaOpenSell() + "" + getActivity().getResources().getText(R.string.zhang));
                        if (check == 0) {
                            zhangs = avaOpenBuy();
                        } else {
                            zhangs = avaOpenSell();
                        }
                    } else {
                        binding.includeLayoutTextOne.Zhang.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                        binding.includeLayoutTextTwo.Zhang2.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                        zhangs = 0;
                    }
                    Clear();
                } else if (tab.getPosition() == 1) {  //平仓
                    mtabtype = 1;
                    binding.mTabOne.setText(R.string.text_flatmore);
                    binding.mTabTwo.setText(R.string.text_flatnull);
                    binding.includeLayoutTextOne.btnOneBuy.setText(R.string.buyflatnull);
                    binding.includeLayoutTextTwo.btnTwoPost.setText(R.string.sellflatmore);
                    binding.includeLayoutTextOne.tvZhangColor.setText(R.string.flatnull);
                    binding.includeLayoutTextTwo.tvZhangColor2.setText(R.string.flatmore);
                    binding.includeLayoutTextOne.mOnetriggerPrice.setText("");
                    binding.includeLayoutTextTwo.mTwotriggerPrice2.setText("");
                    if (check == 0) {
                        binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.typeRed));
                        binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                        binding.includeLayoutTextOne.mOneLayout.setVisibility(View.GONE);
                        binding.includeLayoutTextTwo.mTwoLayout.setVisibility(View.VISIBLE);
                    } else {
                        binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                        binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.typeGreen));
                        binding.includeLayoutTextOne.mOneLayout.setVisibility(View.VISIBLE);
                        binding.includeLayoutTextTwo.mTwoLayout.setVisibility(View.GONE);
                    }
                    binding.mTabOne.setBackgroundResource(R.drawable.selector_left_sell_background);
                    binding.mTabTwo.setBackgroundResource(R.drawable.selector_right_sell_background);
                    if (MyApplication.getApp().isLogin()) {
                        if (data != null) {
                            binding.includeLayoutTextTwo.Zhang2.setText((int) data.getUsdtBuyPosition() + " " + getActivity().getResources().getText(R.string.zhang));
                            binding.includeLayoutTextOne.Zhang.setText((int) data.getUsdtSellPosition() + " " + getActivity().getResources().getText(R.string.zhang));
                            if (check == 0) {
                                zhangs = (int) data.getUsdtBuyPosition();
                            } else {
                                zhangs = (int) data.getUsdtSellPosition();
                            }
                        }
                    } else {
                        binding.includeLayoutTextTwo.Zhang2.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                        binding.includeLayoutTextOne.Zhang.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                        zhangs = 0;
                    }
                    Clear();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        binding.refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                refresh();
            }
        });

        binding.mTabOne.setSelected(true);

        initRecyclerView();
        initPlate();

    }

    private void refresh() {
        if (MyApplication.getApp().isLogin()) {
            if (sixinfo != null) {
                if (now == 1) {
                    mPresenter.getCurrentOrder(getmActivity().getToken(), sixinfo.getId(), startPage, pageSize);
                    // pageNo++;
                }
            }
            binding.refreshLayout.setEnabled(true);
            binding.refreshLayout.setRefreshing(false);
        } else {
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            binding.refreshLayout.setEnabled(true);
            binding.refreshLayout.setRefreshing(false);
        }
    }

    private List<CurrentEntrust.ContentBean> mcurrenentrust = new ArrayList<>();
    CurrentEntrustAdapter currentEntrustAdapter = new CurrentEntrustAdapter(mcurrenentrust);

    private void initRecyclerView() {
       binding.recyclersix.setLayoutManager(new LinearLayoutManager(getActivity()));
        binding.recyclersix.setAdapter(currentEntrustAdapter);
        binding.recyclersix.setNestedScrollingEnabled(false);
        currentEntrustAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                showBottomFragment((CurrentEntrust.ContentBean) adapter.getData().get(position));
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
        WonderfulOkhttpUtils.post().url(UrlFactory.getDeleteUrl()).addHeader("x-auth-token", token).addParams("symbol", symbol).build().execute(new StringCallback() {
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
        WonderfulOkhttpUtils.post().url(UrlFactory.getAddUrl()).addHeader("x-auth-token", token).addParams("symbol", symbol).build().execute(new StringCallback() {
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
        binding.includeLayoutTextOne.mOnetriggerPrice.setText(null);
        binding.includeLayoutTextTwo.mTwotriggerPrice2.setText(null);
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

    double mTwoText, mOneTextPrice, mTwoTextPrice, mTwoMyText;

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
            if (type.equals("LIMIT_PRICE") || type.equals("PLAN_PRICE")) {
                if (!"--".equals(e.getPrice())) {
                    if (check == 0) {
                        if (mtabtype == 0) {
                            binding.includeLayoutTextOne.mOnePrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        } else {
                            binding.includeLayoutTextTwo.mTwoPrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        }
                    } else {
                        if (mtabtype == 0) {
                            binding.includeLayoutTextTwo.mTwoPrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        } else {
                            binding.includeLayoutTextOne.mOnePrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        }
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
            if (type.equals("LIMIT_PRICE") || type.equals("PLAN_PRICE")) {
                if (!"--".equals(e.getPrice())) {
                    if (check == 0) {
                        if (mtabtype == 0) {
                            binding.includeLayoutTextOne.mOnePrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        } else {
                            binding.includeLayoutTextTwo.mTwoPrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        }
                    } else {
                        if (mtabtype == 0) {
                            binding.includeLayoutTextTwo.mTwoPrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        } else {
                            binding.includeLayoutTextOne.mOnePrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        }
                    }
                }
            }
        }
    };

    private void showBottomFragment(CurrentEntrust.ContentBean contentBean) {
        EntrustConstractDialogFragment entrustConstractDialogFragment = EntrustConstractDialogFragment.getInstance(contentBean);
        entrustConstractDialogFragment.show(getActivity().getSupportFragmentManager(), "bottom");
        entrustConstractDialogFragment.setCallback(new EntrustConstractDialogFragment.OperateCallback() {
            @Override
            public void cancleOrder(String entrustId) {
                // 撤消
                if (mPresenter != null) {
                    displayLoadingPopup();
                    mPresenter.getCancelEntrust(getmActivity().getToken(), entrustId);
                }
            }
        });
    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        if (MyApplication.getApp().isLogin() && TextUtils.isEmpty(getmActivity().getToken())) {
            MyApplication.getApp().loginAgain(this);
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_login_disabled) + "");
            return;
        }
        // 获取盘口的信息
        if (this.currency != null && !TextUtils.isEmpty(getmActivity().getToken())) {
            mPresenter.getExchange(currency.getSymbol());
            Log.i("six", "获取钱包");
        }
        if (!MyApplication.getApp().isLogin()) {
            binding.btnToLogin.setVisibility(View.VISIBLE);
            //vpTrust.setVisibility(View.GONE);
            binding.recyclersix.setVisibility(View.GONE);
            binding.mTvsix.setVisibility(View.GONE);
            binding.llDeal.setVisibility(View.GONE);
            SharedPreferenceInstance.getInstance().saveaToken("");
            SharedPreferenceInstance.getInstance().saveTOKEN("");
        } else {

            if (MyApplication.getApp().isLogin() && this.currency != null) {
                currentPage = startPage;
                historyPage = startPage;
                setCurrentSelected();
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
            binding.tvTitle.setText(this.currency.getSymbol() + " " + getActivity().getResources().getText(R.string.constract));
            binding.textTitleAmount.setText(getActivity().getResources().getText(R.string.number) + "\n" + "(" + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")) + ")");
            binding.textTitlePrice.setText(getActivity().getResources().getText(R.string.price) + "\n" + "(" + this.currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1) + ")");
            buttonTextBuy = String.valueOf(getActivity().getResources().getText(R.string.text_buy) + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
            buttonTextSell = String.valueOf(getActivity().getResources().getText(R.string.text_sale) + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
//            btnBuy.setText(buttonTextBuy);
//            btnSale.setText(buttonTextSell);
        }
        if (currency != null) {
            String format = new DecimalFormat("#0.00000000").format(currency.getClose());

            BigDecimal bg = new BigDecimal(format);
            String v = bg.setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();

            binding.mTvPanJia.setText(String.valueOf(v));
        }
        if (currency != null) {
            binding.mTvPanJia.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) : ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
        }
        if (currency != null) {
            if ("CNY".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                binding.mTvMoney.setText(String.valueOf("≈ " + WonderfulMathUtils.getRundNumber(currency.getClose() * 1 * currency.getBaseUsdRate(), 2, null) + " CNY"));
            } else {
                binding.mTvMoney.setText(String.valueOf("≈ " + WonderfulMathUtils.getRundNumber(currency.getClose() * MainActivity.rate, 2, null) + " CNY"));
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
            EventBus.getDefault().post(new SocketMessage(1, ISocket.CMD.SUBSCRIBE_EXCHANGE_TRADE_CONTRACT, buildGetBodyJson(symbol).toString().getBytes()));
        } else {
            // 需要ID
            EventBus.getDefault().post(new SocketMessage(1, ISocket.CMD.SUBSCRIBE_EXCHANGE_TRADE_CONTRACT, buildGetBodyJson(symbol, id).toString().getBytes()));
        }
        oldSymbol = symbol;
    }

    /**
     * 这里取消某个币盘口的信息
     */
    private void stop(String symbol, int id) {
        if (id == 0) {
            EventBus.getDefault().post(new SocketMessage(1, ISocket.CMD.UNSUBSCRIBE_EXCHANGE_TRADE_CONTRACT, buildGetBodyJson(symbol).toString().getBytes()));
        } else {
            EventBus.getDefault().post(new SocketMessage(1, ISocket.CMD.UNSUBSCRIBE_EXCHANGE_TRADE_CONTRACT, buildGetBodyJson(symbol, id).toString().getBytes()));
        }

    }

    /**
     * 这个是从主界面(左滑动栏目)来的，表示选择了某个币种
     */
    public void resetSymbol(Currency currency) {
        this.currency = currency;
        Log.i("six", "执行函数：resetSymbol====" + this.currency.getSymbol());
        if (this.currency != null) {
            Log.i("six", "执行函数：this.currency != null");
            setCurrentSelected();
            binding.includeLayoutTextOne.mOneSeekBar.setProgress(0f);
            binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(0f);
            binding.includeLayoutTextTwo.mTwoDeal.setText("--");


            setPriceNull();
            String format2 = new DecimalFormat("#0.00000000").format(currency.getClose());
            BigDecimal bg2 = new BigDecimal(format2);
            String v2 = bg2.setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
            binding.includeLayoutTextOne.mOnePrice.setText(v2);
            binding.includeLayoutTextTwo.mTwoPrice.setText(v2);
            // 获取盘口信息
            mPresenter.getExchange(this.currency.getSymbol());
            // 获取当前币种精确度
            mPresenter.getSymbolInfo(this.currency.getSymbol());
            // 如果是登录状态
            if (!WonderfulStringUtils.isEmpty(getmActivity().getToken())) {
                // 获取该币的委托信息
                currentPage = startPage;
                historyPage = startPage;
            }
            // 修改标题
            isFace = addFace(this.currency.getSymbol());
            binding.ivCollect.setSelected(isFace);
            binding.tvTitle.setText(this.currency.getSymbol() + " " + getActivity().getResources().getText(R.string.constract));
            binding.textTitleAmount.setText(getActivity().getResources().getText(R.string.number) + "\n" + "(" + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")) + ")");
            binding.textTitlePrice.setText(getActivity().getResources().getText(R.string.price) + "\n" + "(" + this.currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1) + ")");
            buttonTextBuy = String.valueOf(getActivity().getResources().getText(R.string.text_buy) + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
            buttonTextSell = String.valueOf(getActivity().getResources().getText(R.string.text_sale) + this.currency.getSymbol().substring(0, currency.getSymbol().indexOf("/")));
//            btnBuy.setText(buttonTextBuy);
//            btnSale.setText(buttonTextSell);
            String format = new DecimalFormat("#0.00000000").format(currency.getClose());
            BigDecimal bg = new BigDecimal(format);
            String v = bg.setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
            binding.mTvPanJia.setText(String.valueOf(v));
//            mPanJia.setText(String.valueOf(currency.getClose()));
            binding.mTvPanJia.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) : ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
            if ("CNY".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                binding.mTvMoney.setText(String.valueOf("≈" + WonderfulMathUtils.getRundNumber(currency.getClose() * 1 * currency.getBaseUsdRate(), 2, null) + "CNY"));
            } else {
                binding.mTvMoney.setText(String.valueOf("≈" + WonderfulMathUtils.getRundNumber(currency.getClose() * MainActivity.rate, 2, null) + "CNY"));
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
                now = 0;
                binding.tvTitle.setText(symbol + " " + getActivity().getResources().getText(R.string.constract));
                binding.textTitleAmount.setText(getActivity().getResources().getText(R.string.number) + "\n" + "(" + symbol.substring(0, symbol.indexOf("/")) + ")");
                binding.textTitlePrice.setText(getActivity().getResources().getText(R.string.price) + "\n" + "(" + symbol.substring(symbol.indexOf("/") + 1) + ")");

                binding.includeLayoutTextOne.mOneTCP.setText(null);
                binding.includeLayoutTextTwo.mTwoTCP.setText(null);
                binding.includeLayoutTextOne.mOneSeekBar.setProgress(0f);

                binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(0f);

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
//        Log.i("six", "执行结束：showPageFragement:"+this.currency.getSymbol());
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
        } else {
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
                binding.mTvPanJia.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) : ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
            }
            if (binding.mTvMoney != null) {
                if ("CNY".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                    binding.mTvMoney.setText(String.valueOf("≈ " + WonderfulMathUtils.getRundNumber(currency.getClose() * 1 * currency.getBaseUsdRate(), 2, null) + " CNY"));
                } else {
                    binding.mTvMoney.setText(String.valueOf("≈ " + WonderfulMathUtils.getRundNumber(currency.getClose() * MainActivity.rate, 2, null) + " CNY"));
                }
            }
            if (now == 0) { //0 当前持仓  1当前委托
                refreshgranary(currency.getClose());
            }

        }
    }

    //刷新当前持仓
    private void refreshgranary(Double close) {
        //获取当前持仓列表
        mPresenter.getPositionList(sixinfo.getId() + "", getmActivity().getToken());
//      if (!MyApplication.getApp().isLogin()) {
//         return;
//      }
//      if (data == null) return;
//      if (data.getUsdtBuyPosition() > 0 || data.getUsdtFrozenBuyPosition() > 0) {
//         if (now == 0) {
//            llDeal.setVisibility(View.VISIBLE);
//            mTvsix.setVisibility(View.GONE);
//            //切换币种时刷新将买卖全部显示出来，
//            llBuy.setVisibility(View.VISIBLE);
//            llSell.setVisibility(View.VISIBLE);
//         }
//      } else if (data.getUsdtSellPosition() > 0 || data.getUsdtFrozenSellPosition() > 0) {
//         if (now == 0) {
//            llDeal.setVisibility(View.VISIBLE);
//            mTvsix.setVisibility(View.GONE);
//            //切换币种时刷新将买卖全部显示出来，
//            llBuy.setVisibility(View.VISIBLE);
//            llSell.setVisibility(View.VISIBLE);
//         }
//      } else {
//         llDeal.setVisibility(View.GONE);
//         mTvsix.setVisibility(View.VISIBLE);
//         return;
//      }
//      if (data.getUsdtBuyPosition() > 0 || data.getUsdtFrozenBuyPosition() > 0) {
//
//         double buyPL = (close - data.getUsdtBuyPrice()) * (data.getUsdtBuyPosition() + data.getUsdtFrozenBuyPosition()) * data.getUsdtShareNumber();
//         //收益
//         if (buyPL > 0) {
//            buyEarnings.setText("+" + getpoint("#.0000", buyPL, 4) + " USDT");
//            buyEarnings.setTextColor(getResources().getColor(R.color.typeGreen));
//         } else {
//            buyEarnings.setText(getpoint("#.0000", buyPL, 4) + " USDT");
//            buyEarnings.setTextColor(getResources().getColor(R.color.typeRed));
//         }
//         //TODO
//         //收益率
//         double rate = (buyPL / data.getUsdtBuyPrincipalAmount()) * 100;
//         if (rate > 0) {
//            buyRate.setText("+" + getpoint("#.00", rate, 2) + " %");
//            buyRate.setTextColor(getResources().getColor(R.color.typeGreen));
//         } else {
//            buyRate.setText(getpoint("#.00", rate, 2) + " %");
//            buyRate.setTextColor(getResources().getColor(R.color.typeRed));
//         }
//         //杠杆倍数
//         buyOne.setText(getActivity().getResources().getText(R.string.more_head) + " " + (int) data.getUsdtBuyLeverage() + "x");
//         //持仓量
//         buyTwo.setText((int) (data.getUsdtBuyPosition() + data.getUsdtFrozenBuyPosition()) + "" + getActivity().getResources().getText(R.string.zhang));
//         //可平量
//         buyThree.setText((int) data.getUsdtBuyPosition() + "" + getActivity().getResources().getText(R.string.zhang));
//         //强平价
//         buySevent.setText(getpoint("#.0000", data.getBuyForcePrice(), 2) + "USDT");
//         //开仓均价
//         buyFour.setText(getpoint("#.0000", data.getUsdtBuyPrice(), 4) + "USDT");
//         //保证金
//         buyFive.setText(getpoint("#.00", data.getUsdtBuyPrincipalAmount(), 2) + "USDT");
//         //TODO
//         //保证金率
//         buySix.setText(getpoint("#.00", ((buyPL + data.getUsdtBuyPrincipalAmount()) / data.getUsdtBuyPrincipalAmount()) * 100, 2) + " %");
//      } else {
//         llBuy.setVisibility(View.GONE);
//      }
//      // 构建空仓数据
//      if (data.getUsdtSellPosition() > 0 || data.getUsdtFrozenSellPosition() > 0) {
//         double sellPL = (data.getUsdtSellPrice() - close) * (data.getUsdtSellPosition() + data.getUsdtFrozenSellPosition()) * data.getUsdtShareNumber();
//         //收益
//         if (sellPL > 0) {
//            sellEarnings.setText("+" + getpoint("#.0000", sellPL, 4) + " USDT");
//            sellEarnings.setTextColor(getResources().getColor(R.color.typeGreen));
//         } else {
//            sellEarnings.setText(getpoint("#.0000", sellPL, 4) + " USDT");
//            sellEarnings.setTextColor(getResources().getColor(R.color.typeRed));
//         }
//         //TODO
//         //收益率
//         double rate = (sellPL / data.getUsdtSellPrincipalAmount()) * 100;
//         if (rate > 0) {
//            sellRate.setText("+" + getpoint("#.00", rate, 2) + " %");
//            sellRate.setTextColor(getResources().getColor(R.color.typeGreen));
//         } else {
//            sellRate.setText(getpoint("#.00", rate, 2) + " %");
//            sellRate.setTextColor(getResources().getColor(R.color.typeRed));
//         }
//         //杠杆倍数
//         sellOne.setText(getActivity().getResources().getText(R.string.null_head) + " " + (int) data.getUsdtSellLeverage() + "x");
//         //持仓量
//         sellTwo.setText((int) (data.getUsdtSellPosition() + data.getUsdtFrozenSellPosition()) + "" + getActivity().getResources().getText(R.string.zhang));
//         //可平量
//         sellThree.setText((int) data.getUsdtSellPosition() + "" + getActivity().getResources().getText(R.string.zhang));
//         //强平价
//         sellSevent.setText(getpoint("#.0000", data.getSellForcePrice(), 2) + "USDT");
//         //开仓均价
//         sellFour.setText(getpoint("#.0000", data.getUsdtSellPrice(), 4) + "USDT");
//         //保证金
//         sellFive.setText(getpoint("#.00", data.getUsdtSellPrincipalAmount(), 2) + "USDT");
//         //TODO
//         //保证金率
//         sellSix.setText(getpoint("#.00", ((sellPL + data.getUsdtSellPrincipalAmount()) / data.getUsdtSellPrincipalAmount()) * 100, 2) + " %");
//      } else {
//         llSell.setVisibility(View.GONE);
//      }
    }

    private int check = 0;

    @Override
    public void onCheckedChanged(RadioGroup radioGroup, int i) {
        if (radioGroup.getCheckedRadioButtonId() == R.id.mTabOne){// 点击多
            check = 0;
            if (mtabtype == 0) {
                binding.includeLayoutTextOne.mOneLayout.setVisibility(View.VISIBLE);
                binding.includeLayoutTextTwo.mTwoLayout.setVisibility(View.GONE);
                binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.typeGreen));
                binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                binding.mTabOne.setBackgroundResource(R.drawable.selector_left_buy_background);
                binding.mTabTwo.setBackgroundResource(R.drawable.selector_right_buy_background);
                binding.includeLayoutTextOne.tvZhangColor.setTextColor(getResources().getColor(R.color.typeGreen));
                binding.includeLayoutTextOne.tvZhangColor.setText(R.string.Openmore);
                if (MyApplication.getApp().isLogin()) {
                    binding.includeLayoutTextOne.Zhang.setText(avaOpenBuy() + " " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = avaOpenBuy();
                } else {
                    binding.includeLayoutTextTwo.Zhang2.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    binding.includeLayoutTextOne.Zhang.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = 0;
                }
            } else if (mtabtype == 1) {
                binding.includeLayoutTextOne.mOneLayout.setVisibility(View.GONE);
                binding.includeLayoutTextTwo.mTwoLayout.setVisibility(View.VISIBLE);
                binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.typeRed));
                binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                binding.mTabOne.setBackgroundResource(R.drawable.selector_left_sell_background);
                binding.mTabTwo.setBackgroundResource(R.drawable.selector_right_sell_background);
                binding.includeLayoutTextTwo.tvZhangColor2.setTextColor(getResources().getColor(R.color.typeRed));
                binding.includeLayoutTextTwo.tvZhangColor2.setText(R.string.flatmore);
                if (MyApplication.getApp().isLogin()) {
                    if (data != null) {
                        binding.includeLayoutTextTwo.Zhang2.setText((int) data.getUsdtBuyPosition() + " " + getActivity().getResources().getText(R.string.zhang));
                        zhangs = (int) data.getUsdtBuyPosition();
                    }

                } else {
                    binding.includeLayoutTextTwo.Zhang2.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    binding.includeLayoutTextOne.Zhang.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = 0;
                }
            }
            binding.mTabOne.setSelected(true);
            binding.mTabTwo.setSelected(false);
            binding.tvMultiples.setText(buyprogres + "x");
            binding.includeLayoutTextOne.mOnetriggerPrice.setText("");
            binding.includeLayoutTextTwo.mTwotriggerPrice2.setText("");
            Clear();
        }else if (radioGroup.getCheckedRadioButtonId() == R.id.mTabTwo ){ // 点击空
            check = 1;
            if (mtabtype == 0) {
                binding.includeLayoutTextOne.mOneLayout.setVisibility(View.GONE);
                binding.includeLayoutTextTwo.mTwoLayout.setVisibility(View.VISIBLE);
                binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.typeRed));
                binding.mTabOne.setBackgroundResource(R.drawable.selector_left_buy_background);
                binding.mTabTwo.setBackgroundResource(R.drawable.selector_right_buy_background);
                binding.includeLayoutTextTwo.tvZhangColor2.setTextColor(getResources().getColor(R.color.typeRed));
                binding.includeLayoutTextTwo.tvZhangColor2.setText(R.string.Opennull);

                if (MyApplication.getApp().isLogin()) {
                    binding.includeLayoutTextTwo.Zhang2.setText(avaOpenSell() + " " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = avaOpenSell();
                } else {
                    binding.includeLayoutTextTwo.Zhang2.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    binding.includeLayoutTextOne.Zhang.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = 0;
                }
            } else if (mtabtype == 1) {
                binding.includeLayoutTextOne.mOneLayout.setVisibility(View.VISIBLE);
                binding.includeLayoutTextTwo.mTwoLayout.setVisibility(View.GONE);
                binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.typeGreen));
                binding.mTabOne.setBackgroundResource(R.drawable.selector_left_sell_background);
                binding.mTabTwo.setBackgroundResource(R.drawable.selector_right_sell_background);
                binding.includeLayoutTextOne.tvZhangColor.setTextColor(getResources().getColor(R.color.typeGreen));
                binding.includeLayoutTextOne.tvZhangColor.setText(R.string.flatnull);
                if (MyApplication.getApp().isLogin()) {
                    if (data != null) {
                        binding.includeLayoutTextOne.Zhang.setText((int) data.getUsdtSellPosition() + " " + getActivity().getResources().getText(R.string.zhang));
                        zhangs = (int) data.getUsdtSellPosition();
                    }
                } else {
                    binding.includeLayoutTextTwo.Zhang2.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    binding.includeLayoutTextOne.Zhang.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = 0;
                }
            }

            binding.mTabOne.setSelected(false);
            binding.mTabTwo.setSelected(true);
            binding.includeLayoutTextOne.mOnetriggerPrice.setText("");
            binding.includeLayoutTextTwo.mTwotriggerPrice2.setText("");
            binding.tvMultiples.setText(sellprogres + "x");
            Clear();
        }
    }

    //可开空:xx 张
    private int avaOpenSell() {
        try {
            if (!MyApplication.getApp().isLogin()) return 0;
            if (data == null) return 0;
            // 计算可开多/空
            if (data.getUsdtPattern() == "FIXED") { // 逐仓，直接usdt余额即可
                return (int) (data.getUsdtSellLeverage() * data.getUsdtBalance() / (data.getUsdtShareNumber() * currency.getClose()));
            } else {

                // 计算可用
                int buyPL = 0;
                if (data.getUsdtBuyPrice() > 0) {
                    buyPL = (int) ((currency.getClose() - data.getUsdtBuyPrice()) * (data.getUsdtBuyPosition() + data.getUsdtFrozenBuyPosition()) * data.getUsdtShareNumber());
                }
                int sellPL = 0;
                if (data.getUsdtSellPrice() > 0) {
                    sellPL = (int) ((data.getUsdtSellPrice() - currency.getClose()) * (data.getUsdtSellPosition() + data.getUsdtFrozenSellPosition()) * data.getUsdtShareNumber());
                }


                double lossandp = buyPL + sellPL + data.getUsdtBuyPrincipalAmount() + data.getUsdtSellPrincipalAmount();
                if (lossandp >= 0) {
                    return (int) (data.getUsdtSellLeverage() * data.getUsdtBalance() / (data.getUsdtShareNumber() * currency.getClose()));
                } else {
                    return (int) (data.getUsdtSellLeverage() * (data.getUsdtBalance() + lossandp) / (data.getUsdtShareNumber() * currency.getClose()));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }


    //可开多:xx 张
    private int avaOpenBuy() {
        try {
            if (!MyApplication.getApp().isLogin()) return 0;
            if (data == null) return 0;
            // 计算可开多/空
            if (data.getUsdtPattern().equals("FIXED")) { // 逐仓，直接usdt余额即可
                return (int) (data.getUsdtBuyLeverage() * data.getUsdtBalance() / (data.getUsdtShareNumber() * currency.getClose()));
            } else {
                // 计算可用
                double buyPL = 0;
                if (data.getUsdtBuyPrice() > 0) {
                    buyPL = ((currency.getClose() - data.getUsdtBuyPrice()) * (data.getUsdtBuyPosition() + data.getUsdtFrozenBuyPosition()) * data.getUsdtShareNumber());

                }
                double sellPL = 0;
                if (data.getUsdtSellPrice() > 0) {
                    sellPL = ((data.getUsdtSellPrice() - currency.getClose()) * (data.getUsdtSellPosition() + data.getUsdtFrozenSellPosition()) * data.getUsdtShareNumber());
                }

                double lossandp = buyPL + sellPL + data.getUsdtBuyPrincipalAmount() + data.getUsdtSellPrincipalAmount();
                if (lossandp >= 0) {
                    return (int) (data.getUsdtBuyLeverage() * data.getUsdtBalance() / (data.getUsdtShareNumber() * currency.getClose()));
                } else {
                    return (int) (data.getUsdtBuyLeverage() * (data.getUsdtBalance() + lossandp) / (data.getUsdtShareNumber() * currency.getClose()));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public void errorMes(int e, String msg) {

        //mTvsix.setVisibility(View.INVISIBLE);
        if (e == 4000) {
            MyApplication.getApp().setCurrentUser(null);
            if (!MyApplication.getApp().isLogin()) {
                binding.btnToLogin.setVisibility(View.VISIBLE);
                //vpTrust.setVisibility(View.GONE);
                binding.recyclersix.setVisibility(View.GONE);
                binding.mTvsix.setVisibility(View.GONE);
                binding.llDeal.setVisibility(View.GONE);
                SharedPreferenceInstance.getInstance().saveaToken("");
                SharedPreferenceInstance.getInstance().saveTOKEN("");

            } else {
                if (MyApplication.getApp().isLogin() && this.currency != null) {
                    currentPage = startPage;
                    historyPage = startPage;
                    mPresenter.getCurrentOrder(getmActivity().getToken(), sixinfo.getId(), startPage, pageSize);
//                mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), startPage, pageSize, this.currency.getSymbol(), "", "", "", "");
                }
            }
        } else {
            WonderfulCodeUtils.checkedErrorCode(getmActivity(), e, msg);
        }
        binding.refreshLayout.setEnabled(true);
        binding.refreshLayout.setRefreshing(false);
        //mTvsix.setVisibility(this.mHistoryData.size() == 0 ? View.VISIBLE : View.INVISIBLE);
    }

    /**
     * 提交委托后返回的信息(买入或者卖出成功)
     */
    @Override
    public void getDataLoad(int code, String message) {
        WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.put_list_ok) + "");
        if (code == 0) {
            binding.includeLayoutTextOne.mOneTCP.setText("");
            binding.includeLayoutTextTwo.mTwoTCP.setText("");
            binding.includeLayoutTextOne.mOneSeekBar.setProgress(0f);

            binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(0f);
            // 提交委托成功
            if (MyApplication.getApp().isLogin() && this.currency != null) {
                // 重新获取当前订单
                currentPage = startPage;
                historyPage = startPage;
                mPresenter.getCurrentOrder(getmActivity().getToken(), sixinfo.getId(), currentPage, pageSize);
                //重新获取用户合约账户信息
                mPresenter.getDetail(sixinfo.getId() + "", getmActivity().getToken());
//                mPresenter.getPositionList(sixinfo.getId() + "", getmActivity().getToken());
                // 重新刷新下盘口信息  也许是不用的
                mPresenter.getExchange(currency.getSymbol());
            }
        }
        if (sixPopFlat != null) {
            if (sixPopFlat.isShowing()) {
                sixPopFlat.dismiss();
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
    public void getswitch(switchpattern switchpattern) {
        if (switchpattern.getCode() == 0) {
            mPresenter.getDetail(sixinfo.getId() + "", getmActivity().getToken());
//            mPresenter.getPositionList(sixinfo.getId() + "", getmActivity().getToken());
            WonderfulToastUtils.showToast("" + switchpattern.getMessage());
        } else {
            WonderfulToastUtils.showToast("" + switchpattern.getMessage());
        }
    }


    @Override
    public void getdetail(Detail detail) {
        if (detail.getCode() == 0) {
            data = detail.getData();
            //仓 模式
//         if (detail.getData().getUsdtPattern().equals("FIXED")) {
            //TODO
            if ("FIXED".equals(detail.getData().getUsdtPattern())) {
                targetPattern = "1";
                binding.tvModel.setText(getActivity().getResources().getText(R.string.text_chase_model));
            } else {
                targetPattern = "0";
                binding.tvModel.setText(getActivity().getResources().getText(R.string.text_all_model));
            }

            //仓  倍数
            String buy = (int) detail.getData().getUsdtBuyLeverage() + "";
            String sell = (int) detail.getData().getUsdtSellLeverage() + "";
            buyprogres = buy;
            sellprogres = sell;
            String[] split = sixinfo.getLeverage().split(",");
            if (Integer.parseInt(buy) < Integer.parseInt(split[0])) {
                buyprogres = split[0];
            }
            if (Integer.parseInt(sell) < Integer.parseInt(split[0])) {
                sellprogres = split[0];
            }
            if (Integer.parseInt(buy) > Integer.parseInt(split[split.length - 1])) {
                buyprogres = split[split.length - 1];
            }
            if (Integer.parseInt(sell) > Integer.parseInt(split[split.length - 1])) {
                sellprogres = split[split.length - 1];
            }


            binding.includeLayoutTextOne.mOneDeal.setText(formatYuetwo(BigDecimal.valueOf(detail.getData().getUsdtBalance())) + "");
            binding.includeLayoutTextTwo.mTwoDeal.setText(formatYuetwo(BigDecimal.valueOf(detail.getData().getUsdtBalance())) + "");
            //张数  倍数
            if (mtabtype == 0) {
                if (check == 0) {
                    binding.includeLayoutTextOne.Zhang.setText(avaOpenBuy() + " " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = avaOpenBuy();
                    binding.tvMultiples.setText(buyprogres + "x");
                } else {
                    binding.includeLayoutTextTwo.Zhang2.setText(avaOpenSell() + " " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = avaOpenSell();
                    binding.tvMultiples.setText(sellprogres + "x");
                }
            } else {
                if (check == 0) {
                    binding.includeLayoutTextTwo.Zhang2.setText((int) data.getUsdtBuyPosition() + " " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = (int) data.getUsdtSellPosition();
                    binding.tvMultiples.setText(sellprogres + "x");
                } else {
                    binding.includeLayoutTextOne.Zhang.setText((int) data.getUsdtSellPosition() + " " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = (int) data.getUsdtBuyPosition();
                    binding.tvMultiples.setText(buyprogres + "x");
                }
            }
            refreshgranary(currency.getClose());
        } else {
            WonderfulToastUtils.showToast("" + detail.getMessage());
        }

    }


    public String getpoint(String s, double data, int i) {
        String format = new DecimalFormat(s).format(data);
        BigDecimal bg = new BigDecimal(format);
        String string = bg.setScale(i, BigDecimal.ROUND_DOWN).toPlainString();
        return string;
    }

    @Override
    public void GetModifyLeverage(modifyleverage modifyleverage) {
        if (modifyleverage.getCode() == 0) {
            WonderfulToastUtils.showToast(R.string.submit_ok);
            if (sixinfo.getLeverageType() == 1) {
                if (sixPopMultiplesView2.isShowing()) {
                    sixPopMultiplesView2.dismiss();
                }
            } else if (sixinfo.getLeverageType() == 2) {
                if (sixPopMultiplesView.isShowing()) {
                    sixPopMultiplesView.dismiss();
                }
            }
            mPresenter.getDetail(sixinfo.getId() + "", getmActivity().getToken());
//            mPresenter.getPositionList(sixinfo.getId() + "", getmActivity().getToken());
        } else {
            WonderfulToastUtils.showToast("" + modifyleverage.getMessage());
        }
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
    public void getDataLoaded(CurrentEntrust entrusts) {
        binding.btnToLogin.setVisibility(View.GONE);
        if (entrusts == null) {
            return;
        }
        setListData(entrusts);
        WonderfulLogUtils.logd("jiejie", "--当前委托啊--" + entrusts);
//        trustFragments.get(0).setListData(TrustFragment.TRUST_TYPE_CURRENT, entrusts);
    }

    public void setListData(CurrentEntrust list) {
        if (list != null && list.getContent().size() > 0) {
            if (now == 1) {
                binding.recyclersix.setVisibility(View.VISIBLE);
                binding.recyclersix.setAdapter(currentEntrustAdapter);
            } else {
                binding.recyclersix.setVisibility(View.GONE);
            }

            binding.mTvsix.setVisibility(View.GONE);
            mcurrenentrust.clear();
            mcurrenentrust.addAll(list.getContent());

            currentEntrustAdapter.notifyDataSetChanged();
        } else {
            binding.recyclersix.setVisibility(View.GONE);
            binding.mTvsix.setVisibility(View.VISIBLE);
        }
        binding.refreshLayout.setEnabled(true);
        binding.refreshLayout.setRefreshing(false);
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
            mPresenter.getCurrentOrder(getmActivity().getToken(), sixinfo.getId(), currentPage, pageSize);
//            } else {
//                mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), historyPage, pageSize, this.currency.getSymbol(), "", "", "", "");
//            }
            // mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), currentPage, pageSize, this.currency.getSymbol(), "", "", "", "");
            // mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), historyPage, pageSize, this.currency.getSymbol(), "", "", "", "");
            // 重新刷新下盘口信息  也许是不用的
            // mPresenter.getExchange(currency.getSymbol());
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

    // 格式化余额及可卖显示数据
    private String formatYuetwo(BigDecimal bYuE) {
        return bYuE.setScale(2, BigDecimal.ROUND_DOWN).toPlainString();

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
                binding.recyclersix.setVisibility(View.GONE);
                binding.llDeal.setVisibility(View.GONE);
            } else {
                binding.recyclersix.setVisibility(View.GONE);
                binding.llDeal.setVisibility(View.GONE);
                binding.btnToLogin.setVisibility(View.VISIBLE);
                SharedPreferenceInstance.getInstance().saveaToken("");
                SharedPreferenceInstance.getInstance().saveTOKEN("");
            }
        } else if (viewId == R.id.ll_history_trust) {
            setHistorySelected();
            if (MyApplication.getApp().isLogin()) {
                binding.btnToLogin.setVisibility(View.GONE);
                binding.recyclersix.setVisibility(View.VISIBLE);
                binding.llDeal.setVisibility(View.GONE);
                historyPage = startPage;
                mPresenter.getCurrentOrder(getmActivity().getToken(), sixinfo.getId(), currentPage, pageSize);
            } else {
                binding.recyclersix.setVisibility(View.GONE);
                binding.llDeal.setVisibility(View.GONE);
                binding.btnToLogin.setVisibility(View.VISIBLE);
                SharedPreferenceInstance.getInstance().saveaToken("");
                SharedPreferenceInstance.getInstance().saveTOKEN("");
            }
        } else if (viewId == R.id.ibMessage) {
            if (this.currency != null)
                KlineActivity.actionStart(getActivity(), this.currency.getSymbol(), "2");
        } else if (viewId == R.id.btn_toLogin) {
            toLoginOrCenter();
        } else if (viewId == R.id.mOneAdd) {
            try {
                double num = Double.valueOf(binding.includeLayoutTextOne.mOnePrice.getText().toString());
                binding.includeLayoutTextOne.mOnePrice.setText(String.valueOf(new DecimalFormat("#0.000").format(num + 0.01)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (viewId == R.id.mOneSum) {
            try {
                double num1 = Double.valueOf(binding.includeLayoutTextOne.mOnePrice.getText().toString());
                if ((num1 - 0.01) > 0) {
                    binding.includeLayoutTextOne.mOnePrice.setText(String.valueOf(new DecimalFormat("#0.000").format(num1 - 0.01)));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (viewId == R.id.mTwoAdd) {
            try {
                double num1 = Double.valueOf(binding.includeLayoutTextTwo.mTwoPrice.getText().toString());
                binding.includeLayoutTextTwo.mTwoPrice.setText(String.valueOf(new DecimalFormat("#0.000").format(num1 + 0.01)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (viewId == R.id.mTwoSub) {
            try {
                double num1 = Double.valueOf(binding.includeLayoutTextTwo.mTwoPrice.getText().toString());
                if ((num1 - 0.01) > 0) {
                    binding.includeLayoutTextTwo.mTwoPrice.setText(String.valueOf(new DecimalFormat("#0.000").format(num1 - 0.01)));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (viewId == R.id.text_to_all) {
            if (MyApplication.getApp().isLogin()) {
                TrustListConstractActivity.show(getActivity(), sixinfo.getId(), 1);
            } else {
                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            }
        } else if (viewId == R.id.btnOneBuy) {
            Buy();
        } else if (viewId == R.id.btnTwoPost) {
            Sale();
        } else if (viewId == R.id.rl_model_spinner) {
            if (MyApplication.getApp().isLogin()) {
                ShowModelPopupWindow();
            }
        } else if (viewId == R.id.ll_all_model) {
            if (targetPattern.equals("1")) {
                mPresenter.getSwitchPattern(getmActivity().getToken(), sixinfo.getId() + "", "0");
            }
            if (sixpopmodelView != null && sixpopmodelView.isShowing()) {
                sixpopmodelView.dismiss();
            }
        } else if (viewId == R.id.ll_chase_model) {
            if (targetPattern.equals("0")) {
                mPresenter.getSwitchPattern(getmActivity().getToken(), sixinfo.getId() + "", "1");
            }
            if (sixpopmodelView != null && sixpopmodelView.isShowing()) {
                sixpopmodelView.dismiss();
            }
        } else if (viewId == R.id.rl_entrust_spinner) {
            ShowEntrustPopupWindow();
        } else if (viewId == R.id.ll_limit_entrust) {
            binding.tvEntrust.setText(getActivity().getResources().getText(R.string.text_limit));
            binding.includeLayoutTextOne.mOnePrice.setHint(getActivity().getResources().getText(R.string.text_enter_price_constract));
            binding.includeLayoutTextOne.mOnePrice.setText("");
            binding.includeLayoutTextTwo.mTwoPrice.setHint(getActivity().getResources().getText(R.string.text_enter_price_constract));
            binding.includeLayoutTextTwo.mTwoPrice.setText("");
            binding.includeLayoutTextOne.mOnetriggerPrice.setText("");
            binding.includeLayoutTextTwo.mTwotriggerPrice2.setText("");
            type = "LIMIT_PRICE";
            binding.includeLayoutTextOne.mOneXian.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoXian.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoShi.setVisibility(View.GONE);
            binding.includeLayoutTextOne.mOneShi.setVisibility(View.GONE);
            binding.includeLayoutTextOne.mOneJiaoYi.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoJiaoYi.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoTCP.setHint(getActivity().getResources().getText(R.string.text_number));
            binding.includeLayoutTextOne.mOneTCP.setHint(getActivity().getResources().getText(R.string.text_number));
            binding.includeLayoutTextOne.mOneSeekBarLin.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoSeekBarLin.setVisibility(View.VISIBLE);
            binding.includeLayoutTextOne.mOnetrigger.setVisibility(View.GONE);
            binding.includeLayoutTextTwo.mTwotrigger2.setVisibility(View.GONE);
            if (sixPopEntrustView != null && sixPopEntrustView.isShowing()) {
                sixPopEntrustView.dismiss();
            }
        } else if (viewId == R.id.ll_Market_entrust) {
            binding.tvEntrust.setText(getActivity().getResources().getText(R.string.text_Market));
            binding.includeLayoutTextOne.mOnePrice.setHint(getActivity().getResources().getText(R.string.text_enter_price_constract));
            binding.includeLayoutTextOne.mOnePrice.setText("");
            binding.includeLayoutTextTwo.mTwoPrice.setHint(getActivity().getResources().getText(R.string.text_enter_price_constract));
            binding.includeLayoutTextTwo.mTwoPrice.setText("");
            binding.includeLayoutTextOne.mOnetriggerPrice.setText("");
            binding.includeLayoutTextTwo.mTwotriggerPrice2.setText("");
            type = "MARKET_PRICE";
            binding.includeLayoutTextOne.mOneXian.setVisibility(View.GONE);
            binding.includeLayoutTextTwo.mTwoXian.setVisibility(View.GONE);
            binding.includeLayoutTextTwo.mTwoShi.setVisibility(View.VISIBLE);
            binding.includeLayoutTextOne.mOneShi.setVisibility(View.VISIBLE);
            binding.includeLayoutTextOne.mOneJiaoYi.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoJiaoYi.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoTCP.setHint(getActivity().getResources().getText(R.string.text_number));
            binding.includeLayoutTextOne.mOneTCP.setHint(getActivity().getResources().getText(R.string.text_number));
            binding.includeLayoutTextOne.mOneSeekBarLin.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoSeekBarLin.setVisibility(View.VISIBLE);
            binding.includeLayoutTextOne.mOnetrigger.setVisibility(View.GONE);
            binding.includeLayoutTextTwo.mTwotrigger2.setVisibility(View.GONE);
            if (sixPopEntrustView != null && sixPopEntrustView.isShowing()) {
                sixPopEntrustView.dismiss();
            }
        } else if (viewId == R.id.ll_plan_entrust) {
            binding.tvEntrust.setText(getActivity().getResources().getText(R.string.text_plan_entrust));
            binding.includeLayoutTextOne.mOnePrice.setHint(getActivity().getResources().getText(R.string.default_market));
            binding.includeLayoutTextOne.mOnePrice.setText("");
            binding.includeLayoutTextTwo.mTwoPrice.setHint(getActivity().getResources().getText(R.string.default_market));
            binding.includeLayoutTextTwo.mTwoPrice.setText("");
            binding.includeLayoutTextOne.mOnetriggerPrice.setText("");
            binding.includeLayoutTextTwo.mTwotriggerPrice2.setText("");
            type = "PLAN_PRICE";
            binding.includeLayoutTextOne.mOneXian.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoXian.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoShi.setVisibility(View.GONE);
            binding.includeLayoutTextOne.mOneShi.setVisibility(View.GONE);
            binding.includeLayoutTextOne.mOneJiaoYi.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwoJiaoYi.setVisibility(View.VISIBLE);
            binding.includeLayoutTextOne.mOnetrigger.setVisibility(View.VISIBLE);
            binding.includeLayoutTextTwo.mTwotrigger2.setVisibility(View.VISIBLE);
            binding.includeLayoutTextOne.mOneSeekBarLin.setVisibility(View.GONE);
            binding.includeLayoutTextTwo.mTwoSeekBarLin.setVisibility(View.GONE);
            if (sixPopEntrustView != null && sixPopEntrustView.isShowing()) {
                sixPopEntrustView.dismiss();
            }
        } else if (viewId == R.id.rl_multiples_spinner) {
            if (MyApplication.getApp().isLogin()) {
                ShowMultiplesPopupWindow();
            }
        } else if (viewId == R.id.bu_true) {
            if (mtabtype == 0) {
                mPresenter.getModifyLeverage(sixinfo.getId() + "", sixPopMultiplesView.getprogress(), "0");
            } else if (mtabtype == 1) {
                mPresenter.getModifyLeverage(sixinfo.getId() + "", sixPopMultiplesView.getprogress(), "1");
            }
        } else if (viewId == R.id.bu_close) {
            if (sixPopMultiplesView != null && sixPopMultiplesView.isShowing()) {
                sixPopMultiplesView.dismiss();
            }
        } else if (viewId == R.id.bu_true2) {
            if (mtabtype == 0) {
                mPresenter.getModifyLeverage(sixinfo.getId() + "", sixPopMultiplesView2.getnumber(), "0");
            } else if (mtabtype == 1) {
                mPresenter.getModifyLeverage(sixinfo.getId() + "", sixPopMultiplesView2.getnumber(), "1");
            }
        } else if (viewId == R.id.bu_close2) {
            if (sixPopMultiplesView2 != null && sixPopMultiplesView2.isShowing()) {
                sixPopMultiplesView2.dismiss();
            }
        } else if (viewId == R.id.tv_flat1) {
            if (data == null || TextUtils.isEmpty(String.valueOf((int) data.getUsdtBuyPosition()))) {
                return;
            }
            sixPopFlat = new SixPopFlat(getActivity(), String.valueOf((int) data.getUsdtBuyPosition()), 1, sixinfo.getId(), mPresenter, this);
            sixPopFlat.showAtLocation(binding.llRoot, Gravity.BOTTOM, 0, 0);
        } else if (viewId == R.id.tv_flat2) {
            if (data == null || TextUtils.isEmpty(String.valueOf((int) data.getUsdtSellPosition()))) {
                return;
            }
            sixPopFlat = new SixPopFlat(getActivity(), String.valueOf((int) data.getUsdtSellPosition()), 2, sixinfo.getId(), mPresenter, this);
            sixPopFlat.showAtLocation(binding.llRoot, Gravity.BOTTOM, 0, 0);
        }
    }


    private void setHistorySelected() {
        now = 1;
        if (MyApplication.getApp().isLogin()) {
            binding.mTvsix.setVisibility(View.GONE);
            binding.tvCurrentTrust.setSelected(false);
            binding.tvHistoryTrust.setSelected(true);
            binding.currentTrustUnderline.setVisibility(View.GONE);
            binding.historyTrustUnderline.setVisibility(View.VISIBLE);
            historyPage = startPage;
            binding.llDeal.setVisibility(View.GONE);
            binding.recyclersix.setVisibility(View.VISIBLE);
            mcurrenentrust.clear();
            binding.recyclersix.setAdapter(currentEntrustAdapter);
            currentEntrustAdapter.notifyDataSetChanged();
            if (sixinfo != null) {
                mPresenter.getCurrentOrder(getmActivity().getToken(), sixinfo.getId(), currentPage, pageSize);
            }
//            mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), historyPage, pageSize, this.currency.getSymbol(), "", "", "", "");
        } else {
//            WonderfulToastUtils.showToast("请去登录");
//            MyApplication.getApp().loginAgain(getmActivity());
            SharedPreferenceInstance.getInstance().saveaToken("");
            SharedPreferenceInstance.getInstance().saveTOKEN("");
        }
    }

    private void setCurrentSelected() {
        if (MyApplication.getApp().isLogin()) {
            now = 0;
            if (binding.btnToLogin == null) {
                return;
            }
            binding.btnToLogin.setVisibility(View.GONE);
            binding.mTvsix.setVisibility(View.GONE);
            binding.tvCurrentTrust.setSelected(true);
            binding.tvHistoryTrust.setSelected(false);
            binding.currentTrustUnderline.setVisibility(View.VISIBLE);
            binding.historyTrustUnderline.setVisibility(View.GONE);
            binding.llDeal.setVisibility(View.GONE);
            binding.recyclersix.setVisibility(View.GONE);
            if (sixinfo != null) {
                mPresenter.getDetail(sixinfo.getId() + "", getmActivity().getToken());
//                mPresenter.getPositionList(sixinfo.getId() + "", getmActivity().getToken());
            }
        } else {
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
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            return;
        }

        if (MyApplication.realVerified != 1) {//1是已实名认证
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.realname) + "");
            return;
        }

        switch (type) {
            case "LIMIT_PRICE":
                price = binding.includeLayoutTextOne.mOnePrice.getText().toString();
                amout = binding.includeLayoutTextOne.mOneTCP.getText().toString();
                if (WonderfulStringUtils.isEmpty(price, amout)) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_entrust_price_number) + "");
                    return;
                }
                if (amout.contains("%")) {
                    String substring = amout.substring(0, amout.length() - 1);
                    if (substring.equals("0")) {
                        WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.number_big_zero) + "");
                        return;
                    }
                    double su = (Double.parseDouble(substring) / 100) * zhangs;
                    if (su < 1) {
                        amout = 1 + "";
                    } else {
                        amout = (int) su + "";
                    }
                }
                if (new BigDecimal(amout).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.number_big_zero) + "");
                    return;
                }
                if (new BigDecimal(price).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_ok_entrust_price) + "");
                    return;
                }

                entrusttype = 1;
                multiples = binding.tvMultiples.getText().toString().trim();
                if (mPresenter != null) {
                    if (mtabtype == 0) {
                        //  1:token 2:市价，限价，计划委托   3：买  0  卖  1 4：id  5：计划委托里触发价   6：价格  7：倍数  8  数量
                        mPresenter.getAddOrder(getmActivity().getToken(), entrusttype + "", "0", sixinfo.getId() + "", "0", price, multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples, amout);
                    } else if (mtabtype == 1) {
                        mPresenter.getcloseOrder(getmActivity().getToken(), entrusttype + "", "0", sixinfo.getId() + "", "0", price, multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples, amout);
                    }
                }
                break;
            case "MARKET_PRICE":
                price = "0.0";
                amout = binding.includeLayoutTextOne.mOneTCP.getText().toString();
                if (WonderfulStringUtils.isEmpty(price, amout)) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_number) + "");
                    return;
                }
                if (amout.contains("%")) {
                    String substring = amout.substring(0, amout.length() - 1);
                    if (substring.equals("0")) {
                        WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.number_big_zero) + "");
                        return;
                    }
                    double su = (Double.parseDouble(substring) / 100) * zhangs;
                    if (su < 1) {
                        amout = 1 + "";
                    } else {
                        amout = (int) su + "";
                    }
                }
                if (new BigDecimal(amout).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.number_big_zero) + "");
                    return;
                }
                entrusttype = 0;
                multiples = binding.tvMultiples.getText().toString().trim();
                if (mPresenter != null) {
                    if (mtabtype == 0) {
                        //  1:token 2:市价，限价，计划委托   3：买  0  卖  1 4：id  5：计划委托里触发价   6：价格  7：倍数  8  数量
                        mPresenter.getAddOrder(getmActivity().getToken(), entrusttype + "", "0", sixinfo.getId() + "", "0", price, multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples, amout);
                    } else if (mtabtype == 1) {
                        mPresenter.getcloseOrder(getmActivity().getToken(), entrusttype + "", "0", sixinfo.getId() + "", "0", price, multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples, amout);
                    }
                }
                break;
            case "PLAN_PRICE":
                String plan = "";
                price = binding.includeLayoutTextOne.mOnePrice.getText().toString();
                amout = binding.includeLayoutTextOne.mOneTCP.getText().toString();
                plan = binding.includeLayoutTextOne.mOnetriggerPrice.getText().toString();
                if (price.equals("")) {
                    price = "0";
                }
                if (WonderfulStringUtils.isEmpty(price, amout)) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_entrust_price_number) + "");
                    return;
                }
                if (new BigDecimal(amout).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.number_big_zero) + "");
                    return;
                }
                if (new BigDecimal(price).compareTo(BigDecimal.ZERO) < 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_ok_entrust_price) + "");
                    return;
                }
                entrusttype = 2;
                multiples = binding.tvMultiples.getText().toString().trim();
                if (mPresenter != null) {
                    if (mtabtype == 0) {
                        //  1:token 2:市价，限价，计划委托   3：买  0  卖  1 4：id  5：计划委托里触发价   6：价格  7：倍数  8  数量
                        mPresenter.getAddOrder(getmActivity().getToken(), entrusttype + "", "0", sixinfo.getId() + "", plan, price, multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples, amout);
                    } else if (mtabtype == 1) {
                        mPresenter.getcloseOrder(getmActivity().getToken(), entrusttype + "", "0", sixinfo.getId() + "", plan, price, multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples, amout);
                    }
                }
                break;
            default:
        }
    }

    private void Sale() {
        if (currency == null) return;
        if (!MyApplication.getApp().isLogin()) {
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            return;
        }

        if (MyApplication.realVerified != 1) {//1是已实名认证
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.realname) + "");
            return;
        }

        switch (type) {
            case "LIMIT_PRICE":
                price = binding.includeLayoutTextTwo.mTwoPrice.getText().toString();
                amout = binding.includeLayoutTextTwo.mTwoTCP.getText().toString();
                if (WonderfulStringUtils.isEmpty(price, amout)) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_entrust_price_number) + "");
                    return;
                }
                if (amout.contains("%")) {
                    String substring = amout.substring(0, amout.length() - 1);
                    if (substring.equals("0")) {
                        WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.number_big_zero) + "");
                        return;
                    }
                    double su = (Double.parseDouble(substring) / 100) * zhangs;
                    if (su < 1) {
                        amout = 1 + "";
                    } else {
                        amout = (int) su + "";
                    }
                }
                if (new BigDecimal(amout).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.number_big_zero) + "");
                    return;
                }
                if (new BigDecimal(price).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_ok_entrust_price) + "");
                    return;
                }

                entrusttype = 1;
                multiples = binding.tvMultiples.getText().toString().trim();
                if (mPresenter != null) {
                    if (mtabtype == 0) {
                        //  1:token 2:市价，限价，计划委托   3：买  0  卖  1 4：id  5：计划委托里触发价   6：价格  7：倍数  8  数量
                        mPresenter.getAddOrder(getmActivity().getToken(), entrusttype + "", "1", sixinfo.getId() + "", "0", price, multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples, amout);
                    }
                    if (mtabtype == 1) {
                        mPresenter.getcloseOrder(getmActivity().getToken(), entrusttype + "", "1", sixinfo.getId() + "", "0", price, multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples, amout);
                    }
                }
                break;
            case "MARKET_PRICE":
                price = "0.0";
                amout = binding.includeLayoutTextTwo.mTwoTCP.getText().toString();
                if (WonderfulStringUtils.isEmpty(price, amout)) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_number) + "");
                    return;
                }
                if (amout.contains("%")) {
                    String substring = amout.substring(0, amout.length() - 1);
                    if (substring.equals("0")) {
                        WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.number_big_zero) + "");
                        return;
                    }
                    double su = (Double.parseDouble(substring) / 100) * zhangs;
                    if (su < 1) {
                        amout = 1 + "";
                    } else {
                        amout = (int) su + "";
                    }
                }
                if (new BigDecimal(amout).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_ok_entrust_price) + "");
                    return;
                }
                entrusttype = 0;
                multiples = binding.tvMultiples.getText().toString().trim();
                if (mPresenter != null) {
                    if (mtabtype == 0) {
                        //  1:token 2:市价，限价，计划委托   3：买  0  卖  1 4：id  5：计划委托里触发价   6：价格  7：倍数  8  数量
                        mPresenter.getAddOrder(getmActivity().getToken(), entrusttype + "", "1", sixinfo.getId() + "", "0", price, multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples, amout);
                    }
                    if (mtabtype == 1) {

                        mPresenter.getcloseOrder(getmActivity().getToken(), entrusttype + "", "1", sixinfo.getId() + "", "0", price, multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples, amout);
                    }
                }
                break;
            case "PLAN_PRICE":
                String plan = "";
                price = binding.includeLayoutTextTwo.mTwoPrice.getText().toString();
                amout = binding.includeLayoutTextTwo.mTwoTCP.getText().toString();
                plan = binding.includeLayoutTextTwo.mTwotriggerPrice2.getText().toString();
                if (price.equals("")) {
                    price = "0";
                }
                if (WonderfulStringUtils.isEmpty(price, amout)) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_entrust_price_number) + "");
                    return;
                }
                if (new BigDecimal(amout).compareTo(BigDecimal.ZERO) <= 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.number_big_zero) + "");
                    return;
                }
                if (new BigDecimal(price).compareTo(BigDecimal.ZERO) < 0) {
                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.input_ok_entrust_price) + "");
                    return;
                }
                entrusttype = 2;
                multiples = binding.tvMultiples.getText().toString().trim();
                if (mPresenter != null) {
                    if (mtabtype == 0) {
                        //  1:token 2:市价，限价，计划委托   3：买  0  卖  1 4：id  5：计划委托里触发价   6：价格  7：倍数  8  数量
                        mPresenter.getAddOrder(getmActivity().getToken(), entrusttype + "", "1", sixinfo.getId() + "", plan, price, multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples, amout);
                    }
                    if (mtabtype == 1) {

                        mPresenter.getcloseOrder(getmActivity().getToken(), entrusttype + "", "1", sixinfo.getId() + "", plan, price, multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples, amout);
                    }
                }
                break;
            default:
        }
    }

    private void ShowModelPopupWindow() {
        sixpopmodelView = new SixPopModelView(getActivity(), this);
        sixpopmodelView.showAsDropDown(getActivity().findViewById(R.id.rl_model_spinner), 0, 0, Gravity.BOTTOM);
    }

    private void ShowEntrustPopupWindow() {
        sixPopEntrustView = new SixPopEntrustView(getActivity(), this);
        sixPopEntrustView.showAsDropDown(getActivity().findViewById(R.id.rl_entrust_spinner), 0, 0, Gravity.BOTTOM);
    }

    private void ShowMultiplesPopupWindow() {
        String progres = "1";
        if (mtabtype == 0) {
            progres = buyprogres;
        } else if (mtabtype == 1) {
            progres = sellprogres;
        }

        if (sixinfo.getLeverageType() == 1) {
            sixPopMultiplesView2 = new SixPopMultiplesView2(getActivity(), progres, sixinfo.getLeverage(), this);
            sixPopMultiplesView2.showAtLocation(getActivity().findViewById(R.id.llRoot), Gravity.BOTTOM, 0, 0);
        } else if (sixinfo.getLeverageType() == 2) {
            sixPopMultiplesView = new SixPopMultiplesView(getActivity(), progres, sixinfo.getLeverage(), this);
            sixPopMultiplesView.showAtLocation(getActivity().findViewById(R.id.llRoot), Gravity.BOTTOM, 0, 0);
        }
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
            case CONTRACT_PUSH_EXCHANGE_PLATE:
                WonderfulLogUtils.logd("jiejie", " 盘口变化的" + response.getResponse());
                try {
                    setResponse(response.getResponse());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            case CONTRACT_PUSH_EXCHANGE_ORDER_CANCELED:
            case CONTRACT_PUSH_EXCHANGE_ORDER_COMPLETED:
            case CONTRACT_PUSH_EXCHANGE_ORDER_TRADE:
                if (MyApplication.getApp().isLogin() && this.currency != null) {
                    currentPage = startPage;
                    historyPage = startPage;
                    mPresenter.getCurrentOrder(getmActivity().getToken(), sixinfo.getId(), currentPage, pageSize);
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

            if (mOneAdapter != null) {
                mOneAdapter.setList(mOne);
                mOneAdapter.notifyDataSetChanged();
            }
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
            mTwoAdapter.setList(mTow);
            mTwoAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void setPresenter(MainContract.SixPresenter presenter) {
        this.presenter = presenter;
    }

//    @Override
//    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
//        binding = FragmentContractUBinding.inflate(inflater, container, false);
//        return binding.getRoot();
//    }

    public void Clear() { //清空数量 和progress
        binding.includeLayoutTextOne.mOneTCP.setText("");
        binding.includeLayoutTextTwo.mTwoTCP.setText("");
        binding.includeLayoutTextOne.mOneSeekBar.setProgress(0);
        binding.includeLayoutTextTwo.mTwoSeekBar.setProgress(0);
        binding.includeLayoutTextOne.mOnePrice.setText("");
        binding.includeLayoutTextTwo.mTwoPrice.setText("");
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        //从k线返回把切换到当前持仓
        now = 0;
        if (currency != null) {
            mPresenter.getSymbolInfo(currency.getSymbol());
            setCurrentSelected();
        }
    }


    private void fillCodeView(long time) {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        timer = new CountDownTimer(time, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                String s = DateUtil.formatTimeNew(millisUntilFinished / 1000);
                binding.tvCountdown.setText(s);
            }

            @Override
            public void onFinish() {
                binding.tvCountdown.setText("00:00:00");
                timer.cancel();
                timer = null;
            }
        };
        timer.start();
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (binding!=null){
            binding = null;
        }
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        hideDialog();
        EventBus.getDefault().unregister(this);
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    //   @Override
    public void fff() {
        setCurrentSelected();
//      WonderfulToastUtils.showToast("我来了");
//      super.onResume();
    }


    @Override
    public void getPositionListDetail(List<PositionDetail.DatasBean.PositionsBean> positionDetailList, Map<String, Double> priceMap) {
        comPutePosition(positionDetailList, priceMap);
    }


    private String totalKs = "0";
    private String buyPosition = "0";
    private String sellPosition = "0";
    private String shareNumber = "0";
    private String profitAndLoss = "0";

    private String forcePriceBuy = "0";
    private String forcePriceSell = "0";

    private PositionDetail.DatasBean.PositionsBean buyBean;
    private PositionDetail.DatasBean.PositionsBean sellBean;

    private void comPutePosition(List<PositionDetail.DatasBean.PositionsBean> positionDetailList, Map<String, Double> priceMap) {
        if (positionDetailList != null && positionDetailList.size() > 0) {
            binding.mTvsix.setVisibility(View.GONE);
            binding.llDeal.setVisibility(View.VISIBLE);
            boolean isDisPlayBuy = false;
            boolean isDisPlaySell = false;
            //计算收益
            //遍历 构建多仓数据
            for (int i = 0; i < positionDetailList.size(); i++) {
                PositionDetail.DatasBean.PositionsBean position = positionDetailList.get(i);
                buyBean = position;
                if ("BUY".equals(position.getDirection()) && sixinfo.getId() == position.getContractId()) {
                    isDisPlayBuy = true;
                    //买&&本交易对
                    //杠杆倍数
                    binding.buyOne.setText(getActivity().getResources().getText(R.string.more_head) + " " + position.getLeverage() + "x");
                    //持仓量
                    binding.buyTwo.setText(position.getPosition() + "" + getActivity().getResources().getText(R.string.zhang));
                    //开仓均价
                    binding.buyFour.setText(getpoint("#.0000", position.getPrice(), 4) + "USDT");
                    //保证金
                    binding.buyFive.setText(getpoint("#.00", position.getPrincipalAmount(), 2) + "USDT");

                    //计算收益
                    String sub = NewBigDecimalUtils.sub(String.valueOf(this.currency.getClose()), String.valueOf(position.getPrice()));
                    String mul = NewBigDecimalUtils.mul(sub, String.valueOf(position.getPosition()));
                    String buyPl = NewBigDecimalUtils.mul2(mul, String.valueOf(position.getShareNumber()), 4);
                    if (NewBigDecimalUtils.isCompareZero(buyPl)) {
                        binding.buyEarnings.setText("+" + buyPl + " USDT");
                        binding.buyEarnings.setTextColor(getResources().getColor(R.color.typeGreen));
                    } else {
                        binding.buyEarnings.setText(buyPl + " USDT");
                        binding.buyEarnings.setTextColor(getResources().getColor(R.color.typeRed));
                    }

                    //收益率
                    String div = NewBigDecimalUtils.div(buyPl, String.valueOf(position.getPrincipalAmount()));
                    String plRtio = NewBigDecimalUtils.mul2(div, "100", 2);
                    if (NewBigDecimalUtils.isCompareZero(buyPl)) {
                        binding.buyRate.setText("+" + plRtio + " %");
                        binding.buyRate.setTextColor(getResources().getColor(R.color.typeGreen));
                    } else {
                        binding.buyRate.setText(plRtio + " %");
                        binding.buyRate.setTextColor(getResources().getColor(R.color.typeRed));
                    }
                    //可平量-可用仓位
                    String avaPosition = NewBigDecimalUtils.sub(String.valueOf(position.getPosition()), String.valueOf(position.getFrozenPosition()));
                    binding.buyThree.setText(avaPosition + "" + getActivity().getResources().getText(R.string.zhang));

                    //保证金率
                    String add = NewBigDecimalUtils.add(buyPl, String.valueOf(position.getPrincipalAmount()));
                    String div1 = NewBigDecimalUtils.div(add, String.valueOf(position.getPrincipalAmount()));
                    String div2 = NewBigDecimalUtils.div(div1, String.valueOf(position.getLeverage()));
                    String mRatio = NewBigDecimalUtils.mul2(div2, "100", 2);
                    binding.buySix.setText(mRatio + " %");

                    shareNumber = String.valueOf(position.getShareNumber());
                    buyPosition = String.valueOf(position.getPosition());
                    profitAndLoss = NewBigDecimalUtils.add(profitAndLoss, buyPl);
                    forcePriceBuy = String.valueOf(position.getForcePrice());

                    if (!NewBigDecimalUtils.isCompareZero(buyPl)) {
                        if ("CROSSED".equals(data.getUsdtPattern())) {
                            totalKs = NewBigDecimalUtils.add(totalKs, buyPl);
                        }
                    }
                } else if ("SELL".equals(position.getDirection()) && position.getContractId() == sixinfo.getId()) {
                    //卖&&本交易对
                    sellBean = position;
                    isDisPlaySell = true;
                    //杠杆倍数
                    binding.sellOne.setText(getActivity().getResources().getText(R.string.more_head) + " " + position.getLeverage() + "x");
                    //持仓量
                    binding.sellTwo.setText(position.getPosition() + "" + getActivity().getResources().getText(R.string.zhang));
                    //开仓均价
                    binding.sellFour.setText(getpoint("#.0000", position.getPrice(), 4) + "USDT");
                    //保证金
                    binding.sellFive.setText(getpoint("#.00", position.getPrincipalAmount(), 2) + "USDT");

                    //计算收益
                    String sub = NewBigDecimalUtils.sub(String.valueOf(position.getPrice()), String.valueOf(this.currency.getClose()));
                    String mul = NewBigDecimalUtils.mul(sub, String.valueOf(position.getPosition()));
                    String sellPL = NewBigDecimalUtils.mul2(mul, String.valueOf(position.getShareNumber()), 4);

                    if (NewBigDecimalUtils.isCompareZero(sellPL)) {
                        binding.sellEarnings.setText("+" + sellPL + " USDT");
                        binding.sellEarnings.setTextColor(getResources().getColor(R.color.typeGreen));
                    } else {
                        binding.sellEarnings.setText(sellPL + " USDT");
                        binding.sellEarnings.setTextColor(getResources().getColor(R.color.typeRed));
                    }

                    //收益率
                    String div = NewBigDecimalUtils.div(sellPL, String.valueOf(position.getPrincipalAmount()));
                    String plRtio = NewBigDecimalUtils.mul2(div, "100", 2);
                    if (NewBigDecimalUtils.isCompareZero(sellPL)) {
                        binding.sellRate.setText("+" + plRtio + " %");
                        binding.sellRate.setTextColor(getResources().getColor(R.color.typeGreen));
                    } else {
                        binding.sellRate.setText(plRtio + " %");
                        binding.sellRate.setTextColor(getResources().getColor(R.color.typeRed));
                    }

                    //可平量-可用仓位
                    String avaPosition = NewBigDecimalUtils.sub(String.valueOf(position.getPosition()), String.valueOf(position.getFrozenPosition()));
                    binding.sellThree.setText(avaPosition + "" + getActivity().getResources().getText(R.string.zhang));

                    //保证金率
                    String add = NewBigDecimalUtils.add(sellPL, String.valueOf(position.getPrincipalAmount()));
                    String div1 = NewBigDecimalUtils.div(add, String.valueOf(position.getPrincipalAmount()));
                    String div2 = NewBigDecimalUtils.div(div1, String.valueOf(position.getLeverage()));
                    String mRatio = NewBigDecimalUtils.mul2(div2, "100", 2);
                    binding.sellSix.setText(mRatio + " %");

                    profitAndLoss = NewBigDecimalUtils.add(profitAndLoss, sellPL);
                    sellPosition = String.valueOf(position.getPosition());
                    forcePriceSell = String.valueOf(position.getForcePrice());
                    if (!NewBigDecimalUtils.isCompareZero(sellPL)) {
                        if ("CROSSED".equals(data.getUsdtPattern())) {
                            totalKs = NewBigDecimalUtils.add(totalKs, sellPL);
                        }
                    }
                } else if ("BUY".equals(position.getDirection()) && position.getContractId() != sixinfo.getId()) {
                    //买&&非本交易对
                    if (position.getPosition() > 0) {
                        Double aDouble = priceMap.get(position.getSymbol());
                        String sub = NewBigDecimalUtils.sub(String.valueOf(aDouble), String.valueOf(position.getPrice()));
                        String mul = NewBigDecimalUtils.mul(sub, String.valueOf(position.getPosition()));
                        String buyPL = NewBigDecimalUtils.mul(mul, String.valueOf(position.getShareNumber()));
                        profitAndLoss = NewBigDecimalUtils.add(profitAndLoss, buyPL);
                        if (!NewBigDecimalUtils.isCompareZero(buyPL)) {
                            totalKs = NewBigDecimalUtils.add(totalKs, buyPL);
                        }
                    }
                } else if ("SELL".equals(position.getDirection()) && position.getContractId() != sixinfo.getId()) {
                    //卖&&非本交易对
                    if (position.getPosition() > 0) {
                        Double aDouble = priceMap.get(position.getSymbol());
                        String sub = NewBigDecimalUtils.sub(String.valueOf(position.getPrice()), String.valueOf(aDouble));
                        String mul = NewBigDecimalUtils.mul(sub, String.valueOf(position.getPosition()));
                        String sellPL = NewBigDecimalUtils.mul(mul, String.valueOf(position.getShareNumber()));
                        profitAndLoss = NewBigDecimalUtils.add(profitAndLoss, sellPL);
                        if (!NewBigDecimalUtils.isCompareZero(sellPL)) {
                            totalKs = NewBigDecimalUtils.add(totalKs, sellPL);
                        }
                    }
                }
            }
            if (isDisPlayBuy || isDisPlaySell) {
                binding.mTvsix.setVisibility(View.GONE);
                binding.llDeal.setVisibility(View.VISIBLE);
                if (isDisPlayBuy) {
                    binding.llBuy.setVisibility(View.VISIBLE);
                } else {
                    binding.llBuy.setVisibility(View.GONE);
                }
                if (isDisPlaySell) {
                    binding.llSell.setVisibility(View.VISIBLE);
                } else {
                    binding.llSell.setVisibility(View.GONE);
                }
            } else {
                binding.mTvsix.setVisibility(View.VISIBLE);
                binding.llDeal.setVisibility(View.GONE);
            }

        } else {
            binding.mTvsix.setVisibility(View.VISIBLE);
            binding.llDeal.setVisibility(View.GONE);
        }

        //计算强平价格 只有全仓模式才计算
        if (data != null) {
            if ("CROSSED".equals(data.getUsdtPattern())) {
                //对冲
                //可用余额 只计算亏损
                String ableBalance = NewBigDecimalUtils.add(String.valueOf(data.getUsdtBalance()), totalKs);
                if (NewBigDecimalUtils.isCompareNumber(buyPosition, sellPosition) == 1) {
                    //多仓大于空仓
                    String lastNum = NewBigDecimalUtils.mul(NewBigDecimalUtils.sub(buyPosition, sellPosition), shareNumber);
                    String mm = NewBigDecimalUtils.div(NewBigDecimalUtils.mul(lastNum, String.valueOf(buyBean.getPrice())), String.valueOf(buyBean.getLeverage()));
                    String tmm = NewBigDecimalUtils.mul(NewBigDecimalUtils.mul(lastNum, String.valueOf(buyBean.getPrice())), String.valueOf(sixinfo.getMaintenanceMarginRate()));
                    //多仓
                    forcePriceBuy = NewBigDecimalUtils.div(NewBigDecimalUtils.add(ableBalance, NewBigDecimalUtils.sub(mm, tmm)), lastNum);
                    //如果强平价格小于0 则强平价格为0
                    if (!NewBigDecimalUtils.isCompareZero(forcePriceBuy)) {
                        forcePriceBuy = "0";
                    }
                    forcePriceSell = "0";
                } else if (NewBigDecimalUtils.isCompareNumber(buyPosition, sellPosition) == -1) {
                    //空仓大于多仓
                    String lastNum = NewBigDecimalUtils.mul(NewBigDecimalUtils.sub(sellPosition, buyPosition), shareNumber);
                    String mm = NewBigDecimalUtils.div(NewBigDecimalUtils.mul(lastNum, String.valueOf(sellBean.getPrice())), String.valueOf(sellBean.getLeverage()));
                    String tmm = NewBigDecimalUtils.mul(NewBigDecimalUtils.mul(lastNum, String.valueOf(sellBean.getPrice())), String.valueOf(sixinfo.getMaintenanceMarginRate()));
                    //空仓
                    forcePriceSell = NewBigDecimalUtils.add(String.valueOf(sellBean.getPrice()), NewBigDecimalUtils.div(NewBigDecimalUtils.add(ableBalance, NewBigDecimalUtils.sub(mm, tmm)), lastNum));
                    if (!NewBigDecimalUtils.isCompareZero(forcePriceSell)) {
                        forcePriceSell = "0";
                    }
                    forcePriceBuy = "0";
                } else if (NewBigDecimalUtils.isCompareNumber(buyPosition, sellPosition) == 0) {
                    //多仓等于空仓
                    forcePriceBuy = "0";
                    forcePriceSell = "0";
                }
            }

            binding.buySevent.setText(NewBigDecimalUtils.reserveDecimalPoint(forcePriceBuy, 2) + "USDT");
            binding.sellSevent.setText(NewBigDecimalUtils.reserveDecimalPoint(forcePriceSell, 2) + "USDT");
        }
    }
}
