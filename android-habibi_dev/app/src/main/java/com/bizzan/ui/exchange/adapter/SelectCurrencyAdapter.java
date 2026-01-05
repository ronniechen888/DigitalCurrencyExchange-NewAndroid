package com.bizzan.ui.exchange.adapter;


import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.entity.WalletConstract;
import com.bizzan.ui.exchange.data.ConvertCoinsBean;
import com.bizzan.utils.WonderfulUriUtils;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

public class SelectCurrencyAdapter extends BaseQuickAdapter<ConvertCoinsBean.DataBean, BaseViewHolder> {
    public SelectCurrencyAdapter(int layoutResId, @Nullable List<ConvertCoinsBean.DataBean> data) {
        super(layoutResId, data);
    }

    @Override
    protected void convert(BaseViewHolder helper, ConvertCoinsBean.DataBean item) {
        helper.setText(R.id.tv_currency_name, item.getCoinUnit());
        ImageView imgSymbol = helper.getView(R.id.iv_logo);
        Glide.with(mContext).load(WonderfulUriUtils.getSymbolS3Url(item.getCoinUnit())).into(imgSymbol);
    }
}
