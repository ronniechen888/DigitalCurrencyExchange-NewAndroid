package com.bizzan.ui.setting;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.databinding.ActivityGoogleSettingBinding; // 添加 ViewBinding 导入
import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.utils.EventBusMsgType;
import com.bizzan.utils.MessageEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

public class GoogleSeetingActivity extends BaseActivity {

    private ActivityGoogleSettingBinding binding; // ViewBinding 实例

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, GoogleSeetingActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_google_setting;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityGoogleSettingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        EventBus.getDefault().register(this);

        // 更新所有视图引用
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.llUnbindGoogle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                UnBindGoogleActivity.actionStart(GoogleSeetingActivity.this);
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

    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(MessageEvent event) {
        if (event.getEventType() == EventBusMsgType.EVENT_UPDATE_GOOGLE_BIND) {
            // 关闭页面
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
        // 清理 ViewBinding 引用
        binding = null;
    }
}