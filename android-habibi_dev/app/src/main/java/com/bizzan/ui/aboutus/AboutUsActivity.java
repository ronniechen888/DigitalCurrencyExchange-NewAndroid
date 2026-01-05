package com.bizzan.ui.aboutus;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.SslErrorHandler;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.RequiresApi;

import com.bizzan.utils.LogUtil;
import com.gyf.immersionbar.ImmersionBar;

import com.bizzan.databinding.ActivityAboutUsBinding;
import com.bizzan.base.BaseActivity;
import com.bizzan.R;

public class AboutUsActivity extends BaseActivity {

    private ActivityAboutUsBinding binding;
    private final String privacyPolicyUrl = "https://www.habibi.exchange/#/privacyPolicy?hiddenHead=true";
    private final String termOfUseUrl = "https://www.habibi.exchange/#/termOfUse?hiddenHead=true";
    private int showFlag;

    public static void actionStart(Context context,int showFlag) {
        Intent intent = new Intent(context, AboutUsActivity.class);
        intent.putExtra("showFlag", showFlag);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_about_us;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityAboutUsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        showFlag = getIntent().getIntExtra("showFlag",1);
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
        initWb();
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

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN)
    private void initWb() {
        binding.wb.getSettings().setJavaScriptEnabled(true);
        binding.wb.getSettings().setRenderPriority(WebSettings.RenderPriority.NORMAL);
        binding.wb.clearCache(true); // 清除缓存
        WebSettings settings = binding.wb.getSettings();
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setDomStorageEnabled(true);
        settings.setDefaultTextEncodingName("UTF-8");
        settings.setAllowContentAccess(true); // 是否可访问Content Provider的资源，默认值 true
        settings.setAllowFileAccess(true);    // 是否可访问本地文件，默认值 true
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);//启用混合内容支持
        // 是否允许通过file url加载的Javascript读取本地文件，默认值 false
        settings.setAllowFileAccessFromFileURLs(false);
        // 是否允许通过file url加载的Javascript读取全部资源(包括文件,http,https)，默认值 false
        settings.setAllowUniversalAccessFromFileURLs(false);
        //开启JavaScript支持
        settings.setJavaScriptEnabled(true);
        // 支持缩放
        settings.setSupportZoom(true);
        binding.wb.setWebViewClient(new WebViewClient(){
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return super.shouldOverrideUrlLoading(view, url);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                LogUtil.printE("开始加载网页===>"+url);
            }
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                LogUtil.printE("加载完成===>"+url);
            }
            @SuppressLint("WebViewClientOnReceivedSslError")
            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                LogUtil.printE("有错误了=========");
                handler.proceed(); // 忽略 SSL 错误，强制继续加载
            }
        });

        binding.wb.setWebChromeClient(new WebChromeClient(){

            @Override
            public boolean onShowFileChooser(WebView webView,
                                             ValueCallback<Uri[]> filePathCallback,
                                             FileChooserParams fileChooserParams) {
                return true;
            }
        });
        binding.wb.loadUrl(showFlag==2?termOfUseUrl:privacyPolicyUrl);

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (binding.wb != null) {
            binding.wb.setWebViewClient(null);
            binding.wb.setWebChromeClient(null);
            binding.wb.loadDataWithBaseURL(null, "", "text/html", "utf-8", null);
            binding.wb.clearHistory();
//            ((ViewGroup) webView.getParent()).removeView(webView);
            binding.wb.destroy();
            // 注意：这里不需要将 binding.wb 设置为 null，因为 binding 会在 onDestroy 后自动清理
        }
    }
}