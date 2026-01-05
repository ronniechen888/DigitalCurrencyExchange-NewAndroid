package com.bizzan.ui.reason;

import android.os.Bundle;
import android.util.Log;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bizzan.R;
import com.bizzan.databinding.FragmentHistoryFixedVoteBinding;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseFragment;
import com.bizzan.ui.reason.adapter.FixedVoteHistoryAdapter;
import com.bizzan.ui.reason.contract.FixedVoteHistoryContract;
import com.bizzan.ui.reason.contract.FixedVoteHistoryPresenter;
import com.bizzan.ui.reason.model.FixedVoteHistoryBean;
import com.bizzan.utils.SharedPreferenceInstance;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;

public class FixedVoteHistoryFragment extends BaseFragment implements FixedVoteHistoryContract.View {

   private FragmentHistoryFixedVoteBinding binding;
   private FixedVoteHistoryContract.Presenter presenter;

   private int pageNo = 1;
   private int pageSize = 20;

   private FixedVoteHistoryAdapter adapter;
   private List<FixedVoteHistoryBean> list = new ArrayList<>();

   public static FixedVoteHistoryFragment getInstance() {
      FixedVoteHistoryFragment fragment = new FixedVoteHistoryFragment();
      return fragment;
   }

   @Override
   protected int getLayoutId() {
      return R.layout.fragment_history_fixed_vote;
   }

   @Override
   protected void initViews(Bundle savedInstanceState) {
      binding = FragmentHistoryFixedVoteBinding.bind(rootView);
      new FixedVoteHistoryPresenter(Injection.provideTasksRepository(getActivity().getApplicationContext()), this);

      LinearLayoutManager manager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
      binding.recycleView.setLayoutManager(manager);
      adapter = new FixedVoteHistoryAdapter(R.layout.adapter_history_fixed_vote, list);
      binding.recycleView.setAdapter(adapter);

      binding.SwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
         @Override
         public void onRefresh() {
            binding.SwipeRefreshLayout.setRefreshing(false);
            pageNo = 1;
            presenter.autoInvestOrderList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
         }
      });

      adapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
         @Override
         public void onLoadMoreRequested() {
            pageNo++;
            presenter.autoInvestOrderList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
         }
      }, binding.recycleView);

      pageNo = 1;
      presenter.autoInvestOrderList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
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
   public void setPresenter(FixedVoteHistoryContract.Presenter presenter) {
      this.presenter = presenter;
   }

   @Override
   public void autoInvestOrderListFail(Integer code, String toastMessage) {

   }

   @Override
   public void autoInvestOrderListSuccess(List<FixedVoteHistoryBean> obj) {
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
}