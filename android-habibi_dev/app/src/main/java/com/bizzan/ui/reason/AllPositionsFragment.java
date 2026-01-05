package com.bizzan.ui.reason;

import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseFragment;
import com.bizzan.ui.reason.adapter.AllPositionsAdapter;
import com.bizzan.ui.reason.contract.AllPositionContract;
import com.bizzan.ui.reason.contract.AllPositionPresenter;
import com.bizzan.ui.reason.model.AllPositionsBean;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.databinding.FragmentAllPositionsBinding;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * 进行中的定期订单
 */
public class AllPositionsFragment extends BaseFragment implements AllPositionContract.View {

    private FragmentAllPositionsBinding binding;

    private AllPositionContract.Presenter presenter;
    private int pageNo = 1;
    private int pageSize = 20;

    private AllPositionsAdapter adapter;
    private List<AllPositionsBean> list = new ArrayList<>();

    public static AllPositionsFragment getInstance() {
        AllPositionsFragment fragment = new AllPositionsFragment();
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_all_positions;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentAllPositionsBinding.bind(rootView);

        new AllPositionPresenter(Injection.provideTasksRepository(getActivity().getApplicationContext()), this);

        LinearLayoutManager manager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        binding.recycleView.setLayoutManager(manager);
        adapter = new AllPositionsAdapter(R.layout.adapter_all_positions, list);
        binding.recycleView.setAdapter(adapter);

        binding.SwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                binding.SwipeRefreshLayout.setRefreshing(false);
                pageNo = 1;
                presenter.goingOrderList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
            }
        });

        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (position >= 0 && position < list.size()) {
                    PeriodicDetailsActivity.actionStart(getActivity(), list.get(position));
                }
            }
        });

        adapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                pageNo++;
                presenter.goingOrderList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
            }
        }, binding.recycleView);

        pageNo = 1;
        presenter.goingOrderList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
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
    public void setPresenter(AllPositionContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void goingOrderListFail(Integer code, String toastMessage) {

    }

    @Override
    public void goingOrderListSuccess(List<AllPositionsBean> obj) {
        if (pageNo == 1) {
            list.clear();
        }
        list.addAll(obj);
        adapter.setNewData(list);

        if (obj.size() < pageSize) {
            adapter.loadMoreEnd();
            adapter.setEnableLoadMore(false);
        } else {
            adapter.loadMoreComplete();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (binding != null) {
            binding = null;
        }
    }
}