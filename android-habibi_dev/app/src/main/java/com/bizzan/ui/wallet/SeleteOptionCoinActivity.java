package com.bizzan.ui.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.adapter.SelectOptionCoinsAdapter;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseActivity;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.databinding.ActivitySelectOptionCoinBinding;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * 期权合约账户-选择币种
 */
public class SeleteOptionCoinActivity extends BaseActivity {
    private ActivitySelectOptionCoinBinding binding;

    private SelectOptionCoinsAdapter selectOptionCoinsAdapter;
    private List<String> coinList;

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_select_option_coin;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivitySelectOptionCoinBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        EventBus.getDefault().register(this);

        coinList = new ArrayList<>();
        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.rvCoins.setLayoutManager(manager);
        selectOptionCoinsAdapter = new SelectOptionCoinsAdapter(R.layout.adapter_select_coins, coinList);
        selectOptionCoinsAdapter.isFirstOnly(true);
        selectOptionCoinsAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                Intent intent = new Intent();
                intent.putExtra("coinSymbol", coinList.get(position));
                setResult(301, intent);
                finish();
            }
        });
        binding.rvCoins.setAdapter(selectOptionCoinsAdapter);

        // 设置返回按钮点击事件
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        getSecondOptionCoins();
    }

    private void getSecondOptionCoins() {
        WonderfulOkhttpUtils.post().url(UrlFactory.getSecondOptionCoins()).build()
                .execute(new StringCallback() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            int code = jsonObject.optInt("code");
                            if (code == 0) {
                                coinList.clear();
                                JSONArray jsonArray = jsonObject.optJSONArray("data");
                                for (int i = 0; i < jsonArray.length(); i++) {
                                    coinList.add(jsonArray.get(i).toString());
                                }
                            }

                            selectOptionCoinsAdapter.notifyDataSetChanged();
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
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