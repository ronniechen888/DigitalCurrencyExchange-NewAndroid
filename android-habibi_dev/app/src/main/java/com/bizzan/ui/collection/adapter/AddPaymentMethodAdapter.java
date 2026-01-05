package com.bizzan.ui.collection.adapter;

import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.ui.collection.model.AddPaymentBean;
import com.bizzan.ui.collection.model.PaymentMethodBean;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

public class AddPaymentMethodAdapter extends BaseQuickAdapter<AddPaymentBean, BaseViewHolder> {

    private PaymentMethodBean paymentMethodBean;
    private int soureType;

    public AddPaymentMethodAdapter(@LayoutRes int layoutResId, @Nullable List<AddPaymentBean> data, int soureType) {
        super(layoutResId, data);
        this.soureType = soureType;
    }

    public void setPaymentMethodBean(PaymentMethodBean bean) {
        this.paymentMethodBean = bean;
    }


    @Override
    protected void convert(BaseViewHolder helper, AddPaymentBean item) {
        helper.addOnClickListener(R.id.tv_re_upload);
        switch (item.getType()) {
//            Color.parseColor("FFFFFF")
            case "input":
                helper.setGone(R.id.ll_input, true);
                helper.setGone(R.id.ll_tip, false);
                helper.setGone(R.id.ll_image, false);
                helper.setText(R.id.tv_input_title, item.getShowText());
                EditText et = helper.getView(R.id.edit_input_text);
                et.setHint(item.getPlaceholder());
                if (soureType == 2) {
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
                }
                if (et.getTag() != null && et.getTag() instanceof TextWatcher) {
                    et.removeTextChangedListener((TextWatcher) et.getTag());
                    et.clearFocus();
                }
                et.setText(item.getInputInfo());
                TextWatcher watcher = new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        String content = s.toString().trim();
                        item.setInputInfo(content);
                    }

                    @Override
                    public void afterTextChanged(Editable s) {

                    }
                };
                et.addTextChangedListener(watcher);
                et.setTag(watcher);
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

                if (soureType==1){
                    helper.setText(R.id.tv_re_upload,"上传");
                }else if (soureType==2){
                    helper.setText(R.id.tv_re_upload,"重新上传");
                }

                if (!TextUtils.isEmpty(item.getImageCodeUrl())) {
                    Glide.with(mContext).load(item.getImageCodeUrl()).into(view);
                } else {
                    if (soureType == 2) {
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
                    }
                }
                break;
        }
    }
}
