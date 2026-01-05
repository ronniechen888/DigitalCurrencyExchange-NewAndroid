package com.bizzan.ui.innovation.adapter;

import android.widget.ImageView;

import com.bizzan.R;
import com.bizzan.entity.MyMiningBean;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

public class MyMinerAdapter extends BaseQuickAdapter<MyMiningBean.ContentBean, BaseViewHolder> {
    public MyMinerAdapter(int layoutResId) {
        super(layoutResId);
    }

    @Override
    protected void convert(BaseViewHolder holder, MyMiningBean.ContentBean item) {
        ImageView ivLogo = holder.getView(R.id.iv_logo);
        Glide.with(mContext).load(item.getImage()).into(ivLogo);
        holder.setText(R.id.tv_name, item.getTitle());
        switch (item.getMiningStatus()) {
            case 1://挖矿中
                holder.setText(R.id.tv_status, mContext.getResources().getString(R.string.mining));
                holder.setBackgroundRes(R.id.tv_status,R.drawable.shape_green_15);
                break;
            case 2://已结束
                holder.setText(R.id.tv_status, mContext.getResources().getString(R.string.string_over));
                holder.setBackgroundRes(R.id.tv_status,R.drawable.shape_gray_15);
                break;
            default://已部署
                holder.setText(R.id.tv_status, mContext.getResources().getString(R.string.yes_deployed));
                holder.setBackgroundRes(R.id.tv_status,R.drawable.shape_green_15);
                break;
        }

        holder.setText(R.id.tv_output_currency,item.getMiningUnit());
        holder.setText(R.id.tv_mining_time,item.getMiningDays()+mContext.getResources().getString(R.string.string_day));
        holder.setText(R.id.tv_yi_wa,item.getMiningedDays()+mContext.getResources().getString(R.string.string_day));
        holder.setText(R.id.tv_ji_chu,item.getMiningDaysprofit()+item.getMiningUnit()+mContext.getResources().getString(R.string.string_day_new));
        holder.setText(R.id.tv_shi_ji,item.getCurrentDaysprofit()+item.getMiningUnit()+mContext.getResources().getString(R.string.string_day_new));

    }
}

