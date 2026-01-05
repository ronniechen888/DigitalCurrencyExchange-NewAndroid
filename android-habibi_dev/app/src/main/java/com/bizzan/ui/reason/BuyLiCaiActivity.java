package com.bizzan.ui.reason;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;

import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.base.BaseFragment;
import com.bizzan.widget.FragmentPagerAdapter;
import com.bizzan.databinding.ActivityBuyLicaiBinding;
import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.List;

public class BuyLiCaiActivity extends BaseActivity {

    private ActivityBuyLicaiBinding binding;

    private RegularFragment regularFragment;
    private FixedVoteFragment fixedVoteFragment;

    private FragmentPagerAdapter mAdapter;
    private List<Fragment> mFragments = new ArrayList<>();
    private List<String> mTitles = new ArrayList<>();

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, BuyLiCaiActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_buy_licai;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityBuyLicaiBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mTitles.add(getResources().getString(R.string.string_title_ding_qi));
        mTitles.add(getResources().getString(R.string.string_title_ding_tou));
        mFragments.add(RegularFragment.getInstance());
        mFragments.add(FixedVoteFragment.getInstance());

        mAdapter = new FragmentPagerAdapter(getSupportFragmentManager(), mFragments, mTitles);
        binding.vpPager.setAdapter(mAdapter);
        binding.tab.setupWithViewPager(binding.vpPager);

        // 设置返回按钮点击监听器
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (binding != null) {
            binding = null;
        }
    }
}