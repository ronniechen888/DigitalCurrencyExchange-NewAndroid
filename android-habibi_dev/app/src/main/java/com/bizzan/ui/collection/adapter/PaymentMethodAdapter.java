package com.bizzan.ui.collection.adapter;

import android.graphics.Color;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.ui.collection.model.AddPaymentMethodBean;
import com.bizzan.ui.collection.model.PaymentMethodBean;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

public class PaymentMethodAdapter extends BaseQuickAdapter<PaymentMethodBean, BaseViewHolder> {

    public PaymentMethodAdapter(@LayoutRes int layoutResId, @Nullable List<PaymentMethodBean> data) {
        super(layoutResId, data);
    }

    @Override
    protected void convert(BaseViewHolder helper, PaymentMethodBean item) {
        helper.setText(R.id.tv_type_name, item.getTypeName());

        helper.setBackgroundColor(R.id.view_line, Color.parseColor(item.getColor()));

        helper.addOnClickListener(R.id.iv_edit);
        helper.addOnClickListener(R.id.iv_1);
        helper.addOnClickListener(R.id.iv_2);
        helper.addOnClickListener(R.id.iv_3);
        helper.addOnClickListener(R.id.iv_4);
        helper.addOnClickListener(R.id.iv_5);
        helper.addOnClickListener(R.id.iv_6);
        helper.addOnClickListener(R.id.iv_7);

        if (!TextUtils.isEmpty(item.getField_1())) {
            helper.setGone(R.id.ll_1, true);

            if (!TextUtils.isEmpty(item.getFieldType().getField_1())){
                switch (item.getFieldType().getField_1()) {
                    case "input":
                        helper.setGone(R.id.tv_1, true);
                        helper.setGone(R.id.iv_1, false);
                        helper.setText(R.id.tv_1, item.getField_1());
                        break;
                    case "image":
                        helper.setGone(R.id.tv_1, false);
                        helper.setGone(R.id.iv_1, true);
                        ImageView iv_1 = helper.getView(R.id.iv_1);
                        Glide.with(mContext).load(item.getField_1()).into(iv_1);
                        break;
                }
            }

        } else {
            helper.setGone(R.id.ll_1, false);
        }

        if (!TextUtils.isEmpty(item.getField_2())) {
            helper.setGone(R.id.ll_2, true);
            if (!TextUtils.isEmpty(item.getFieldType().getField_2())){
                switch (item.getFieldType().getField_2()) {
                    case "input":
                        helper.setGone(R.id.tv_2, true);
                        helper.setGone(R.id.iv_2, false);
                        helper.setText(R.id.tv_2, item.getField_2());
                        break;
                    case "image":
                        helper.setGone(R.id.tv_2, false);
                        helper.setGone(R.id.iv_2, true);
                        ImageView iv_2 = helper.getView(R.id.iv_2);
                        Glide.with(mContext).load(item.getField_2()).into(iv_2);
                        break;
                }
            }
        } else {
            helper.setGone(R.id.ll_2, false);
        }

        if (!TextUtils.isEmpty(item.getField_3())) {
            helper.setGone(R.id.ll_3, true);
            if (!TextUtils.isEmpty(item.getFieldType().getField_3())){
                switch (item.getFieldType().getField_3()) {
                    case "input":
                        helper.setGone(R.id.tv_3, true);
                        helper.setGone(R.id.iv_3, false);
                        helper.setText(R.id.tv_3, item.getField_3());
                        break;
                    case "image":
                        helper.setGone(R.id.tv_3, false);
                        helper.setGone(R.id.iv_3, true);
                        ImageView iv_3 = helper.getView(R.id.iv_3);
                        Glide.with(mContext).load(item.getField_3()).into(iv_3);
                        break;
                }
            }

        } else {
            helper.setGone(R.id.ll_3, false);
        }

        if (!TextUtils.isEmpty(item.getField_4())) {
            helper.setGone(R.id.ll_4, true);
            if (!TextUtils.isEmpty(item.getFieldType().getField_4())){
                switch (item.getFieldType().getField_4()) {
                    case "input":
                        helper.setGone(R.id.tv_4, true);
                        helper.setGone(R.id.iv_4, false);
                        helper.setText(R.id.tv_4, item.getField_4());
                        break;
                    case "image":
                        helper.setGone(R.id.tv_4, false);
                        helper.setGone(R.id.iv_4, true);
                        ImageView iv_4 = helper.getView(R.id.iv_4);
                        Glide.with(mContext).load(item.getField_4()).into(iv_4);
                        break;
                }
            }

        } else {
            helper.setGone(R.id.ll_4, false);
        }


        if (!TextUtils.isEmpty(item.getField_5())) {
            helper.setGone(R.id.ll_5, true);

            if (!TextUtils.isEmpty(item.getFieldType().getField_5())){
                switch (item.getFieldType().getField_5()) {
                    case "input":
                        helper.setGone(R.id.tv_5, true);
                        helper.setGone(R.id.iv_5, false);
                        helper.setText(R.id.tv_5, item.getField_5());
                        break;
                    case "image":
                        helper.setGone(R.id.tv_5, false);
                        helper.setGone(R.id.iv_5, true);
                        ImageView iv_5 = helper.getView(R.id.iv_5);
                        Glide.with(mContext).load(item.getField_5()).into(iv_5);
                        break;
                }
            }

        } else {
            helper.setGone(R.id.ll_5, false);
        }


        if (!TextUtils.isEmpty(item.getField_6())) {
            helper.setGone(R.id.ll_6, true);

            if (!TextUtils.isEmpty(item.getFieldType().getField_6())){
                switch (item.getFieldType().getField_6()) {
                    case "input":
                        helper.setGone(R.id.tv_6, true);
                        helper.setGone(R.id.iv_6, false);
                        helper.setText(R.id.tv_6, item.getField_6());
                        break;
                    case "image":
                        helper.setGone(R.id.tv_6, false);
                        helper.setGone(R.id.iv_6, true);
                        ImageView iv_6 = helper.getView(R.id.iv_6);
                        Glide.with(mContext).load(item.getField_6()).into(iv_6);
                        break;
                }
            }

        } else {
            helper.setGone(R.id.ll_6, false);
        }


        if (!TextUtils.isEmpty(item.getField_7())) {
            helper.setGone(R.id.ll_7, true);

            if (!TextUtils.isEmpty(item.getFieldType().getField_7())){
                switch (item.getFieldType().getField_7()) {
                    case "input":
                        helper.setGone(R.id.tv_7, true);
                        helper.setGone(R.id.iv_7, false);
                        helper.setText(R.id.tv_7, item.getField_7());
                        break;
                    case "image":
                        helper.setGone(R.id.tv_7, false);
                        helper.setGone(R.id.iv_7, true);
                        ImageView iv_7 = helper.getView(R.id.iv_7);
                        Glide.with(mContext).load(item.getField_7()).into(iv_7);
                        break;
                }
            }

        } else {
            helper.setGone(R.id.ll_7, false);
        }

    }
}
