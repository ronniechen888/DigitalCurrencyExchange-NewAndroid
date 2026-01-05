package com.bizzan.ui.login;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;
import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityLoginNewBinding;
import com.bizzan.entity.Country;
import com.bizzan.ui.country.CountryActivity;
import com.bizzan.widget.FragmentPagerAdapter;
import java.util.ArrayList;
import java.util.List;

public class NewLoginActivity extends BaseActivity {

   public static final int RETURN_LOGIN = 0;

   private ActivityLoginNewBinding binding;
   private FragmentPagerAdapter mAdapter;
   private List<Fragment> mFragments = new ArrayList<>();
   private List<String> mTitles = new ArrayList<>();

   private int seletedPosition = 0;

   private EmailLoginFragment emailLoginFragment;
   private PhoneLoginFragment phoneLoginFragment;

   public static void actionStart(Context context) {
      Intent intent = new Intent(context, NewLoginActivity.class);
      context.startActivity(intent);
   }

   @Override
   protected int getActivityLayoutId() {
      return R.layout.activity_login_new;
   }

   @Override
   protected void initViews(Bundle savedInstanceState) {
      binding = ActivityLoginNewBinding.inflate(getLayoutInflater());
      setContentView(binding.getRoot());

      mTitles.add("");
      mTitles.add("");
      emailLoginFragment = EmailLoginFragment.getInstance();
      phoneLoginFragment = PhoneLoginFragment.getInstance();
      mFragments.add(emailLoginFragment);
      mFragments.add(phoneLoginFragment);
      setTitleStatus();
      mAdapter = new FragmentPagerAdapter(getSupportFragmentManager(), mFragments, mTitles);
      binding.vpPager.setAdapter(mAdapter);

      binding.vpPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
         @Override
         public void onPageScrolled(int i, float v, int i1) {

         }

         @Override
         public void onPageSelected(int i) {
            seletedPosition = i;
            setTitleStatus();
         }

         @Override
         public void onPageScrollStateChanged(int i) {

         }
      });

      // 设置点击监听器
      binding.tvEmail.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View v) {
            if (seletedPosition == 0) {
               return;
            }
            binding.vpPager.setCurrentItem(0);
         }
      });

      binding.tvPhone.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View v) {
            if (seletedPosition == 1) {
               return;
            }
            binding.vpPager.setCurrentItem(1);
         }
      });
   }

   private void setTitleStatus(){
      switch (seletedPosition){
         case 0:
            binding.tvEmail.setTextColor(getResources().getColor(R.color.color_20));
            binding.tvEmail.setBackgroundResource(R.drawable.shape_primary_backdark);
            binding.tvPhone.setTextColor(getResources().getColor(R.color.color_a0a0a0));
            binding.tvPhone.setBackgroundResource(R.drawable.shape_primary_back_normal);
            break;
         case 1:
            binding.tvEmail.setTextColor(getResources().getColor(R.color.color_a0a0a0));
            binding.tvEmail.setBackgroundResource(R.drawable.shape_primary_back_normal);
            binding.tvPhone.setTextColor(getResources().getColor(R.color.color_20));
            binding.tvPhone.setBackgroundResource(R.drawable.shape_primary_backdark);
            break;
      }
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
   protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
      super.onActivityResult(requestCode, resultCode, data);
      if (requestCode == CountryActivity.RETURN_COUNTRY && resultCode == RESULT_OK){
         Country country = (Country) data.getSerializableExtra("country");
         if (phoneLoginFragment != null){
            phoneLoginFragment.setCountryInfo(country);
         }
      }
   }

   @Override
   protected void onDestroy() {
      super.onDestroy();
      if (binding != null) {
         binding = null;
      }
   }
}