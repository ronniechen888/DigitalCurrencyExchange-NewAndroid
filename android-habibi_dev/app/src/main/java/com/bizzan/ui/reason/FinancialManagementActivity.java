package com.bizzan.ui.reason;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.bizzan.R;
import com.bizzan.databinding.ActivityFinancialManagementBinding;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.reason.contract.EarnContract;
import com.bizzan.ui.reason.contract.EarnPresenter;
import com.bizzan.ui.reason.model.EarnAssetsBean;
import com.bizzan.widget.FragmentPagerAdapter;
import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.List;

/**
 * 理财页面
 */
public class FinancialManagementActivity extends BaseActivity implements EarnContract.View {

    private ActivityFinancialManagementBinding binding;
    private EarnContract.Presenter presenter;

    private AllPositionsFragment allPositionsFragment;
    private AllScheduledVotesFragment allScheduledVotesFragment;

    private FragmentPagerAdapter mAdapter;
    private List<Fragment> mFragments = new ArrayList<>();
    private List<String> mTitles = new ArrayList<>();

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, FinancialManagementActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_financial_management;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityFinancialManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        new EarnPresenter(Injection.provideTasksRepository(getApplicationContext()), this);
        mTitles.add(getResources().getString(R.string.string_title_ding_qi));
        mTitles.add(getResources().getString(R.string.string_title_ding_tou));
        mFragments.add(AllPositionsFragment.getInstance());
        mFragments.add(AllScheduledVotesFragment.getInstance());

        mAdapter = new FragmentPagerAdapter(getSupportFragmentManager(), mFragments, mTitles);
        binding.vpPager.setAdapter(mAdapter);
        binding.tab.setupWithViewPager(binding.vpPager);

        // 设置点击监听
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.tvBuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //申请理财产品
                BuyLiCaiActivity.actionStart(FinancialManagementActivity.this);
            }
        });

        binding.ivHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //历史记录
                ReasonHistoryActivity.actionStart(FinancialManagementActivity.this);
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
        presenter.assetsTotal(getToken());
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
    public void setPresenter(EarnContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void assetsTotaltFail(Integer code, String toastMessage) {

    }

    @Override
    public void assetsTotalSuccess(EarnAssetsBean obj) {
        binding.tvTotalBtc.setText(obj.getTotalBtc() + " BTC");
        binding.tvTotalMoney.setText(" ≈$" + obj.getTotal());
        binding.tvAllEarn.setText(obj.getEarn());
    }
}