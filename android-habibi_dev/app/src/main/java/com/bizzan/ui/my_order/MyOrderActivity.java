package com.bizzan.ui.my_order;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.adapter.PagerAdapter;
import com.bizzan.base.BaseActivity;
import com.bizzan.base.BaseFragment;
import com.bizzan.databinding.ActivityMyOrderBinding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MyOrderActivity extends BaseActivity {
    private ActivityMyOrderBinding binding;
    private String[] status;
    private List<BaseFragment> fragments = new ArrayList<>();
    private int type;

    public static void actionStart(Context context, int type) {
        Intent intent = new Intent(context, MyOrderActivity.class);
        intent.putExtra("type", type);
        context.startActivity(intent);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((keyCode == KeyEvent.KEYCODE_BACK)) {
            displayLoadingPopup();
            finish();
            return false;
        } else {
            return super.onKeyDown(keyCode, event);
        }
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_my_order;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityMyOrderBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 获取数组资源
        status = getResources().getStringArray(R.array.order_status);

        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                displayLoadingPopup();
                finish();
            }
        });
        binding.viewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                displayLoadingPopup();
                finish();
            }
        });

        setFragments();
        type = getIntent().getIntExtra("type", 0);
        binding.vpPager.setCurrentItem(type);
        binding.vpPager.setOffscreenPageLimit(1);
    }

    private void setFragments() {
        addFragments();
        binding.vpPager.setOffscreenPageLimit(fragments.size() - 1);
        binding.vpPager.setAdapter(new PagerAdapter(getSupportFragmentManager(), fragments, Arrays.asList(status)));
        binding.tab.setupWithViewPager(binding.vpPager);
    }

    @Override
    protected ViewGroup getEmptyView() {
        return binding.llContainer;
    }

    private void addFragments() {
        fragments.add(OrderFragment.getInstance(OrderFragment.Status.UNPAID));
        fragments.add(OrderFragment.getInstance(OrderFragment.Status.PAID));
        fragments.add(OrderFragment.getInstance(OrderFragment.Status.DONE));
        fragments.add(OrderFragment.getInstance(OrderFragment.Status.CANC));
        fragments.add(OrderFragment.getInstance(OrderFragment.Status.COMPLAINING));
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
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case NewLoginActivity.RETURN_LOGIN:
                if (resultCode == Activity.RESULT_OK) {
                    hideToLoginView();
                    setFragments();
                }
                break;
        }
    }
}