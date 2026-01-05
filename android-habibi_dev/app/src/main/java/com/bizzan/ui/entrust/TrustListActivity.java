package com.bizzan.ui.entrust;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bigkoo.pickerview.builder.TimePickerBuilder;
import com.bigkoo.pickerview.listener.OnTimeSelectListener;
import com.bigkoo.pickerview.view.TimePickerView;
import com.bizzan.R;
import com.bizzan.adapter.ConvertHistoryAdapter;
import com.bizzan.adapter.TrustAdapterNewHistory;
import com.bizzan.app.MyApplication;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityCurrentTrustBinding;
import com.bizzan.entity.ConvertHistoryEntity;
import com.bizzan.entity.Currency;
import com.bizzan.entity.EntrustHistory;
import com.bizzan.entity.EntrustHistory_constract;
import com.bizzan.ui.dialog.EntrustOperateDialogFragment;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

import okhttp3.Request;

/**
 * 当前委托的界面
 */
public class TrustListActivity extends BaseActivity implements ITrustContract.View {

    public static void show(Activity activity,int selectTab) {
        Intent intent = new Intent(activity, TrustListActivity.class);
        intent.putExtra("selectTab",selectTab);
        activity.startActivity(intent);
    }

    private ActivityCurrentTrustBinding binding;
    private List<EntrustHistory> entrusts = new ArrayList<>();
    TrustAdapterNewHistory adapter_2;
    private List<EntrustHistory> entrustHistories = new ArrayList<>();
    TrustAdapterNewHistory adapter;
    private int currentPage = 1;
    private int historyPage = 1;
    private ITrustContract.Presenter mPresenter;
    private String symbol = "";
    String startTime = "";
    String endTime = "";
    String type = "";
    String direction = "";
    //    boolean isCurrent = true;
    private int currentTab = 1;
    private int convertPage = 0;
    int pageSize = 30;
    private int selectTab;

    private ConvertHistoryAdapter convertHistoryAdapter;
    private List<ConvertHistoryEntity> covertList = new ArrayList<>();

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mPresenter.onDetach();
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_current_trust;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityCurrentTrustBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mPresenter = new TrustPresentImpl(this);

        // 设置点击监听器
        binding.ibBack.setOnClickListener(v -> finish());
        binding.ivFilter.setOnClickListener(v -> toggleFilter());
        binding.tvTitleCurrentTrust.setOnClickListener(v -> {
            displayLoadingPopup();
            setCurrentSelected();
        });
        binding.tvTitleHistoryTrust.setOnClickListener(v -> {
            displayLoadingPopup();
            setHistorySelected();
        });
        binding.tvTitleHistoryConvert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                displayLoadingPopup();
                setConvertSelected();
            }
        });
        binding.tvReset.setOnClickListener(v -> clearFilters());
        binding.tvConfirm.setOnClickListener(v -> confirmFilter());
        binding.tvStartTime.setOnClickListener(v -> showTimePickerView(binding.tvStartTime, true));
        binding.tvEndTime.setOnClickListener(v -> showTimePickerView(binding.tvEndTime, false));

        initSpinners();

        if (null!= getIntent()){
            selectTab = getIntent().getIntExtra("selectTab",1);
        }
        findViewById(R.id.tv_title_current_trust).post(new Runnable() {
            @Override
            public void run() {
                displayLoadingPopup();
                if (currentTab !=3){
                    setCurrentSelected();
                }
            }
        });

        binding.line2.setVisibility(View.GONE);
        binding.viewZhe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.dropdownLayout.hide();
                binding.line2.setVisibility(View.GONE);
                Drawable drawable = getResources().getDrawable(R.drawable.icon_filter_no);
                binding.ivFilter.setBackgroundDrawable(drawable);
            }
        });

        binding.refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                if (currentTab == 1) {
                    displayLoadingPopup();
                    currentPage = 1;
                    WonderfulLogUtils.logi("miao", "2333");
                    mPresenter.getCurrentOrder(getToken(), currentPage, pageSize, symbol, type, direction, startTime, endTime);
                    if (adapter_2 != null) {
                        adapter_2.setEnableLoadMore(false);
                        adapter_2.loadMoreEnd(false);
                        adapter_2.notifyDataSetChanged();
                    }
                } else if (currentTab == 2) {
                    displayLoadingPopup();
                    historyPage = 1;
                    mPresenter.getOrderHistory(getToken(), historyPage, pageSize, symbol, type, direction, startTime, endTime);
                    if (adapter != null) {
                        adapter.setEnableLoadMore(false);
                        adapter.loadMoreEnd(false);
                        adapter.notifyDataSetChanged();
                    }
                }
            }
        });
        initRvWallet();

    }

    private void toggleFilter() {
        if (binding.dropdownLayout.isOpen()) {
            binding.dropdownLayout.hide();
            binding.line2.setVisibility(View.GONE);
            Drawable drawable = getResources().getDrawable(R.drawable.icon_filter_no);
            binding.ivFilter.setBackgroundDrawable(drawable);
        } else {
            binding.dropdownLayout.show();
            binding.line2.setVisibility(View.VISIBLE);
            Drawable drawable = getResources().getDrawable(R.drawable.icon_filter_orange);
            binding.ivFilter.setBackgroundDrawable(drawable);
        }
    }

    //只有现货交易有过滤条件 所以按照以前逻辑
    private void confirmFilter() {
        Log.i("params", symbol + "" + type + "--" + direction + "--" + startTime + "--" + endTime);
        if (checkFilter()) {
            displayLoadingPopup();
            if (currentTab == 1) {
                WonderfulLogUtils.logi("当前委托", "999");
                mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), currentPage, pageSize, symbol, type, direction, startTime, endTime);
            } else {
                mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), historyPage, pageSize, symbol, type, direction, startTime, endTime);
            }
            binding.dropdownLayout.hide();
            binding.line2.setVisibility(View.GONE);
        }
    }

    private void loadMore() {
        displayLoadingPopup();
        if (currentTab == 1) {
            binding.refreshLayout.setEnabled(false);
            currentPage = currentPage + 1;
            mPresenter.getCurrentOrder(getToken(), currentPage, pageSize, symbol, type, direction, startTime, endTime);
        } else if (currentTab == 2) {
            binding.refreshLayout.setEnabled(false);
            historyPage = historyPage + 1;
            mPresenter.getOrderHistory(getToken(), historyPage, pageSize, symbol, type, direction, startTime, endTime);
        } else {
            convertPage = convertPage + 1;
            getConvertHistory(convertPage,pageSize);
        }
    }

    private void initSpinners() {
        //类型选择（市价-MARKET_PRICE，限价-LIMIT_PRICE）
        binding.line2.setVisibility(View.VISIBLE);
        binding.spType.attachDataSource(new LinkedList<>(Arrays.asList(getResources().getTextArray((R.array.text_type_array)))));
        binding.spType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    type = "";
                    binding.spType.setText("");
                } else {
                    CharSequence[] textArray = getResources().getTextArray(R.array.text_type_param);
                    type = textArray[position] + "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        //方向选择（买0，卖1）
        binding.spDirection.attachDataSource(new LinkedList<>(Arrays.asList(getResources().getTextArray(R.array.text_direction))));
        binding.spDirection.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    direction = "";
                    binding.spDirection.setText("");
                } else {
                    direction = (position - 1) + "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        final List<String> currencyNames = getAllCurrencyName(MyApplication.list);
        //交易对选择
        binding.spSymbol.attachDataSource(currencyNames);
        binding.spSymbol.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    symbol = "";
                    binding.spSymbol.setText("");
                } else {
                    symbol = currencyNames.get(position);
                }

                Log.i("sp_symbol", symbol + "--" + position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        binding.spType.setText("");
        binding.spDirection.setText("");
        binding.spSymbol.setText("");
    }

    private List<String> getAllCurrencyName(List<Currency> list) {
        List<String> names = new ArrayList<>();
        names.add(WonderfulToastUtils.getString(this, R.string.no_select));
        for (Currency currency : list) {
            names.add(currency.getSymbol());
        }
        return names;
    }

    @Override
    protected void obtainData() {
        // 原有的 obtainData 逻辑
        selectTab = getIntent().getIntExtra("selectTab",1);
    }

    private void showBottomFragment(EntrustHistory entrust) {
        EntrustOperateDialogFragment entrustOperateFragment =
                EntrustOperateDialogFragment.getInstance(entrust);
        entrustOperateFragment.show(getSupportFragmentManager(), "bottom");
        entrustOperateFragment.setCallback(new EntrustOperateDialogFragment.OperateCallback() {
            @Override
            public void cancleOrder(String orderId) {
                // 撤消
                if (mPresenter != null) {
                    mPresenter.getCancelEntrust(getToken(), orderId);
                }
            }
        });
    }

    @Override
    protected void fillWidget() {
        if (selectTab==3){
            setConvertSelected();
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
    protected void loadData() {
        // 原有的 loadData 逻辑
    }

    private void setCurrentSelected() {
        currentPage = 1;
        binding.tvTitleCurrentTrust.setSelected(true);
        binding.currentTrustUnderline.setVisibility(View.VISIBLE);
        binding.tvTitleHistoryTrust.setSelected(false);
        binding.historyTrustUnderline.setVisibility(View.GONE);
        binding.tvTitleHistoryConvert.setSelected(false);
        binding.historyConvertUnderline.setVisibility(View.GONE);
        currentTab = 1;
        binding.convertView.setVisibility(View.GONE);
        binding.refreshLayout.setVisibility(View.VISIBLE);
        mPresenter.getCurrentOrder(SharedPreferenceInstance.getInstance().getTOKEN(), currentPage, pageSize, "", "", "", "", "");
    }

    private void setHistorySelected() {
        historyPage = 1;
        binding.tvTitleCurrentTrust.setSelected(false);
        binding.currentTrustUnderline.setVisibility(View.GONE);
        binding.tvTitleHistoryTrust.setSelected(true);
        binding.historyTrustUnderline.setVisibility(View.VISIBLE);
        binding.tvTitleHistoryConvert.setSelected(false);
        binding.historyConvertUnderline.setVisibility(View.GONE);
        currentTab = 2;
        binding.convertView.setVisibility(View.GONE);
        binding.refreshLayout.setVisibility(View.VISIBLE);
        mPresenter.getOrderHistory(SharedPreferenceInstance.getInstance().getTOKEN(), historyPage, pageSize, "", "", "", "", "");
    }


    private void setConvertSelected() {
        convertPage = 1;
        binding.tvTitleCurrentTrust.setSelected(false);
        binding.currentTrustUnderline.setVisibility(View.GONE);
        binding.tvTitleHistoryTrust.setSelected(false);
        binding.historyTrustUnderline.setVisibility(View.GONE);
        binding.tvTitleHistoryConvert.setSelected(true);
        binding.historyConvertUnderline.setVisibility(View.VISIBLE);
        currentTab = 3;
        binding.convertView.setVisibility(View.VISIBLE);
        binding.refreshLayout.setVisibility(View.GONE);
        getConvertHistory(convertPage,pageSize);
    }

    public void showTimePickerView(final TextView tvTime, final boolean isStart) {
        Calendar startDate = Calendar.getInstance();
        startDate.set(2018, 4, 1, 0, 0, 0);
        Calendar endDate = Calendar.getInstance();
        endDate.setTimeInMillis(System.currentTimeMillis());
        TimePickerView pvTime = new TimePickerBuilder(this, new OnTimeSelectListener() {
            @Override
            public void onTimeSelect(Date date, View v) {
                DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:00");
                tvTime.setText(df.format(date));
                if (isStart) {
                    startTime = WonderfulStringUtils.dateToLong(date) + "";
                } else {
                    endTime = WonderfulStringUtils.dateToLong(date) + "";
                }
            }
        }).setType(new boolean[]{true, true, true, true, false, false})
                .setCancelText(WonderfulToastUtils.getString(this, R.string.cancle))//取消按钮文字
                .setSubmitText(WonderfulToastUtils.getString(this, R.string.tv_affirm))//确认按钮文字
                .setTitleText(WonderfulToastUtils.getString(this, R.string.star_time))//标题文字
                .setSubmitColor(Color.parseColor("#0b0b0b"))//确定按钮文字颜色
                .setCancelColor(Color.parseColor("#787878"))//取消按钮文字颜色
                .setRangDate(startDate, endDate)//起始终止年月日设定

                .build();
        pvTime.show();
    }

    private void clearFilters() {
        symbol = "";
        type = "";
        direction = "";
        startTime = "";
        endTime = "";
        binding.spSymbol.setText("");
        binding.spDirection.setText("");
        binding.spType.setText("");
        binding.tvStartTime.setText("");
        binding.tvEndTime.setText("");
    }

    private boolean checkFilter() {
        //如果筛选条件全为空
        if (TextUtils.isEmpty(symbol) && TextUtils.isEmpty(type) && TextUtils.isEmpty(direction) && TextUtils.isEmpty(startTime) && TextUtils.isEmpty(endTime)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.tv_select_condition));
            return false;
        }
        //开始时间和结束时间
        if (TextUtils.isEmpty(startTime) && !TextUtils.isEmpty(endTime)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.tv_select_start_time));
            return false;
        }
        if (!TextUtils.isEmpty(startTime) && TextUtils.isEmpty(endTime)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.tv_select_finish_time));
            return false;
        }
        return true;
    }

    @Override
    public void errorMes(int e, String meg) {
        hideLoadingPopup();
        if (binding.refreshLayout == null) {
            return;
        }
        binding.refreshLayout.setEnabled(true);
        binding.refreshLayout.setRefreshing(false);
    }

    @Override
    public void onDataNotAvailable(int code, String message) {
        hideLoadingPopup();
        if (binding.refreshLayout == null) {
            return;
        }
        binding.refreshLayout.setEnabled(true);
        binding.refreshLayout.setRefreshing(false);
        if (code == 4000) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.unknown_error));
        }
    }

    @Override
    public void getHistorySuccess(List<EntrustHistory> entrustHistories) {
        hideLoadingPopup();
        if (binding.refreshLayout == null) {
            return;
        }
        binding.refreshLayout.setEnabled(true);
        binding.refreshLayout.setRefreshing(false);
        if (entrustHistories == null || entrustHistories.size() == 0) {
            if (historyPage == 1) {
                binding.tvNoData.setVisibility(View.VISIBLE);
                binding.rvAds.setVisibility(View.GONE);
            }
            return;
        }
        setListData(entrustHistories);
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void getHistoryConstractSuccess(List<EntrustHistory_constract.ContentBean> success) {

    }

    public void setListData(List list) {
        if (list != null && list.size() > 0) {
            binding.refreshLayout.setVisibility(View.VISIBLE);
            binding.rvAds.setVisibility(View.VISIBLE);
            binding.tvNoData.setVisibility(View.GONE);
            Log.i("Trust", "当前页面" + String.valueOf(historyPage));
            if (currentTab == 1) {
                if (currentPage == 1) {
                    entrusts.clear();
                    adapter_2 = new TrustAdapterNewHistory(entrusts, true);
                    binding.rvAds.setLayoutManager(new LinearLayoutManager(TrustListActivity.this));
                    binding.rvAds.setAdapter(adapter_2);
                }
                entrusts.addAll(list);
                adapter_2.notifyDataSetChanged();
                adapter_2.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                    @Override
                    public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                        showBottomFragment((EntrustHistory) adapter.getData().get(position));
                    }
                });
                if (list.size() < pageSize) {
                    adapter_2.setEnableLoadMore(false);
                    adapter_2.loadMoreEnd(true);
                } else {
                    adapter_2.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
                        @Override
                        public void onLoadMoreRequested() {
                            loadMore();
                        }
                    }, binding.rvAds);
                }
            } else {
                if (historyPage == 1) {
                    this.entrustHistories.clear();
                    adapter = new TrustAdapterNewHistory(this.entrustHistories, false);
                    binding.rvAds.setLayoutManager(new LinearLayoutManager(TrustListActivity.this));
                    binding.rvAds.setAdapter(adapter);
                    adapter.setEnableLoadMore(true);
                    adapter.loadMoreEnd(false);
                }
                this.entrustHistories.addAll(list);
                adapter.notifyDataSetChanged();
                if (list.size() < pageSize) {
                    Log.i("Trust", "PageSize大于listsize");
                    adapter.setEnableLoadMore(false);
                    adapter.loadMoreEnd(true);
                } else {
                    adapter.setEnableLoadMore(true);
                    adapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
                        @Override
                        public void onLoadMoreRequested() {
                            loadMore();
                        }
                    }, binding.rvAds);
                }
                adapter.disableLoadMoreIfNotFullPage();
            }
        } else {
            if (currentPage == 1) {
                binding.tvNoData.setVisibility(View.VISIBLE);
                binding.rvAds.setVisibility(View.GONE);
            }
            if (historyPage == 1) {
                binding.tvNoData.setVisibility(View.VISIBLE);
                binding.rvAds.setVisibility(View.GONE);
            }
        }
    }

    /**
     * 取消委托成功的返回
     */
    @Override
    public void getCancelSuccess(String success) {
        WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.text_cancel_success));
        if (currentTab !=3){
            setCurrentSelected();
        }
    }

    @Override
    public void getCurrentSuccess(List<EntrustHistory> entrust) {
        hideLoadingPopup();
        if (binding.refreshLayout == null) {
            return;
        }
        binding.refreshLayout.setEnabled(true);
        binding.refreshLayout.setRefreshing(false);
        if (entrust == null) {
            if (currentPage == 1) {
                binding.tvNoData.setVisibility(View.VISIBLE);
                binding.rvAds.setVisibility(View.GONE);
            }
            return;
        }
        setListData(entrust);
        if (adapter_2 != null) {
            adapter_2.notifyDataSetChanged();
        }
    }

    private void initRvWallet() {
        LinearLayoutManager manager = new LinearLayoutManager(TrustListActivity.this, LinearLayoutManager.VERTICAL, false);
        binding.convertView.setLayoutManager(manager);
        convertHistoryAdapter = new ConvertHistoryAdapter(R.layout.adapter_exchange_history, covertList);
        convertHistoryAdapter.openLoadAnimation(BaseQuickAdapter.SCALEIN);
        convertHistoryAdapter.isFirstOnly(true);
        binding.convertView.setAdapter(convertHistoryAdapter);
        binding.convertView.setHasFixedSize(true);
        binding.convertView.setNestedScrollingEnabled(false);
        convertHistoryAdapter.setOnItemClickListener((adapter, view, position) -> {

        });
    }

    private void getConvertHistory(int currentPage,int pageSize) {
        WonderfulOkhttpUtils.post().url(UrlFactory.orderList())
                .addHeader("x-auth-token", getToken())
                .addParams("pageNo", currentPage + "")
                .addParams("pageSize", pageSize + "")
                .build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);

                    }
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject object = new JSONObject(response);
                            if (object.optInt("code") == 0) {
                                JsonObject jsonObject = new JsonParser().parse(response).getAsJsonObject();
                                JsonObject jsonData = jsonObject.getAsJsonObject("data").getAsJsonObject();
                                JsonArray array = jsonData.getAsJsonArray("content").getAsJsonArray();
                                List<ConvertHistoryEntity> objs = gson.fromJson(array, new TypeToken<List<ConvertHistoryEntity>>() {
                                }.getType());
                                setConvertData(objs);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    private void setConvertData(List<ConvertHistoryEntity> datas){
        hideLoadingPopup();
        if (convertPage==1){
            this.covertList.clear();
        }
        this.covertList.addAll(datas);
        binding.tvNoData.setVisibility(this.covertList.isEmpty()?View.VISIBLE:View.GONE);
        convertHistoryAdapter.notifyDataSetChanged();

        if (this.covertList.size()<pageSize){
            convertHistoryAdapter.setEnableLoadMore(false);
            convertHistoryAdapter.loadMoreEnd(true);
        } else {
            convertHistoryAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
                @Override
                public void onLoadMoreRequested() {
                    loadMore();
                }
            }, binding.convertView);
        }
    }
}