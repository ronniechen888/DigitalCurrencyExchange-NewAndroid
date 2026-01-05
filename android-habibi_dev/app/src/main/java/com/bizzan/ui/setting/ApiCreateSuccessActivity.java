package com.bizzan.ui.setting;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityApiCreateSuccessBinding;
import com.bizzan.entity.ApiKeyEntity;
import com.bizzan.utils.TextUtil;
import com.bizzan.utils.WonderfulCommonUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;

public class ApiCreateSuccessActivity extends BaseActivity {
    private ActivityApiCreateSuccessBinding binding;
    private ApiKeyEntity apiKeyEntity;

    public static void actionStart(Context context, String apiMessage) {
        Intent intent = new Intent(context, ApiCreateSuccessActivity.class);
        intent.putExtra("apiMessage", apiMessage);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_api_create_success;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityApiCreateSuccessBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.ibBack.setOnClickListener(v -> finish());
        binding.tvClose.setOnClickListener(view -> {
            finish();
        });
        binding.imgCopy.setOnClickListener(view -> {
            WonderfulCommonUtils.copyText(this, apiKeyEntity.getApiKey());
            WonderfulToastUtils.showToast(R.string.copy_success);

        });
        binding.imgApiSecretCopy.setOnClickListener(view -> {
            WonderfulCommonUtils.copyText(this, apiKeyEntity.getSecretKey());
            WonderfulToastUtils.showToast(R.string.copy_success);
        });
    }

    @Override
    protected void obtainData() {
        String apiMessage = getIntent().getStringExtra("apiMessage");
        if (!TextUtils.isEmpty(apiMessage)) {
            apiKeyEntity = new Gson().fromJson(apiMessage, ApiKeyEntity.class);
        }
    }

    @Override
    protected void fillWidget() {
        try {
            if (null != apiKeyEntity) {
                binding.tvApiKey.setText(apiKeyEntity.getApiKey());
                binding.tvApiSecret.setText(apiKeyEntity.getSecretKey());
                String permission = TextUtils.join(",", apiKeyEntity.getPermissions());
                binding.tvPermission.setText(permission);

                String[] bindIps = apiKeyEntity.getBindIps();
                if (null != bindIps && bindIps.length>0) {
                    String ips = TextUtils.join(",", bindIps);
                    binding.tvIpWhitelist.setText(ips);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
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


}