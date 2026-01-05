package com.bizzan.ui.reason;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.reason.adapter.MyFixedVoteAdapter;
import com.bizzan.ui.reason.contract.MyFixedVoteContract;
import com.bizzan.ui.reason.contract.MyFixedVotePresenter;
import com.bizzan.ui.reason.model.AllScheduledVoteBean;
import com.bizzan.databinding.ActivityMyFixedVoteBinding;
import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.List;

/**
 * 我的定投
 */
//TODO 先把接口逻辑写了。页面待确认
public class MyFixedVoteActivity extends BaseActivity implements MyFixedVoteContract.View{

    private ActivityMyFixedVoteBinding binding;

    private MyFixedVoteAdapter adapter;
    List<String> list = new ArrayList<>();

    private MyFixedVoteContract.Presenter presenter;
    private String id = "";

    private AllScheduledVoteBean allScheduledVoteBean;

    public static void actionStart(Context context, AllScheduledVoteBean allScheduledVoteBean) {
        Intent intent = new Intent(context, MyFixedVoteActivity.class);
        intent.putExtra("allScheduledVoteBean", allScheduledVoteBean);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_my_fixed_vote;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityMyFixedVoteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new MyFixedVotePresenter(Injection.provideTasksRepository(getApplicationContext()), this);
        allScheduledVoteBean = (AllScheduledVoteBean) getIntent().getSerializableExtra("allScheduledVoteBean");
        id = allScheduledVoteBean.getId();

        for (int i = 0; i < 20; i++) {
            list.add("");
        }
        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.recycleView.setLayoutManager(manager);
        adapter = new MyFixedVoteAdapter(R.layout.adapter_my_fixed_vote, list);
        binding.recycleView.setAdapter(adapter);

        // 设置返回按钮点击监听器
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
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
        presenter.planDetail(getToken(), id);
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }

    @Override
    public void setPresenter(MyFixedVoteContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void planDetailFail(Integer code, String toastMessage) {

    }

    @Override
    public void planDetailSuccess(AllScheduledVoteBean obj) {
        this.allScheduledVoteBean = obj;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (binding != null) {
            binding = null;
        }
    }
}