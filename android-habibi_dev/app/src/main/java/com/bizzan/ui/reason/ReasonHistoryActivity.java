package com.bizzan.ui.reason;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;

import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.widget.FragmentPagerAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.databinding.ActivityResonHistoryBinding; // 添加 ViewBinding 导入

import java.util.ArrayList;
import java.util.List;

/**
 * 理财-历史记录--已完成的订单
 */
public class ReasonHistoryActivity extends BaseActivity {

   private ActivityResonHistoryBinding binding;

   private FragmentPagerAdapter mAdapter;
   private List<Fragment> mFragments = new ArrayList<>();
   private List<String> mTitles = new ArrayList<>();

   public static void actionStart(Context context) {
      Intent intent = new Intent(context, ReasonHistoryActivity.class);
      context.startActivity(intent);
   }

   @Override
   protected int getActivityLayoutId() {
      return R.layout.activity_reson_history;
   }

   @Override
   protected void initViews(Bundle savedInstanceState) {
      // 初始化 ViewBinding
      binding = ActivityResonHistoryBinding.inflate(getLayoutInflater());
      setContentView(binding.getRoot());

      // 设置点击监听器
      binding.ibBack.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View v) {
            finish();
         }
      });

      mTitles.add(getResources().getString(R.string.string_title_ding_qi));
      mTitles.add(getResources().getString(R.string.string_title_ding_tou));
      mFragments.add(RegularHistoryFragment.getInstance());
      mFragments.add(FixedVoteHistoryFragment.getInstance());

      mAdapter = new FragmentPagerAdapter(getSupportFragmentManager(), mFragments, mTitles);
      binding.vpPager.setAdapter(mAdapter);
      binding.tab.setupWithViewPager(binding.vpPager);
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
   protected void initImmersionBar() {
      super.initImmersionBar();
      if (!isSetTitle) {
         ImmersionBar.setTitleBar(this, binding.llTitle);
         isSetTitle = true;
      }
   }

   @Override
   protected void onDestroy() {
      super.onDestroy();
      // 清理 ViewBinding 引用
      binding = null;
   }
}