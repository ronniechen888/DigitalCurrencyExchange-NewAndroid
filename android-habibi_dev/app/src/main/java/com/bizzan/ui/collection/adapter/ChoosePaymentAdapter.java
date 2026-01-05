package com.bizzan.ui.collection.adapter;


import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.ui.collection.model.ChoosePaymentBean;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

public class ChoosePaymentAdapter extends BaseQuickAdapter<ChoosePaymentBean, BaseViewHolder> {

   public ChoosePaymentAdapter(@LayoutRes int layoutResId, @Nullable List<ChoosePaymentBean> data) {
      super(layoutResId, data);
   }

   @Override
   protected void convert(BaseViewHolder helper, ChoosePaymentBean item) {
      helper.setText(R.id.tv_type,item.getCode());

   }
}
