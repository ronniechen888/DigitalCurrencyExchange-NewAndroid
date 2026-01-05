package com.bizzan.ui.reason.adapter;


import androidx.annotation.Nullable;

import com.bizzan.R;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

public class MyFixedVoteAdapter  extends BaseQuickAdapter<String, BaseViewHolder> {
   public MyFixedVoteAdapter(int layoutResId, @Nullable List<String> data) {
      super(layoutResId, data);
   }

   @Override
   protected void convert(BaseViewHolder helper, String item) {

   }
}
