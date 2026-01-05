package com.bizzan.ui.common;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebViewClient;

import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityPermissionBinding;

public class PermissionActivity extends BaseActivity {
    private ActivityPermissionBinding binding;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, PermissionActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_permission;
    }

    @Override
    protected ViewGroup getEmptyView() {
        return null;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityPermissionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        initWeb();
    }

    private void initWeb() {
        binding.wb.getSettings().setJavaScriptEnabled(true);
        binding.wb.getSettings().setSupportZoom(false);
        binding.wb.getSettings().setBuiltInZoomControls(true);
        binding.wb.getSettings().setDefaultFontSize(16);
        binding.wb.setWebViewClient(new WebViewClient());
        binding.wb.loadUrl("file:///android_asset/phone_permission.html");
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
}