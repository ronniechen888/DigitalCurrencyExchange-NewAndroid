package com.bizzan.ui.innovation;

import android.os.Bundle;

import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bizzan.R;
import com.bizzan.databinding.FragmentMyMinerBinding;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseFragment;
import com.bizzan.entity.MyMiningBean;
import com.bizzan.ui.innovation.adapter.MyMinerAdapter;
import com.bizzan.ui.innovation.presenter.MiningContract;
import com.bizzan.ui.innovation.presenter.MiningPresenter;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * 我的矿机
 */
public class MyMinerFragment extends BaseFragment implements MiningContract.View {

    private FragmentMyMinerBinding binding;
    private MyMinerAdapter adapter;

    private MiningContract.Presenter presenter;
    List<MyMiningBean.ContentBean> list = new ArrayList<>();

    private int pageNo = 1;
    private int pageSize = 20;

    public static MyMinerFragment getInstance() {
        MyMinerFragment sf = new MyMinerFragment();
        return sf;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_my_miner;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentMyMinerBinding.bind(rootView);
        new MiningPresenter(Injection.provideTasksRepository(getActivity().getApplicationContext()), this);

        binding.SwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                binding.SwipeRefreshLayout.setRefreshing(false);
                pageNo = 1;
                presenter.getMyMining(pageNo, pageSize);
            }
        });

        adapter = new MyMinerAdapter(R.layout.item_my_miner);
        binding.recycleView.setAdapter(adapter);

        adapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                pageNo++;
                presenter.getMyMining(pageNo, pageSize);
            }
        }, binding.recycleView);

        pageNo = 1;
        presenter.getMyMining(pageNo, pageSize);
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
    public void getMyMiningSuccess(MyMiningBean obj) {
        if (pageNo == 1) {
            list.clear();
        }
        List<MyMiningBean.ContentBean> contentList = obj.getContent();
        list.addAll(contentList);
        adapter.setNewData(list);
        if (contentList.size() < pageSize) {
            adapter.loadMoreEnd();
            adapter.setEnableLoadMore(false);
        } else {
            adapter.loadMoreComplete();
        }
    }

    @Override
    public void getMyMiningFail(Integer code, String toastMessage) {

    }

    @Override
    public void setPresenter(MiningContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}