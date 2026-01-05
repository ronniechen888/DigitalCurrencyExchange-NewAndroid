package com.bizzan.ui.setting;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.adapter.IPAddressAdapter;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityApiCreateBinding;
import com.bizzan.entity.ApiKeyEntity;
import com.bizzan.entity.IPAddressEntity;
import com.bizzan.entity.User;
import com.bizzan.utils.LogUtil;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.WonderfulUriUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.bizzan.utils.okhttp.post.PostFormBuilder;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import okhttp3.Request;

public class ApiCreateActivity extends BaseActivity {
    private ActivityApiCreateBinding binding;
    private IPAddressAdapter ipAddressAdapter;
    private List<IPAddressEntity> ips = new ArrayList<>();
    private String apiKey;
    private String[] permissions;
    private String[] bindIps;

    public static void actionStart(Context context, ApiKeyEntity apiKeyEntity) {
        Intent intent = new Intent(context, ApiCreateActivity.class);
        if (null != apiKeyEntity) {
            intent.putExtra("apiKey", apiKeyEntity.getApiKey());
            intent.putExtra("permissions", apiKeyEntity.getPermissions());
            intent.putExtra("bindIps", apiKeyEntity.getBindIps());
        }
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_api_create;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityApiCreateBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initRv();
        binding.ibBack.setOnClickListener(v -> finish());
        binding.tvCancel.setOnClickListener(view -> {
            finish();
        });
        binding.layView.setOnClickListener(view -> {
            binding.cbView.setChecked(!binding.cbView.isChecked());
        });
        binding.layTrade.setOnClickListener(view -> {
            binding.cbTrade.setChecked(!binding.cbTrade.isChecked());
        });
        binding.layWithdraw.setOnClickListener(view -> {
            binding.cbWithdraw.setChecked(!binding.cbWithdraw.isChecked());
        });
        binding.tvAddIpAddress.setOnClickListener(view -> {
            addIP();
        });
        binding.tvCreate.setOnClickListener(view -> {
            JSONArray permissionArray = new JSONArray();
            if (binding.cbView.isChecked()) {
                permissionArray.put("View");
            }
            if (binding.cbTrade.isChecked()) {
                permissionArray.put("Trade");
            }
            if (binding.cbWithdraw.isChecked()) {
                permissionArray.put("Withdraw");
            }
            if (permissionArray.length() == 0) {
                WonderfulToastUtils.showToast(R.string.permissionsNotNull);
                return;
            }
            List<IPAddressEntity> bindIpList = ipAddressAdapter.getData();
            JSONArray jsonArray = new JSONArray();
            for (IPAddressEntity item : bindIpList) {
                String ip = item.getBindIp();
                if (!TextUtils.isEmpty(ip)) {
                    jsonArray.put(ip);
                }
            }
            displayLoadingPopup();
            if (!TextUtils.isEmpty(apiKey)) { //修改
                updateApiKey(apiKey, permissionArray.toString(), jsonArray.length() > 0 ? jsonArray.toString() : "", "");
            } else {//新增
                saveApiKey(permissionArray.toString(), jsonArray.length() > 0 ? jsonArray.toString() : "", "");
            }
        });
    }

    @Override
    protected void obtainData() {
        Intent intent = getIntent();
        if (null != intent) {
            apiKey = intent.getStringExtra("apiKey");
            permissions = intent.getStringArrayExtra("permissions");
            bindIps = intent.getStringArrayExtra("bindIps");
        }
    }

    @Override
    protected void fillWidget() {
        if (!TextUtils.isEmpty(apiKey)) {
            List<String> listP = Arrays.asList(permissions);
            binding.cbView.setChecked(listP.contains("View"));
            binding.cbTrade.setChecked(listP.contains("Trade"));
            binding.cbWithdraw.setChecked(listP.contains("Withdraw"));
            if (null != bindIps) {
                List<String> ipList = Arrays.asList(bindIps);
                editIP(ipList);
            }
        } else {
            // 默认加一条
            addIP();
        }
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

    private void addIP() {
        List<IPAddressEntity> currentList = ipAddressAdapter.getData();
        if (!currentList.isEmpty()) {
            IPAddressEntity last = currentList.get(currentList.size() - 1);
            if (TextUtils.isEmpty(last.getBindIp())) {
                return;
            }
        }
        //真正新增（通过 Adapter）
        IPAddressEntity defIp = new IPAddressEntity();
        defIp.setIndex(System.currentTimeMillis());
        defIp.setBindIp("");
        ipAddressAdapter.addItem(defIp);
        binding.recycleView.post(() -> {
            binding.recycleView.requestLayout();
        });
        binding.recycleView.post(() -> {
            // RecyclerView 滚到最后一条
            binding.recycleView.scrollToPosition(ipAddressAdapter.getItemCount() - 1);
            // 再滚动 NestedScrollView 保证可见
            binding.nestedScrollView.smoothScrollTo(0, binding.recycleView.getBottom());
        });
    }

    private void editIP(List<String> ipList) {
        for (String ip : ipList) {
            IPAddressEntity defIp = new IPAddressEntity();
            defIp.setIndex(System.currentTimeMillis());
            defIp.setBindIp(ip);
            ipAddressAdapter.addItem(defIp);
        }

        binding.recycleView.post(() -> {
            binding.recycleView.requestLayout();
        });
        binding.recycleView.post(() -> {
            // RecyclerView 滚到最后一条
            binding.recycleView.scrollToPosition(ipAddressAdapter.getItemCount() - 1);
            // 再滚动 NestedScrollView 保证可见
            binding.nestedScrollView.smoothScrollTo(0, binding.recycleView.getBottom());
        });
    }

    private void initRv() {
        binding.recycleView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        ipAddressAdapter = new IPAddressAdapter(ips);
        binding.recycleView.setAdapter(ipAddressAdapter);
        binding.recycleView.setHasFixedSize(true);
        binding.recycleView.setNestedScrollingEnabled(false);
    }

    private void saveApiKey(String permissions, String ips, String remark) {
        PostFormBuilder postFormBuilder = WonderfulOkhttpUtils.post().url(UrlFactory.saveApiKey())
                .addHeader("x-auth-token", getToken())
                .addParams("permissions", permissions)
                .addParams("remark", remark);
        if (!TextUtils.isEmpty(ips)) {
            postFormBuilder.addParams("bindIps", ips);
        }
        postFormBuilder.build().execute(new StringCallback() {
            @Override
            public void onError(Request request, Exception e) {
                LogUtil.printE("保存api出错====>" + e.getMessage());
                super.onError(request, e);
                hideLoadingPopup();
            }

            @Override
            public void onResponse(String response) {
                hideLoadingPopup();
                LogUtil.printE("保存API====>" + response);
                try {
                    JSONObject object = new JSONObject(response);
                    if (object.optInt("code") == 0) {
                        String apiJson = object.getJSONObject("data").toString();
                        saveApiSuccess(apiJson);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void saveApiSuccess(String apiJson) {
        ApiCreateSuccessActivity.actionStart(ApiCreateActivity.this, apiJson);
        finish();
    }

    private void updateApiKey(String apiKey, String permissions, String ips, String remark) {
        PostFormBuilder postFormBuilder = WonderfulOkhttpUtils.post().url(UrlFactory.updateApiKey())
                .addHeader("x-auth-token", getToken())
                .addParams("apiKey", apiKey)
                .addParams("permissions", permissions)
                .addParams("remark", remark);
        if (!TextUtils.isEmpty(ips)) {
            postFormBuilder.addParams("bindIps", ips);
        }
        postFormBuilder.build().execute(new StringCallback() {
            @Override
            public void onError(Request request, Exception e) {
                LogUtil.printE("修改api出错====>" + e.getMessage());
                super.onError(request, e);
                hideLoadingPopup();
            }

            @Override
            public void onResponse(String response) {
                hideLoadingPopup();
                LogUtil.printE("修改API====>" + response);
                try {
                    JSONObject object = new JSONObject(response);
                    if (object.optInt("code") == 0) {
                        WonderfulToastUtils.showToast(R.string.success);
                        finish();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

}