package com.bizzan.ui.innovation;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import com.bizzan.R;
import com.bizzan.databinding.ActivityKuangJiBinding;
import com.bizzan.base.BaseActivity;
import com.bizzan.widget.FragmentPagerAdapter;
import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.List;

public class KuangJiActivity extends BaseActivity {

    private ActivityKuangJiBinding binding;

    private FragmentPagerAdapter mAdapter;
    private List<Fragment> mFragments = new ArrayList<>();
    private List<String> mTitles = new ArrayList<>();

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, KuangJiActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_kuang_ji;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityKuangJiBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.ibBack.setOnClickListener(v -> finish());

        mTitles.add(getResources().getString(R.string.my_participated));
        mTitles.add(getResources().getString(R.string.my_miner));
        mTitles.add(getResources().getString(R.string.my_lock));
        mFragments.add(ParticipatedFragment.getInstance());
        mFragments.add(MyMinerFragment.getInstance());
        mFragments.add(MyLockFragment.getInstance());

        mAdapter = new FragmentPagerAdapter(getSupportFragmentManager(), mFragments, mTitles);
        binding.viewPage.setAdapter(mAdapter);
        binding.tab.setupWithViewPager(binding.viewPage);
        binding.viewPage.setOffscreenPageLimit(mFragments.size() - 1);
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

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }
}