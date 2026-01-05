package com.bizzan.ui.innovation.adapter;

import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import com.bizzan.R;
import com.bizzan.entity.QueryActivityBean;
import com.bizzan.ui.innovation.InnovationDeatilsActivity;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

public class InnovationAdapter extends BaseQuickAdapter<QueryActivityBean.ContentBean, BaseViewHolder> {
    public InnovationAdapter(int layoutResId) {
        super(layoutResId);
    }

    @Override
    protected void convert(BaseViewHolder holder, final QueryActivityBean.ContentBean item) {
        switch (item.getStep()){
            case 0:
                holder.setText(R.id.tv_status,mContext.getResources().getString(R.string.about_to_start));
                break;
            case 1:
                holder.setText(R.id.tv_status,mContext.getResources().getString(R.string.string_in_progress));
                break;
            case 2:
                holder.setText(R.id.tv_status,mContext.getResources().getString(R.string.string_distributing));
                break;
            case 3:
                holder.setText(R.id.tv_status,mContext.getResources().getString(R.string.string_over));
                break;
        }

        Glide.with(mContext).load(item.getSmallImageUrl()).into(holder.<ImageView>getView(R.id.iv_image));
        holder.setText(R.id.tv_start_time,item.getStartTime());
        holder.setText(R.id.tv_end_time,item.getEndTime());
        ProgressBar progressBar = holder.getView(R.id.progress_bar);
        if (item.getType()==3){
            switch (item.getStep()){
                case 1:
                    progressBar.setProgress(50);
                    holder.setText(R.id.tv_progress,"50%");
                    break;
                case 2:
                    progressBar.setProgress(75);
                    holder.setText(R.id.tv_progress,"75%");
                    break;
                case 3:
                    progressBar.setProgress(100);
                    holder.setText(R.id.tv_progress,"100%");
                    break;
                default:
                    progressBar.setProgress(0);
                    holder.setText(R.id.tv_progress,"0%");
                    break;
            }
        }else {
            progressBar.setProgress(item.getProgress());
            holder.setText(R.id.tv_progress,item.getProgress()+"%");
        }

        holder.setText(R.id.tv_total_num,item.getTotalSupply()+item.getUnit());
        LinearLayout llItem = holder.getView(R.id.ll_item);
        llItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                InnovationDeatilsActivity.actionStart(mContext,item);
            }
        });
    }
}
