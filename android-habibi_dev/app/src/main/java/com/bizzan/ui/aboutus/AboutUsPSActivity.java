package com.bizzan.ui.aboutus;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityAboutPsBinding;
import com.gyf.immersionbar.ImmersionBar;

public class AboutUsPSActivity extends BaseActivity {

    private ActivityAboutPsBinding binding;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, AboutUsPSActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_about_ps;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityAboutPsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        binding.viewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.layPrivacyPolicy.setOnClickListener(view -> {
            AboutUsActivity.actionStart(AboutUsPSActivity.this,1);
        });

        binding.layTermsService.setOnClickListener(view -> {
            AboutUsActivity.actionStart(AboutUsPSActivity.this,2);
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
//       presenter.appInfo();
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            isSetTitle = true;
            ImmersionBar.setTitleBar(this, binding.llTitle);
        }
    }
}