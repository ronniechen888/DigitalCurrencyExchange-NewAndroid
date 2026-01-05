package com.bizzan.ui.innovation;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import com.bizzan.R;
import com.bizzan.databinding.ActivityInnovationLabBinding;
import com.bizzan.base.BaseActivity;
import com.bizzan.widget.FragmentPagerAdapter;
import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.List;

public class InnovationLabActivity extends BaseActivity {

    private ActivityInnovationLabBinding binding;

    private FragmentPagerAdapter mAdapter;
    private List<Fragment> mFragments = new ArrayList<>();
    private List<String> mTitles = new ArrayList<>();

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, InnovationLabActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_innovation_lab;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityInnovationLabBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.ibBack.setOnClickListener(v -> finish());

        mTitles.add(getResources().getString(R.string.string_all));
        mTitles.add(getResources().getString(R.string.about_to_start));
        mTitles.add(getResources().getString(R.string.string_in_progress));
        mTitles.add(getResources().getString(R.string.string_distributing));
        mTitles.add(getResources().getString(R.string.string_completed));
        for (int i = 0; i < mTitles.size(); i++) {
            mFragments.add(InnovationFragment.getInstance(i-1));
        }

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