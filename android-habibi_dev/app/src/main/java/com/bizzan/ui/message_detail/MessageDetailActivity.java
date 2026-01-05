package com.bizzan.ui.message_detail;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;


import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.Message;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulLogUtils;

import com.bizzan.databinding.ActivityMessageDetailBinding;
import com.bizzan.app.Injection;
import com.bizzan.utils.WonderfulToastUtils;
import com.gyf.immersionbar.ImmersionBar;

public class MessageDetailActivity extends BaseActivity implements MessageDetailContract.View {

    private ActivityMessageDetailBinding binding;

    private String title;
    private MessageDetailContract.Presenter presenter;
    private String id;

    public static void actionStart(Context context, String id) {
        Intent intent = new Intent(context, MessageDetailActivity.class);
        intent.putExtra("id", id);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_message_detail;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityMessageDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        presenter = new MessageDetailPresenter(Injection.provideTasksRepository(getApplicationContext()), this);
        initWb();
        title = "【" + WonderfulToastUtils.getString(this,R.string.help) + "】- ";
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
        binding.ibSahre.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent textIntent = new Intent(Intent.ACTION_SEND);
                textIntent.setType("text/plain");
                textIntent.putExtra(Intent.EXTRA_TEXT, title +
                        "(" + WonderfulToastUtils.getString(MessageDetailActivity.this,R.string.details) +
                        "：https://www.bizzan.com/notice/index?id=" + id + ") -" +
                        WonderfulToastUtils.getString(MessageDetailActivity.this,R.string.web_url) + " | " +
                        WonderfulToastUtils.getString(MessageDetailActivity.this,R.string.web_tv1) +
                        " | " + WonderfulToastUtils.getString(MessageDetailActivity.this,R.string.web_tv2) + "");
                startActivity(Intent.createChooser(textIntent, WonderfulToastUtils.getString(MessageDetailActivity.this,R.string.web_share)));
            }
        });
    }

    private void initWb() {
        binding.wb.getSettings().setJavaScriptEnabled(true);
        binding.wb.getSettings().setSupportZoom(false);
        binding.wb.getSettings().setBuiltInZoomControls(false);
        binding.wb.getSettings().setUseWideViewPort(true);
        binding.wb.getSettings().setLoadWithOverviewMode(true);
        binding.wb.getSettings().setDefaultFontSize(20);
        binding.wb.setWebViewClient(new WebViewClient());
        binding.wb.setBackgroundColor(getResources().getColor(R.color.colorPrimary));
    }

    @Override
    protected void obtainData() {
        id = getIntent().getStringExtra("id");
        WonderfulLogUtils.logi("miao", id);
    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        displayLoadingPopup();
        presenter.messageDetail(id);
    }

    @Override
    public void setPresenter(MessageDetailContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            isSetTitle = true;
            ImmersionBar.setTitleBar(this, binding.llTitle);
        }
    }

    @Override
    public void messageDetailSuccess(Message obj) {
        hideLoadingPopup();
        if (obj == null) return;
        if (binding.text == null) {
            return;
        }
        binding.text.setText(obj.getTitle());
        title = title + obj.getTitle();
        binding.textTime.setText(obj.getCreateTime());
        binding.wb.getSettings().setTextSize(WebSettings.TextSize.LARGEST);
        binding.wb.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                view.loadUrl("javascript:function modifyTextColor(){" +
                        "document.getElementsByTagName('body')[0].style.webkitTextFillColor='#74777a'" +
                        "};modifyTextColor();");
            }
        });
        binding.wb.loadDataWithBaseURL(null, obj.getContent(), "text/html", "utf-8", null);

    }

    @Override
    public void messageDetailFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }
}