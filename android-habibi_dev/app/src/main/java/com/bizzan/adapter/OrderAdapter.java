package com.bizzan.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.widget.ImageView;

import androidx.annotation.LayoutRes;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.bizzan.R;
import com.bizzan.entity.Order;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulToastUtils;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Created by Administrator on 2018/2/5.
 */

public class OrderAdapter extends BaseQuickAdapter<Order, BaseViewHolder> {

    private Context context;

    public OrderAdapter(Context context, @LayoutRes int layoutResId, @Nullable List<Order> data) {
        super(layoutResId, data);
        this.context = context;
    }

    @Override
    protected void convert(BaseViewHolder helper, Order item) {
       /* helper.setText(R.id.tvName, item.getName()).setText(R.id.tvType, ("BUY".equals(item.getType()) ? mContext.getResources().getText(R.string.text_buy) : mContext.getResources().getText(R.string.text_sell_two)) + item.getUnit())
                .setBackgroundColor(R.id.tvType, "BUY".equals(item.getType()) ? context.getResources().getColor(R.color.typeGreen) : context.getResources().getColor(R.color.typeRed)).setText(R.id.tvCount, item.getAmount() + item.getUnit()).setText(R.id.tvTotal, item.getMoney() + item.getCurrency());
        if (item.getAvatar() == null || "".equals(item.getAvatar())) {
            Glide.with(context).load(R.mipmap.icon_default_header)
                    .error(R.mipmap.icon_default_header)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .into((ImageView) helper.getView(R.id.ivHeader));
        } else {
//            ImageOptions options = new ImageOptions.Builder().setUseMemCache(false).build();
//            x.image().bind((ImageView) helper.getView(R.id.ivHeader), item.getAvatar(),options);
            WonderfulLogUtils.logi("miao1",item.getAvatar()+"----"+helper.getPosition());
            Glide.with(context).load(item.getAvatar())
                    .diskCacheStrategy(DiskCacheStrategy.NONE).into((ImageView) helper.getView(R.id.ivHeader));
        }*/


        helper.setText(R.id.tvName, item.getName());
        helper.setText(R.id.tvType, ("BUY".equals(item.getType()) ? mContext.getResources().getText(R.string.text_buy) : mContext.getResources().getText(R.string.text_sell_two)));
        helper.setTextColor(R.id.tvType, "BUY".equals(item.getType()) ? context.getResources().getColor(R.color.typeGreen) : context.getResources().getColor(R.color.typeRed));
        helper.setText(R.id.tvSymbol, item.getUnit());
        helper.setText(R.id.tvStatus, item.getStatus());
        helper.setText(R.id.tvTime, item.getCreateTime());
        helper.setText(R.id.tvCount, item.getPrice()+" "+item.getCurrency());
        helper.setText(R.id.tvTotal, item.getMoney()+" "+item.getCurrency());
        if (TextUtils.isEmpty(item.getAvatar())) {
            helper.getView(R.id.ivHeader).setBackgroundResource(R.mipmap.icon_default_header);
        } else {
            Glide.with(context).load(item.getAvatar())
                    .error(R.mipmap.icon_default_header)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .into((ImageView) helper.getView(R.id.ivHeader));
        }
    }
}
