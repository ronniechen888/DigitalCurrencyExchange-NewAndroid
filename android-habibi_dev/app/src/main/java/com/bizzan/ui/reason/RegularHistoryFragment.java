package com.bizzan.ui.reason;

import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseFragment;
import com.bizzan.databinding.FragmentHistoryRegularBinding;
import com.bizzan.databinding.FragmentRegularBinding;
import com.bizzan.ui.reason.adapter.RegularHistoryAdapter;
import com.bizzan.ui.reason.contract.RegularHistoryContract;
import com.bizzan.ui.reason.contract.RegularHistoryPresenter;
import com.bizzan.ui.reason.model.AllPositionsBean;
import com.bizzan.utils.SharedPreferenceInstance;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;


public class RegularHistoryFragment extends BaseFragment implements RegularHistoryContract.View{

   private FragmentHistoryRegularBinding binding;
   private RegularHistoryContract.Presenter presenter;

   private int pageNo = 1;
   private int pageSize = 20;

   private RegularHistoryAdapter adapter;
   private List<AllPositionsBean> list = new ArrayList<>();


   public static RegularHistoryFragment getInstance() {
      RegularHistoryFragment fragment = new RegularHistoryFragment();
      return fragment;
   }

   @Override
   protected int getLayoutId() {
      return R.layout.fragment_history_regular;
   }

   @Override
   protected void initViews(Bundle savedInstanceState) {
      binding = FragmentHistoryRegularBinding.bind(rootView);
      new RegularHistoryPresenter(Injection.provideTasksRepository(getActivity().getApplicationContext()), this);
      LinearLayoutManager manager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
      binding.recycleView.setLayoutManager(manager);
      adapter = new RegularHistoryAdapter(R.layout.adapter_positions_history, list);
      binding.recycleView.setAdapter(adapter);

      binding.SwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
         @Override
         public void onRefresh() {
            binding.SwipeRefreshLayout.setRefreshing(false);
            pageNo = 1;
            presenter.doneOrderList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
         }
      });

      adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
         @Override
         public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
            PeriodicDetailsActivity.actionStart(getmActivity(),list.get(position));
         }
      });

      adapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
         @Override
         public void onLoadMoreRequested() {
            pageNo++;
            presenter.doneOrderList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
         }
      }, binding.recycleView);

      pageNo = 1;
      presenter.doneOrderList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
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
   public void setPresenter(RegularHistoryContract.Presenter presenter) {
      this.presenter = presenter;
   }

   @Override
   public void doneOrderListFail(Integer code, String toastMessage) {

   }

   @Override
   public void doneOrderListSuccess(List<AllPositionsBean> obj) {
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
