package com.bizzan.ui.innovation;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bizzan.R;
import com.bizzan.databinding.ActivityInvitationRewardBinding;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.MyInviteRewardBean;
import com.bizzan.ui.innovation.adapter.InvitationRewardAdapter;
import com.bizzan.ui.innovation.presenter.MyInviteRewardContract;
import com.bizzan.ui.innovation.presenter.MyInviteRewardPresenter;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.List;

public class InvitationRewardActivity extends BaseActivity implements MyInviteRewardContract.View {

    private MyInviteRewardContract.Presenter presenter;
    private ActivityInvitationRewardBinding binding;

    private int pageNo = 1;
    private int pageSize = 20;

    private InvitationRewardAdapter adapter;
    private List<MyInviteRewardBean> inviteList = new ArrayList<>();

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, InvitationRewardActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_invitation_reward;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityInvitationRewardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new MyInviteRewardPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.SwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                binding.SwipeRefreshLayout.setRefreshing(false);
                pageNo = 1;
                presenter.getMyRecord(pageNo, pageSize);
            }
        });

        adapter = new InvitationRewardAdapter(R.layout.item_invitation_reward);
        binding.recycleView.setAdapter(adapter);

        adapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                pageNo++;
                presenter.getMyRecord(pageNo, pageSize);
            }
        }, binding.recycleView);
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        pageNo = 1;
        presenter.getMyRecord(pageNo, pageSize);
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
    public void getMyRecordSuccess(List<MyInviteRewardBean> obj) {
        if (pageNo == 1) {
            inviteList.clear();
        }
        inviteList.addAll(obj);
        adapter.setNewData(inviteList);

        if (obj.size() < pageSize) {
            adapter.loadMoreEnd();
            adapter.setEnableLoadMore(false);
        } else {
            adapter.loadMoreComplete();
        }
    }

    @Override
    public void getMyRecordFail(Integer code, String toastMessage) {

    }

    @Override
    public void setPresenter(MyInviteRewardContract.Presenter presenter) {
        this.presenter = presenter;
    }
}