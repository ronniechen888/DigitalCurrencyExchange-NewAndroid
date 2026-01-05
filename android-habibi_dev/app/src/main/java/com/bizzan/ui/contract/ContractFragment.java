package com.bizzan.ui.contract;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.viewpager.widget.ViewPager;

import com.bizzan.R;
import com.bizzan.adapter.PagerAdapter;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseNestingTransFragment;
import com.bizzan.base.BaseTransFragment;
import com.bizzan.customview.intercept.WonderfulViewPager;
import com.bizzan.entity.Currency;
import com.bizzan.entity.OptionBean;
import com.bizzan.ui.home.BTCMarketFragment;
import com.bizzan.ui.home.ETHMarketFragment;
import com.bizzan.ui.home.FavoriteFragment;
import com.bizzan.ui.home.MainActivity;
import com.bizzan.ui.home.MainContract;
import com.bizzan.ui.home.MarketBaseFragment;
import com.bizzan.ui.home.USDTMarketFragment;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.ui.option.OptionActivityKt;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulMathUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.bizzan.databinding.FragmentContractNewBinding;
import com.gyf.immersionbar.ImmersionBar;

public class ContractFragment extends BaseNestingTransFragment implements MainContract.SixView{

   public static final String TAG = ContractFragment.class.getSimpleName();

   private MainContract.SixPresenter presenter;


   private FragmentContractNewBinding binding;
   private String[] tabs;

   private UFragment uFragment;
   private BiFragment biFragment;
   private QiQuanFragment qiQuanFragment;

   private List<OptionBean.DataBean>  qiQuanList = new ArrayList<>();
   private List<Currency>  uList = new ArrayList<>();
   private List<Currency>  biList = new ArrayList<>();

   private int seletedPosition = 0;

   @Override
   protected int getLayoutId() {
      return R.layout.fragment_contract_new;
   }

   @Override
   protected void initViews(Bundle savedInstanceState) {
      // 初始化 ViewBinding
      binding = FragmentContractNewBinding.bind(rootView);

      // 获取数组资源
      tabs = getResources().getStringArray(R.array.contract_top_tab);

      if (savedInstanceState != null) recoveryFragments();
      binding.vpPager.setOffscreenPageLimit(2);
      List<String> tabs = Arrays.asList(this.tabs);
      binding.vpPager.setAdapter(new PagerAdapter(getChildFragmentManager(), fragments, tabs));
      binding.tab.setupWithViewPager(binding.vpPager, true);
      binding.tab.getTabAt(0).select();

      binding.vpPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
         @Override
         public void onPageScrolled(int i, float v, int i1) {

         }

         @Override
         public void onPageSelected(int position) {
            seletedPosition = position;
         }

         @Override
         public void onPageScrollStateChanged(int i) {

         }
      });

      binding.tvTitleOption.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View view) {
            if (!MyApplication.getApp().isLogin()) {
               NewLoginActivity.actionStart(getmActivity());
               return;
            }
            OptionActivityKt.goOptionActivity(getmActivity());
         }
      });
   }

   @Override
   protected void obtainData() {

   }

   @Override
   protected void fillWidget() {

   }

   @Override
   protected void loadData() {
       if (null==qiQuanFragment)
           return;
       qiQuanFragment.setCurrencyInfo(qiQuanList);
   }

   @Override
   protected void addFragments() {
      int type = MarketBaseFragment.MarketOperateCallback.TYPE_TO_KLINE;
      if (uFragment == null) fragments.add(uFragment = UFragment.getInstance(type,uList));
      if (biFragment == null) fragments.add(biFragment = BiFragment.getInstance(type,biList));
      if (qiQuanFragment == null) fragments.add(qiQuanFragment = QiQuanFragment.getInstance(type,qiQuanList));
   }

   @Override
   protected void recoveryFragments() {
      uFragment = (UFragment) getChildFragmentManager().findFragmentByTag(makeFragmentName(binding.vpPager.getId(), 0));
      biFragment = (BiFragment) getChildFragmentManager().findFragmentByTag(makeFragmentName(binding.vpPager.getId(), 1));
      qiQuanFragment = (QiQuanFragment) getChildFragmentManager().findFragmentByTag(makeFragmentName(binding.vpPager.getId(), 2));

      fragments.add(uFragment);
      fragments.add(biFragment);
      fragments.add(qiQuanFragment);
   }

   public void tcpNotify() {

      uFragment.tcpNotify();
      biFragment.tcpNotify();
   }

   // K线页面跳转
   public void showPageFragment(String symbol, int pageNo) {
      switch (seletedPosition){
         case 0:
            if (uFragment!=null){
               uFragment.showPageFragment(symbol,pageNo);
            }
            break;
         case 1:
            if (biFragment!=null){
               biFragment.showPageFragment(symbol,pageNo);
            }
            break;
         default:
            break;
      }
   }

   /**
    * 初始化u本位合约
    * @param currencies
    */
   public void setCurrencyInfoForU(List<Currency> currencies) {
      uList.clear();
      uList.addAll(currencies);
      //其实这个没什么卵用
       if (null==uFragment)
           return;
      uFragment.setCurrencyInfo(currencies);
   }

   /**
    * 初始化币币合约数据
    * @param currencies
    */
   public void setCurrencyInfoForBi(List<Currency> currencies) {
      biList.clear();
      biList.addAll(currencies);
      //其实这个没什么卵用
      biFragment.setCurrencyInfo(currencies);
   }

   /**
    * 初始化期权合约数据
    * @param dataBeans
    */
   public void setQiquanCurrencyInfo(List<OptionBean.DataBean> dataBeans){
      qiQuanList.clear();
      qiQuanList.addAll(dataBeans);
      //其实这个没什么卵用
       if (null!= qiQuanFragment){
           qiQuanFragment.setCurrencyInfo(dataBeans);
       }
   }

   /**
    * 这个是从主界面(左滑动栏目)来的，表示选择了某个币种
    */
   public void resetSymbol(Currency currency) {
       if (null==uFragment)
           return;
      uFragment.resetSymbol(currency);
   }

   public void resetSymbolForBi(Currency currency) {
      biFragment.resetSymbol(currency);
   }

   public void resetQiQuanSymbol(OptionBean.DataBean optionBean) {
       if (null==qiQuanFragment)
           return;
       qiQuanFragment.resetSymbol(optionBean);
   }

   @Override
   protected String getmTag() {
      return TAG;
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
   public void setPresenter(MainContract.SixPresenter presenter) {
      this.presenter = presenter;
   }

   // 添加清理资源的方法
   @Override
   public void onDestroyView() {
      super.onDestroyView();
      binding = null;
   }
}