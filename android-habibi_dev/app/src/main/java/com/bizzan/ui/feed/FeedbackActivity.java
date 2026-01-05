package com.bizzan.ui.feed;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.databinding.ActivityFeedbackBinding;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;

import com.bizzan.app.Injection;

public class FeedbackActivity extends BaseActivity implements FeedBackContract.View {
    private ActivityFeedbackBinding binding; // 添加 ViewBinding 变量

    private FeedBackContract.Presenter presenter;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, FeedbackActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
            if (requestCode == NewLoginActivity.RETURN_LOGIN) {
                fillWidget();
            }
        }
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_feedback;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 使用 ViewBinding 初始化视图
        binding = ActivityFeedbackBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        new FeedBackPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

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

        binding.tvSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                remark();
            }
        });
    }

    private void remark() {
        String remark = binding.etRemark.getText().toString();
        if (WonderfulStringUtils.isEmpty(remark)) return;
        presenter.remark(getToken(), remark);
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {
        if (MyApplication.getApp().isLogin()) {
            hideToLoginView();
        } else {
            showToLoginView();
        }
    }

    @Override
    protected void loadData() {

    }

    @Override
    protected ViewGroup getEmptyView() {
        return binding.llContainer; // 修改为使用 binding
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle); // 修改为使用 binding
            isSetTitle = true;
        }
    }

    @Override
    public void setPresenter(FeedBackContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void remarkSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        finish();
    }

    @Override
    public void remarkFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }
}