package com.bizzan.ui.reason.adapter;


import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.ui.reason.model.AllScheduledVoteBean;
import com.bizzan.widget.MyCheckBox;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

public class AllScheduledVoteAdapter extends BaseQuickAdapter<AllScheduledVoteBean, BaseViewHolder> {
    public AllScheduledVoteAdapter(int layoutResId, @Nullable List<AllScheduledVoteBean> data) {
        super(layoutResId, data);
    }

    @Override
    protected void convert(BaseViewHolder helper, AllScheduledVoteBean item) {

        helper.addOnClickListener(R.id.ll_switch_button);

        helper.setText(R.id.tv_coin_name,item.getCoinUnit());

        MyCheckBox cbMycheckbox = helper.getView(R.id.cb_mycheckbox);
        switch (item.getStatus()){
            case "0":
                cbMycheckbox.setChecked(true);
                break;
            case "1":
                cbMycheckbox.setChecked(false);
                break;
        }

        switch (item.getCycle()) {
            case 0:
                helper.setText(R.id.tv_zhou_qi, mContext.getResources().getString(R.string.string_every_day));
                break;
            case 1:
                helper.setText(R.id.tv_zhou_qi, mContext.getResources().getString(R.string.string_weekly));
                break;
            case 2:
                helper.setText(R.id.tv_zhou_qi, mContext.getResources().getString(R.string.string_per_month));
                break;
        }

        helper.setText(R.id.tv_leiji_touzi,item.getCumulativeAmount()+" "+item.getBaseUnit());
        helper.setText(R.id.tv_chiyou_num,item.getCumulativeBuyAmount()+" "+item.getCoinUnit());
        helper.setText(R.id.tv_pingjun_amount,item.getAveragePrice()+" "+item.getBaseUnit());
        helper.setText(R.id.tv_wei_shi_xian,item.getProfitLoss()+" "+item.getBaseUnit());
        helper.setText(R.id.tv_roi,item.getRoi());
        helper.setText(R.id.tv_next_time,item.getNextTime());
        helper.setText(R.id.tv_start_time,item.getStartTime());
    }
}
