package com.bizzan.adapter;


import androidx.annotation.Nullable;

import com.bizzan.ui.collection.model.PaymentMethodBean;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.bizzan.R;
import com.bizzan.entity.PayWay;

import java.util.List;

/**
 * Created by Administrator on 2018/3/1.
 */
public class PayWayAdapter extends BaseQuickAdapter<PaymentMethodBean, BaseViewHolder> {
    public PayWayAdapter(int layoutResId, @Nullable List<PaymentMethodBean> data) {
        super(layoutResId, data);
    }

    @Override
    protected void convert(BaseViewHolder helper, PaymentMethodBean item) {
        helper.setText(R.id.tvCoinName, item.getTypeName());
        helper.setVisible(R.id.ivSellect, item.isSelect());

    }
}
