package com.bizzan.ui.wallet;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.adapter.SelectCoinsAdapter;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivitySelectCoinBinding;
import com.bizzan.entity.WalletConstract;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.Serializable;
import java.util.List;

public class SelectCoinActivity extends BaseActivity {

    private ActivitySelectCoinBinding binding;
    private List<WalletConstract> constracts;
    private SelectCoinsAdapter adapter;

    public static void actionStart(Context context, List<WalletConstract> constracts) {
        Intent intent = new Intent(context, SelectCoinActivity.class);
        intent.putExtra("constract", (Serializable) constracts);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_select_coin;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivitySelectCoinBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        EventBus.getDefault().register(this);

        constracts = (List<WalletConstract>) getIntent().getSerializableExtra("constract");

        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.rvCoins.setLayoutManager(manager);
        adapter = new SelectCoinsAdapter(R.layout.adapter_select_coins, constracts);
        adapter.isFirstOnly(true);
        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                Intent intent = new Intent();
                intent.putExtra("coinSymbol", constracts.get(position).getContractCoin().getCoinSymbol());
                setResult(201, intent);
                finish();
            }
        });
        binding.rvCoins.setAdapter(adapter);

        // 设置返回按钮点击事件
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
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // ViewBinding 已经在 initViews 中初始化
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
        EventBus.getDefault().unregister(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void WalletMessage(String coin) {
        // 处理 EventBus 消息
    }
}