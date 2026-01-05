package com.bizzan.ui.home;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.adapter.HomeAdapter;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseFragment;
import com.bizzan.databinding.FragmentMarketOneBinding;
import com.bizzan.entity.Currency;
import com.bizzan.ui.kline.KlineActivity;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.scwang.smart.refresh.header.MaterialHeader;
import com.scwang.smart.refresh.layout.api.RefreshLayout;
import com.scwang.smart.refresh.layout.listener.OnRefreshListener;

import java.util.ArrayList;
import java.util.List;

import okhttp3.Request;

/**
 * @author PC39
 * @date 2025-11-24
 */

public class MarketTwoFragment extends BaseFragment {
    private FragmentMarketOneBinding binding;
    private HomeAdapter adapter;
    private List<Currency> currencies = new ArrayList<>();

    public static MarketTwoFragment getInstance() {
        MarketTwoFragment marketTwoFragment = new MarketTwoFragment();
        return marketTwoFragment;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    @Override
    public void onStop() {
        super.onStop();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_market_one;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentMarketOneBinding.bind(rootView);
        initRvContent();
        MaterialHeader header = new MaterialHeader(getContext());
        header.setColorSchemeResources(R.color.grgray, R.color.grgray, R.color.grgray, R.color.grgray);
        binding.refreshLayout.setRefreshHeader(header);
        binding.refreshLayout.setOnRefreshListener(refreshLayout -> {
            getAllCoin();
            refreshLayout.finishRefresh();
        });
    }

    /**
     * 初始化列表数据
     */
    private void initRvContent() {
        // 涨幅榜的适配器
        binding.mRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        System.out.println("currencies" + currencies.toString());
        adapter = new HomeAdapter(currencies);
        adapter.openLoadAnimation(BaseQuickAdapter.SCALEIN);
        adapter.isFirstOnly(true);
        adapter.setLoad(true);
        binding.mRecyclerView.setAdapter(adapter);
        binding.mRecyclerView.setHasFixedSize(true);
        binding.mRecyclerView.setNestedScrollingEnabled(false);
        adapter.setOnItemClickListener((adapter, view, position) -> KlineActivity.actionStart(getActivity(), MarketTwoFragment.this.adapter.getData().get(position).getSymbol(), "1"));
    }

    @Override
    protected void obtainData() {
        getAllCoin();
    }

    @Override
    protected void fillWidget() {
    }

    @Override
    protected void loadData() {
    }

    /**
     * 获取交易对
     */
    private void getAllCoin() {
        WonderfulOkhttpUtils.post().url(UrlFactory.getAllCurrency()).build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                    }

                    @Override
                    public void onResponse(String response) {
                        WonderfulLogUtils.logi("Habibi 获取交易对==>", "获取交易对==>" + response.toString());
                        // 获取所有币种
                        try {
                            List<Currency> obj = new Gson().fromJson(response, new TypeToken<List<Currency>>() {}.getType());
                            initData(obj);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
    }
    /**
     * 填充数据
     */
    private void initData( List<Currency> objList) {
        this.currencies.clear();
        this.currencies.addAll(objList);
        adapter.notifyDataSetChanged();
    }


}