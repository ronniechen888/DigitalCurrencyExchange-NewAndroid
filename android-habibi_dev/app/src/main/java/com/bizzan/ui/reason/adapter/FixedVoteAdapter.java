package com.bizzan.ui.reason.adapter;


import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.ui.reason.model.FixedVoteBean;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class FixedVoteAdapter extends BaseQuickAdapter<FixedVoteBean, BaseViewHolder> {
    public FixedVoteAdapter(int layoutResId, @Nullable List<FixedVoteBean> data) {
        super(layoutResId, data);
    }

    @Override
    protected void convert(BaseViewHolder helper, FixedVoteBean item) {
        helper.addOnClickListener(R.id.tv_create_plan);
        helper.addOnClickListener(R.id.tv_san_nian);
        helper.addOnClickListener(R.id.tv_yi_nian);
        helper.addOnClickListener(R.id.tv_liu_yue);
        helper.addOnClickListener(R.id.tv_san_yue);

        helper.setText(R.id.tv_coin_name, item.getCoinUnit());
        helper.setText(R.id.tv_price, item.getPrice());

        switch (item.getSeletedRate()) {
           case 0:
               try {
                   JSONObject jsonObject = new JSONObject(item.getRate());
                   String ty = jsonObject.optString("ty");
                   helper.setText(R.id.tv_shouyi,ty+"%");
               } catch (JSONException e) {
                   e.printStackTrace();
               }
               helper.setBackgroundColor(R.id.tv_san_nian,mContext.getResources().getColor(R.color.primaryBackDark));
               helper.setBackgroundColor(R.id.tv_yi_nian,mContext.getResources().getColor(R.color.primaryBackNormal));
               helper.setBackgroundColor(R.id.tv_liu_yue,mContext.getResources().getColor(R.color.primaryBackNormal));
               helper.setBackgroundColor(R.id.tv_san_yue,mContext.getResources().getColor(R.color.primaryBackNormal));
              break;
           case 1:
               try {
                   JSONObject jsonObject = new JSONObject(item.getRate());
                   String oy = jsonObject.optString("oy");
                   helper.setText(R.id.tv_shouyi,oy+"%");
               } catch (JSONException e) {
                   e.printStackTrace();
               }
               helper.setBackgroundColor(R.id.tv_san_nian,mContext.getResources().getColor(R.color.primaryBackNormal));
               helper.setBackgroundColor(R.id.tv_yi_nian,mContext.getResources().getColor(R.color.primaryBackDark));
               helper.setBackgroundColor(R.id.tv_liu_yue,mContext.getResources().getColor(R.color.primaryBackNormal));
               helper.setBackgroundColor(R.id.tv_san_yue,mContext.getResources().getColor(R.color.primaryBackNormal));
              break;
           case 2:
               try {
                   JSONObject jsonObject = new JSONObject(item.getRate());
                   String sm = jsonObject.optString("sm");
                   helper.setText(R.id.tv_shouyi,sm+"%");
               } catch (JSONException e) {
                   e.printStackTrace();
               }
               helper.setBackgroundColor(R.id.tv_san_nian,mContext.getResources().getColor(R.color.primaryBackNormal));
               helper.setBackgroundColor(R.id.tv_yi_nian,mContext.getResources().getColor(R.color.primaryBackNormal));
               helper.setBackgroundColor(R.id.tv_liu_yue,mContext.getResources().getColor(R.color.primaryBackDark));
               helper.setBackgroundColor(R.id.tv_san_yue,mContext.getResources().getColor(R.color.primaryBackNormal));
              break;
           case 3:
               try {
                   JSONObject jsonObject = new JSONObject(item.getRate());
                   String tm = jsonObject.optString("tm");
                   helper.setText(R.id.tv_shouyi,tm+"%");
                   helper.setBackgroundColor(R.id.tv_san_nian,mContext.getResources().getColor(R.color.primaryBackNormal));
                   helper.setBackgroundColor(R.id.tv_yi_nian,mContext.getResources().getColor(R.color.primaryBackNormal));
                   helper.setBackgroundColor(R.id.tv_liu_yue,mContext.getResources().getColor(R.color.primaryBackNormal));
                   helper.setBackgroundColor(R.id.tv_san_yue,mContext.getResources().getColor(R.color.primaryBackDark));
               } catch (JSONException e) {
                   e.printStackTrace();
               }
              break;
           default:
              helper.setText(R.id.tv_shouyi,"--");
              break;
        }
    }
}