package com.bizzan.adapter;

import android.text.TextUtils;
import android.widget.ImageView;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.entity.Coin;
import com.bizzan.entity.PromotionRecord;
import com.bizzan.utils.WonderfulMathUtils;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.math.BigDecimal;
import java.util.List;


public class MyReferralAdapter extends BaseQuickAdapter<PromotionRecord, BaseViewHolder> {
    public MyReferralAdapter(@LayoutRes int layoutResId, @Nullable List<PromotionRecord> data) {
        super(layoutResId, data);

    }
    @Override
    protected void convert(final BaseViewHolder helper, PromotionRecord item) {
        String userName = item.getUsername();
        String userF = !TextUtils.isEmpty(userName)?userName.substring(0,1):"";
        helper.setText(R.id.tvUserFirst, userF);
        helper.setText(R.id.itemUserName, userName);
        helper.setText(R.id.itemDate, item.getCreateTime());
        helper.setText(R.id.itemStatus, item.getRealNameStatus());

    }


}
