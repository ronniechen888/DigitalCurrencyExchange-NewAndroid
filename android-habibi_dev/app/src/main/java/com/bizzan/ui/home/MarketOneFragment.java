package com.bizzan.ui.home;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bizzan.R;
import com.bizzan.adapter.HomeAdapter;
import com.bizzan.base.BaseFragment;
import com.bizzan.databinding.FragmentMarketOneBinding;
import com.bizzan.entity.Currency;
import com.bizzan.ui.kline.KlineActivity;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smart.refresh.header.MaterialHeader;
import com.scwang.smart.refresh.layout.api.RefreshLayout;
import com.scwang.smart.refresh.layout.listener.OnRefreshListener;
import java.util.ArrayList;
import java.util.List;

/**
 * @author PC39
 * @date 2025-11-24
 * 收藏
 */

public class MarketOneFragment extends BaseFragment {
    private FragmentMarketOneBinding binding;
    private HomeAdapter adapter;
    private List<Currency> currencies = new ArrayList<>();

    public static MarketOneFragment getInstance() {
        MarketOneFragment marketOneFragment = new MarketOneFragment();
        return marketOneFragment;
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
        binding.refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
//                getAllCoin();
                refreshLayout.finishRefresh();
            }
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
        adapter.setOnItemClickListener((adapter, view, position) -> KlineActivity.actionStart(getActivity(), MarketOneFragment.this.adapter.getData().get(position).getSymbol(), "1"));
    }

    @Override
    protected void obtainData() {
    }

    @Override
    protected void fillWidget() {
    }

    @Override
    protected void loadData() {
    }
    /**
     * 填充数据
     */
    public void initData( List<Currency> objList) {
        if (objList!=null&&!objList.isEmpty()){
            binding.tvNoData.setVisibility(View.GONE);
            binding.mRecyclerView.setVisibility(View.VISIBLE);
        }else{
            binding.tvNoData.setVisibility(View.VISIBLE);
            binding.mRecyclerView.setVisibility(View.GONE);
        }

        this.currencies.clear();
        this.currencies.addAll(objList);
        adapter.notifyDataSetChanged();
    }

}