package com.bizzan.ui.innovation.adapter;

import com.bizzan.R;
import com.bizzan.entity.ParticipatedBean;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

public class ParticipatedAdapter extends BaseQuickAdapter<ParticipatedBean.ContentBean, BaseViewHolder> {
    public ParticipatedAdapter(int layoutResId) {
        super(layoutResId);
    }

    @Override
    protected void convert(BaseViewHolder holder, ParticipatedBean.ContentBean item) {
        holder.setText(R.id.tv_title,item.getActivityName());
        if (item.getType()==5){
            switch (item.getState()){
                case 1:
                    holder.setText(R.id.tv_status, mContext.getResources().getString(R.string.not_deployed));
                    break;
                case 2:
                    holder.setText(R.id.tv_status, mContext.getResources().getString(R.string.yes_deployed));
                    break;
                case 3:
                    holder.setText(R.id.tv_status, mContext.getResources().getString(R.string.yes_revoked));
                    break;
            }
        }else {
            switch (item.getState()){
                case 1:
                    holder.setText(R.id.tv_status, mContext.getResources().getString(R.string.pending_deal));
                    break;
                case 2:
                    holder.setText(R.id.tv_status, mContext.getResources().getString(R.string.deal_done));
                    break;
                case 3:
                    holder.setText(R.id.tv_status, mContext.getResources().getString(R.string.yes_revoked));
                    break;
            }
        }

        switch (item.getType()){
            case 1:
                holder.setText(R.id.tv_lei_xing,mContext.getResources().getString(R.string.first_rush));
                break;
            case 2:
                holder.setText(R.id.tv_lei_xing,mContext.getResources().getString(R.string.starting_share));
                break;
            case 3:
                holder.setText(R.id.tv_lei_xing,mContext.getResources().getString(R.string.hold_positions_to_share));
                break;
            case 4:
                holder.setText(R.id.tv_lei_xing,mContext.getResources().getString(R.string.free_subscription));
                break;
            case 5:
                holder.setText(R.id.tv_lei_xing,mContext.getResources().getString(R.string.cloud_mining_machine_subscription));
                break;
            case 6:
                holder.setText(R.id.tv_lei_xing,mContext.getResources().getString(R.string.lock_up));
                break;
            default:
                holder.setText(R.id.tv_lei_xing,mContext.getResources().getString(R.string.unknown));
                break;
        }

        holder.setText(R.id.tv_ren_gou,item.getCoinSymbol());
        holder.setText(R.id.tv_rengou_num,item.getAmount());
        holder.setText(R.id.tv_chengjiao_amount,item.getTurnover()+item.getBaseSymbol());
        holder.setText(R.id.tv_canyu_coin,item.getBaseSymbol());
        holder.setText(R.id.tv_create_time,item.getCreateTime());

    }
}
