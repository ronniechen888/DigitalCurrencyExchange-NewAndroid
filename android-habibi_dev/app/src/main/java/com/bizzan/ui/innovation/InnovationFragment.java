package com.bizzan.ui.innovation;

import android.os.Bundle;

import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bizzan.R;
import com.bizzan.databinding.FragmentInnovationBinding;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseFragment;
import com.bizzan.entity.QueryActivityBean;
import com.bizzan.ui.innovation.adapter.InnovationAdapter;
import com.bizzan.ui.innovation.presenter.InnovationContract;
import com.bizzan.ui.innovation.presenter.InnovationPresenter;
import com.bizzan.utils.WonderfulCodeUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;

public class InnovationFragment extends BaseFragment implements InnovationContract.View {
    private int pageNo = 1;
    private int pageSize = 20;
    private int step;

    private FragmentInnovationBinding binding;

    private InnovationAdapter adapter;
    private InnovationContract.Presenter presenter;

    private List<QueryActivityBean.ContentBean> contentList = new ArrayList<>();

    public static InnovationFragment getInstance(int step) {
        InnovationFragment sf = new InnovationFragment();
        sf.step = step;
        return sf;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_innovation;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentInnovationBinding.bind(rootView);

        new InnovationPresenter(Injection.provideTasksRepository(getActivity().getApplicationContext()), this);

        binding.SwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                binding.SwipeRefreshLayout.setRefreshing(false);
                pageNo = 1;
                presenter.getQueryActivity(pageNo, pageSize, step);
            }
        });

        adapter = new InnovationAdapter(R.layout.item_innovation);
        binding.recycleView.setAdapter(adapter);
        pageNo = 1;
        presenter.getQueryActivity(pageNo, pageSize, step);

        adapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                pageNo++;
                presenter.getQueryActivity(pageNo, pageSize, step);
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
    }

    @Override
    public void myActivitySuccess(QueryActivityBean obj) {
        if (pageNo == 1) {
            contentList.clear();
        }
        contentList.clear();
        contentList.addAll(obj.getContent());
        adapter.setNewData(contentList);

        if (obj.getContent().size() < pageSize) {
            adapter.loadMoreEnd();
            adapter.setEnableLoadMore(false);
        } else {
            adapter.loadMoreComplete();
        }
    }

    @Override
    public void myActivityFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void setPresenter(InnovationContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}