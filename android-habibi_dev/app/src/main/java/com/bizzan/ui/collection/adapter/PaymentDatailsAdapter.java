package com.bizzan.ui.collection.adapter;

import android.text.TextUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.ui.collection.model.AddPaymentBean;
import com.bizzan.ui.collection.model.PaymentMethodBean;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

public class PaymentDatailsAdapter extends BaseQuickAdapter<AddPaymentBean, BaseViewHolder> {

    private PaymentMethodBean paymentMethodBean;

    public PaymentDatailsAdapter(@LayoutRes int layoutResId, @Nullable List<AddPaymentBean> data) {
        super(layoutResId, data);
    }

    public void setPaymentMethodBean(PaymentMethodBean bean) {
        this.paymentMethodBean = bean;
    }


    @Override
    protected void convert(BaseViewHolder helper, AddPaymentBean item) {
        switch (item.getType()) {
            case "input":
                helper.setGone(R.id.ll_input, true);
                helper.setGone(R.id.ll_tip, false);
                helper.setGone(R.id.ll_image, false);
                helper.setText(R.id.tv_input_title, item.getShowText());
                TextView tvInputInfo = helper.getView(R.id.edit_input_text);
                if (!TextUtils.isEmpty(paymentMethodBean.getField_1())) {
                    if ("field_1".equals(item.getFieldName())) {
                        item.setInputInfo(paymentMethodBean.getField_1());
                    }
                }

                if (!TextUtils.isEmpty(paymentMethodBean.getField_2())) {
                    if ("field_2".equals(item.getFieldName())) {
                        item.setInputInfo(paymentMethodBean.getField_2());
                    }
                }

                if (!TextUtils.isEmpty(paymentMethodBean.getField_3())) {
                    if ("field_3".equals(item.getFieldName())) {
                        item.setInputInfo(paymentMethodBean.getField_3());
                    }
                }

                if (!TextUtils.isEmpty(paymentMethodBean.getField_4())) {
                    if ("field_4".equals(item.getFieldName())) {
                        item.setInputInfo(paymentMethodBean.getField_4());
                    }
                }

                if (!TextUtils.isEmpty(paymentMethodBean.getField_5())) {
                    if ("field_5".equals(item.getFieldName())) {
                        item.setInputInfo(paymentMethodBean.getField_5());
                    }
                }


                if (!TextUtils.isEmpty(paymentMethodBean.getField_6())) {
                    if ("field_6".equals(item.getFieldName())) {
                        item.setInputInfo(paymentMethodBean.getField_6());
                    }
                }


                if (!TextUtils.isEmpty(paymentMethodBean.getField_7())) {
                    if ("field_7".equals(item.getFieldName())) {
                        item.setInputInfo(paymentMethodBean.getField_7());
                    }
                }

                tvInputInfo.setText(item.getInputInfo());
                break;
            case "tip":
                helper.setGone(R.id.ll_input, false);
                helper.setGone(R.id.ll_tip, true);
                helper.setGone(R.id.ll_image, false);
                helper.setText(R.id.tv_tip_title, item.getShowText());
                helper.setText(R.id.tv_tip_content, item.getPlaceholder());
                break;
            case "image":
                helper.setGone(R.id.ll_input, false);
                helper.setGone(R.id.ll_tip, false);
                helper.setGone(R.id.ll_image, true);
                helper.setText(R.id.tv_image_title, item.getShowText());

                ImageView view = helper.getView(R.id.iv_image);
                if (!TextUtils.isEmpty(paymentMethodBean.getField_1())) {
                    if ("field_1".equals(item.getFieldName())) {
                        Glide.with(mContext).load(paymentMethodBean.getField_1()).into(view);
                    }
                }

                if (!TextUtils.isEmpty(paymentMethodBean.getField_2())) {
                    if ("field_2".equals(item.getFieldName())) {
                        Glide.with(mContext).load(paymentMethodBean.getField_2()).into(view);
                    }
                }

                if (!TextUtils.isEmpty(paymentMethodBean.getField_3())) {
                    if ("field_3".equals(item.getFieldName())) {
                        Glide.with(mContext).load(paymentMethodBean.getField_3()).into(view);
                    }
                }

                if (!TextUtils.isEmpty(paymentMethodBean.getField_4())) {
                    if ("field_4".equals(item.getFieldName())) {
                        Glide.with(mContext).load(paymentMethodBean.getField_4()).into(view);
                    }
                }

                if (!TextUtils.isEmpty(paymentMethodBean.getField_5())) {
                    if ("field_5".equals(item.getFieldName())) {
                        Glide.with(mContext).load(paymentMethodBean.getField_5()).into(view);
                    }
                }


                if (!TextUtils.isEmpty(paymentMethodBean.getField_6())) {
                    if ("field_6".equals(item.getFieldName())) {
                        Glide.with(mContext).load(paymentMethodBean.getField_6()).into(view);
                    }
                }


                if (!TextUtils.isEmpty(paymentMethodBean.getField_7())) {
                    if ("field_7".equals(item.getFieldName())) {
                        Glide.with(mContext).load(paymentMethodBean.getField_7()).into(view);
                    }
                }
                break;
        }
    }
}
