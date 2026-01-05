package com.bizzan.ui.home;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import com.bizzan.R;
import com.bizzan.adapter.TrustCurrentAdapter;
import com.bizzan.adapter.TrustHistoryAdapter;
import com.bizzan.base.BaseFragment;
import com.bizzan.customview.FullyLinearLayoutManager;
import com.bizzan.databinding.FragmentTrustBinding;
import com.bizzan.entity.EntrustHistory;

import java.util.ArrayList;
import java.util.List;

public class TrustFragment extends BaseFragment {
    private FragmentTrustBinding binding;

    TrustCurrentAdapter trustCurrentAdapter;
    TrustHistoryAdapter trustHistoryAdapter;
    private List<EntrustHistory> mCurrentData = new ArrayList<>();
    private List<EntrustHistory> mHistoryData = new ArrayList<>();

    public static int TRUST_TYPE_CURRENT = 0;
    public static int TRUST_TYPE_HISTORY = 1;

    public static TrustFragment getInstance(int type) {
        TrustFragment trustFragment = new TrustFragment();
        Bundle bundle = new Bundle();
        bundle.putInt("type", type);
        trustFragment.setArguments(bundle);
        return trustFragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_trust;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = FragmentTrustBinding.bind(rootView);

        Bundle bundle = getArguments();
        int type = bundle.getInt("type");
        binding.rvTrust.setLayoutManager(new FullyLinearLayoutManager(getActivity()));
        if (TRUST_TYPE_CURRENT == type) {
            trustCurrentAdapter = new TrustCurrentAdapter(mCurrentData);
            binding.rvTrust.setAdapter(trustCurrentAdapter);
        } else {
            trustHistoryAdapter = new TrustHistoryAdapter(mHistoryData);
            binding.rvTrust.setAdapter(trustHistoryAdapter);
        }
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

    public void setListData(int type, List list) {
        if (list != null && list.size() > 0) {
            binding.tvNoData.setVisibility(View.GONE);
            binding.rvTrust.setVisibility(View.VISIBLE);
            if (TRUST_TYPE_CURRENT == type) {
                mCurrentData.clear();
                mCurrentData.addAll(list);
                trustCurrentAdapter.notifyDataSetChanged();
            } else {
                mHistoryData.clear();
                mHistoryData.addAll(list);
                trustHistoryAdapter.notifyDataSetChanged();
            }
        } else {
            binding.rvTrust.setVisibility(View.GONE);
            binding.tvNoData.setVisibility(View.VISIBLE);
        }
        Log.i("height", "" + binding.rvTrust.getLayoutParams().height + "--" + binding.rvTrust.getMeasuredHeight() + "");
    }

    // 添加清理资源的方法
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}