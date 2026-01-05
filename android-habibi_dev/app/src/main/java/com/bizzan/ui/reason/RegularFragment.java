package com.bizzan.ui.reason;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseFragment;
import com.bizzan.ui.reason.adapter.RegularAdapter;
import com.bizzan.ui.reason.contract.RegularContract;
import com.bizzan.ui.reason.contract.RegularPresenter;
import com.bizzan.ui.reason.model.RegularBean;
import com.bizzan.utils.SharedPreferenceInstance;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.bizzan.databinding.FragmentRegularBinding; // 添加 ViewBinding 导入

import java.util.ArrayList;
import java.util.List;

/**
 * 定期
 */
public class RegularFragment extends BaseFragment implements RegularContract.View {

    private FragmentRegularBinding binding;

    private RegularContract.Presenter presenter;

    private RegularAdapter regularAdapter;
    private List<RegularBean> list = new ArrayList<>();

    private int pageNo = 1;
    private int pageSize = 20;

    public static RegularFragment getInstance() {
        RegularFragment fragment = new RegularFragment();
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_regular;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = FragmentRegularBinding.bind(rootView);

        new RegularPresenter(Injection.provideTasksRepository(getActivity().getApplicationContext()), this);

        LinearLayoutManager manager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
        binding.recycleView.setLayoutManager(manager);
        regularAdapter = new RegularAdapter(R.layout.adapter_regular, list);
        binding.recycleView.setAdapter(regularAdapter);

        regularAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                if (view.getId()==R.id.tv_shen_qing){
                    BuyRegularActivity.actionStart(getmActivity(), list.get(position));

                }
            }
        });

        binding.SwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                binding.SwipeRefreshLayout.setRefreshing(false);
                pageNo = 1;
                presenter.activityList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
            }
        });

        regularAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                pageNo++;
                presenter.activityList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
            }
        }, binding.recycleView);

        pageNo = 1;
        presenter.activityList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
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
    public void setPresenter(RegularContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void activityListFail(Integer code, String toastMessage) {
        Toast.makeText(getActivity(), toastMessage, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void activityListSuccess(List<RegularBean> obj) {
        if (pageNo == 1) {
            list.clear();
        }
        list.addAll(obj);
        regularAdapter.setNewData(list);

        if (obj.size() < pageSize) {
            regularAdapter.loadMoreEnd();
            regularAdapter.setEnableLoadMore(false);
        } else {
            regularAdapter.loadMoreComplete();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // 清理 ViewBinding 引用
        binding = null;
    }
}