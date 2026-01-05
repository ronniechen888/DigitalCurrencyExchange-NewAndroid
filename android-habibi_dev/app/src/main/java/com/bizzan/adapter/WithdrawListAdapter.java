package com.bizzan.adapter;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.entity.DepositEntity;
import com.bizzan.utils.DateUtil;
import com.bizzan.utils.WonderfulCommonUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.WonderfulUriUtils;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;


public class WithdrawListAdapter extends BaseQuickAdapter<DepositEntity, BaseViewHolder> {
    private Context mContext;

    public WithdrawListAdapter(Context context, @LayoutRes int layoutResId, @Nullable List<DepositEntity> data) {
        super(layoutResId, data);
        this.mContext = context;

    }
    @Override
    protected void convert(final BaseViewHolder helper, DepositEntity item) {
        helper.setText(R.id.textCoin, item.getCoinName());
//        ImageView imgStatus = helper.getView(R.id.imgPending);
        int status = item.getStatus();
//        imgStatus.setVisibility(status==2?ImageView.VISIBLE: ImageView.GONE);
        TextView tvAmount = helper.getView(R.id.textAmount);
        TextView tvStatus = helper.getView(R.id.tvStatus);

        tvAmount.setTextColor(getStatusColor(status));
        tvAmount.setText(""+item.getMoney()+"");

//        if (status==1){
//            tvAmount.setTextColor(mContext.getResources().getColor(R.color.color_17CF82));
//            imgStatus.setVisibility(View.GONE);
//        }else{
//            tvAmount.setTextColor(mContext.getResources().getColor(R.color.text_orange));
//            imgStatus.setVisibility(View.VISIBLE);
//        }
        tvStatus.setTextColor(getStatusColor(status));
        tvStatus.setText(getStatus(status));

        helper.setText(R.id.tvNetWork, item.getProtocolName());
        helper.setText(R.id.textTime, DateUtil.formatyMdHms(item.getAddTime()));

        TextView tvTxId = helper.getView(R.id.tvTxid);
        helper.setText(R.id.tvTxid, item.getHash());

        ImageView imgSymbol = helper.getView(R.id.imgSymbol);
        Glide.with(mContext).load(WonderfulUriUtils.getSymbolS3Url(item.getCoinName())).into(imgSymbol);


        tvTxId.setOnClickListener(view -> {
            WonderfulCommonUtils.copyText(mContext, item.getHash());
            WonderfulToastUtils.showToast(R.string.copy_success);

        });
    }

    /**
     * -1--驳回
     * 0--待处理
     * 1--处理中
     * 2--已处理
     * 3--失败
     * @param status
     * @return
     */
    private String getStatus(int status){
        if (status==-1){
            return mContext.getString(R.string.fail);
        }else if (status==2){
            return mContext.getString(R.string.string_completed);
        }else if (status==3){
            return mContext.getString(R.string.fail);
        }else{
            return mContext.getString(R.string.pendingLabel);
        }
    }


    private int getStatusColor(int status){
        if (status==-1||status==3){
            return mContext.getResources().getColor(R.color.color_FC6062);
        }else if (status==2){
            return mContext.getResources().getColor(R.color.color_17CF82);
        }else{
            return mContext.getResources().getColor(R.color.text_orange);
        }
    }


}
