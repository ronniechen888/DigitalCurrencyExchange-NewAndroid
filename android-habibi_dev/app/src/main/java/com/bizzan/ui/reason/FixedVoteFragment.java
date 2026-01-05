package com.bizzan.ui.reason;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseFragment;
import com.bizzan.ui.reason.adapter.FixedVoteAdapter;
import com.bizzan.ui.reason.contract.FixedVoteContract;
import com.bizzan.ui.reason.contract.FixedVotePresenter;
import com.bizzan.ui.reason.model.FixedVoteBean;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.databinding.FragmentFixedVoteBinding;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * 定投
 */
public class FixedVoteFragment extends BaseFragment implements FixedVoteContract.View {

   private FragmentFixedVoteBinding binding;

   private FixedVoteAdapter fixedVoteAdapter;
   List<FixedVoteBean> list = new ArrayList<>();

   private FixedVoteContract.Presenter presenter;

   private int pageNo = 1;
   private int pageSize = 20;

   public static FixedVoteFragment getInstance() {
      FixedVoteFragment fragment = new FixedVoteFragment();
      return fragment;
   }

   @Override
   protected int getLayoutId() {
      return R.layout.fragment_fixed_vote;
   }

   @Override
   protected void initViews(Bundle savedInstanceState) {
      binding = FragmentFixedVoteBinding.bind(rootView);

      new FixedVotePresenter(Injection.provideTasksRepository(getActivity().getApplicationContext()), this);

      LinearLayoutManager manager = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
      binding.recycleView.setLayoutManager(manager);
      fixedVoteAdapter = new FixedVoteAdapter(R.layout.adapter_fixed_vote, list);
      binding.recycleView.setAdapter(fixedVoteAdapter);

      fixedVoteAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
         @Override
         public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
            try {
               // 检查位置有效性
               if (position < 0 || position >= list.size()) {
                  return;
               }

               FixedVoteBean currentItem = list.get(position);
               if (currentItem == null) {
                  return;
               }

               int viewId = view.getId();
               if (viewId == R.id.tv_create_plan) {
                  // 启动购买页面
                  if (getmActivity() != null) {
                     BuyFixedVoteActivity.actionStart(getmActivity(), currentItem);
                  }
               } else {
                  // 处理利率选择
                  int selectedRate = -1;
                  if (viewId == R.id.tv_san_nian) {
                     selectedRate = 0;
                  } else if (viewId == R.id.tv_yi_nian) {
                     selectedRate = 1;
                  } else if (viewId == R.id.tv_liu_yue) {
                     selectedRate = 2;
                  } else if (viewId == R.id.tv_san_yue) {
                     selectedRate = 3;
                  }

                  if (selectedRate != -1) {
                     currentItem.setSeletedRate(selectedRate);
                     adapter.notifyItemChanged(position);
                  }
               }
            } catch (Exception e) {
               e.printStackTrace();
            }
         }
      });
      binding.SwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
         @Override
         public void onRefresh() {
            binding.SwipeRefreshLayout.setRefreshing(false);
            pageNo = 1;
            presenter.FixedVoteList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
         }
      });

      fixedVoteAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
         @Override
         public void onLoadMoreRequested() {
            pageNo++;
            presenter.FixedVoteList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
         }
      }, binding.recycleView);

      pageNo = 1;
      presenter.FixedVoteList(SharedPreferenceInstance.getInstance().getTOKEN(), pageNo, pageSize);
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
   public void FixedVoteListFail(Integer code, String toastMessage) {
      Toast.makeText(getActivity(), toastMessage, Toast.LENGTH_SHORT).show();
   }

   @Override
   public void FixedVoteListSuccess(List<FixedVoteBean> obj) {
      if (pageNo == 1) {
         list.clear();
      }
      list.addAll(obj);
      fixedVoteAdapter.setNewData(list);

      if (obj.size() < pageSize) {
         fixedVoteAdapter.loadMoreEnd();
         fixedVoteAdapter.setEnableLoadMore(false);
      } else {
         fixedVoteAdapter.loadMoreComplete();
      }
   }

   @Override
   public void setPresenter(FixedVoteContract.Presenter presenter) {
      this.presenter = presenter;
   }

   @Override
   public void onDestroyView() {
      super.onDestroyView();
      if (binding != null) {
         binding = null;
      }
   }
}