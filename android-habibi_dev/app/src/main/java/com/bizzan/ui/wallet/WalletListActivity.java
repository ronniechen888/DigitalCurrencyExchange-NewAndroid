package com.bizzan.ui.wallet;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.adapter.WalletListAdapter;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityWalletListBinding;
import com.bizzan.entity.Coin;
import com.bizzan.entity.CoinEntity;
import com.bizzan.ui.extract.ExtractActivity;
import com.bizzan.ui.recharge.RechargeActivity;
import com.bizzan.utils.WonderfulToastUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WalletListActivity extends BaseActivity {
    private ActivityWalletListBinding binding;

    private Map<String, List<CoinEntity>> list;
    private WalletListAdapter adapter;
    private List<Coin> coins;
    private int type; // 1 充币  2 提币

    public static void actionStart(Context context, Map<String, List<CoinEntity>> coins, int type) {
        Intent intent = new Intent(context, WalletListActivity.class);
        Bundle mBundle = new Bundle();
        mBundle.putInt("type", type);
        mBundle.putSerializable("coins", (Serializable) coins);
        intent.putExtras(mBundle);
        context.startActivity(intent);
    }

//    public static void actionStart(Context context, List<Coin> coins, int type) {
//        Intent intent = new Intent(context, WalletListActivity.class);
//        Bundle mBundle = new Bundle();
//        mBundle.putInt("type", type);
//        mBundle.putSerializable("coins", (Serializable) coins);
//        intent.putExtras(mBundle);
//        context.startActivity(intent);
//    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_wallet_list;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityWalletListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Intent intent = getIntent();
        list = (Map<String, List<CoinEntity>>) intent.getSerializableExtra("coins");
//        coins = (ArrayList<Coin>) intent.getSerializableExtra("coins");
        type = intent.getIntExtra("type", 0);

        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.rvCurrency.setLayoutManager(manager);
        final List<String> coins = new ArrayList<>(list.keySet());

        adapter = new WalletListAdapter(R.layout.adapter_wallet_list, coins);
        adapter.openLoadAnimation(BaseQuickAdapter.SCALEIN);
        adapter.isFirstOnly(true);
        adapter.setOnItemClickListener((adapter, view, position) -> {
            List<CoinEntity> data = list.get(coins.get(position));
            if (type == 1) {//充币
                boolean can = false;
                if (data != null) {
                    for (CoinEntity item : data) {
                        if ("IS_TRUE".equals(item.getIsRecharge())) {
                            can = true;
                            break;
                        }
                    }
                }
                if (!can) {
                    WonderfulToastUtils.showToast(WonderfulToastUtils.getString(WalletListActivity.this, R.string.notChargeMoneyTip));
                } else {
                    RechargeActivity.actionStart(WalletListActivity.this, data);
                }
            } else if (type == 2) {//提币
                boolean can = false;
                if (data != null) {
                    for (CoinEntity item : data) {
                        if ("IS_TRUE".equals(item.getIsRecharge())) {
                            can = true;
                            break;
                        }
                    }
                }
                if (!can) {
                    WonderfulToastUtils.showToast(WonderfulToastUtils.getString(WalletListActivity.this, R.string.notMentionMoneyTip));
                } else {
                    ExtractActivity.actionStart(WalletListActivity.this, data);
                }
            }
        });
        binding.rvCurrency.setAdapter(adapter);

        // 设置返回按钮点击事件
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        binding.viewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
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
            // 使用 binding 访问标题布局
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }

    // 移除 @OnClick 注解，使用直接设置点击监听器的方式
    // @OnClick({R.id.ibBack, R.id.view_back})
    // public void onViewClicked(View view) {
    //     switch (view.getId()) {
    //         case R.id.ibBack:
    //         case R.id.view_back:
    //             onBackPressed();
    //             break;
    //     }
    // }

    /*public void huoQu(final Coin coin) {
        if (coin.getCoin().getAccountType() != 1) {
            WonderfulOkhttpUtils.post().url(UrlFactory.getChongbi())
                    .addHeader("x-auth-token", SharedPreferenceInstance.getInstance().getTOKEN())
                    .addParams("unit", coin.getCoin().getUnit())
                    .build().execute(new StringCallback() {
                @Override
                public void onError(Request request, Exception e) {
                    super.onError(request, e);
                }

                @Override
                public void onResponse(String response) {
                    // WonderfulToastUtils.showToast(WonderfulToastUtils.getString(R.string.noAddAddressTip));
                    WonderfulLogUtils.logi("miao", response);
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        int code = jsonObject.optInt("code");
                        if (code == 0) {
                            RechargeActivity.actionStart(WalletListActivity.this, coin);
                        } else {
                            WonderfulToastUtils.showToast("" + jsonObject.optString("message"));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });
        } else {
            RechargeActivity.actionStart(WalletListActivity.this, coin);
        }
    }*/
}