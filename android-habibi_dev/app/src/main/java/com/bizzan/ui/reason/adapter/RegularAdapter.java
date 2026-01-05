package com.bizzan.ui.reason.adapter;

import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.ui.reason.model.RegularBean;
import com.bizzan.utils.BigDecimalUtil;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.math.BigDecimal;
import java.util.List;

public class RegularAdapter extends BaseQuickAdapter<RegularBean, BaseViewHolder> {
   public RegularAdapter(int layoutResId, @Nullable List<RegularBean> data) {
      super(layoutResId, data);
   }

   @Override
   protected void convert(BaseViewHolder helper, RegularBean item) {
      helper.addOnClickListener(R.id.tv_shen_qing);

      helper.setText(R.id.tv_regular_name,item.getCoinUnit());
      if (!TextUtils.isEmpty(item.getRate())){
         String multiply = BigDecimalUtil.multiply(new BigDecimal(item.getRate()), new BigDecimal("100"), 0).toPlainString();
         helper.setText(R.id.tv_rate,multiply+"%");
      }else {
         helper.setText(R.id.tv_rate,"-");
      }
      helper.setText(R.id.tv_cycle,item.getDuration());

   }
}