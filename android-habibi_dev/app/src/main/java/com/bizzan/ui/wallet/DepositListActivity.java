package com.bizzan.ui.wallet;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.adapter.DepositListAdapter;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityDepositHistoryBinding;
import com.bizzan.entity.ChongBiBean;
import com.bizzan.entity.DepositEntity;
import com.bizzan.entity.Message;
import com.bizzan.utils.LogUtil;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.Request;

public class DepositListActivity extends BaseActivity {
    private ActivityDepositHistoryBinding binding;
    private List<DepositEntity> beans = new ArrayList<>();
    private int currentPage = 0;
    private int pageSize=40;
    private DepositListAdapter adapter;

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_deposit_history;
    }

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, DepositListActivity.class);
        context.startActivity(intent);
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

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityDepositHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initRv();
        // 使用 binding 访问视图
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
        getDepositHistory(currentPage,pageSize);
    }

    private void initRv() {
        LinearLayoutManager manager = new LinearLayoutManager(DepositListActivity.this, LinearLayoutManager.VERTICAL, false);
        binding.mRecyclerView.setLayoutManager(manager);
        adapter = new DepositListAdapter(DepositListActivity.this,R.layout.adapter_chongbi, beans);
        adapter.openLoadAnimation(BaseQuickAdapter.SCALEIN);
        adapter.isFirstOnly(true);
        binding.mRecyclerView.setAdapter(adapter);
        binding.mRecyclerView.setHasFixedSize(true);
        binding.mRecyclerView.setNestedScrollingEnabled(false);
    }

    private void getDepositHistory(int page,int pageSize) {
        WonderfulOkhttpUtils.post().url(UrlFactory.getRechargeList())
                .addHeader("x-auth-token", getToken())
                .addParams("page", page + "")
                .addParams("pageSize", pageSize+"")
                .build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        hideLoadingPopup();
                    }

                    @Override
                    public void onResponse(String response) {
                        hideLoadingPopup();
                        LogUtil.printE("充币记录====>" + response);
                        if (page == 1) {
                            beans.clear();
                        }
                        try {
                            JSONObject object = new JSONObject(response);
                            if (object.optInt("code") == 0) {
                                List<DepositEntity> depositEntityList = new Gson().fromJson(object.getJSONObject("data").getJSONArray("content").toString(), new TypeToken<List<DepositEntity>>() {}.getType());
                                setListData(depositEntityList);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    private void setListData(List<DepositEntity> depositEntityList){
        if (null!=depositEntityList&&!depositEntityList.isEmpty()){
            binding.tvEmpty.setVisibility(View.GONE);
            binding.mRecyclerView.setVisibility(View.VISIBLE);
            beans.addAll(depositEntityList);
            adapter.notifyDataSetChanged();

            if (beans.size() < pageSize) {
                adapter.setEnableLoadMore(false);
                adapter.loadMoreEnd(true);
            } else {
                adapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
                    @Override
                    public void onLoadMoreRequested() {
                        loadMore();
                    }
                }, binding.mRecyclerView);
            }
        }else{
            binding.tvEmpty.setVisibility(View.VISIBLE);
            binding.mRecyclerView.setVisibility(View.GONE);
        }
    }

    private void loadMore() {
        displayLoadingPopup();
        currentPage = currentPage + 1;
        getDepositHistory(currentPage,pageSize);
    }
}