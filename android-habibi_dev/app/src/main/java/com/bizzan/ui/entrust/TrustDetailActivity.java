package com.bizzan.ui.entrust;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.adapter.DetailAdapter;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.EntrustHistory;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.databinding.ActivityTrustDetailBinding;

import java.math.BigDecimal;

/**
 * 交易明细
 */
public class TrustDetailActivity extends BaseActivity {
    private ActivityTrustDetailBinding binding;

    private EntrustHistory historyOrder;
    private String symbol;

    public static void show(Context activity, String symbol, EntrustHistory order) {
        Intent intent = new Intent(activity, TrustDetailActivity.class);
        intent.putExtra("symbol", symbol);
        intent.putExtra("order", order);
        activity.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_trust_detail;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityTrustDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Intent intent = getIntent();
        if (intent == null) {
            finish();
        } else {
            symbol = intent.getStringExtra("symbol");
            binding.barTitle.setText(symbol);
            historyOrder = (EntrustHistory) intent.getSerializableExtra("order");
        }

        // 使用 binding 访问视图
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        binding.viewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.mRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        if (historyOrder.getDetail() == null || historyOrder.getDetail().size() == 0) {
            binding.detailLayout.setVisibility(View.GONE);
        }
        binding.mRecyclerView.setAdapter(new DetailAdapter(historyOrder.getDetail()));
    }

    @Override
    protected void obtainData() {
        if ("BUY".equals(historyOrder.getDirection())) {
            binding.mDetailType.setText(WonderfulToastUtils.getString(this, R.string.text_buy));
            binding.mDetailType.setTextColor(ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen));
        } else {
            binding.mDetailType.setText(WonderfulToastUtils.getString(this, R.string.text_sale));
            binding.mDetailType.setTextColor(ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
        }

        binding.mDetailName.setText(symbol);
        binding.mDetailTotal.setText(WonderfulToastUtils.getString(this, R.string.text_total_deal) + "(" + historyOrder.getBaseSymbol() + ")");
        binding.mDetailFour.setText(WonderfulToastUtils.getString(this, R.string.text_average_price) + "(" + historyOrder.getBaseSymbol() + ")");
        binding.mDetailFive.setText(WonderfulToastUtils.getString(this, R.string.text_volume) + "(" + historyOrder.getCoinSymbol() + ")");

        // 成交总额
        binding.mDetailOne.setText(new BigDecimal(String.valueOf(historyOrder.getTurnover())).setScale(8, BigDecimal.ROUND_HALF_DOWN).stripTrailingZeros().toPlainString());

        // 成交均价
        if (historyOrder.getTradedAmount() == 0.0 || historyOrder.getTurnover() == 0.0) {
            binding.mDetailTwo.setText(String.valueOf(0.0));
        } else {
            binding.mDetailTwo.setText(new BigDecimal(String.valueOf(historyOrder.getTurnover() / historyOrder.getTradedAmount())).setScale(8, BigDecimal.ROUND_HALF_DOWN).stripTrailingZeros().toPlainString());
        }

        // 成交量
        binding.mDetailThree.setText(new BigDecimal(String.valueOf(historyOrder.getTradedAmount())).toPlainString());

        // 注释掉的原有代码保持不变
        // String[] times = WonderfulDateUtils.getFormatTime(null, new Date(historyOrder.getTime())).split(" ");
        // binding.mDetailTime.setText(times[0].substring(5,times[0].length()) + " " + times[1].substring(0,5));
        // binding.mDetailPrice.setText(String.valueOf(historyOrder.getPrice()) + historyOrder.getBaseSymbol());
        // binding.mDetailNum.setText(String.valueOf(historyOrder.getAmount()) + historyOrder.getCoinSymbol());
        // binding.mDetailChg.setText(String.valueOf(historyOrder.getTurnover() + historyOrder.getBaseSymbol()));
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
            // 使用 binding 访问标题布局
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }
}