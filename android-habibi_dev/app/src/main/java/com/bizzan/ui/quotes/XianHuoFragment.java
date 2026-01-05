package com.bizzan.ui.quotes;

import android.os.Bundle;

import com.bizzan.R;
import com.bizzan.databinding.FragmentXianHuoBinding;
import com.bizzan.adapter.PagerAdapter;
import com.bizzan.base.BaseNestingTransFragment;
import com.bizzan.customview.intercept.WonderfulViewPager;
import com.bizzan.entity.Currency;
import com.bizzan.ui.home.BTCMarketFragment;
import com.bizzan.ui.home.ETHMarketFragment;
import com.bizzan.ui.home.MainContract;
import com.bizzan.ui.home.MarketBaseFragment;
import com.bizzan.ui.home.TwoFragment;
import com.bizzan.ui.home.USDTMarketFragment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class XianHuoFragment extends BaseNestingTransFragment implements MainContract.TwoView {

   public static final String TAG = TwoFragment.class.getSimpleName();
   private FragmentXianHuoBinding binding;
   private MainContract.TwoPresenter presenter;

   private List<Currency> baseUsdt = new ArrayList<>();
   private List<Currency> baseBtc = new ArrayList<>();
   private List<Currency> baseEth = new ArrayList<>();

   private USDTMarketFragment usdtMarketFragment;
   private BTCMarketFragment btcMarketFragment;
   private ETHMarketFragment ethMarketFragment;

   public static XianHuoFragment getInstance(int type) {
      XianHuoFragment xianHuoFragment = new XianHuoFragment();
      Bundle bundle = new Bundle();
      bundle.putInt("type", type);
      xianHuoFragment.setArguments(bundle);
      return xianHuoFragment;
   }

   @Override
   protected int getLayoutId() {
      return R.layout.fragment_xian_huo;
   }

   @Override
   protected void initViews(Bundle savedInstanceState) {
      binding = FragmentXianHuoBinding.bind(rootView);

      if (savedInstanceState != null) recoveryFragments();
      binding.vpPager.setOffscreenPageLimit(2);
      List<String> tabs = Arrays.asList(getResources().getStringArray(R.array.home_two_top_tab_two));
      binding.vpPager.setAdapter(new PagerAdapter(getChildFragmentManager(), fragments, tabs));
      binding.tab.setupWithViewPager(binding.vpPager, true);
      binding.tab.getTabAt(0).select();
   }

   @Override
   protected void obtainData() {

   }

   @Override
   protected void fillWidget() {

   }

   @Override
   protected void loadData() {
      usdtMarketFragment.dataLoaded(baseUsdt);
      btcMarketFragment.dataLoaded(baseBtc);
      ethMarketFragment.dataLoaded(baseEth);
   }

   @Override
   protected void addFragments() {
      int type = MarketBaseFragment.MarketOperateCallback.TYPE_TO_KLINE;
      if (usdtMarketFragment == null) fragments.add(usdtMarketFragment = USDTMarketFragment.getInstance(type));
      if (btcMarketFragment == null) fragments.add(btcMarketFragment = BTCMarketFragment.getInstance(type));
      if (ethMarketFragment == null) fragments.add(ethMarketFragment = ETHMarketFragment.getInstance(type));
   }

   @Override
   protected void recoveryFragments() {
      usdtMarketFragment = (USDTMarketFragment) getChildFragmentManager().findFragmentByTag(makeFragmentName(binding.vpPager.getId(), 0));
      btcMarketFragment = (BTCMarketFragment) getChildFragmentManager().findFragmentByTag(makeFragmentName(binding.vpPager.getId(), 1));
      ethMarketFragment = (ETHMarketFragment) getChildFragmentManager().findFragmentByTag(makeFragmentName(binding.vpPager.getId(), 2));

      fragments.add(usdtMarketFragment);
      fragments.add(btcMarketFragment);
      fragments.add(ethMarketFragment);
   }

   public void dataLoaded(final List<Currency> baseUsdt, final List<Currency> baseBtc, final List<Currency> baseEth) {
      this.baseUsdt.clear();
      this.baseUsdt.addAll(baseUsdt);

      this.baseBtc.clear();
      this.baseBtc.addAll(baseBtc);

      this.baseEth.clear();
      this.baseEth.addAll(baseEth);

      try {
         usdtMarketFragment.dataLoaded(baseUsdt);
         btcMarketFragment.dataLoaded(baseBtc);
         ethMarketFragment.dataLoaded(baseEth);
      } catch (NullPointerException ex) {
         //do nothing
      }
   }

   @Override
   protected String getmTag() {
      return TAG;
   }

   @Override
   public void setPresenter(MainContract.TwoPresenter presenter) {
      this.presenter = presenter;
   }

   public void tcpNotify() {
      usdtMarketFragment.tcpNotify();
      btcMarketFragment.tcpNotify();
      ethMarketFragment.tcpNotify();
   }

   public void isChange(boolean isLoad) {
      usdtMarketFragment.isChange(isLoad);
      btcMarketFragment.isChange(isLoad);
   }
}