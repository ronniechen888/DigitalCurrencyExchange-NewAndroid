package com.bizzan.adapter;

import android.widget.ImageView;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.customview.MyHorizontalScrollView;
import com.bizzan.entity.Coin;
import com.bizzan.utils.LogUtil;
import com.bizzan.utils.WonderfulMathUtils;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Administrator on 2025/11/24.
 */

public class WalletCoinAdapter extends BaseQuickAdapter<Coin, BaseViewHolder> {
    public WalletCoinAdapter(@LayoutRes int layoutResId, @Nullable List<Coin> data) {
        super(layoutResId, data);

    }
    @Override
    protected void convert(final BaseViewHolder helper, Coin item) {
        helper.setText(R.id.item_coin_symbol, item.getCoin().getUnit());
        helper.setText(R.id.item_coin_full, item.getCoin().getName());
        double showBalance = this.type==2?item.getFrozenBalance():item.getBalance();
        String balance = processPrice(new BigDecimal(showBalance));
        helper.setText(R.id.item_count, balance);

        String amount = WonderfulMathUtils.getMultiplyBigDecimal(String.valueOf(showBalance),String.valueOf(item.getCoin().getUsdRate()));
        helper.setText(R.id.item_amount, "$"+WonderfulMathUtils.formatAmount(amount));

        ImageView view = helper.getView(R.id.iv_logo);
        String imgUrl = item.getCoin().getIconUrl();
        Glide.with(mContext).load(imgUrl).into(view);
    }

    private String processPrice(BigDecimal bPrice) {
        if(bPrice.compareTo(BigDecimal.valueOf(1000000)) >= 0){
            return bPrice.setScale(0, BigDecimal.ROUND_DOWN).toPlainString();
        }
        if(bPrice.compareTo(BigDecimal.valueOf(100000)) >= 0){
            return bPrice.setScale(1, BigDecimal.ROUND_DOWN).toPlainString();
        }
        if(bPrice.compareTo(BigDecimal.valueOf(10000)) >= 0){
            return bPrice.setScale(2, BigDecimal.ROUND_DOWN).toPlainString();
        }
        if(bPrice.compareTo(BigDecimal.valueOf(1000)) >= 0){
            return bPrice.setScale(3, BigDecimal.ROUND_DOWN).toPlainString();
        }
        if(bPrice.compareTo(BigDecimal.valueOf(100)) >= 0){
            return bPrice.setScale(4, BigDecimal.ROUND_DOWN).toPlainString();
        }
        if(bPrice.compareTo(BigDecimal.valueOf(10)) >= 0){
            return bPrice.setScale(5, BigDecimal.ROUND_DOWN).toPlainString();
        }
        if(bPrice.compareTo(BigDecimal.valueOf(1)) >= 0){
            return bPrice.setScale(6, BigDecimal.ROUND_DOWN).toPlainString();
        }
        return bPrice.setScale(7, BigDecimal.ROUND_DOWN).toPlainString();
    }
    private int type; //2--冻结 3--可用
    public void setAssetType(int type){
        this.type = type;
    }

}
