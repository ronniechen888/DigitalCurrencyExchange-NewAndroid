package com.bizzan.ui.setting;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bizzan.R;
import com.bizzan.adapter.ApiKeyAdapter;
import com.bizzan.adapter.WithdrawListAdapter;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityApiMamagerBinding;
import com.bizzan.entity.ApiKeyEntity;
import com.bizzan.entity.Coin;
import com.bizzan.entity.DepositEntity;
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

public class ApiManagerActivity extends BaseActivity {
    private ActivityApiMamagerBinding binding;
    private ApiKeyAdapter apiKeyAdapter;
    private List<ApiKeyEntity> apiKeys = new ArrayList<>();

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, ApiManagerActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_api_mamager;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityApiMamagerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initRv();
        binding.ibBack.setOnClickListener(v -> finish());
        binding.layCreateApi.setOnClickListener(view -> {
            actionApi(null);
        });
        binding.refreshLayout.setOnRefreshListener(() -> refresh());
    }

    private void refresh() {
        apiKeyAdapter.setEnableLoadMore(false);
        apiKeyAdapter.loadMoreEnd(false);
        getApiKey();
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        getApiKey();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        getApiKey();
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }

    private void initRv() {
        LinearLayoutManager manager = new LinearLayoutManager(ApiManagerActivity.this, LinearLayoutManager.VERTICAL, false);
        binding.recycleView.setLayoutManager(manager);
        apiKeyAdapter = new ApiKeyAdapter(ApiManagerActivity.this,R.layout.adapter_api_key, apiKeys);
        apiKeyAdapter.openLoadAnimation(BaseQuickAdapter.SCALEIN);
        apiKeyAdapter.isFirstOnly(true);
        binding.recycleView.setAdapter(apiKeyAdapter);
        binding.recycleView.setHasFixedSize(true);
        binding.recycleView.setNestedScrollingEnabled(false);
        apiKeyAdapter.setDeleteCallback(new ApiKeyAdapter.DeleteCallback() {
            @Override
            public void deleteApi(ApiKeyEntity item) {
                delApiKey(item.getApiKey());
                if (apiKeys.contains(item)){
                    apiKeys.remove(item);
                    apiKeyAdapter.notifyDataSetChanged();
                }
                setListData(apiKeys,true);
            }
        });
        apiKeyAdapter.setOnItemClickListener((adapter, view, position) -> {
            ApiKeyEntity updateApi = apiKeys.get(position);
            actionApi(updateApi);
        });
    }

    private void actionApi(ApiKeyEntity apiKeyEntity){
        ApiCreateActivity.actionStart(ApiManagerActivity.this,apiKeyEntity);
    }

    private void getApiKey() {
        WonderfulOkhttpUtils.get().url(UrlFactory.getApiKey())
                .addHeader("x-auth-token", getToken())
                .build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        LogUtil.printE("获取api出错====>" + e.getMessage());
                        super.onError(request, e);
                        hideLoadingPopup();
                    }
                    @Override
                    public void onResponse(String response) {
                        hideLoadingPopup();
                        LogUtil.printE("api记录====>" + response);
                        try {
                            if (binding.refreshLayout == null) {
                                return;
                            }
                            binding.refreshLayout.setEnabled(true);
                            binding.refreshLayout.setRefreshing(false);
                            JSONObject object = new JSONObject(response);
                            if (object.optInt("code") == 0) {
                                List<ApiKeyEntity> objs = gson.fromJson(object.getJSONArray("data").toString(), new TypeToken<List<ApiKeyEntity>>(){}.getType());
                                setListData(objs,false);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    private void setListData(List<ApiKeyEntity> keyEntities,boolean localDel){
        if (null!=keyEntities&&!keyEntities.isEmpty()){
            binding.tvApiCount.setText("("+keyEntities.size()+"/3)");
            binding.tvEmptyData.setVisibility(View.GONE);
            binding.refreshLayout.setVisibility(View.VISIBLE);
            binding.layCreateApi.setVisibility(keyEntities.size()>2?View.GONE:View.VISIBLE);
           if (!localDel){
               apiKeys.clear();
               apiKeys.addAll(keyEntities);
               apiKeyAdapter.notifyDataSetChanged();
           }
        }else{
            binding.tvApiCount.setText("(0/3)");
            binding.tvEmptyData.setVisibility(View.VISIBLE);
            binding.refreshLayout.setVisibility(View.GONE);
            binding.layCreateApi.setVisibility(View.VISIBLE);
        }
    }

    private void delApiKey(String apiKey) {
        WonderfulOkhttpUtils.post().url(UrlFactory.deleteApiKey())
                .addHeader("x-auth-token", getToken())
                .addParams("apiKey",apiKey)
                .build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        LogUtil.printE("删除apiKey出错====>" + e.getMessage());
                        super.onError(request, e);
                    }
                    @Override
                    public void onResponse(String response) {
                        LogUtil.printE("删除apiKey success====>" + response);
                    }
                });
    }

}