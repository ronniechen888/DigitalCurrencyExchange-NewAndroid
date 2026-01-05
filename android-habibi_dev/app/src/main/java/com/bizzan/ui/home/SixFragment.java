package com.bizzan.ui.home;

import android.content.Intent;
import android.os.Bundle;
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
import com.bizzan.base.BaseTransFragment;
import com.bizzan.databinding.FragmentSixBinding;
import com.bizzan.databinding.LayoutTextOne2Binding;
import com.bizzan.databinding.LayoutTextTwo2Binding;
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
import com.bizzan.ui.home.presenter.SixImpl;
import com.bizzan.ui.kline.KlineActivity;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.ui.option.OptionActivityKt;
import com.bizzan.utils.IMyTextChange;
import com.bizzan.utils.LoadDialog;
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
import java.util.List;
import java.util.Map;

import okhttp3.Request;

/**
 * @author: wuzongjie
 * time  : 2018/4/17 0017 15:20
 */
public class SixFragment extends BaseTransFragment implements MainContract.SixView, RadioGroup.OnCheckedChangeListener, ISixContract.View, View.OnClickListener {
    public static final String TAG = SixFragment.class.getSimpleName();

    private FragmentSixBinding binding;
    private LayoutTextOne2Binding includeOneBinding;
    private LayoutTextTwo2Binding includeTwoBinding;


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

    @Override
    public void getAccuracy(final int one, final int two, SixInfo info) {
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
            includeOneBinding.mOneYuE.setText((int) sixinfo.getShareNumber() + " USDT");
            includeTwoBinding.mTwoYuE.setText((int) sixinfo.getShareNumber() + " USDT");

            //获取全仓还是逐仓
            if (MyApplication.getApp().isLogin()) {
                System.out.println(sixinfo.getId() + "");
                System.out.println(SharedPreferenceInstance.getInstance().getTOKEN());
                mPresenter.getDetail(sixinfo.getId() + "", SharedPreferenceInstance.getInstance().getTOKEN());
            }
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_six;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentSixBinding.bind(rootView);
        // 获取 include 布局的绑定
        includeOneBinding = LayoutTextOne2Binding.bind(binding.includeLayoutTextOne2.getRoot());
        includeTwoBinding = LayoutTextTwo2Binding.bind(binding.includeLayoutTextTwo2.getRoot());

        // 设置点击监听器
        includeOneBinding.mOneAdd.setOnClickListener(this);
        includeOneBinding.mOneSum.setOnClickListener(this);
        includeOneBinding.btnOneBuy.setOnClickListener(this);

        includeTwoBinding.mTwoAdd.setOnClickListener(this);
        includeTwoBinding.mTwoSub.setOnClickListener(this);
        includeTwoBinding.btnTwoPost.setOnClickListener(this);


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
        includeOneBinding.mOneAdd.setOnClickListener(this);
        includeOneBinding.mOneSum.setOnClickListener(this);
        includeTwoBinding.mTwoAdd.setOnClickListener(this);
        includeTwoBinding.mTwoSub.setOnClickListener(this);
        includeOneBinding.btnOneBuy.setOnClickListener(this);
        includeTwoBinding.btnTwoPost.setOnClickListener(this);
        binding.ibMessage.setOnClickListener(this);
        binding.btnToLogin.setOnClickListener(this);
        binding.llCurrentTrust.setOnClickListener(this);
        binding.llHistoryTrust.setOnClickListener(this);
        binding.rlModelSpinner.setOnClickListener(this);
        binding.rlEntrustSpinner.setOnClickListener(this);
        binding.rlMultiplesSpinner.setOnClickListener(this);
        binding.tvFlat1.setOnClickListener(this);
        binding.tvFlat2.setOnClickListener(this);
        binding.tvTitleOption.setOnClickListener(this);
        // 买入价格的变化
        includeOneBinding.mOnePrice.addTextChangedListener(new IMyTextChange() {
            @Override
            public void afterTextChanged(Editable editable) {
                super.afterTextChanged(editable);
                if (currency == null) return;
                try {
                    mOneTextPrice = Double.valueOf(includeOneBinding.mOnePrice.getText().toString());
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
        includeTwoBinding.mTwoPrice.addTextChangedListener(new IMyTextChange() {
            @Override
            public void afterTextChanged(Editable editable) {
                super.afterTextChanged(editable);
                if (currency == null) return;
                try {
                    mTwoTextPrice = Double.valueOf(includeTwoBinding.mTwoPrice.getText().toString());

                } catch (Exception e) {
                    mTwoTextPrice = 0;
                }
                if (type.equals("LIMIT_PRICE")) {
                    if ("CNY".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                        mTwoMyText = mTwoText * mTwoTextPrice;
                    } else {
                        mTwoMyText = mTwoText * mTwoTextPrice * MainActivity.rate;
                    }
                    if (!TextUtils.isEmpty(includeTwoBinding.mTwoTCP.getText())) {
                        includeTwoBinding.mTwoDeal.setText(String.valueOf(WonderfulMathUtils.getRundNumber(mul(mTwoText * mTwoTextPrice, 1), 5, null) + " " +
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
        includeOneBinding.mOneTCP.addTextChangedListener(new IMyTextChange() {
            @Override
            public void afterTextChanged(Editable editable) {
                super.afterTextChanged(editable);
                if (currency == null) return;
            }
        });
        includeOneBinding.mOneTCP.setOnFocusChangeListener(new View.
                OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    // 此处为得到焦点时的处理内容
                    if (includeOneBinding.mOneTCP.getText().toString().contains("%")) {
                        isinput = 1;
                        includeOneBinding.mOneTCP.setText("");
                        includeOneBinding.mOneSeekBar.setProgress(0);
                    }
                } else {
                    // 此处为失去焦点时的处理内容
                    isinput = 0;
                }
            }
        });
        includeOneBinding.mOneSeekBar.setOnProgressChangedListener(new BubbleSeekBar.OnProgressChangedListenerAdapter() {
            @Override
            public void onProgressChanged(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat, boolean fromUser) {
                if (fromUser) {  //是否用户设置progress
                    includeOneBinding.mOneTCP.setText(progress + "%");
                    includeOneBinding.mOneTCP.clearFocus();
                }
            }

            @Override
            public void getProgressOnActionUp(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat) {
            }

            @Override
            public void getProgressOnFinally(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat, boolean fromUser) {
            }
        });

        binding.includeLayoutTextOne2.mOneSeekBar.setCustomSectionTextArray(new BubbleSeekBar.CustomSectionTextArray() {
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
        includeTwoBinding.mTwoTCP.addTextChangedListener(new IMyTextChange() {
            @Override
            public void afterTextChanged(Editable editable) {
                super.afterTextChanged(editable);
                if (currency == null) return;
            }
        });
        includeTwoBinding.mTwoTCP.setOnFocusChangeListener(new View.
                OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    // 此处为得到焦点时的处理内容
                    if (includeTwoBinding.mTwoTCP.getText().toString().contains("%")) {
                        isinput = 1;
                        includeTwoBinding.mTwoTCP.setText("");
                        includeTwoBinding.mTwoSeekBar.setProgress(0);
                    }
                } else {
                    // 此处为失去焦点时的处理内容
                    isinput = 0;
                }
            }
        });
        includeTwoBinding.mTwoSeekBar.setOnProgressChangedListener(new BubbleSeekBar.OnProgressChangedListenerAdapter() {
            @Override
            public void onProgressChanged(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat, boolean fromUser) {
                if (fromUser) {  //是否用户设置progress
                    includeTwoBinding.mTwoTCP.setText(progress + "%");
                    includeTwoBinding.mTwoTCP.clearFocus();
                }
            }

            @Override
            public void getProgressOnActionUp(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat) {
            }

            @Override
            public void getProgressOnFinally(BubbleSeekBar bubbleSeekBar, int progress, float progressFloat, boolean fromUser) {
            }
        });
        includeTwoBinding.mTwoSeekBar.setCustomSectionTextArray(new BubbleSeekBar.CustomSectionTextArray() {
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
                        includeOneBinding.mOnePrice.setText(binding.mTvPanJia.getText());
                    } else {
                        includeTwoBinding.mTwoPrice.setText(binding.mTvPanJia.getText());
                    }
                } else {
                    if (mtabtype == 0) {
                        includeTwoBinding.mTwoPrice.setText(binding.mTvPanJia.getText());
                    } else {
                        includeOneBinding.mOnePrice.setText(binding.mTvPanJia.getText());
                    }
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
        List<String> tabs = Arrays.asList(getResources().getStringArray(R.array.home_six_top_tab));
        binding.tab.addTab(binding.tab.newTab().setText(tabs.get(0)));
        binding.tab.addTab(binding.tab.newTab().setText(tabs.get(1)));
        binding.tab.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {  //开仓
                    mtabtype = 0;
                    binding.mTabOne.setText(R.string.text_open_many);
                    binding.mTabTwo.setText(R.string.text_open_null);
                    includeOneBinding.btnOneBuy.setText(R.string.buyOpenmore);
                    includeTwoBinding.btnTwoPost.setText(R.string.sellOpennull);
                    includeOneBinding.tvZhangColor.setText(R.string.Openmore);
                    includeTwoBinding.tvZhangColor2.setText(R.string.Opennull);
                    includeOneBinding.mOnetriggerPrice.setText("");
                    includeTwoBinding.mTwotriggerPrice2.setText("");
                    if (check == 0) {
                        includeOneBinding.mOneLayout.setVisibility(View.VISIBLE);
                        includeTwoBinding.mTwoLayout.setVisibility(View.GONE);
                        binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.white));
                        binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                    } else {
                        includeOneBinding.mOneLayout.setVisibility(View.GONE);
                        includeTwoBinding.mTwoLayout.setVisibility(View.VISIBLE);
                        binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                        binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.white));
                    }

                    binding.mTabOne.setBackgroundResource(R.drawable.selector_left_buy_background);
                    binding.mTabTwo.setBackgroundResource(R.drawable.selector_right_buy_background);
                    if (MyApplication.getApp().isLogin()) {
                        includeOneBinding.Zhang.setText(avaOpenBuy() + "" + getActivity().getResources().getText(R.string.zhang));
                        includeTwoBinding.Zhang2.setText(avaOpenSell() + "" + getActivity().getResources().getText(R.string.zhang));
                        if (check == 0) {
                            zhangs = avaOpenBuy();
                        } else {
                            zhangs = avaOpenSell();
                        }
                    } else {
                        includeOneBinding.Zhang.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                        includeTwoBinding.Zhang2.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                        zhangs = 0;
                    }
                    Clear();
                } else if (tab.getPosition() == 1) {  //平仓
                    mtabtype = 1;
                    binding.mTabOne.setText(R.string.text_flatmore);
                    binding.mTabTwo.setText(R.string.text_flatnull);
                    includeOneBinding.btnOneBuy.setText(R.string.buyflatnull);
                    includeTwoBinding.btnTwoPost.setText(R.string.sellflatmore);
                    includeOneBinding.tvZhangColor.setText(R.string.flatnull);
                    includeTwoBinding.tvZhangColor2.setText(R.string.flatmore);
                    includeOneBinding.mOnetriggerPrice.setText("");
                    includeTwoBinding.mTwotriggerPrice2.setText("");
                    if (check == 0) {
                        binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.white));
                        binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                        includeOneBinding.mOneLayout.setVisibility(View.GONE);
                        includeTwoBinding.mTwoLayout.setVisibility(View.VISIBLE);
                    } else {
                        binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                        binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.white));
                        includeOneBinding.mOneLayout.setVisibility(View.VISIBLE);
                        includeTwoBinding.mTwoLayout.setVisibility(View.GONE);
                    }
                    binding.mTabOne.setBackgroundResource(R.drawable.selector_left_sell_background);
                    binding.mTabTwo.setBackgroundResource(R.drawable.selector_right_sell_background);
                    if (MyApplication.getApp().isLogin()) {
                        if (data != null) {
                            includeTwoBinding.Zhang2.setText((int) data.getUsdtBuyPosition() + " " + getActivity().getResources().getText(R.string.zhang));
                            includeOneBinding.Zhang.setText((int) data.getUsdtSellPosition() + " " + getActivity().getResources().getText(R.string.zhang));
                            if (check == 0) {
                                zhangs = (int) data.getUsdtBuyPosition();
                            } else {
                                zhangs = (int) data.getUsdtSellPosition();
                            }
                        }
                    } else {
                        includeTwoBinding.Zhang2.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                        includeOneBinding.Zhang.setText("0 " + getActivity().getResources().getText(R.string.zhang));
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
                    mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), sixinfo.getId(), startPage, pageSize);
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
        includeOneBinding.mOnePrice.setText(null);
        includeTwoBinding.mTwoPrice.setText(null);
        includeOneBinding.mOneTCP.setText(null);
        includeTwoBinding.mTwoTCP.setText(null);
        includeOneBinding.mOnetriggerPrice.setText(null);
        includeTwoBinding.mTwotriggerPrice2.setText(null);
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
                            includeOneBinding.mOnePrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        } else {
                            includeTwoBinding.mTwoPrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        }
                    } else {
                        if (mtabtype == 0) {
                            includeTwoBinding.mTwoPrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        } else {
                            includeOneBinding.mOnePrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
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
                            includeOneBinding.mOnePrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        } else {
                            includeTwoBinding.mTwoPrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        }
                    } else {
                        if (mtabtype == 0) {
                            includeTwoBinding.mTwoPrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        } else {
                            includeOneBinding.mOnePrice.setText(String.valueOf(WonderfulMathUtils.getRundNumber(Double.valueOf(e.getPrice()), oneAccuracy, null)));
                        }
                    }
                }
            }
        }
    };

    private void showBottomFragment(CurrentEntrust.ContentBean contentBean) {
        EntrustConstractDialogFragment entrustConstractDialogFragment =
                EntrustConstractDialogFragment.getInstance(contentBean);
        entrustConstractDialogFragment.show(getActivity().getSupportFragmentManager(), "bottom");
        entrustConstractDialogFragment.setCallback(new EntrustConstractDialogFragment.OperateCallback() {
            @Override
            public void cancleOrder(String entrustId) {
                // 撤消
                if (mPresenter != null) {
                    displayLoadingPopup();
                    mPresenter.getCancelEntrust(SharedPreferenceInstance.getInstance().getTOKEN(), entrustId);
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
            includeOneBinding.mOnePrice.setText(v);
            includeTwoBinding.mTwoPrice.setText(v);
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
            binding.mTvPanJia.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) :
                    ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
        }
        if (currency != null) {
            if ("CNY".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                binding.mTvMoney.setText(String.valueOf("≈ " + WonderfulMathUtils.getRundNumber(currency.getClose() * 1 * currency.getBaseUsdRate(),
                        2, null) + " CNY"));
            } else {
                binding.mTvMoney.setText(String.valueOf("≈ " + WonderfulMathUtils.getRundNumber(currency.getClose() * MainActivity.rate,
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
            EventBus.getDefault().post(new SocketMessage(1, ISocket.CMD.SUBSCRIBE_EXCHANGE_TRADE_CONTRACT,
                    buildGetBodyJson(symbol).toString().getBytes()));
        } else {
            // 需要ID
            EventBus.getDefault().post(new SocketMessage(1, ISocket.CMD.SUBSCRIBE_EXCHANGE_TRADE_CONTRACT,
                    buildGetBodyJson(symbol, id).toString().getBytes()));
        }
        oldSymbol = symbol;
    }

    /**
     * 这里取消某个币盘口的信息
     */
    private void stop(String symbol, int id) {
        if (id == 0) {
            EventBus.getDefault().post(new SocketMessage(1, ISocket.CMD.UNSUBSCRIBE_EXCHANGE_TRADE_CONTRACT,
                    buildGetBodyJson(symbol).toString().getBytes()));
        } else {
            EventBus.getDefault().post(new SocketMessage(1, ISocket.CMD.UNSUBSCRIBE_EXCHANGE_TRADE_CONTRACT,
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
        Log.i("six", "执行函数：resetSymbol" + this.currency.getSymbol());
        if (this.currency != null) {
            setCurrentSelected();
            binding.includeLayoutTextOne2.mOneSeekBar.setProgress(0f);
            binding.includeLayoutTextTwo2.mTwoSeekBar.setProgress(0f);
            binding.includeLayoutTextTwo2.mTwoDeal.setText("--");


            setPriceNull();
            String format2 = new DecimalFormat("#0.00000000").format(currency.getClose());
            BigDecimal bg2 = new BigDecimal(format2);
            String v2 = bg2.setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
            includeOneBinding.mOnePrice.setText(v2);
            includeTwoBinding.mTwoPrice.setText(v2);
            // 获取盘口信息
            mPresenter.getExchange(this.currency.getSymbol());
            // 获取当前币种精确度
            mPresenter.getSymbolInfo(this.currency.getSymbol());
            // 如果是登录状态
            if (!WonderfulStringUtils.isEmpty(SharedPreferenceInstance.getInstance().getTOKEN())) {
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
            binding.mTvPanJia.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) :
                    ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
            if ("CNY".equals(currency.getSymbol().substring(currency.getSymbol().indexOf("/") + 1, currency.getSymbol().length()))) {
                binding.mTvMoney.setText(String.valueOf("≈" + WonderfulMathUtils.getRundNumber(currency.getClose() * 1 * currency.getBaseUsdRate(),
                        2, null) + "CNY"));
            } else {
                binding.mTvMoney.setText(String.valueOf("≈" + WonderfulMathUtils.getRundNumber(currency.getClose() * MainActivity.rate,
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
                now = 0;
                binding.tvTitle.setText(symbol + " " + getActivity().getResources().getText(R.string.constract));
                binding.textTitleAmount.setText(getActivity().getResources().getText(R.string.number) + "\n" + "(" + symbol.substring(0, symbol.indexOf("/")) + ")");
                binding.textTitlePrice.setText(getActivity().getResources().getText(R.string.price) + "\n" + "(" + symbol.substring(symbol.indexOf("/") + 1) + ")");

                binding.includeLayoutTextOne2.mOneTCP.setText(null);
                binding.includeLayoutTextTwo2.mTwoTCP.setText(null);
                binding.includeLayoutTextOne2.mOneSeekBar.setProgress(0f);

                binding.includeLayoutTextTwo2.mTwoSeekBar.setProgress(0f);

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
                    binding.mTvMoney.setText(String.valueOf("≈ " + WonderfulMathUtils.getRundNumber(currency.getClose() * MainActivity.rate,
                            2, null) + " CNY"));
                }
            }
            if (now == 0) { //0 当前持仓  1当前委托
                refreshgranary(currency.getClose());
            }

        }
    }

    //刷新当前持仓
    private void refreshgranary(Double close) {
        if (!MyApplication.getApp().isLogin()) {
            return;
        }
        if (data == null) return;
        if (data.getUsdtBuyPosition() > 0 || data.getUsdtFrozenBuyPosition() > 0) {
            if (now == 0) {
                binding.llDeal.setVisibility(View.VISIBLE);
                binding.mTvsix.setVisibility(View.GONE);
                //切换币种时刷新将买卖全部显示出来，
                binding.llBuy.setVisibility(View.VISIBLE);
                binding.llSell.setVisibility(View.VISIBLE);
            }
        } else if (data.getUsdtSellPosition() > 0 || data.getUsdtFrozenSellPosition() > 0) {
            if (now == 0) {
                binding.llDeal.setVisibility(View.VISIBLE);
                binding.mTvsix.setVisibility(View.GONE);
                //切换币种时刷新将买卖全部显示出来，
                binding.llBuy.setVisibility(View.VISIBLE);
                binding.llSell.setVisibility(View.VISIBLE);
            }
        } else {
            binding.llDeal.setVisibility(View.GONE);
            binding.mTvsix.setVisibility(View.VISIBLE);
            return;
        }
        //当前持仓
        // 构建多仓数据
        if (data.getUsdtBuyPosition() > 0 || data.getUsdtFrozenBuyPosition() > 0) {
            double buyPL = (close / data.getUsdtBuyPrice() - 1) * (data.getUsdtBuyPosition() + data.getUsdtFrozenBuyPosition()) * data.getUsdtShareNumber();
            //收益
            if (buyPL > 0) {
                binding.buyEarnings.setText("+" + getpoint("#.0000", buyPL, 4) + " USDT");
                binding.buyEarnings.setTextColor(getResources().getColor(R.color.typeGreen));
            } else {
                binding.buyEarnings.setText(getpoint("#.0000", buyPL, 4) + " USDT");
                binding.buyEarnings.setTextColor(getResources().getColor(R.color.typeRed));
            }
            //收益率
            double rate = (buyPL / data.getUsdtBuyPrincipalAmount()) * 100;
            if (rate > 0) {
                binding.buyRate.setText("+" + getpoint("#.00", rate, 2) + " %");
                binding.buyRate.setTextColor(getResources().getColor(R.color.typeGreen));
            } else {
                binding.buyRate.setText(getpoint("#.00", rate, 2) + " %");
                binding.buyRate.setTextColor(getResources().getColor(R.color.typeRed));
            }
            //杠杆倍数
            binding.buyOne.setText(getActivity().getResources().getText(R.string.more_head) + " " + (int) data.getUsdtBuyLeverage() + "x");
            //持仓量
            binding.buyTwo.setText((int) (data.getUsdtBuyPosition() + data.getUsdtFrozenBuyPosition()) + "" + getActivity().getResources().getText(R.string.zhang));
            //可平量
            binding.buyThree.setText((int) data.getUsdtBuyPosition() + "" + getActivity().getResources().getText(R.string.zhang));
            //开仓均价
            binding.buyFour.setText(getpoint("#.0000", data.getUsdtBuyPrice(), 4) + "USDT");
            //保证金
            binding.buyFive.setText(getpoint("#.00", data.getUsdtBuyPrincipalAmount(), 2) + "USDT");
            //保证金率
            binding.buySix.setText(getpoint("#.00", ((buyPL + data.getUsdtBuyPrincipalAmount()) / data.getUsdtBuyPrincipalAmount() / data.getUsdtBuyLeverage()) * 100, 2) + " %");
        } else {
            binding.llBuy.setVisibility(View.GONE);
        }
        // 构建空仓数据
        if (data.getUsdtSellPosition() > 0 || data.getUsdtFrozenSellPosition() > 0) {
            double sellPL = (1 - close / data.getUsdtSellPrice()) * (data.getUsdtSellPosition() + data.getUsdtFrozenSellPosition()) * data.getUsdtShareNumber();
            //收益
            if (sellPL > 0) {
                binding.sellEarnings.setText("+" + getpoint("#.0000", sellPL, 4) + " USDT");
                binding.sellEarnings.setTextColor(getResources().getColor(R.color.typeGreen));
            } else {
                binding.sellEarnings.setText(getpoint("#.0000", sellPL, 4) + " USDT");
                binding.sellEarnings.setTextColor(getResources().getColor(R.color.typeRed));
            }
            //收益率
            double rate = (sellPL / data.getUsdtSellPrincipalAmount()) * 100;
            if (rate > 0) {
                binding.sellRate.setText("+" + getpoint("#.00", rate, 2) + " %");
                binding.sellRate.setTextColor(getResources().getColor(R.color.typeGreen));
            } else {
                binding.sellRate.setText(getpoint("#.00", rate, 2) + " %");
                binding.sellRate.setTextColor(getResources().getColor(R.color.typeRed));
            }
            //杠杆倍数
            binding.sellOne.setText(getActivity().getResources().getText(R.string.null_head) + " " + (int) data.getUsdtSellLeverage() + "x");
            //持仓量
            binding.sellTwo.setText((int) (data.getUsdtSellPosition() + data.getUsdtFrozenSellPosition()) + "" + getActivity().getResources().getText(R.string.zhang));
            //可平量
            binding.sellThree.setText((int) data.getUsdtSellPosition() + "" + getActivity().getResources().getText(R.string.zhang));
            //开仓均价
            binding.sellFour.setText(getpoint("#.0000", data.getUsdtSellPrice(), 4) + "USDT");
            //保证金
            binding.sellFive.setText(getpoint("#.00", data.getUsdtSellPrincipalAmount(), 2) + "USDT");
            //保证金率
            binding.sellSix.setText(getpoint("#.00", ((sellPL + data.getUsdtSellPrincipalAmount()) / data.getUsdtSellPrincipalAmount() / data.getUsdtSellLeverage()) * 100, 2) + " %");
        } else {
            binding.llSell.setVisibility(View.GONE);
        }
    }

    private int check = 0;

    @Override
    public void onCheckedChanged(RadioGroup radioGroup, int i) {
        if (radioGroup.getCheckedRadioButtonId() == R.id.mTabOne) {
            check = 0;
            if (mtabtype == 0) {
                includeOneBinding.mOneLayout.setVisibility(View.VISIBLE);
                includeTwoBinding.mTwoLayout.setVisibility(View.GONE);
                binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.white));
                binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                binding.mTabOne.setBackgroundResource(R.drawable.selector_left_buy_background);
                binding.mTabTwo.setBackgroundResource(R.drawable.selector_right_buy_background);
                includeOneBinding.tvZhangColor.setTextColor(getResources().getColor(R.color.typeGreen));
                includeOneBinding.tvZhangColor.setText(R.string.Openmore);
                if (MyApplication.getApp().isLogin()) {
                    includeOneBinding.Zhang.setText(avaOpenBuy() + " " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = avaOpenBuy();
                } else {
                    includeTwoBinding.Zhang2.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    includeOneBinding.Zhang.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = 0;
                }
            } else if (mtabtype == 1) {
                includeOneBinding.mOneLayout.setVisibility(View.GONE);
                includeTwoBinding.mTwoLayout.setVisibility(View.VISIBLE);
                binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.white));
                binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                binding.mTabOne.setBackgroundResource(R.drawable.selector_left_sell_background);
                binding.mTabTwo.setBackgroundResource(R.drawable.selector_right_sell_background);
                includeTwoBinding.tvZhangColor2.setTextColor(getResources().getColor(R.color.typeRed));
                includeTwoBinding.tvZhangColor2.setText(R.string.flatmore);
                if (MyApplication.getApp().isLogin()) {
                    if (data != null) {
                        includeTwoBinding.Zhang2.setText((int) data.getUsdtBuyPosition() + " " + getActivity().getResources().getText(R.string.zhang));
                        zhangs = (int) data.getUsdtBuyPosition();
                    }

                } else {
                    includeTwoBinding.Zhang2.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    includeOneBinding.Zhang.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = 0;
                }
            }
            binding.mTabOne.setSelected(true);
            binding.mTabTwo.setSelected(false);
            binding.tvMultiples.setText(buyprogres + "x");
            includeOneBinding.mOnetriggerPrice.setText("");
            includeTwoBinding.mTwotriggerPrice2.setText("");
            Clear();
        } else if (radioGroup.getCheckedRadioButtonId() == R.id.mTabTwo) {
            check = 1;
            if (mtabtype == 0) {
                includeOneBinding.mOneLayout.setVisibility(View.GONE);
                includeTwoBinding.mTwoLayout.setVisibility(View.VISIBLE);
                binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.white));
                binding.mTabOne.setBackgroundResource(R.drawable.selector_left_buy_background);
                binding.mTabTwo.setBackgroundResource(R.drawable.selector_right_buy_background);
                includeTwoBinding.tvZhangColor2.setTextColor(getResources().getColor(R.color.typeRed));
                includeTwoBinding.tvZhangColor2.setText(R.string.Opennull);

                if (MyApplication.getApp().isLogin()) {
                    includeTwoBinding.Zhang2.setText(avaOpenSell() + " " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = avaOpenSell();
                } else {
                    includeTwoBinding.Zhang2.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    includeOneBinding.Zhang.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = 0;
                }
            } else if (mtabtype == 1) {
                includeOneBinding.mOneLayout.setVisibility(View.VISIBLE);
                includeTwoBinding.mTwoLayout.setVisibility(View.GONE);
                binding.mTabOne.setTextColor(getActivity().getResources().getColor(R.color.typeDefault));
                binding.mTabTwo.setTextColor(getActivity().getResources().getColor(R.color.white));
                binding.mTabOne.setBackgroundResource(R.drawable.selector_left_sell_background);
                binding.mTabTwo.setBackgroundResource(R.drawable.selector_right_sell_background);
                includeOneBinding.tvZhangColor.setTextColor(getResources().getColor(R.color.typeGreen));
                includeOneBinding.tvZhangColor.setText(R.string.flatnull);
                if (MyApplication.getApp().isLogin()) {
                    if (data != null) {
                        includeOneBinding.Zhang.setText((int) data.getUsdtSellPosition() + " " + getActivity().getResources().getText(R.string.zhang));
                        zhangs = (int) data.getUsdtSellPosition();
                    }
                } else {
                    includeTwoBinding.Zhang2.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    includeOneBinding.Zhang.setText("0 " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = 0;
                }
            }

            binding.mTabOne.setSelected(false);
            binding.mTabTwo.setSelected(true);
            includeOneBinding.mOnetriggerPrice.setText("");
            includeTwoBinding.mTwotriggerPrice2.setText("");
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
                return (int) (data.getUsdtSellLeverage() * data.getUsdtBalance() / data.getUsdtShareNumber());
            } else {
                // 计算可用
                int buyPL = 0;
                if (data.getUsdtBuyPrice() > 0) {
                    buyPL = (int) ((currency.getClose() / data.getUsdtBuyPrice() - 1) * (data.getUsdtBuyPosition() + data.getUsdtFrozenBuyPosition()) * data.getUsdtShareNumber());
                }
                int sellPL = 0;
                if (data.getUsdtSellPrice() > 0) {
                    buyPL = (int) ((1 - currency.getClose() / data.getUsdtSellPrice()) * (data.getUsdtSellPosition() + data.getUsdtFrozenSellPosition()) * data.getUsdtShareNumber());
                }
                double lossandp = buyPL + sellPL + data.getUsdtBuyPrincipalAmount() + data.getUsdtSellPrincipalAmount();
                if (lossandp >= 0) {
                    return (int) (data.getUsdtSellLeverage() * data.getUsdtBalance() / data.getUsdtShareNumber());
                } else {
                    return (int) (data.getUsdtSellLeverage() * (data.getUsdtBalance() - lossandp) / data.getUsdtShareNumber());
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
                return (int) (data.getUsdtBuyLeverage() * data.getUsdtBalance() / data.getUsdtShareNumber());
            } else {
                // 计算可用
                int buyPL = 0;
                if (data.getUsdtBuyPrice() > 0) {
                    buyPL = (int) ((currency.getClose() / data.getUsdtBuyPrice() - 1) * (data.getUsdtBuyPosition() + data.getUsdtFrozenBuyPosition()) * data.getUsdtShareNumber());
                }
                int sellPL = 0;
                if (data.getUsdtSellPrice() > 0) {
                    buyPL = (int) ((1 - currency.getClose() / data.getUsdtSellPrice()) * (data.getUsdtSellPosition() + data.getUsdtFrozenSellPosition()) * data.getUsdtShareNumber());
                }
                double lossandp = buyPL + sellPL + data.getUsdtBuyPrincipalAmount() + data.getUsdtSellPrincipalAmount();
                if (lossandp >= 0) {
                    return (int) (data.getUsdtBuyLeverage() * data.getUsdtBalance() / data.getUsdtShareNumber());
                } else {
                    return (int) (data.getUsdtBuyLeverage() * (data.getUsdtBalance() - lossandp) / data.getUsdtShareNumber());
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
                    mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), sixinfo.getId(), startPage, pageSize);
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
            binding.includeLayoutTextOne2.mOneTCP.setText(null);
            binding.includeLayoutTextTwo2.mTwoTCP.setText(null);
            binding.includeLayoutTextOne2.mOneSeekBar.setProgress(0f);

            binding.includeLayoutTextTwo2.mTwoSeekBar.setProgress(0f);
            // 提交委托成功
            if (MyApplication.getApp().isLogin() && this.currency != null) {
                // 重新获取当前订单
                currentPage = startPage;
                historyPage = startPage;
                mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), sixinfo.getId(), currentPage, pageSize);
                //重新获取用户合约账户信息
                mPresenter.getDetail(sixinfo.getId() + "", SharedPreferenceInstance.getInstance().getTOKEN());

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
            mPresenter.getDetail(sixinfo.getId() + "", SharedPreferenceInstance.getInstance().getTOKEN());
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
            if (detail.getData().getUsdtPattern().equals("FIXED")) {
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


            binding.includeLayoutTextOne2.mOneDeal.setText(formatYuetwo(BigDecimal.valueOf(detail.getData().getUsdtBalance())) + "");
            binding.includeLayoutTextTwo2.mTwoDeal.setText(formatYuetwo(BigDecimal.valueOf(detail.getData().getUsdtBalance())) + "");
            //张数  倍数
            if (mtabtype == 0) {
                if (check == 0) {
                    includeOneBinding.Zhang.setText(avaOpenBuy() + " " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = avaOpenBuy();
                    binding.tvMultiples.setText(buyprogres + "x");
                } else {
                    includeTwoBinding.Zhang2.setText(avaOpenSell() + " " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = avaOpenSell();
                    binding.tvMultiples.setText(sellprogres + "x");
                }
            } else {
                if (check == 0) {
                    includeTwoBinding.Zhang2.setText((int) data.getUsdtBuyPosition() + " " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = (int) data.getUsdtSellPosition();
                    binding.tvMultiples.setText(sellprogres + "x");
                } else {
                    includeOneBinding.Zhang.setText((int) data.getUsdtSellPosition() + " " + getActivity().getResources().getText(R.string.zhang));
                    zhangs = (int) data.getUsdtBuyPosition();
                    binding.tvMultiples.setText(buyprogres + "x");
                }
            }
            refreshgranary(currency.getClose());
        } else {
            WonderfulToastUtils.showToast("" + detail.getMessage());
        }

    }

    @Override
    public void getPositionListDetail(List<PositionDetail.DatasBean.PositionsBean> positionDetailList, Map<String, Double> priceMap) {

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
            mPresenter.getDetail(sixinfo.getId() + "", SharedPreferenceInstance.getInstance().getTOKEN());
        } else {
            WonderfulToastUtils.showToast("" + modifyleverage.getMessage());
        }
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
            mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), sixinfo.getId(), currentPage, pageSize);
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
        if (view.getId() == R.id.ll_current_trust) {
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
        } else if (view.getId() == R.id.ll_history_trust) {
            setHistorySelected();
            if (MyApplication.getApp().isLogin()) {
                binding.btnToLogin.setVisibility(View.GONE);
                binding.recyclersix.setVisibility(View.VISIBLE);
                binding.llDeal.setVisibility(View.GONE);
                historyPage = startPage;
                mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), sixinfo.getId(), currentPage, pageSize);
            } else {
                binding.recyclersix.setVisibility(View.GONE);
                binding.llDeal.setVisibility(View.GONE);
                binding.btnToLogin.setVisibility(View.VISIBLE);
                SharedPreferenceInstance.getInstance().saveaToken("");
                SharedPreferenceInstance.getInstance().saveTOKEN("");
            }
        } else if (view.getId() == R.id.ibMessage) {
            if (this.currency != null)
                KlineActivity.actionStart(getActivity(), this.currency.getSymbol(), "2");
        } else if (view.getId() == R.id.btn_toLogin) {// 点击登录
            toLoginOrCenter();
        }else if (view.getId() == R.id.mOneAdd){
            try {
                double num = Double.valueOf(includeOneBinding.mOnePrice.getText().toString());
                includeOneBinding.mOnePrice.setText(String.valueOf(new DecimalFormat("#0.000").format(num + 0.01)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }else if (view.getId() == R.id.mOneSum){
            try {
                double num1 = Double.valueOf(includeOneBinding.mOnePrice.getText().toString());
                if ((num1 - 0.01) > 0) {
                    includeOneBinding.mOnePrice.setText(String.valueOf(new DecimalFormat("#0.000").format(num1 - 0.01)));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
    }else if (view.getId() == R.id.mTwoAdd){
            try {
                double num1 = Double.valueOf(includeTwoBinding.mTwoPrice.getText().toString());
                includeTwoBinding.mTwoPrice.setText(String.valueOf(new DecimalFormat("#0.000").format(num1 + 0.01)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        else if (view.getId() == R.id.mTwoSub){
            try {
                double num1 = Double.valueOf(includeTwoBinding.mTwoPrice.getText().toString());
                if ((num1 - 0.01) > 0) {
                    includeTwoBinding.mTwoPrice.setText(String.valueOf(new DecimalFormat("#0.000").format(num1 - 0.01)));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        else if (view.getId() == R.id.text_to_all){// 查看更多委托
            if (MyApplication.getApp().isLogin()) {
                TrustListConstractActivity.show(getActivity(), sixinfo.getId(), 1);
            } else {
                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            }
        }
        else if (view.getId() == R.id.btnOneBuy){ //买入
            Buy();
        }
        else if (view.getId() == R.id.btnTwoPost){ // 卖出
            Sale();
        }else if (view.getId() == R.id.rl_model_spinner){
            //弹出popupwindow 选择全仓和逐仓模式
            if (MyApplication.getApp().isLogin()) {
                ShowModelPopupWindow();
            }
        }else if (view.getId() == R.id.ll_all_model){
            //点击全仓
            if (targetPattern.equals("1")) {
                mPresenter.getSwitchPattern(getmActivity().getToken(), sixinfo.getId() + "", "0");
            }
            sixpopmodelView.dismiss();
        }else if (view.getId() ==  R.id.ll_chase_model){
//点击逐仓
            if (targetPattern.equals("0")) {
                mPresenter.getSwitchPattern(getmActivity().getToken(), sixinfo.getId() + "", "1");
            }
            sixpopmodelView.dismiss();
        }else if (view.getId() == R.id.rl_entrust_spinner){
            //弹出popupwindow 选择限价委托和市价委托
            ShowEntrustPopupWindow();
        }else if (view.getId() == R.id.ll_limit_entrust){
            //点击限价委托
            binding.tvEntrust.setText(getActivity().getResources().getText(R.string.text_limit));
            includeOneBinding.mOnePrice.setHint(getActivity().getResources().getText(R.string.text_enter_price_constract));
            includeOneBinding.mOnePrice.setText("");
            includeTwoBinding.mTwoPrice.setHint(getActivity().getResources().getText(R.string.text_enter_price_constract));
            includeTwoBinding.mTwoPrice.setText("");
            includeOneBinding.mOnetriggerPrice.setText("");
            includeTwoBinding.mTwotriggerPrice2.setText("");
            type = "LIMIT_PRICE";
            includeOneBinding.mOneXian.setVisibility(View.VISIBLE);
            includeTwoBinding.mTwoXian.setVisibility(View.VISIBLE);
            includeTwoBinding.mTwoShi.setVisibility(View.GONE);
            includeOneBinding.mOneShi.setVisibility(View.GONE);
            includeOneBinding.mOneJiaoYi.setVisibility(View.VISIBLE);
            includeTwoBinding.mTwoJiaoYi.setVisibility(View.VISIBLE);
            includeTwoBinding.mTwoTCP.setHint(getActivity().getResources().getText(R.string.text_number));
            includeOneBinding.mOneTCP.setHint(getActivity().getResources().getText(R.string.text_number));
            includeOneBinding.mOneSeekBarLin.setVisibility(View.VISIBLE);
            includeTwoBinding.mTwoSeekBarLin.setVisibility(View.VISIBLE);
            includeOneBinding.mOnetrigger.setVisibility(View.GONE);
            includeTwoBinding.mTwotrigger2.setVisibility(View.GONE);
            sixPopEntrustView.dismiss();
        }else if (view.getId() == R.id.ll_Market_entrust){
//点击市价委托
            binding.tvEntrust.setText(getActivity().getResources().getText(R.string.text_Market));
            includeOneBinding.mOnePrice.setHint(getActivity().getResources().getText(R.string.text_enter_price_constract));
            includeOneBinding.mOnePrice.setText("");
            includeTwoBinding.mTwoPrice.setHint(getActivity().getResources().getText(R.string.text_enter_price_constract));
            includeTwoBinding.mTwoPrice.setText("");
            includeOneBinding.mOnetriggerPrice.setText("");
            includeTwoBinding.mTwotriggerPrice2.setText("");
            type = "MARKET_PRICE";
            includeOneBinding.mOneXian.setVisibility(View.GONE);
            includeTwoBinding.mTwoXian.setVisibility(View.GONE);
            includeTwoBinding.mTwoShi.setVisibility(View.VISIBLE);
            includeOneBinding.mOneShi.setVisibility(View.VISIBLE);
            includeOneBinding.mOneJiaoYi.setVisibility(View.VISIBLE);
            includeTwoBinding.mTwoJiaoYi.setVisibility(View.VISIBLE);
            includeTwoBinding.mTwoTCP.setHint(getActivity().getResources().getText(R.string.text_number));
            includeOneBinding.mOneTCP.setHint(getActivity().getResources().getText(R.string.text_number));
            includeOneBinding.mOneSeekBarLin.setVisibility(View.VISIBLE);
            includeTwoBinding.mTwoSeekBarLin.setVisibility(View.VISIBLE);
            includeOneBinding.mOnetrigger.setVisibility(View.GONE);
            includeTwoBinding.mTwotrigger2.setVisibility(View.GONE);
            sixPopEntrustView.dismiss();
        }else if (view.getId() == R.id.ll_plan_entrust){
            binding.tvEntrust.setText(getActivity().getResources().getText(R.string.text_plan_entrust));
            includeOneBinding.mOnePrice.setHint(getActivity().getResources().getText(R.string.default_market));
            includeOneBinding.mOnePrice.setText("");
            includeTwoBinding.mTwoPrice.setHint(getActivity().getResources().getText(R.string.default_market));
            includeTwoBinding.mTwoPrice.setText("");
            includeOneBinding.mOnetriggerPrice.setText("");
            includeTwoBinding.mTwotriggerPrice2.setText("");
            type = "PLAN_PRICE";
            includeOneBinding.mOneXian.setVisibility(View.VISIBLE);
            includeTwoBinding.mTwoXian.setVisibility(View.VISIBLE);
            includeTwoBinding.mTwoShi.setVisibility(View.GONE);
            includeOneBinding.mOneShi.setVisibility(View.GONE);
            includeOneBinding.mOneJiaoYi.setVisibility(View.VISIBLE);
            includeTwoBinding.mTwoJiaoYi.setVisibility(View.VISIBLE);
            includeOneBinding.mOnetrigger.setVisibility(View.VISIBLE);
            includeTwoBinding.mTwotrigger2.setVisibility(View.VISIBLE);
            includeOneBinding.mOneSeekBarLin.setVisibility(View.GONE);
            includeTwoBinding.mTwoSeekBarLin.setVisibility(View.GONE);
            sixPopEntrustView.dismiss();
        }else if (view.getId() == R.id.rl_multiples_spinner){
//弹出popupwindow 选择倍数
            if (MyApplication.getApp().isLogin()) {
                ShowMultiplesPopupWindow();
            }
        }else if (view.getId() == R.id.bu_true){
// 确认倍数
            if (mtabtype == 0) {

                mPresenter.getModifyLeverage(sixinfo.getId() + "", sixPopMultiplesView.getprogress(), "0");
            } else if (mtabtype == 1) {

                mPresenter.getModifyLeverage(sixinfo.getId() + "", sixPopMultiplesView.getprogress(), "1");
            }
        }else if (view.getId() == R.id.bu_close){
            //取消选择倍数popuwindow
            sixPopMultiplesView.dismiss();
        }else if (view.getId() == R.id.bu_true2){
            // 确认倍数
            if (mtabtype == 0) {

                mPresenter.getModifyLeverage(sixinfo.getId() + "", sixPopMultiplesView2.getnumber(), "0");
            } else if (mtabtype == 1) {

                mPresenter.getModifyLeverage(sixinfo.getId() + "", sixPopMultiplesView2.getnumber(), "1");
            }
        }else if (view.getId() == R.id.bu_close2){
            //取消选择倍数popuwindow
            sixPopMultiplesView2.dismiss();
        }else if (view.getId() ==  R.id.tv_flat1){
            if (TextUtils.isEmpty((int) data.getUsdtBuyPosition() + "")) {
                return;
            }
            sixPopFlat = new SixPopFlat(getActivity(), (int) data.getUsdtBuyPosition() + "", 1, sixinfo.getId(), mPresenter, this);
            sixPopFlat.showAtLocation(getActivity().findViewById(R.id.llRoot), Gravity.BOTTOM, 0, 0);
//                Toast.makeText(getActivity(), "1", Toast.LENGTH_SHORT).show();
        }else if (view.getId() == R.id.tv_flat2){
            if (TextUtils.isEmpty((int) data.getUsdtSellPosition() + "")) {
                return;
            }
            sixPopFlat = new SixPopFlat(getActivity(), (int) data.getUsdtSellPosition() + "", 2, sixinfo.getId(), mPresenter, this);
            sixPopFlat.showAtLocation(getActivity().findViewById(R.id.llRoot), Gravity.BOTTOM, 0, 0);
//                sixPopFlat = new SixPopFlat(getActivity(), this);
//                sixPopFlat.showAtLocation(getActivity().findViewById(R.id.llRoot), Gravity.BOTTOM, 0, 0);
//                Toast.makeText(getActivity(), "1", Toast.LENGTH_SHORT).show();
        }else if (view.getId() == R.id.tvTitleOption){
            if (!MyApplication.getApp().isLogin()) {
                NewLoginActivity.actionStart(getmActivity());
                return;
            }
            OptionActivityKt.goOptionActivity(getmActivity());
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
                mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), sixinfo.getId(), currentPage, pageSize);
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
            binding.btnToLogin.setVisibility(View.GONE);
            binding.mTvsix.setVisibility(View.GONE);
            binding.tvCurrentTrust.setSelected(true);
            binding.tvHistoryTrust.setSelected(false);
            binding.currentTrustUnderline.setVisibility(View.VISIBLE);
            binding.historyTrustUnderline.setVisibility(View.GONE);
            binding.llDeal.setVisibility(View.GONE);
            binding.recyclersix.setVisibility(View.GONE);
            if (sixinfo != null) {
                mPresenter.getDetail(sixinfo.getId() + "", SharedPreferenceInstance.getInstance().getTOKEN());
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

        switch (type) {
            case "LIMIT_PRICE":
                price = includeOneBinding.mOnePrice.getText().toString();
                amout = includeOneBinding.mOneTCP.getText().toString();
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
                        mPresenter.getAddOrder(SharedPreferenceInstance.getInstance().getTOKEN(),
                                entrusttype + "", "0", sixinfo.getId() + "", "0", price,
                                multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples,
                                amout);
                    } else if (mtabtype == 1) {
                        mPresenter.getcloseOrder(SharedPreferenceInstance.getInstance().getTOKEN(),
                                entrusttype + "", "0", sixinfo.getId() + "", "0", price,
                                multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples,
                                amout);
                    }
                }
                break;
            case "MARKET_PRICE":
                price = "0.0";
                amout = includeOneBinding.mOneTCP.getText().toString();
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
                        mPresenter.getAddOrder(SharedPreferenceInstance.getInstance().getTOKEN(),
                                entrusttype + "", "0", sixinfo.getId() + "", "0", price,
                                multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples,
                                amout);
                    } else if (mtabtype == 1) {
                        mPresenter.getcloseOrder(SharedPreferenceInstance.getInstance().getTOKEN(),
                                entrusttype + "", "0", sixinfo.getId() + "", "0", price,
                                multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples,
                                amout);
                    }
                }
                break;
            case "PLAN_PRICE":
                String plan = "";
                price = includeOneBinding.mOnePrice.getText().toString();
                amout = includeOneBinding.mOneTCP.getText().toString();
                plan = includeOneBinding.mOnetriggerPrice.getText().toString();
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
                        mPresenter.getAddOrder(SharedPreferenceInstance.getInstance().getTOKEN(),
                                entrusttype + "", "0", sixinfo.getId() + "", plan, price,
                                multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples,
                                amout);
                    } else if (mtabtype == 1) {
                        mPresenter.getcloseOrder(SharedPreferenceInstance.getInstance().getTOKEN(),
                                entrusttype + "", "0", sixinfo.getId() + "", plan, price,
                                multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples,
                                amout);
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
        switch (type) {
            case "LIMIT_PRICE":
                price = includeTwoBinding.mTwoPrice.getText().toString();
                amout = includeTwoBinding.mTwoTCP.getText().toString();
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
                        mPresenter.getAddOrder(SharedPreferenceInstance.getInstance().getTOKEN(),
                                entrusttype + "", "1", sixinfo.getId() + "", "0", price,
                                multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples,
                                amout);
                    }
                    if (mtabtype == 1) {
                        mPresenter.getcloseOrder(SharedPreferenceInstance.getInstance().getTOKEN(),
                                entrusttype + "", "1", sixinfo.getId() + "", "0", price,
                                multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples,
                                amout);
                    }
                }
                break;
            case "MARKET_PRICE":
                price = "0.0";
                amout = includeTwoBinding.mTwoTCP.getText().toString();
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
                        mPresenter.getAddOrder(SharedPreferenceInstance.getInstance().getTOKEN(),
                                entrusttype + "", "1", sixinfo.getId() + "", "0", price,
                                multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples,
                                amout);
                    }
                    if (mtabtype == 1) {

                        mPresenter.getcloseOrder(SharedPreferenceInstance.getInstance().getTOKEN(),
                                entrusttype + "", "1", sixinfo.getId() + "", "0", price,
                                multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples,
                                amout);
                    }
                }
                break;
            case "PLAN_PRICE":
                String plan = "";
                price = includeTwoBinding.mTwoPrice.getText().toString();
                amout = includeTwoBinding.mTwoTCP.getText().toString();
                plan = includeTwoBinding.mTwotriggerPrice2.getText().toString();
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
                        mPresenter.getAddOrder(SharedPreferenceInstance.getInstance().getTOKEN(),
                                entrusttype + "", "1", sixinfo.getId() + "", plan, price,
                                multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples,
                                amout);
                    }
                    if (mtabtype == 1) {

                        mPresenter.getcloseOrder(SharedPreferenceInstance.getInstance().getTOKEN(),
                                entrusttype + "", "1", sixinfo.getId() + "", plan, price,
                                multiples.contains("x") ? multiples.substring(0, multiples.length() - 1) : multiples,
                                amout);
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
                    mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), sixinfo.getId(), currentPage, pageSize);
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
            mTwoAdapter.setList(mTow);
            mTwoAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void setPresenter(MainContract.SixPresenter presenter) {
        this.presenter = presenter;
    }


    public void Clear() { //清空数量 和progress
        includeOneBinding.mOneTCP.setText("");
        includeTwoBinding.mTwoTCP.setText("");
        includeOneBinding.mOneSeekBar.setProgress(0);
        includeTwoBinding.mTwoSeekBar.setProgress(0);
        includeOneBinding.mOnePrice.setText("");
        includeTwoBinding.mTwoPrice.setText("");
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        //从k线返回把切换到当前持仓
        now = 0;
        if (currency != null) {
            mPresenter.getSymbolInfo(currency.getSymbol());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}