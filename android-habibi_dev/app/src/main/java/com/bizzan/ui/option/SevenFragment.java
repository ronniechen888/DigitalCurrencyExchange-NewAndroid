package com.bizzan.ui.option;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.databinding.FragmentSevenBinding;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.chad.library.adapter.base.listener.OnItemChildClickListener;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smart.refresh.footer.ClassicsFooter;
import com.scwang.smart.refresh.layout.SmartRefreshLayout;
import com.scwang.smart.refresh.layout.api.RefreshLayout;
import com.scwang.smart.refresh.layout.constant.SpinnerStyle;
import com.scwang.smart.refresh.layout.listener.OnLoadMoreListener;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONArray;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import com.bizzan.R;
import com.bizzan.adapter.AddAmount;
import com.bizzan.adapter.OptionHistoryAdapter;
import com.bizzan.adapter.OptionIconAdapter;
import com.bizzan.app.GlobalConstant;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseFragment;
import com.bizzan.base.BaseTransFragment;
import com.bizzan.entity.Currency;
import com.bizzan.entity.CurrentBean;
import com.bizzan.entity.ForecaseBean;
import com.bizzan.entity.Money;
import com.bizzan.entity.OptionBean;
import com.bizzan.entity.OptionIconBean;
import com.bizzan.entity.OptionOrderHistoryBean;
import com.bizzan.serivce.SocketResponse;
import com.bizzan.socket.ISocket;
import com.bizzan.ui.home.ConstractFragment;
import com.bizzan.ui.home.MainActivity;
import com.bizzan.ui.home.MainContract;
import com.bizzan.ui.home.MarketBaseFragment;
import com.bizzan.ui.kline.kline.KData;
import com.bizzan.ui.kline.kline.KLineView;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.ui.mychart.DataParse;
import com.bizzan.ui.mychart.KLineBean;
import com.bizzan.ui.option.presenter.SevenImpl;
import com.bizzan.utils.LoadDialog;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulDateUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.widget.SevenPopIconView;

public class SevenFragment extends BaseTransFragment implements MainContract.SevenView, ISevenContract.View, View.OnClickListener {
    public static final String TAG = SevenFragment.class.getSimpleName();

    private FragmentSevenBinding binding; // ViewBinding 实例

    private String[] titles;
    private String[] tabs; // 添加这个变量

    private ArrayList<TextView> textViews;
    private MainContract.SevenPresenter presenter;
    private List<BaseFragment> menusFragments = new ArrayList<>();
    private OptionBean.DataBean optionBean;
    private List<OptionBean.DataBean> optionBeans = new ArrayList<>();
    private List<OptionIconBean.DataBean.ContentBean> contentBean = new ArrayList<>();
    private OptionIconAdapter iconAdapter; // 往期结果图标适配器
    private ISevenContract.Presenter mPresenter;

    private KData lastKline = new KData();
    private ConstractFragment constractframent;
    private Gson gson = new Gson();
//    private Unbinder unbinder1;
    private long to;
    private Date endDate;
    private long from;
    private Date startDate;
    private String resolution;
    private int type = GlobalConstant.TAG_THIRTY_MINUTE;
    private TextView selectedTextView;
    private ArrayList<KLineBean> kLineDatas;
    private ArrayList<KData> kLineEntities;
    private SevenPopIconView sevenPopIconView;
    private AddAmount adapter;
    private OptionHistoryAdapter historyAdapter;
    private List<String> amountlist;
    private List<OptionOrderHistoryBean.DataBean.ContentBean> historybean;
    private int currentPosition = -1;
    private long nowtime;
    private Money.DataBean data;
    private int historySize = 10;
    private int historyPage = 0;
    private List<ForecaseBean.DataBean> Starting;
    private List<ForecaseBean.DataBean> Opening;
    private Timer timer;
    private OptionOrderHistoryBean.DataBean OrderHistory;
    private int history = 0;
    private Timer timer2;


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_seven;
    }


    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentSevenBinding.bind(rootView);
        // 初始化数组资源
        titles = getResources().getStringArray(R.array.k_line_tab_option);
        tabs = getResources().getStringArray(R.array.home_seven_top_tab);
        String[] tabStrings = getResources().getStringArray(R.array.home_seven_top_tab);

        binding.tvDealTrust.setSelected(true);
        binding.tvUseMoney.setText(getActivity().getResources().getText(R.string.text_use_balance) + "：0.00 USDT");

        if (mPresenter == null) {
            mPresenter = new SevenImpl(this);
        }
        if (constractframent == null) {
            int type = MarketBaseFragment.MarketOperateCallback.TYPE_SWITCH_SYMBOL;
            menusFragments.add(constractframent = ConstractFragment.getInstance(type));
        }

        // 打开左侧的滑动
        binding.ibOpen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((MainActivity) getActivity()).show_option();
                ((MainActivity) getActivity()).getDlRoot().openDrawer(Gravity.LEFT);
            }
        });

        binding.smartrefreshLayout.setEnableRefresh(false);//禁用下拉刷新
        binding.smartrefreshLayout.setEnableLoadMore(true);
        binding.smartrefreshLayout.setRefreshFooter(new ClassicsFooter(getActivity()).setSpinnerStyle(SpinnerStyle.Scale));
        binding.smartrefreshLayout.setEnableAutoLoadMore(true);//是否启用列表惯性滑动到底部时自动加载更多
        binding.smartrefreshLayout.setEnablePureScrollMode(false);//是否启用纯滚动模式
        binding.smartrefreshLayout.setOnLoadMoreListener(new OnLoadMoreListener() {
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                loadMore();
                binding.smartrefreshLayout.finishLoadMore(true);
            }
        });

        List<String> tabs = Arrays.asList(tabStrings);
        binding.tab.addTab(binding.tab.newTab().setText(tabs.get(0)));
        binding.tab.addTab(binding.tab.newTab().setText(tabs.get(1)));
        binding.tab.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {  //往期结果
                    binding.llK.setVisibility(View.GONE);
                    binding.rvOption.setVisibility(View.VISIBLE);
                } else if (tab.getPosition() == 1) {  // 实时行情
                    binding.llK.setVisibility(View.VISIBLE);
                    binding.rvOption.setVisibility(View.GONE);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        amountlist = new ArrayList<>();
        LinearLayoutManager manager = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
        binding.rvAmount.setLayoutManager(manager);
        adapter = new AddAmount(R.layout.adapter_addmultiples, amountlist);
        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                //这里赋值s
                currentPosition = position;
                //每点击一次item就刷新适配器
                adapter.notifyDataSetChanged();
            }
        });
        adapter.setItemSelectedCallBack(new AddAmount.ItemSelectedCallBack() {
            @Override
            public void convert(BaseViewHolder holder, int position) {
                //初始化组件
                TextView tv = holder.getView(R.id.tv_add);
                //判断传入的position是否和当前一致
                if (position == currentPosition) {
                    tv.setBackgroundResource(R.drawable.shape_six_multiples_item_color_orange);
                } else {
                    tv.setBackgroundResource(R.color.transparent);
                }
            }
        });
        binding.rvAmount.setAdapter(adapter);

        historybean = new ArrayList<>();
        binding.rvHistory.setLayoutManager(new LinearLayoutManager(getActivity()));
        historyAdapter = new OptionHistoryAdapter(historybean);
        binding.rvHistory.setAdapter(historyAdapter);

        initPlate();

        binding.llDealTrust.setOnClickListener(this);
        binding.llCurrentTrust.setOnClickListener(this);
        binding.llHistoryTrust.setOnClickListener(this);
        binding.buRise.setOnClickListener(this);
        binding.buFall.setOnClickListener(this);
    }


    double mTwoText, mOneTextPrice, mTwoTextPrice, mTwoMyText;

    @Override
    protected void obtainData() {
        binding.rvOption.setLayoutManager(new GridLayoutManager(getActivity(), 9));
        iconAdapter = new OptionIconAdapter(R.layout.item_option_icon, contentBean);
        binding.rvOption.setAdapter(iconAdapter);
        binding.rvOption.addOnItemTouchListener(new OnItemChildClickListener() {
            @Override
            public void onSimpleItemChildClick(BaseQuickAdapter adapter, View view, int position) {
            }

            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                super.onItemChildClick(adapter, view, position);
                if (view.getId()==R.id.ll_backgrount){
                    showIconData(position);
                }
            }
        });

        textViews = new ArrayList<>();
        loadData2();
        initTextView();

        selectedTextView = textViews.get(3);
        Drawable home_zhang_no = getResources().getDrawable(R.drawable.tab);
        selectedTextView.setCompoundDrawablesWithIntrinsicBounds(null, null, null, home_zhang_no);
        this.type = (int) selectedTextView.getTag();
    }

    //点击往期结果里icon弹出当前的数据
    private void showIconData(int position) {
        sevenPopIconView = new SevenPopIconView(getActivity(), contentBean.get(position), this);
        sevenPopIconView.showAtLocation(getActivity().findViewById(R.id.llRoot), Gravity.BOTTOM, 0, 0);
    }


    @Override
    protected void fillWidget() {

    }

    public void setCurrencyInfo(List<OptionBean.DataBean> dataBeans) {
        this.optionBeans.clear();
        this.optionBeans.addAll(dataBeans);
        this.optionBean = optionBeans.get(0);

    }

    /**
     * 这个是从主界面(左滑动栏目)来的，表示选择了某个币种
     */
    public void resetSymbol(OptionBean.DataBean optionBean) {
        this.optionBean = optionBean;
        Log.i("six", "执行函数：resetSymbol" + this.optionBean.getSymbol());
        if (this.optionBean != null) {
            mPresenter.OptionHistory(optionBean.getSymbol(), SharedPreferenceInstance.getInstance().getTOKEN());
            mPresenter.OptionStarting(optionBean.getSymbol(), SharedPreferenceInstance.getInstance().getTOKEN());
            mPresenter.OptionOpening(optionBean.getSymbol(), SharedPreferenceInstance.getInstance().getTOKEN());
            if (MyApplication.getApp().isLogin()) {
                mPresenter.OrderHistory(optionBean.getSymbol(), historyPage + "", historySize + "", SharedPreferenceInstance.getInstance().getTOKEN());
            }
            if (timer != null) {
                timer.cancel();
            }
            binding.tvTitle.setText(this.optionBean.getSymbol() + " " + getActivity().getResources().getText(R.string.Option_contract));

            loadData2();
        }
    }

    @Override
    protected void loadData() {
        Log.e(TAG,"--------loadData-----------MyApplication.getApp().isLogin()=="+MyApplication.getApp().isLogin());
        Log.e(TAG,"--------loadData----------TextUtils.isEmpty(SharedPreferenceInstance.getInstance().getTOKEN()=="+TextUtils.isEmpty(SharedPreferenceInstance.getInstance().getTOKEN()));

        if (MyApplication.getApp().isLogin() && TextUtils.isEmpty(SharedPreferenceInstance.getInstance().getTOKEN())) {
            MyApplication.getApp().loginAgain(this);
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_login_disabled) + "");
            return;
        }

        Log.e(TAG,"--------optionBean-----------"+optionBean.toString());
        // 获取往期行情信息
        if(optionBean!=null) {
            mPresenter.OptionHistory(optionBean.getSymbol(), SharedPreferenceInstance.getInstance().getTOKEN());
            mPresenter.OptionStarting(optionBean.getSymbol(), SharedPreferenceInstance.getInstance().getTOKEN());
            Log.e(TAG,"--------466-----------");
            mPresenter.OptionOpening(optionBean.getSymbol(), SharedPreferenceInstance.getInstance().getTOKEN());
        }

        if (MyApplication.getApp().isLogin()) {
            mPresenter.getWallet(SharedPreferenceInstance.getInstance().getTOKEN(), "usdt");
            if(optionBean!=null) {
                mPresenter.OrderHistory(optionBean.getSymbol(), historyPage + "", historySize + "", SharedPreferenceInstance.getInstance().getTOKEN());
            }
        }

        if (optionBean != null) {
            binding.tvTitle.setText(this.optionBean.getSymbol() + " " + getActivity().getResources().getText(R.string.Option_contract));
        }

        binding.llDeal.setVisibility(View.VISIBLE);
        binding.llCurrent.setVisibility(View.GONE);
        binding.llHistory.setVisibility(View.GONE);
        binding.tvDealTrust.setSelected(true);
        binding.tvCurrentTrust.setSelected(false);
        binding.tvHistoryTrust.setSelected(false);
        binding.dealTrustUnderline.setVisibility(View.VISIBLE);
        binding.currentTrustUnderline.setVisibility(View.GONE);
        binding.historyTrustUnderline.setVisibility(View.GONE);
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
     * 这个是刚开始
     */
    public void initPlate() {
        if (this.optionBean != null) {
            // 获取盘口
//            mPresenter.getExchange(this.currency.getSymbol());
            // 获取盘口精确度
//            mPresenter.getSymbolInfo(this.currency.getSymbol());
//            if (!TextUtils.isEmpty(oldSymbol)) stop(oldSymbol, getmActivity().getId());
//            startTCP(currency.getSymbol(), getmActivity().getId());
        }
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        EventBus.getDefault().register(this);
    }


    private void toLoginOrCenter() {
        startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
    }

    @Override
    public void onClick(View view) {
        int viewId = view.getId();

        if (viewId == binding.btnToLogin.getId()) { // 点击登录
            toLoginOrCenter();
        } else if (viewId == binding.llDealTrust.getId()) { // 点击交易
            if (MyApplication.getApp().isLogin()) {
                binding.llDeal.setVisibility(View.VISIBLE);
                binding.llCurrent.setVisibility(View.GONE);
                binding.llHistory.setVisibility(View.GONE);
                binding.tvDealTrust.setSelected(true);
                binding.tvCurrentTrust.setSelected(false);
                binding.tvHistoryTrust.setSelected(false);
                binding.dealTrustUnderline.setVisibility(View.VISIBLE);
                binding.currentTrustUnderline.setVisibility(View.GONE);
                binding.historyTrustUnderline.setVisibility(View.GONE);
            } else {
                binding.llDeal.setVisibility(View.VISIBLE);
                binding.llCurrent.setVisibility(View.GONE);
                binding.llHistory.setVisibility(View.GONE);
                binding.tvDealTrust.setSelected(true);
                binding.tvCurrentTrust.setSelected(false);
                binding.tvHistoryTrust.setSelected(false);
                binding.dealTrustUnderline.setVisibility(View.VISIBLE);
                binding.currentTrustUnderline.setVisibility(View.GONE);
                binding.historyTrustUnderline.setVisibility(View.GONE);
            }
        } else if (viewId == binding.llCurrentTrust.getId()) { // 点击当前委托
            if (MyApplication.getApp().isLogin()) {
                binding.llDeal.setVisibility(View.GONE);
                binding.llCurrent.setVisibility(View.VISIBLE);
                binding.llHistory.setVisibility(View.GONE);
                binding.tvDealTrust.setSelected(false);
                binding.tvCurrentTrust.setSelected(true);
                binding.tvHistoryTrust.setSelected(false);
                binding.dealTrustUnderline.setVisibility(View.GONE);
                binding.currentTrustUnderline.setVisibility(View.VISIBLE);
                binding.historyTrustUnderline.setVisibility(View.GONE);
            } else {
                binding.llDeal.setVisibility(View.VISIBLE);
                binding.llCurrent.setVisibility(View.GONE);
                binding.llHistory.setVisibility(View.GONE);
                binding.tvDealTrust.setSelected(true);
                binding.tvCurrentTrust.setSelected(false);
                binding.tvHistoryTrust.setSelected(false);
                binding.dealTrustUnderline.setVisibility(View.VISIBLE);
                binding.currentTrustUnderline.setVisibility(View.GONE);
                binding.historyTrustUnderline.setVisibility(View.GONE);
            }
        } else if (viewId == binding.llHistoryTrust.getId()) { // 点击历史委托
            if (MyApplication.getApp().isLogin()) {
                binding.llDeal.setVisibility(View.GONE);
                binding.llCurrent.setVisibility(View.GONE);
                binding.llHistory.setVisibility(View.VISIBLE);
                binding.tvDealTrust.setSelected(false);
                binding.tvCurrentTrust.setSelected(false);
                binding.tvHistoryTrust.setSelected(true);
                binding.dealTrustUnderline.setVisibility(View.GONE);
                binding.currentTrustUnderline.setVisibility(View.GONE);
                binding.historyTrustUnderline.setVisibility(View.VISIBLE);
            } else {
                binding.llDeal.setVisibility(View.VISIBLE);
                binding.llCurrent.setVisibility(View.GONE);
                binding.llHistory.setVisibility(View.GONE);
                binding.tvDealTrust.setSelected(true);
                binding.tvCurrentTrust.setSelected(false);
                binding.tvHistoryTrust.setSelected(false);
                binding.dealTrustUnderline.setVisibility(View.VISIBLE);
                binding.currentTrustUnderline.setVisibility(View.GONE);
                binding.historyTrustUnderline.setVisibility(View.GONE);
            }
        } else if (viewId == binding.buRise.getId()) {
            look(1);
        } else if (viewId == binding.buFall.getId()) {
            look(2);
        }
    }
    //点击  1看涨  2看跌
    private void look(int type) {
        if (!MyApplication.getApp().isLogin()) {
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            return;
        }
        if (currentPosition == -1) {
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.please_select_number) + "");
            return;
        }
        if (data.getBalance() < Integer.parseInt(amountlist.get(currentPosition))) {
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.use_money_dissatisfy) + "");
            return;
        }
        if (type == 1) {
            mPresenter.Add(optionBean.getSymbol(), "0", Starting.get(0).getId() + "", amountlist.get(currentPosition), SharedPreferenceInstance.getInstance().getTOKEN());
        } else if (type == 2) {
            mPresenter.Add(optionBean.getSymbol(), "1", Starting.get(0).getId() + "", amountlist.get(currentPosition), SharedPreferenceInstance.getInstance().getTOKEN());
        }
    }


    /**
     * socket 推送过来的信息
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onSocketMessage(SocketResponse response) {
        if (response.getCmd() == ISocket.CMD.CONTRACT_PUSH_SYMBOL_THUMB) {
            // 如果是合约盘口返回的信息
            try {
                Currency temp = new Gson().fromJson(response.getResponse(), Currency.class);
                for (OptionBean.DataBean bean : optionBeans) {
                    if (temp.getSymbol().equals(bean.getSymbol())) {
                        Currency currency = temp;
//                        Currency.shallowClone(currency, temp);
                        if (currency.getSymbol().equals(optionBean.getSymbol())) {
                            if (currency.getClose() > this.lastKline.getMaxPrice()) {
                                this.lastKline.setMaxPrice(currency.getClose().floatValue());
                            }
                            if (currency.getClose() < this.lastKline.getMinPrice()) {
                                this.lastKline.setMinPrice(currency.getClose().floatValue());
                            }

                            this.lastKline.setClosePrice(currency.getClose().floatValue());
                            System.out.println("lase:" + this.lastKline.getClosePrice());
                            if(binding.klineView==null){
                                break;
                            }
                            binding.klineView.addSingleData(lastKline);
                            binding.tvNowPrice.setText(temp.getClose() + " USDT");
                        }

                        break;
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    /**
     * 设置tab栏显示内容
     */
    private void initTextView() {
        List<String> titles = Arrays.asList(this.titles);
        for (int i = 0; i < titles.size(); i++) {
            TextView textView = (TextView) LayoutInflater.from(getActivity()).inflate(R.layout.textview_pop, null);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
            layoutParams.weight = 1;
            textView.setLayoutParams(layoutParams);
            textView.setText(titles.get(i));
            if (titles.get(i).equals("30分钟")) {
                textView.setTag(5);
            } else if (titles.get(i).equals("1小时")) {
                textView.setTag(3);
            } else if (titles.get(i).equals("1天")) {
                textView.setTag(4);
            } else {
                textView.setTag(i);
            }
            textView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    selectedTextView = (TextView) view;
                    int selectedTag = (int) selectedTextView.getTag();
                    type = selectedTag;
                    setPagerView();
                }
            });
            textViews.add(textView);
            binding.tabTime.addView(textView);
        }
    }

    /**
     * viewpager和textview的点击事件
     */
    private void setPagerView() {
        for (int j = 0; j < textViews.size(); j++) {
            textViews.get(j).setSelected(false);
            textViews.get(j).setCompoundDrawablesWithIntrinsicBounds(null,
                    null, null, null);
            int tag = (int) textViews.get(j).getTag();
            if (tag == type) {
                textViews.get(j).setSelected(true);
                Drawable home_zhang_no1 = getResources().getDrawable(
                        R.drawable.tab);
                textViews.get(j).setCompoundDrawablesWithIntrinsicBounds(null,
                        null, null, home_zhang_no1);

                if (type != GlobalConstant.TAG_DIVIDE_TIME) {
                    if (binding.klineView.isShowInstant()) {
                        binding.klineView.setShowInstant(!binding.klineView.isShowInstant());
                    } else {

                    }

                    loadData2();
                } else {
                    if (binding.klineView.isShowInstant()) {
                    } else {
                        binding.klineView.setShowInstant(!binding.klineView.isShowInstant());
                    }
                    loadData2();
                }
            }
        }
    }

    private void loadData2() {
        to = System.currentTimeMillis();
        endDate = WonderfulDateUtils.getDate("HH:mm", to);
        from = to;
        WonderfulLogUtils.logi("miao", "type==" + type);

        switch (type) {
            case GlobalConstant.TAG_DIVIDE_TIME:
                Calendar c = Calendar.getInstance();
                int hour = c.get(Calendar.HOUR_OF_DAY) - 1;
                c.set(Calendar.HOUR_OF_DAY, hour);
                String strDate = WonderfulDateUtils.getFormatTime("HH:mm", c.getTime());
                startDate = WonderfulDateUtils.getDateTransformString(strDate, "HH:mm");
                resolution = 1 + "";
                String str = WonderfulDateUtils.getFormatTime(null, c.getTime());
                from = WonderfulDateUtils.getTimeMillis(null, str);
                binding.klineView.setTime_Type(GlobalConstant.TAG_DIVIDE_TIME);
                break;
            case GlobalConstant.TAG_ONE_MINUTE:
                from = to - 24L * 60 * 60 * 1000;//前一天数据
                resolution = 1 + "";
                binding.klineView.setTime_Type(GlobalConstant.TAG_ONE_MINUTE);
                break;
            case GlobalConstant.TAG_FIVE_MINUTE:
                from = to - 2 * 24L * 60 * 60 * 1000;//前两天数据
                resolution = 5 + "";
                binding.klineView.setTime_Type(GlobalConstant.TAG_FIVE_MINUTE);
                break;
            case GlobalConstant.TAG_THIRTY_MINUTE:
                from = to - 12 * 24L * 60 * 60 * 1000; //前12天数据
                resolution = 30 + "";
                binding.klineView.setTime_Type(GlobalConstant.TAG_THIRTY_MINUTE);
                break;
            case GlobalConstant.TAG_AN_HOUR:
                from = to - 24 * 24L * 60 * 60 * 1000;//前 24天数据
                resolution = 60 + "";
                binding.klineView.setTime_Type(GlobalConstant.TAG_AN_HOUR);
                break;
            case GlobalConstant.TAG_DAY:
                from = to - 60 * 24L * 60 * 60 * 1000 * 3; //前60天数据*3
                resolution = 1 + "D";
                binding.klineView.setTime_Type(GlobalConstant.TAG_DAY);
                break;
            case GlobalConstant.TAG_WEEK:
                from = to - 730 * 24L * 60 * 60 * 1000 * 3; //前两年数据*3
                resolution = 1 + "W";
                binding.klineView.setTime_Type(GlobalConstant.TAG_WEEK);
                break;
            case GlobalConstant.TAG_MONTH:
                from = to - 1095 * 24L * 60 * 60 * 1000 * 3; //前三年数据*3
                resolution = 1 + "M";
                binding.klineView.setTime_Type(GlobalConstant.TAG_MONTH);
                break;
            default:
        }
        if(optionBean!=null){
            mPresenter.KData(optionBean.getSymbol(), from, to, resolution, "1",false);
        }
        if (timer2 != null) {
            timer2.cancel();
        }
        timer2 = new Timer();
        timer2.schedule(new TimerTask() {
            @Override
            public void run() {
                long time = System.currentTimeMillis();
                if (lastKline.getTime() != 0) {
                    switch (type) {
                        case GlobalConstant.TAG_DIVIDE_TIME:
                            if (time >= (lastKline.getTime() + (1000 * 60 + 1000)) && optionBean!=null) {
                                mPresenter.KData(optionBean.getSymbol(), from, time, resolution, "1",true);
                            }
                            break;
                        case GlobalConstant.TAG_ONE_MINUTE:
                            if (time >= (lastKline.getTime() + (1000 * 60 + 1000)) && optionBean!=null) {
                                mPresenter.KData(optionBean.getSymbol(), from, time, resolution, "1",true);
                            }
                            break;
                        case GlobalConstant.TAG_FIVE_MINUTE:
                            if (time >= (lastKline.getTime() + (1000 * 60 * 5 + 1000)) && optionBean!=null) {
                                mPresenter.KData(optionBean.getSymbol(), from, time, resolution, "1",true);
                            }
                            break;
                        case GlobalConstant.TAG_THIRTY_MINUTE:
                            if (time >= (lastKline.getTime() + (1000 * 60 * 30 + 1000)) && optionBean!=null) {
                                mPresenter.KData(optionBean.getSymbol(), from, time, resolution, "1",true);
                            }
                            break;
                        case GlobalConstant.TAG_AN_HOUR:
                            if (time >= (lastKline.getTime() + (1000 * 60 * 60 + 1000)) && optionBean!=null) {
                                mPresenter.KData(optionBean.getSymbol(), from, time, resolution, "1",true);
                            }
                            break;
                        case GlobalConstant.TAG_DAY:
                            if (time >= (lastKline.getTime() + (1000 * 60 * 60 * 24 + 1000)) && optionBean!=null) {
                                mPresenter.KData(optionBean.getSymbol(), from, time, resolution, "1",true);
                            }
                            break;
                        case GlobalConstant.TAG_WEEK:
                            if (time >= (lastKline.getTime() + (1000 * 60 * 60 * 24 * 7 + 1000)) && optionBean!=null) {
                                mPresenter.KData(optionBean.getSymbol(), from, time, resolution, "1",true);
                            }
                            break;
                        case GlobalConstant.TAG_MONTH:
                            if (time >= (lastKline.getTime() + (1000 * 60 * 60 * 24 * 30 + 1000)) && optionBean!=null) {
                                mPresenter.KData(optionBean.getSymbol(), from, time, resolution, "1",true);
                            }
                            break;
                        default:
                    }
                }
            }
        }, 1000, 1000);
    }

    @Override
    public void errorMes(int e, String meg) {
        WonderfulCodeUtils.checkedErrorCode(this, e, meg);
    }

    @Override
    public void option_History(OptionIconBean.DataBean beans) {
//        if (contentBean.size() == 0) {
        this.contentBean.clear();
        this.contentBean.addAll(beans.getContent());
        Collections.reverse(contentBean);
        iconAdapter.notifyDataSetChanged();
//        } else {
//            this.contentBean.add(beans.getContent().get(beans.getSize() - 1));
//            iconAdapter.notifyItemChanged(beans.getSize() - 1);
//        }

    }

    @Override
    public void option_Order_History(OptionOrderHistoryBean.DataBean objs) {
        OrderHistory = objs;
        binding.smartrefreshLayout.setEnableLoadMore(true);
        setListData(objs);
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    public void setListData(OptionOrderHistoryBean.DataBean list) {
        if (historyPage == 0) {
            historybean.clear();
            historyAdapter = new OptionHistoryAdapter(historybean);
            binding.rvHistory.setLayoutManager(new LinearLayoutManager(getActivity()));
            binding.rvHistory.setAdapter(historyAdapter);
            historyAdapter.setEnableLoadMore(true);
            historyAdapter.loadMoreEnd(false);
        }
        for (int i = 0; i < list.getContent().size(); i++) {
            if (!list.getContent().get(i).getResult().equals("WAIT")) {
                historybean.add(list.getContent().get(i));
            }
        }
//        historybean.addAll(list.getContent());
        historyAdapter.notifyDataSetChanged();

        if (list.getContent().size() < historyPage) {
            binding.smartrefreshLayout.setEnableLoadMore(false);
        } else {
            binding.smartrefreshLayout.setEnableLoadMore(true);
        }
    }

    private void loadMore() {
        historyPage = historyPage + 1;
        if (MyApplication.getApp().isLogin()) {
            mPresenter.OrderHistory(optionBean.getSymbol(), historyPage + "", historySize + "", SharedPreferenceInstance.getInstance().getTOKEN());
        }
    }

    @Override
    public void option_Starting(List<ForecaseBean.DataBean> objs) {
        Starting = objs;
        if(objs!=null && objs.size()>0) {
            // 下面这个从外面移到了里面
            if (MyApplication.getApp().isLogin()) {
                mPresenter.OptionCurrent(optionBean.getSymbol(), objs.get(0).getId() + "", SharedPreferenceInstance.getInstance().getTOKEN(), "1");
            }
            binding.tvExpect.setText(getActivity().getResources().getText(R.string.nos) + "" + objs.get(0).getOptionNo() + "" + getActivity().getResources().getText(R.string.expect));
            binding.tvTime.setText(getActivity().getResources().getText(R.string.forecast_cycle) +
                    WonderfulDateUtils.getFormatTime("yyyy-MM-dd HH:mm", new Date(objs.get(0).getCreateTime() + optionBeans.get(0).getOpenTimeGap() * 1000)) +
                    " ~ " + WonderfulDateUtils.getFormatTime("yyyy-MM-dd HH:mm", new Date(objs.get(0).getCreateTime() + optionBeans.get(0).getOpenTimeGap() * 1000 + optionBeans.get(0).getCloseTimeGap() * 1000)));
            binding.tvBuy.setText(processAmount(objs.get(0).getTotalBuy(), "2") + " USDT");
            binding.tvSell.setText(processAmount(objs.get(0).getTotalSell(), "2") + " USDT");
        }

        String amount = optionBean.getAmount();
        String[] split = amount.split(",");
        amountlist.clear();
        for (int i = 0; i < split.length; i++) {
            amountlist.add(split[i]);
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void option_Add(String msg) {
        WonderfulToastUtils.showToast(msg);
        mPresenter.OptionStarting(optionBean.getSymbol(), SharedPreferenceInstance.getInstance().getTOKEN());
        if (MyApplication.getApp().isLogin()) {
            mPresenter.getWallet(SharedPreferenceInstance.getInstance().getTOKEN(), "usdt");
            mPresenter.OrderHistory(optionBean.getSymbol(), historyPage + "", historySize + "", SharedPreferenceInstance.getInstance().getTOKEN());
        }
    }

    @Override
    public void option_Opening(final List<ForecaseBean.DataBean> objs) {
        Opening = objs;
        if(objs==null || objs.size()==0) {
            return;
        }
        binding.tvExpect2.setText(getActivity().getResources().getText(R.string.nos) + "" + objs.get(0).getOptionNo() + "" + getActivity().getResources().getText(R.string.expect));
        binding.tvBuy2.setText(processAmount(objs.get(0).getTotalBuy(), "2") + " USDT");
        binding.tvSell2.setText(processAmount(objs.get(0).getTotalSell(), "2") + " USDT");
        binding.tvOpenPrice.setText(processAmount(objs.get(0).getOpenPrice(), "2") + " USDT");
        binding.tvTimeCurrent.setText(getActivity().getResources().getText(R.string.forecast_cycle) +
                WonderfulDateUtils.getFormatTime("yyyy-MM-dd HH:mm", new Date(objs.get(0).getCreateTime() + optionBeans.get(0).getOpenTimeGap() * 1000)) +
                " ~ " + WonderfulDateUtils.getFormatTime("yyyy-MM-dd HH:mm", new Date(objs.get(0).getCreateTime() + optionBeans.get(0).getOpenTimeGap() * 1000 + optionBeans.get(0).getCloseTimeGap() * 1000)));
        if (MyApplication.getApp().isLogin()) {
            mPresenter.OptionCurrent(optionBean.getSymbol(), objs.get(0).getId() + "", SharedPreferenceInstance.getInstance().getTOKEN(), "2");
        }
//        if (OrderHistory)
        if (timer != null) {
            timer.cancel();
        }
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                nowtime = System.currentTimeMillis();
                System.out.println("time:" + nowtime);
                double d = ((double) (nowtime - objs.get(0).getOpenTime())) / (optionBeans.get(0).getOpenTimeGap() * 1000);
                final double time = (d * 100);
                if (getActivity() == null) {
                    return;
                }
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (time < 100) {
                            System.out.println("time:" + time);
                            binding.tvPercent.setText(processAmount(time, "2") + "%");
                            binding.seekbar.setProgress((int) time);
                        } else {
                            System.out.println("time:" + time);
                            binding.tvPercent.setText("100%");
                            binding.seekbar.setProgress(100);
                            mPresenter.OptionHistory(optionBean.getSymbol(), SharedPreferenceInstance.getInstance().getTOKEN());
                            mPresenter.OptionStarting(optionBean.getSymbol(), SharedPreferenceInstance.getInstance().getTOKEN());
                            Log.e(TAG,"--------1020-----------");
                            mPresenter.OptionOpening(optionBean.getSymbol(), SharedPreferenceInstance.getInstance().getTOKEN());
                            if (MyApplication.getApp().isLogin()) {
                                mPresenter.OrderHistory(optionBean.getSymbol(), historyPage + "", historySize + "", SharedPreferenceInstance.getInstance().getTOKEN());
                            }
                            timer.cancel();
                        }
                    }
                });
            }
        }, 0, 1000);
        binding.llOneCurrent.setVisibility(View.GONE);
        if (OrderHistory == null) {//如果OrderHistory表示该Opening先请求到的，在请求一个， 5次还为空就不请求了
            if (MyApplication.getApp().isLogin()) {
                history++;
                if (history < 5) {
                    Log.e(TAG,"--------1036-----------");
                    mPresenter.OptionOpening(optionBean.getSymbol(), SharedPreferenceInstance.getInstance().getTOKEN());
                }
            }
        } else {
            for (int i = 0; i < OrderHistory.getContent().size(); i++) {
                if (OrderHistory.getContent().get(i).getOptionNo() == objs.get(0).getOptionNo()) {
                    binding.llOneCurrent.setVisibility(View.VISIBLE);
                    binding.installments.setText(getActivity().getResources().getText(R.string.nos) + "" + OrderHistory.getContent().get(i).getOptionNo() + "" + getActivity().getResources().getText(R.string.expect));
                    binding.tvTime2.setText(WonderfulDateUtils.getFormatTime("yyyy-MM-dd HH:mm:ss", new Date(OrderHistory.getContent().get(i).getCreateTime())));
                    binding.nowOne.setText((int) OrderHistory.getContent().get(i).getBetAmount() + "");
//                    nowFour.setText(getPoint(OrderHistory.getContent().get(i).getRewardAmount()) + "");
//                    nowFive.setText(getPoint(OrderHistory.getContent().get(i).getFee()) + "");
//                    nowSix.setText(getPoint(OrderHistory.getContent().get(i).getWinFee()) + "");
                    binding.nowThree.setText(getActivity().getResources().getText(R.string.underway));
                    if (OrderHistory.getContent().get(i).getDirection().equals("BUY")) {//涨
                        binding.nowTwo.setText(getActivity().getResources().getText(R.string.text_look_up));
                        binding.nowTwo.setTextColor(getActivity().getResources().getColor(R.color.typeGreen));
                    } else if (OrderHistory.getContent().get(i).getDirection().equals("SELL")) {//跌
                        binding.nowTwo.setText(getActivity().getResources().getText(R.string.text_look_down));
                        binding.nowTwo.setTextColor(getActivity().getResources().getColor(R.color.typeRed));
                    }
                    return;
                }
            }
        }
    }

    @Override
    public void option_Current(List<CurrentBean.DataBean> objs) {
        binding.tvAmount.setText("0.00 USDT");
        if (objs.size() != 0) {
            if (objs.get(0).getOptionNo() == Starting.get(0).getOptionNo()) {
                binding.tvAmount.setText((int) objs.get(0).getBetAmount() + " USDT");
            }
        }
    }

    @Override
    public void option_Current2(List<CurrentBean.DataBean> objs) {
        binding.tvAmount2.setText("0.00 USDT");
        if (objs.size() != 0) {
            if (objs.get(0).getOptionNo() == Opening.get(0).getOptionNo()) {
                binding.tvAmount2.setText((int) objs.get(0).getBetAmount() + " USDT");
            }
        }
    }

    @Override
    public void option_WalletUrl(Money money) {
        data = money.getData();
        binding.tvUseMoney.setText(getActivity().getResources().getText(R.string.text_use_balance) + "：" + processAmount(data.getBalance(), "2") + " USDT");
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
    public void KDataSuccess(JSONArray obj,boolean isTimer) {
        DataParse kData = new DataParse();
        try {
            kData.parseKLine(obj, type);
            kLineDatas = kData.getKLineDatas();
            if (kLineDatas != null && kLineDatas.size() > 0) {
                binding.klineView.setVisibility(View.VISIBLE);
                kLineEntities = new ArrayList<>();
                kLineEntities.clear();
                for (int i = 0; i < kLineDatas.size(); i++) {
                    KData lineEntity = new KData();
                    KLineBean kLineBean = kLineDatas.get(i);
                    lineEntity.setTime(Long.parseLong(kLineBean.getDate()));
                    lineEntity.setOpenPrice(kLineBean.getOpen());
                    lineEntity.setClosePrice(kLineBean.getClose());
                    lineEntity.setMaxPrice(kLineBean.getHigh());
                    lineEntity.setMinPrice(kLineBean.getLow());
                    lineEntity.setVolume(kLineBean.getVol());
                    kLineEntities.add(lineEntity);
                    if (i == kLineDatas.size() - 1) {
                        this.lastKline.setTime(Long.parseLong(kLineBean.getDate()));
                        this.lastKline.setOpenPrice(kLineBean.getOpen());
                        this.lastKline.setClosePrice(kLineBean.getClose());
                        this.lastKline.setMaxPrice(kLineBean.getHigh());
                        this.lastKline.setMinPrice(kLineBean.getLow());
                        this.lastKline.setVolume(kLineBean.getVol());
                    }
                }

                WonderfulLogUtils.logi("miao", kLineDatas.get(0).getClose() + "--" + kLineDatas.get(0).getHigh() + "--" + kLineDatas.get(0).getLow() + "--" + kLineDatas.get(0).getOpen() + "--" + kLineDatas.get(0).getVol());
                WonderfulLogUtils.logi("miao", kLineEntities.size() + "--");
                if (binding.klineView.getTotalDataList().size() != 0) {
                    binding.klineView.resetDataList(kLineEntities,isTimer);
                } else {
                    binding.klineView.initKDataList(kLineEntities);
                }
            } else {
                binding.klineView.setVisibility(View.INVISIBLE);
            }

            binding.klineView.setOnRequestDataListListener(new KLineView.OnRequestDataListListener() {
                @Override
                public void requestData() {
                    to = from;
                    switch (type) {
                        case GlobalConstant.TAG_DIVIDE_TIME:
                            Calendar c = Calendar.getInstance();
                            int hour = c.get(Calendar.HOUR_OF_DAY) - 1;
                            c.set(Calendar.HOUR_OF_DAY, hour);
                            String strDate = WonderfulDateUtils.getFormatTime("HH:mm", c.getTime());
                            startDate = WonderfulDateUtils.getDateTransformString(strDate, "HH:mm");
                            resolution = 1 + "";
                            String str = WonderfulDateUtils.getFormatTime(null, c.getTime());
                            from = WonderfulDateUtils.getTimeMillis(null, str);
                            binding.klineView.setTime_Type(GlobalConstant.TAG_DIVIDE_TIME);
                            break;
                        case GlobalConstant.TAG_ONE_MINUTE:
                            from = to - 24L * 60 * 60 * 1000;//前一天数据
                            resolution = 1 + "";
                            binding.klineView.setTime_Type(GlobalConstant.TAG_ONE_MINUTE);
                            break;
                        case GlobalConstant.TAG_FIVE_MINUTE:
                            from = to - 2 * 24L * 60 * 60 * 1000;//前两天数据
                            resolution = 5 + "";
                            binding.klineView.setTime_Type(GlobalConstant.TAG_FIVE_MINUTE);
                            break;
                        case GlobalConstant.TAG_THIRTY_MINUTE:
                            from = to - 12 * 24L * 60 * 60 * 1000; //前12天数据
                            resolution = 30 + "";
                            binding.klineView.setTime_Type(GlobalConstant.TAG_THIRTY_MINUTE);
                            break;
                        case GlobalConstant.TAG_AN_HOUR:
                            from = to - 24 * 24L * 60 * 60 * 1000;//前 24天数据
                            resolution = 60 + "";
                            binding.klineView.setTime_Type(GlobalConstant.TAG_AN_HOUR);
                            break;
                        case GlobalConstant.TAG_DAY:
                            from = to - 60 * 24L * 60 * 60 * 1000; //前60天数据
                            resolution = 1 + "D";
                            binding.klineView.setTime_Type(GlobalConstant.TAG_DAY);
                            break;
                        case GlobalConstant.TAG_WEEK:
                            from = to - 730 * 24L * 60 * 60 * 1000; //前两年数据
                            resolution = 1 + "W";
                            binding.klineView.setTime_Type(GlobalConstant.TAG_WEEK);
                            break;
                        case GlobalConstant.TAG_MONTH:
                            from = to - 1095 * 24L * 60 * 60 * 1000; //前三年数据
                            resolution = 1 + "M";
                            binding.klineView.setTime_Type(GlobalConstant.TAG_MONTH);
                            break;
                        default:
                    }
                    mPresenter.KData(optionBean.getSymbol(), from, to, resolution, "2",isTimer);
                }
            });
        } catch (Exception e) {
//            WonderfulToastUtils.showToast(getString(R.string.parse_error));
        }
    }

    @Override
    public void KDataSuccess2(JSONArray obj,boolean isTimer) {
        DataParse kData = new DataParse();
        try {
            kData.parseKLine(obj, type);
            kLineDatas = kData.getKLineDatas();
            if (kLineDatas != null && kLineDatas.size() > 0) {
                kLineEntities = new ArrayList<>();
                kLineEntities.clear();
                for (int i = 0; i < kLineDatas.size(); i++) {
                    KData lineEntity = new KData();
                    KLineBean kLineBean = kLineDatas.get(i);
                    lineEntity.setTime(Long.parseLong(kLineBean.getDate()));
                    lineEntity.setOpenPrice(kLineBean.getOpen());
                    lineEntity.setClosePrice(kLineBean.getClose());
                    lineEntity.setMaxPrice(kLineBean.getHigh());
                    lineEntity.setMinPrice(kLineBean.getLow());
                    lineEntity.setVolume(kLineBean.getVol());
                    kLineEntities.add(lineEntity);
                }
                WonderfulLogUtils.logi("miao", kLineDatas.get(0).getClose() + "--" + kLineDatas.get(0).getHigh() + "--" + kLineDatas.get(0).getLow() + "--" + kLineDatas.get(0).getOpen() + "--" + kLineDatas.get(0).getVol());
                WonderfulLogUtils.logi("miao", kLineEntities.size() + "--");
                binding.klineView.addPreDataList(kLineEntities, true);
            } else {
            }
        } catch (Exception e) {
            WonderfulToastUtils.showToast(getString(R.string.parse_error));
        }
    }

    @Override
    public void setPresenter(MainContract.SevenPresenter presenter) {
        this.presenter = presenter;
    }

    private String processAmount(Double d, String s) {
        BigDecimal bg = new BigDecimal(d);
        String v1 = "0.00";
        if (s.equals("2")) {
            v1 = bg.setScale(2, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
        }
        return v1;
    }

    public String getPoint(double data) {
        String format = new DecimalFormat("#").format(data);
        BigDecimal bg = new BigDecimal(format);
        String s = bg.setScale(0, BigDecimal.ROUND_DOWN).toPlainString();
        return s;
    }
}