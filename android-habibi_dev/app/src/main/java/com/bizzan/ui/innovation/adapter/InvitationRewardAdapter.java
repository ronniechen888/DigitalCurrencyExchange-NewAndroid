package com.bizzan.ui.innovation.adapter;

import com.bizzan.R;
import com.bizzan.entity.MyInviteRewardBean;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.text.SimpleDateFormat;
import java.util.Date;

public class InvitationRewardAdapter extends BaseQuickAdapter<MyInviteRewardBean, BaseViewHolder> {
    public InvitationRewardAdapter(int layoutResId) {
        super(layoutResId);
    }

    @Override
    protected void convert(BaseViewHolder holder, final MyInviteRewardBean item) {

        holder.setText(R.id.tv_from_user,item.getFromUser());
        switch (item.getLevel()){
            case 1:
                holder.setText(R.id.tv_level,mContext.getResources().getString(R.string.direct_push));
                break;
            case 2:
                holder.setText(R.id.tv_level,mContext.getResources().getString(R.string.string_indirect));
                break;
        }

        holder.setText(R.id.tv_time,conversionTime(String.valueOf(item.getCreateTime())));

        switch (item.getType()){
            case 0:
                holder.setText(R.id.tv_type,mContext.getResources().getString(R.string.string_coins));
                break;
            case 1:
                holder.setText(R.id.tv_type,mContext.getResources().getString(R.string.constract));
                break;
            case 2:
                holder.setText(R.id.tv_type,mContext.getResources().getString(R.string.option));
                break;
            case 3:
                holder.setText(R.id.tv_type,mContext.getResources().getString(R.string.string_laboratory));
                break;
        }

        holder.setText(R.id.tv_num,item.getAmount()+"");
    }

    public String conversionTime(String timeStamp) {
        //yyyy-MM-dd HH:mm:ss 转换的时间格式  可以自定义
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        //转换
        String time = sdf.format(new Date(Long.parseLong(timeStamp)));
        return time;
    }
}

