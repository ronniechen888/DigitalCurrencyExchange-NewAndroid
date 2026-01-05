package com.bizzan.ui.exchange;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.exchange.adapter.SelectCurrencyAdapter;
import com.bizzan.ui.exchange.data.ConvertCoinsBean;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

// 移除 ButterKnife 导入
// import butterknife.BindView;
// import butterknife.OnClick;
import com.bizzan.databinding.ActivitySelectCurrencyBinding; // 添加 ViewBinding 导入
import com.gyf.immersionbar.ImmersionBar;

public class SelectCurrencyActivity extends BaseActivity {

    // 移除所有 @BindView 注解
    // @BindView(R.id.llTitle)
    // LinearLayout llTitle;
    // @BindView(R.id.ibBack)
    // ImageButton ibBack;
    // @BindView(R.id.recycle_view)
    // RecyclerView recycleView;

    private ActivitySelectCurrencyBinding binding; // 添加 ViewBinding 变量

    private SelectCurrencyAdapter adapter;
    private List<ConvertCoinsBean.DataBean> currencyList;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, SelectCurrencyActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_select_currency;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivitySelectCurrencyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        currencyList = (List<ConvertCoinsBean.DataBean>) getIntent().getSerializableExtra("currencyList");

        // 设置点击监听器
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.recycleView.setLayoutManager(manager);
        adapter = new SelectCurrencyAdapter(R.layout.adapter_select_currency, currencyList);
        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                Intent intent = new Intent();
                intent.putExtra("coinSymbol", currencyList.get(position).getCoinUnit());
                setResult(101, intent);
                finish();
            }
        });
        binding.recycleView.setAdapter(adapter);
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

    // 移除 @OnClick 注解方法，改为直接在 initViews 中设置点击监听
    // @OnClick({R.id.ibBack})
    // public void onViewClicked(View view) {
    //     switch (view.getId()) {
    //         case R.id.ibBack:
    //             finish();
    //             break;
    //     }
    // }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            // 修改为使用 binding 引用
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 清理 binding 引用
        binding = null;
    }
}