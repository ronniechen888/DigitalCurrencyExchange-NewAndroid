package com.bizzan.ui.aboutus;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.webkit.WebViewClient;

import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;

import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityAddUrlBinding; // 添加 ViewBinding 导入

public class AddUrlActivity extends BaseActivity {

    private ActivityAddUrlBinding binding; // 添加 ViewBinding 变量
    private String url;

    public static void show(Activity activity, String title, String url) {
        Intent intent = new Intent(activity, AddUrlActivity.class);
        intent.putExtra("title", title);
        intent.putExtra("url", url);
//        Log.i("miao","url"+url);
        activity.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_add_url;
    }

    private void initWb() {
        binding.wb.getSettings().setJavaScriptEnabled(true);
        binding.wb.getSettings().setSupportZoom(false);
        binding.wb.getSettings().setBuiltInZoomControls(false);
//        binding.wb.getSettings().setLayoutAlgorithm(WebSettings.LayoutAlgorithm.SINGLE_COLUMN);
        binding.wb.getSettings().setDefaultFontSize(14);
        binding.wb.setWebViewClient(new WebViewClient());
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityAddUrlBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.title.setText(getIntent().getStringExtra("title"));
        url = getIntent().getStringExtra("url");

        // 设置返回按钮点击事件
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        initWb();
//        Log.d("jiejie",url + "--" + title);
        if (!TextUtils.isEmpty(url)) {
            if (url.contains("http")) {
                binding.wb.loadUrl(url);
            } else {
                binding.wb.loadDataWithBaseURL(null, url, "text/html", "utf-8", null);
            }
        }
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
            isSetTitle = true;
            // 修改为使用 binding 引用
            ImmersionBar.setTitleBar(this, binding.llTitle);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 清理 binding 引用
        binding = null;
    }
}