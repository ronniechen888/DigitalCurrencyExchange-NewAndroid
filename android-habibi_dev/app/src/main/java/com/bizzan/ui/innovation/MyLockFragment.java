package com.bizzan.ui.innovation;

import android.os.Bundle;

import com.bizzan.R;
import com.bizzan.databinding.FragmentMyLockBinding;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseFragment;
import com.bizzan.entity.MyLockBean;
import com.bizzan.ui.innovation.adapter.MyLockAdapter;
import com.bizzan.ui.innovation.presenter.MyLockContract;
import com.bizzan.ui.innovation.presenter.MylockPresenter;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;

public class MyLockFragment extends BaseFragment implements MyLockContract.View {

    private MyLockContract.Presenter presenter;
    private FragmentMyLockBinding binding;

    private MyLockAdapter adapter;
    List<MyLockBean.ContentBean> list = new ArrayList<>();

    private int pageNo = 1;
    private int pageSize = 20;

    public static MyLockFragment getInstance() {
        MyLockFragment sf = new MyLockFragment();
        return sf;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_my_lock;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentMyLockBinding.bind(rootView);
        new MylockPresenter(Injection.provideTasksRepository(getActivity().getApplicationContext()), this);

        binding.SwipeRefreshLayout.setOnRefreshListener(() -> {
            binding.SwipeRefreshLayout.setRefreshing(false);
            pageNo = 1;
            presenter.getMyLock(pageNo, pageSize);
        });

        adapter = new MyLockAdapter(R.layout.item_my_lock);
        binding.recycleView.setAdapter(adapter);

        adapter.setOnLoadMoreListener(() -> {
            pageNo++;
            presenter.getMyLock(pageNo, pageSize);
        }, binding.recycleView);

        pageNo = 1;
        presenter.getMyLock(pageNo, pageSize);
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
    public void getMyLockSuccess(MyLockBean myLockBean) {
        if (pageNo == 1) {
            list.clear();
        }
        List<MyLockBean.ContentBean> contentList = myLockBean.getContent();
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
    public void getMyLockFail(Integer code, String toastMessage) {
        // 可以在这里处理失败情况，比如显示错误提示
    }

    @Override
    public void setPresenter(MyLockContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}