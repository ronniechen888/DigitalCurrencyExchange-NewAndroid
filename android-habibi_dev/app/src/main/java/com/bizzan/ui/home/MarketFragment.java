package com.bizzan.ui.home;

import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import com.bizzan.R;
import com.bizzan.adapter.PagerAdapter;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseFragment;
import com.bizzan.base.BaseTransFragment;
import com.bizzan.databinding.FragmentMarketBinding;
import com.bizzan.entity.Coin;
import com.bizzan.entity.Currency;
import com.bizzan.entity.Favorite;
import com.bizzan.utils.WonderfulCodeUtils;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Administrator on 2024/11/24.
 */

public class MarketFragment extends BaseTransFragment implements MainContract.MarketView{
    public static final String TAG = MarketFragment.class.getSimpleName();

    private FragmentMarketBinding binding;
    private MainContract.MarketPresenter presenter;
    private List<Coin> coins = new ArrayList<>();
    private List<Currency> favorites = new ArrayList<>();
    // 加载框
    private PopupWindow loadingPopup;
    private List<String> tabs = new ArrayList<>();
    private List<BaseFragment> fragments = new ArrayList<>();
    private MarketTwoFragment marketTwoFragment;
    private MarketOneFragment marketOneFragment;
    private PagerAdapter pagerAdapter;

    public static List<Favorite> mFavorte = new ArrayList<>();
    private List<Currency> currencyListAll = new ArrayList<>();
    private List<Currency> favorteList = new ArrayList<>();


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_market;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentMarketBinding.bind(rootView);

        initLoadingPopup();
        initTabPager();
    }


    private void initTabPager() {
        tabs.add(getString(R.string.favorites));
        tabs.add(getString(R.string.spot_account));
        marketOneFragment = MarketOneFragment.getInstance();
        marketTwoFragment = MarketTwoFragment.getInstance();
        fragments.add(marketOneFragment);
        fragments.add(marketTwoFragment);
        pagerAdapter = new PagerAdapter(getActivity().getSupportFragmentManager(), fragments, tabs);
        binding.marketPager.setAdapter(pagerAdapter);
        binding.tab.setTabMode(TabLayout.MODE_FIXED);
        binding.tab.setupWithViewPager(binding.marketPager);
        binding.marketPager.setCurrentItem(1);
    }
    /**
     * 初始化加载dialog
     */
    private void initLoadingPopup() {
        View loadingView = getLayoutInflater().inflate(R.layout.pop_loading, null);
        loadingPopup = new PopupWindow(loadingView, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        loadingPopup.setFocusable(true);
        loadingPopup.setClippingEnabled(false);
        loadingPopup.setBackgroundDrawable(new ColorDrawable());
    }

    /**
     * 显示加载框
     */
    @Override
    public void displayLoadingPopup() {
        loadingPopup.showAtLocation(getActivity().getWindow().getDecorView(), Gravity.CENTER, 0, 0);
    }

    @Override
    public void setPresenter(MainContract.MarketPresenter presenter) {
        this.presenter = presenter;
    }
    /**
     * 隐藏加载框
     */
    @Override
    public void hideLoadingPopup() {
        if (loadingPopup != null) {
            loadingPopup.dismiss();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    protected String getmTag() {
        return TAG;
    }

    @Override
    protected void obtainData() {
    }

    @Override
    protected void fillWidget() {
        initRvContent();
    }


    private void initRvContent() {

    }

    @Override
    protected void loadData() {
        notifyData();
        presenter.allCurrency();
        if (MyApplication.getApp().isLogin()) {
            //presenter.myWallet(getmActivity().getToken());
            presenter.find(getmActivity().getToken());
        }
    }

    @Override
    public void myWalletSuccess(List<Coin> obj) {
        if (obj == null) return;
        this.coins.clear();
        this.coins.addAll(obj);
        //todo 数据加载完成
    }


    @Override
    public void myWalletFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void findSuccess(List<Favorite> obj) {
        mFavorte.clear();
        mFavorte.addAll(obj);
        setFavorite();
    }

    @Override
    public void findFail(Integer code, String toastMessage) {

    }

    @Override
    public void allCurrencySuccess(List<Currency> obj) {
        if (obj == null || obj.size() == 0) return;
        this.currencyListAll.clear();
        this.currencyListAll.addAll(obj);
        setFavorite();
    }

    @Override
    public void allCurrencyFail(Integer code, String toastMessage) {

    }

    private void setFavorite(){
        favorteList.clear();
        for (Currency currency : currencyListAll) {
            currency.setCollect(false);
        }
        for (Currency currency : currencyListAll) {
            for (Favorite favorite : mFavorte) {
                if (favorite.getSymbol().equals(currency.getSymbol())) {
                    currency.setCollect(true);
//                    Log.d("jiejie", "我的收藏collect  " + currency.getSymbol());
                    favorteList.add(currency);
                }
            }
        }
        if (null !=marketOneFragment) marketOneFragment.initData(favorteList);
    }


    public void notifyData() {
        if (pagerAdapter != null) {
            pagerAdapter.notifyDataSetChanged();
        }

    }

    // 核心时间参数
    private long lastUpdateTime = 0L;
    private long timeThreshold = 3000L; // 时间阈值，单位毫秒

    public void tcpNotify() {
        // 时间差大于阈值，立即刷新
        long currentTime = System.currentTimeMillis();
        long timeDiff = currentTime - lastUpdateTime;
        if (timeDiff >= timeThreshold) {
            if (pagerAdapter != null) {
                pagerAdapter.notifyDataSetChanged();
            }
            lastUpdateTime = System.currentTimeMillis(); // 更新最后刷新时间
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView called");
        // 停止所有动画和清理资源
        if (binding != null) {
            binding = null; // 重要：防止内存泄漏
        }
        hideLoadingPopup();
    }

    @Override
    public void onStart() {
        super.onStart();
        hideLoadingPopup();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        Log.d(TAG, "onHiddenChanged: hidden = " + hidden + ", view = " + (getView() != null));

        // 重要：检查 View 是否已经创建
        if (getView() == null || binding == null) {
            Log.w(TAG, "onHiddenChanged called before view creation, skipping...");
        }

    }

}