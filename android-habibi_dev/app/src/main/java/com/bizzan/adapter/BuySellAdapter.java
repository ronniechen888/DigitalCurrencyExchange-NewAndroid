package com.bizzan.adapter;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.bizzan.R;
import com.bizzan.app.MyApplication;
import com.bizzan.entity.Exchange;

import java.util.List;

/**
 * Created by Administrator on 2018/1/30.
 */

public class BuySellAdapter extends BaseQuickAdapter<Exchange, BaseViewHolder> {
    public BuySellAdapter(@LayoutRes int layoutResId, @Nullable List<Exchange> data) {
        super(layoutResId, data);
    }

    @Override
    protected void convert(BaseViewHolder helper, Exchange item) {
        int red = ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed);
        int green = ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen);
        if (item.getType() == 1) {
            helper.setTextColor(R.id.tvType, green).setText(R.id.tvType, item.getIdText())
                    .setTextColor(R.id.tvPrice, green).setText(R.id.tvPrice, item.getPrice())
                    .setText(R.id.tvAmount, item.getAmount());
        } else helper.setTextColor(R.id.tvType, red).setText(R.id.tvType, item.getIdText())
                .setTextColor(R.id.tvPrice, red).setText(R.id.tvPrice, item.getPrice())
                .setText(R.id.tvAmount, item.getAmount());
    }
}
