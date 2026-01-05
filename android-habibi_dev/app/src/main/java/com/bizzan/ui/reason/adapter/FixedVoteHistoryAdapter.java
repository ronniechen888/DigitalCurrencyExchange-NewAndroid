package com.bizzan.ui.reason.adapter;


import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.ui.reason.model.FixedVoteHistoryBean;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.math.BigDecimal;
import java.util.List;

public class FixedVoteHistoryAdapter extends BaseQuickAdapter<FixedVoteHistoryBean, BaseViewHolder> {
   public FixedVoteHistoryAdapter(int layoutResId, @Nullable List<FixedVoteHistoryBean> data) {
      super(layoutResId, data);
   }

   @Override
   protected void convert(BaseViewHolder helper, FixedVoteHistoryBean item) {

      helper.setText(R.id.tv_start_time,item.getInvestTime());
      helper.setText(R.id.tv_coin_name,item.getCoinUnit());
      helper.setText(R.id.tv_tou_num,item.getBaseNum()+" "+item.getBaseUnit());
      helper.setText(R.id.tv_chiyou_num,item.getNum());
      helper.setText(R.id.tv_rate,new BigDecimal(item.getFee()).toPlainString() +" "+item.getCoinUnit());

      if (item.getStatus()==0){
         helper.setText(R.id.tv_status,mContext.getResources().getString(R.string.success));
      }else {
         helper.setText(R.id.tv_status,mContext.getResources().getString(R.string.fail));
      }
   }
}