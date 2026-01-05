package com.bizzan.ui.reason;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bizzan.R;
import com.bizzan.databinding.FragmentAllScheduledVotesBinding;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseFragment;
import com.bizzan.ui.reason.adapter.AllPositionsAdapter;
import com.bizzan.ui.reason.adapter.AllScheduledVoteAdapter;
import com.bizzan.ui.reason.contract.AllPositionPresenter;
import com.bizzan.ui.reason.contract.AllScheduledVoteContract;
import com.bizzan.ui.reason.contract.AllScheduledVotePresenter;
import com.bizzan.ui.reason.model.AllPositionsBean;
import com.bizzan.ui.reason.model.AllScheduledVoteBean;
import com.bizzan.utils.SharedPreferenceInstance;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * 定投
 */
public class AllScheduledVotesFragment extends BaseFragment implements AllScheduledVoteContract.View {

   private FragmentAllScheduledVotesBinding binding;
   private AllScheduledVoteContract.Presenter presenter;
   private int pageNo = 1;
   private int pageSize = 20;

   private AllScheduledVoteAdapter adapter;
   private List<AllScheduledVoteBean> list = new ArrayList<>();

   public static AllScheduledVotesFragment getInstance() {
      AllScheduledVotesFragment fragment = new AllScheduledVotesFragment();
      return fragment;
   }

   @Override
   protected int getLayoutId() {
      return R.layout.fragment_all_scheduled_votes;
   }

   @Override
   protected void initViews(Bundle savedInstanceState) {
      binding = FragmentAllScheduledVotesBinding.bind(rootView);
      new AllScheduledVotePresenter(Injection.provideTasksRepository(getActivity().getApplicationContext()), this);
      LinearLayoutManager manager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
      binding.recycleView.setLayoutManager(manager);
      adapter = new AllScheduledVoteAdapter(R.layout.adapter_all_scheduled_vote, list);
      binding.recycleView.setAdapter(adapter);

      adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
         @Override
         public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
            int viewId = view.getId();

            // 使用资源名称进行比较
            if (viewId == getResources().getIdentifier("ll_switch_button", "id", getActivity().getPackageName())) {
               switch (list.get(position).getStatus()) {
                  case "0":
                     presenter.planUpdateStatus(SharedPreferenceInstance.getInstance().getTOKEN(), list.get(position).getId(), "1");
                     break;
                  case "1":
                     presenter.planUpdateStatus(SharedPreferenceInstance.getInstance().getTOKEN(), list.get(position).getId(), "0");
                     break;
               }
            }
         }
      });
//      adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
//         @Override
//         public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
//            MyFixedVoteActivity.actionStart(getmActivity(),list.get(position));
//         }
//      });
      binding.SwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
         @Override
         public void onRefresh() {
            binding.SwipeRefreshLayout.setRefreshing(false);
            pageNo = 1;
            presenter.planList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
         }
      });

      adapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
         @Override
         public void onLoadMoreRequested() {
            pageNo++;
            presenter.planList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
         }
      }, binding.recycleView);

      pageNo = 1;
      presenter.planList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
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
   public void setPresenter(AllScheduledVoteContract.Presenter presenter) {
      this.presenter = presenter;
   }

   @Override
   public void planListFail(Integer code, String toastMessage) {

   }

   @Override
   public void planListSuccess(List<AllScheduledVoteBean> obj) {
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
   public void planUpdateStatusFail(Integer code, String toastMessage) {
      Toast.makeText(getmActivity(), toastMessage, Toast.LENGTH_SHORT).show();
   }

   @Override
   public void planUpdateStatusSuccess(String obj) {
      pageNo = 1;
      presenter.planList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
   }
}