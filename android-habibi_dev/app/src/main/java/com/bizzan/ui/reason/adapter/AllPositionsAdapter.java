package com.bizzan.ui.reason.adapter;

import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.ui.reason.model.AllPositionsBean;
import com.bizzan.utils.BigDecimalUtil;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.math.BigDecimal;
import java.util.List;

public class AllPositionsAdapter extends BaseQuickAdapter<AllPositionsBean, BaseViewHolder> {
   public AllPositionsAdapter(int layoutResId, @Nullable List<AllPositionsBean> data) {
      super(layoutResId, data);
   }

   @Override
   protected void convert(BaseViewHolder helper, AllPositionsBean item) {
      helper.setText(R.id.tv_name,item.getCoinUnit()+" "+mContext.getResources().getString(R.string.string_title_ding_qi));
      if (!TextUtils.isEmpty(item.getRate())){
         String multiply = BigDecimalUtil.multiply(new BigDecimal(item.getRate()), new BigDecimal("100"), 0).toPlainString();
         helper.setText(R.id.tv_nian_hua,multiply+"%");
      }else {
         helper.setText(R.id.tv_nian_hua,"-");
      }

      helper.setText(R.id.tv_num,item.getNum()+" "+item.getCoinUnit());
      helper.setText(R.id.tv_yuji_shouyi,item.getEarnNum()+" "+item.getCoinUnit());

   }
}