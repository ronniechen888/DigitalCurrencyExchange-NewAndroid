package com.bizzan.ui.option;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.databinding.FragmentContractBinding;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.listener.OnItemChildClickListener;

import java.util.ArrayList;
import java.util.List;

import com.bizzan.R;
import com.bizzan.adapter.Homes_Option_Adapter;
import com.bizzan.entity.OptionBean;
import com.bizzan.ui.home.MarketBaseFragment;

/**
 * Created by Administrator on 2018/1/29.
 */

public class OptionFragment extends MarketBaseFragment {

    private FragmentContractBinding binding;

    private Homes_Option_Adapter adapter;
    private List<OptionBean.DataBean> currencies = new ArrayList<>();
    private int type;

    public static OptionFragment getInstance(int type) {
        OptionFragment ethMarketFragment = new OptionFragment();
        Bundle bundle = new Bundle();
        bundle.putInt("type", type);
        ethMarketFragment.setArguments(bundle);
        return ethMarketFragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_contract;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentContractBinding.bind(rootView);
        type = getArguments().getInt("type");
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {
        initRvContent();
    }

    private void initRvContent() {
        LinearLayoutManager manager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        binding.rvContent.setLayoutManager(manager);
        adapter = new Homes_Option_Adapter(currencies);

        binding.rvContent.addOnItemTouchListener(new OnItemChildClickListener() {
            @Override
            public void onSimpleItemChildClick(BaseQuickAdapter adapter, View view, int position) {

            }

            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                super.onItemChildClick(adapter, view, position);
//                switch (view.getId()){
//                    case R.id.ll_option:
//                        ((MarketOperateCallback) getActivity()).itemClick2(OptionFragment.this.adapter.getItem(position), type);
//                        break;
                    if (view.getId() == R.id.ll_option) {
                        ((MarketOperateCallback) getActivity()).itemClick2(OptionFragment.this.adapter.getItem(position), type);
                    }
//                }
            }
        });

        adapter.isFirstOnly(true);
        binding.rvContent.setAdapter(adapter);
    }

    @Override
    protected void loadData() {
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    protected boolean isImmersionBarEnabled() {
        return false;
    }

    public void dataLoaded(List<OptionBean.DataBean> base) {
        this.currencies.clear();
        this.currencies.addAll(base);
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    public void tcpNotify() {
        if (getUserVisibleHint() && adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}