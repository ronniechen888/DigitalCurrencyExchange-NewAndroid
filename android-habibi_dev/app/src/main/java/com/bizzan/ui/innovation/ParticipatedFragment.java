package com.bizzan.ui.innovation;

import android.os.Bundle;

import com.bizzan.R;
import com.bizzan.databinding.FragmentParticipatedBinding;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseFragment;
import com.bizzan.entity.ParticipatedBean;
import com.bizzan.ui.innovation.adapter.ParticipatedAdapter;
import com.bizzan.ui.innovation.presenter.ParticipatedContract;
import com.bizzan.ui.innovation.presenter.ParticipatedPresenter;
import com.bizzan.utils.WonderfulToastUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * 我参与的
 */
public class ParticipatedFragment extends BaseFragment implements ParticipatedContract.View {

    private ParticipatedContract.Presenter presenter;
    private FragmentParticipatedBinding binding;

    private ParticipatedAdapter adapter;
    List<ParticipatedBean.ContentBean> list = new ArrayList<>();

    private int pageNo = 1;
    private int pageSize = 20;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_participated;
    }

    public static ParticipatedFragment getInstance() {
        ParticipatedFragment sf = new ParticipatedFragment();
        return sf;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentParticipatedBinding.bind(rootView);
        new ParticipatedPresenter(Injection.provideTasksRepository(getActivity().getApplicationContext()), this);
        binding.SwipeRefreshLayout.setOnRefreshListener(() -> {
            binding.SwipeRefreshLayout.setRefreshing(false);
            pageNo = 1;
            presenter.getParticipated(pageNo, pageSize);
        });

        adapter = new ParticipatedAdapter(R.layout.item_participated);
        binding.recycleView.setAdapter(adapter);

        adapter.setOnLoadMoreListener(() -> {
            pageNo++;
            presenter.getParticipated(pageNo, pageSize);
        }, binding.recycleView);

        pageNo = 1;
        presenter.getParticipated(pageNo, pageSize);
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
    public void getParticipatedSuccess(ParticipatedBean participatedBean) {
        if (pageNo == 1) {
            list.clear();
        }
        List<ParticipatedBean.ContentBean> contentList = participatedBean.getContent();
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
    public void getParticipatedFail(Integer code, String toastMessage) {
        WonderfulToastUtils.showToast(toastMessage);
    }

    @Override
    public void setPresenter(ParticipatedContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}