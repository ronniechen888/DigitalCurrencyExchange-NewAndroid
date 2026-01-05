package com.bizzan.adapter;


import android.widget.ImageView;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.entity.Coin;
import com.bizzan.utils.WonderfulMathUtils;
import com.bizzan.utils.WonderfulUriUtils;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.math.BigDecimal;
import java.util.List;

/**
 * Created by Administrator on 2018/2/5.
 */

public class WalletListAdapter extends BaseQuickAdapter<String, BaseViewHolder> {
    public WalletListAdapter(@LayoutRes int layoutResId, @Nullable List<String> data) {
        super(layoutResId, data);

    }
    @Override
    protected void convert(final BaseViewHolder helper, String item) {

        helper.setText(R.id.item_coin_symbol, item);
//        helper.setText(R.id.item_coin_full, item.getCoin().getName());
//        helper.setText(R.id.item_count, WonderfulMathUtils.formatAmount(String.valueOf(item.getBalance()),6));
//
//        String amount = WonderfulMathUtils.getMultiplyBigDecimal(String.valueOf(item.getBalance()),String.valueOf(item.getCoin().getUsdRate()));
//        helper.setText(R.id.item_amount, "$"+WonderfulMathUtils.formatAmount(amount));

        ImageView view = helper.getView(R.id.iv_logo);
        Glide.with(mContext).load(WonderfulUriUtils.getSymbolS3Url(item)).into(view);

    }

    private String processPrice(BigDecimal bPrice) {
        if (bPrice.compareTo(BigDecimal.valueOf(1000000)) >= 0) {
            return bPrice.setScale(0, BigDecimal.ROUND_DOWN).toPlainString();
        }
        if (bPrice.compareTo(BigDecimal.valueOf(100000)) >= 0) {
            return bPrice.setScale(1, BigDecimal.ROUND_DOWN).toPlainString();
        }
        if (bPrice.compareTo(BigDecimal.valueOf(10000)) >= 0) {
            return bPrice.setScale(2, BigDecimal.ROUND_DOWN).toPlainString();
        }
        if (bPrice.compareTo(BigDecimal.valueOf(1000)) >= 0) {
            return bPrice.setScale(3, BigDecimal.ROUND_DOWN).toPlainString();
        }
        if (bPrice.compareTo(BigDecimal.valueOf(100)) >= 0) {
            return bPrice.setScale(4, BigDecimal.ROUND_DOWN).toPlainString();
        }
        if (bPrice.compareTo(BigDecimal.valueOf(10)) >= 0) {
            return bPrice.setScale(5, BigDecimal.ROUND_DOWN).toPlainString();
        }
        if (bPrice.compareTo(BigDecimal.valueOf(1)) >= 0) {
            return bPrice.setScale(6, BigDecimal.ROUND_DOWN).toPlainString();
        }
        return bPrice.setScale(7, BigDecimal.ROUND_DOWN).toPlainString();
    }

}
