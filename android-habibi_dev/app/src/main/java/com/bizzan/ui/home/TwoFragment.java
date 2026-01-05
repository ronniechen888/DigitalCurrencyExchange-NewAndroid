package com.bizzan.ui.home;

import android.os.Bundle;
import android.view.View;

import com.bizzan.ui.quotes.BiQuotesFragment;
import com.bizzan.ui.quotes.UQuotesFragment;
import com.bizzan.ui.quotes.XianHuoFragment;
import com.bizzan.R;
import com.bizzan.databinding.FragmentTwoBinding;
import com.bizzan.adapter.PagerAdapter;
import com.bizzan.base.BaseNestingTransFragment;
import com.bizzan.entity.Currency;
import com.bizzan.customview.intercept.WonderfulViewPager;
import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Created by Administrator on 2018/1/29.
 */

public class TwoFragment extends BaseNestingTransFragment implements MainContract.TwoView {
    public static final String TAG = TwoFragment.class.getSimpleName();

    private FragmentTwoBinding binding;

    private List<Currency> baseUsdt = new ArrayList<>();
    private List<Currency> baseBtc = new ArrayList<>();
    private List<Currency> baseEth = new ArrayList<>();
    private List<Currency> favoriteCoin = new ArrayList<>();

    private List<Currency> uBenWeiList = new ArrayList<>();
    private List<Currency> biBenWeiList = new ArrayList<>();

    private FavoriteFragment favoriteFragment;
    private XianHuoFragment xianHuoFragment;
    private UQuotesFragment uQuotesFragment;
    private BiQuotesFragment biQuotesFragment;

    private MainContract.TwoPresenter presenter;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_two;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentTwoBinding.bind(rootView);

        if (savedInstanceState != null) recoveryFragments();
        binding.vpPager.setOffscreenPageLimit(3);
        List<String> tabs = Arrays.asList(getResources().getStringArray(R.array.home_two_top_tab_new));
        binding.vpPager.setAdapter(new PagerAdapter(getChildFragmentManager(), fragments, tabs));
        binding.tab.setupWithViewPager(binding.vpPager, true);
        binding.tab.getTabAt(0).select();
        binding.ibMessage.setOnClickListener(view -> changeLoad(isLoad));
    }

    private boolean isLoad = false;

    private void changeLoad(boolean isLoads){
        isLoad = !isLoads;
        if(favoriteFragment != null) favoriteFragment.isChange(isLoad);
        if(xianHuoFragment != null) xianHuoFragment.isChange(isLoad);
        if(uQuotesFragment != null) uQuotesFragment.isChange(isLoad);
        if(biQuotesFragment != null) biQuotesFragment.isChange(isLoad);
    }

    @Override
    protected void addFragments() {
        int type = MarketBaseFragment.MarketOperateCallback.TYPE_SWITCH_SYMBOL;
        if (favoriteFragment == null) fragments.add(favoriteFragment = FavoriteFragment.getInstance(type));
        if (xianHuoFragment == null) fragments.add(xianHuoFragment = XianHuoFragment.getInstance(type));
        if (uQuotesFragment == null) fragments.add(uQuotesFragment = UQuotesFragment.getInstance(type));
        if (biQuotesFragment == null) fragments.add(biQuotesFragment = BiQuotesFragment.getInstance(type));
    }

    @Override
    protected void recoveryFragments() {
        favoriteFragment = (FavoriteFragment) getChildFragmentManager().findFragmentByTag(makeFragmentName(binding.vpPager.getId(), 0));
        xianHuoFragment = (XianHuoFragment) getChildFragmentManager().findFragmentByTag(makeFragmentName(binding.vpPager.getId(), 1));
        uQuotesFragment = (UQuotesFragment) getChildFragmentManager().findFragmentByTag(makeFragmentName(binding.vpPager.getId(), 1));
        biQuotesFragment = (BiQuotesFragment) getChildFragmentManager().findFragmentByTag(makeFragmentName(binding.vpPager.getId(), 1));
        fragments.add(favoriteFragment);
        fragments.add(xianHuoFragment);
        fragments.add(uQuotesFragment);
        fragments.add(biQuotesFragment);
    }

    @Override
    protected void obtainData() {
    }

    @Override
    protected void fillWidget() {
    }

    @Override
    protected void loadData() {
        favoriteFragment.dataLoaded(favoriteCoin);
        xianHuoFragment.dataLoaded(baseUsdt,baseBtc,baseEth);
        uQuotesFragment.dataLoaded(uBenWeiList);
        biQuotesFragment.dataLoaded(uBenWeiList);
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(getActivity(), binding.llTitle);
            isSetTitle = true;
        }
    }

    @Override
    public void setPresenter(MainContract.TwoPresenter presenter) {
        this.presenter = presenter;
    }

    public void dataLoaded(final List<Currency> baseUsdt, final List<Currency> baseBtc, final List<Currency> baseEth, final List<Currency> favoriteCoin) {
        this.baseUsdt.clear();
        this.baseUsdt.addAll(baseUsdt);

        this.baseBtc.clear();
        this.baseBtc.addAll(baseBtc);

        this.baseEth.clear();
        this.baseEth.addAll(baseEth);

        this.favoriteCoin.clear();
        this.favoriteCoin.addAll(favoriteCoin);

        try {
            favoriteFragment.dataLoaded(this.favoriteCoin);
        }catch (Exception e){}
        try {
            xianHuoFragment.dataLoaded(this.baseUsdt,this.baseBtc,this.baseEth);

        } catch (NullPointerException ex) {
            //do nothing
        }
    }

    public void dataLoadedForU(final List<Currency> uBenWeiList){
        this.uBenWeiList.clear();
        this.uBenWeiList.addAll(uBenWeiList);
        try {
            uQuotesFragment.dataLoaded(this.uBenWeiList);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public void dataLoadedForBi(final List<Currency> uBenWeiList){
        this.biBenWeiList.clear();
        this.biBenWeiList.addAll(uBenWeiList);
        try {
            biQuotesFragment.dataLoaded(this.biBenWeiList);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    protected String getmTag() {
        return TAG;
    }

    public void tcpNotify() {
        favoriteFragment.tcpNotify();
        xianHuoFragment.tcpNotify();
        uQuotesFragment.tcpNotify();
        biQuotesFragment.tcpNotify();
    }
}