package com.bizzan.ui.innovation.adapter;

import com.bizzan.R;
import com.bizzan.entity.MyLockBean;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

public class MyLockAdapter extends BaseQuickAdapter<MyLockBean.ContentBean, BaseViewHolder> {
    public MyLockAdapter(int layoutResId) {
        super(layoutResId);
    }

    @Override
    protected void convert(BaseViewHolder holder, MyLockBean.ContentBean item) {

        holder.setText(R.id.tv_name, item.getTitle());
        switch (item.getLockedStatus()) {
            case 1:
                holder.setText(R.id.tv_status, mContext.getResources().getString(R.string.releasing));
                holder.setBackgroundRes(R.id.tv_status,R.drawable.shape_green_15);
                break;
            case 2:
                holder.setText(R.id.tv_status, mContext.getResources().getString(R.string.string_over));
                holder.setBackgroundRes(R.id.tv_status,R.drawable.shape_gray_15);
                break;
            default:
                holder.setText(R.id.tv_status, mContext.getResources().getString(R.string.to_be_released));
                holder.setBackgroundRes(R.id.tv_status,R.drawable.shape_green_15);
                break;
        }

        holder.setText(R.id.tv_coin_name,item.getReleaseUnit());
        holder.setText(R.id.tv_total_lock,item.getTotalLocked());
        holder.setText(R.id.tv_total_release_day,item.getLockedDays()+mContext.getResources().getString(R.string.string_day));
        holder.setText(R.id.tv_release_day,item.getReleasedDays()+mContext.getResources().getString(R.string.string_day));
        holder.setText(R.id.tv_ji_chu,item.getOriginReleaseamount()+item.getReleaseUnit()+mContext.getResources().getString(R.string.string_day_new));
        holder.setText(R.id.tv_ji_chu,item.getOriginReleaseamount()+item.getReleaseUnit()+mContext.getResources().getString(R.string.string_day_new));
        holder.setText(R.id.tv_shi_ji,item.getCurrentReleaseamount()+item.getReleaseUnit()+mContext.getResources().getString(R.string.string_day_new));

    }
}

