package com.bizzan.ui.entrust;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.List;

import com.bizzan.R;
import com.bizzan.adapter.TrustAdapterHistory_constract;
import com.bizzan.adapter.TrustAdapterNewHistory;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.EntrustHistory;
import com.bizzan.entity.EntrustHistory_constract;
import com.bizzan.ui.dialog.EntrustOperateDialogFragment;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.databinding.ActivityCurrentConstractBinding;

/**
 * 当前委托的界面   合约
 */
public class TrustListConstractActivity extends BaseActivity implements ITrustContract.View {

    private int id;

    //1 U本位合约  2 币本位合约
    private int contractType;

    private ActivityCurrentConstractBinding binding;

    public static void show(Activity activity, int id, int contractType) {
        Intent intent = new Intent(activity, TrustListConstractActivity.class);
        intent.putExtra("id", id);
        intent.putExtra("contractType", contractType);
        activity.startActivity(intent);
    }

    private List<EntrustHistory_constract.ContentBean> entrustHistories = new ArrayList<>();
    TrustAdapterHistory_constract adapter;
    private int currentPage = 1;
    private int historyPage = 1;
    private ITrustContract.Presenter mPresenter;
    private String symbol = "";
    String startTime = "";
    String endTime = "";
    String type = "";
    String direction = "";
    boolean isCurrent = true;
    int pageSize = 50;

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mPresenter.onDetach();
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_current_constract;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityCurrentConstractBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mPresenter = new TrustPresentImpl(this);

        // 使用 View.OnClickListener 匿名类
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.ivFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 处理筛选按钮点击
                // 可以在这里添加筛选逻辑
                onFilterClick();
            }
        });

        binding.tvTitleHistoryTrust.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                displayLoadingPopup();
                setHistorySelected();
            }
        });

        binding.tvTitleNowTrust.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 处理当前委托点击
                onCurrentTrustClick();
            }
        });

        id = getIntent().getIntExtra("id", 0);
        contractType = getIntent().getIntExtra("contractType", 1);

        setHistorySelected();

        binding.refreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                displayLoadingPopup();
                historyPage = 1;
                if (contractType == 2) {
                    mPresenter.getOrderHistory_constractForBi(getToken(), id + "", historyPage + "", pageSize + "");
                } else {
                    mPresenter.getOrderHistory_constract(getToken(), id + "", historyPage + "", pageSize + "");
                }
                if (adapter != null) {
                    adapter.setEnableLoadMore(false);
                    adapter.loadMoreEnd(false);
                    adapter.notifyDataSetChanged();
                }
            }
        });
    }

    // 单独的方法处理筛选点击
    private void onFilterClick() {
        // 在这里实现筛选逻辑
        // 例如显示筛选对话框等
        WonderfulToastUtils.showToast("筛选功能");
    }

    // 单独的方法处理当前委托点击
    private void onCurrentTrustClick() {
        // 在这里实现当前委托点击逻辑
        WonderfulToastUtils.showToast("当前委托");
        setCurrentSelected();
    }

    private void loadMore() {
        displayLoadingPopup();
        binding.refreshLayout.setEnabled(false);
        historyPage = historyPage + 1;
        if (contractType == 2) {
            mPresenter.getOrderHistory_constractForBi(getToken(), id + "", historyPage + "", pageSize + "");
        } else {
            mPresenter.getOrderHistory_constract(getToken(), id + "", historyPage + "", pageSize + "");
        }
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }

    @Override
    protected void loadData() {

    }

    private void setHistorySelected() {
        historyPage = 1;
        binding.tvTitleHistoryTrust.setSelected(true);
        binding.historyTrustUnderline.setVisibility(View.VISIBLE);
        isCurrent = false;
        if (contractType == 2) {
            mPresenter.getOrderHistory_constractForBi(getToken(), id + "", historyPage + "", pageSize + "");
        } else {
            mPresenter.getOrderHistory_constract(getToken(), id + "", historyPage + "", pageSize + "");
        }
    }

    private void setCurrentSelected() {
        currentPage = 1;
        binding.tvTitleHistoryTrust.setSelected(false);
        binding.historyTrustUnderline.setVisibility(View.GONE);
        isCurrent = true;
        WonderfulLogUtils.logi("miao", "444");
    }

    @Override
    public void errorMes(int e, String meg) {
        hideLoadingPopup();
        if (binding.refreshLayout == null) {
            return;
        }
        binding.refreshLayout.setEnabled(true);
        binding.refreshLayout.setRefreshing(false);
    }

    @Override
    public void onDataNotAvailable(int code, String message) {
        hideLoadingPopup();
        if (binding.refreshLayout == null) {
            return;
        }
        binding.refreshLayout.setEnabled(true);
        binding.refreshLayout.setRefreshing(false);
        if (code == 4000) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.unknown_error));
        }
    }

    @Override
    public void getHistorySuccess(List<EntrustHistory> entrustHistories) {
    }

    @Override
    public void getHistoryConstractSuccess(List<EntrustHistory_constract.ContentBean> success) {
        hideLoadingPopup();
        if (binding.refreshLayout == null) {
            return;
        }
        binding.refreshLayout.setEnabled(true);
        binding.refreshLayout.setRefreshing(false);
        if (success == null || success.size() == 0) {
            if (historyPage == 1) {
                binding.tvNoData.setVisibility(View.VISIBLE);
                binding.rvAds.setVisibility(View.GONE);
            }
            return;
        }
        setListData(success);
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    public void setListData(List<EntrustHistory_constract.ContentBean> list) {
        if (list != null && list.size() > 0) {
            binding.refreshLayout.setVisibility(View.VISIBLE);
            binding.rvAds.setVisibility(View.VISIBLE);
            binding.tvNoData.setVisibility(View.GONE);
            if (historyPage == 1) {
                entrustHistories.clear();
                adapter = new TrustAdapterHistory_constract(entrustHistories, false);
                binding.rvAds.setLayoutManager(new LinearLayoutManager(TrustListConstractActivity.this));
                binding.rvAds.setAdapter(adapter);
                adapter.setEnableLoadMore(true);
                adapter.loadMoreEnd(false);
            }
            entrustHistories.addAll(list);
            adapter.notifyDataSetChanged();
            adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                    TrustlistconstractdataActivity.show(TrustListConstractActivity.this, entrustHistories.get(position));
                }
            });
            if (list.size() < pageSize) {
                Log.i("Trust", "PageSize大于listsize");
                adapter.setEnableLoadMore(false);
                adapter.loadMoreEnd(true);
            } else {
                adapter.setEnableLoadMore(true);
                adapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
                    @Override
                    public void onLoadMoreRequested() {
                        loadMore();
                    }
                }, binding.rvAds);
            }
            adapter.disableLoadMoreIfNotFullPage();
        } else {
            if (currentPage == 1) {
                binding.tvNoData.setVisibility(View.VISIBLE);
                binding.rvAds.setVisibility(View.GONE);
            }
            if (historyPage == 1) {
                binding.tvNoData.setVisibility(View.VISIBLE);
                binding.rvAds.setVisibility(View.GONE);
            }
        }
    }

    /**
     * 取消委托成功的返回
     */
    @Override
    public void getCancelSuccess(String success) {
        WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.text_cancel_success));
        setCurrentSelected();
    }

    @Override
    public void getCurrentSuccess(List<EntrustHistory> entrust) {

    }
}