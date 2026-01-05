package com.bizzan.ui.reason;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.reason.model.AllPositionsBean;
import com.bizzan.utils.BigDecimalUtil;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.databinding.ActivityPeriodicDetailsBinding; // 添加 ViewBinding 导入

import java.math.BigDecimal;

public class PeriodicDetailsActivity extends BaseActivity {

    private ActivityPeriodicDetailsBinding binding;

    private AllPositionsBean bean;

    public static void actionStart(Context context, AllPositionsBean allPositionsBean) {
        Intent intent = new Intent(context, PeriodicDetailsActivity.class);
        intent.putExtra("allPositionsBean", allPositionsBean);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_periodic_details;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityPeriodicDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        bean = (AllPositionsBean) getIntent().getSerializableExtra("allPositionsBean");

        // 更新所有视图引用
        binding.tvNum.setText(bean.getNum() + " " + bean.getCoinUnit());
        binding.tvCoinName.setText(bean.getCoinUnit());
        binding.tvQiXian.setText(bean.getDuration());
        String multiply = BigDecimalUtil.multiply(new BigDecimal(bean.getRate()), new BigDecimal("100"), 0).toPlainString();
        binding.tvNianHua.setText(multiply + "%");

        binding.tvStartTime.setText(bean.getStartTime());
        binding.tvEndTime.setText(bean.getEndTime());
        binding.tvLiXi.setText(bean.getEarnNum() + " " + bean.getCoinUnit());

        // 设置点击监听器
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
        // 清理 ViewBinding 引用
        binding = null;
    }
}