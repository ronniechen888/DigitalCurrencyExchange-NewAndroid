package com.bizzan.ui.dialog;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.bizzan.R;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseDialogFragment;
import com.bizzan.databinding.DialogFragmentExchangeBbBinding;
import com.bizzan.utils.WonderfulDpPxUtils;
import com.bizzan.utils.WonderfulToastUtils;

/**
 * Created by Administrator on 2018/3/14.
 */

public class BBConfirmDialogFragment extends BaseDialogFragment {
    private DialogFragmentExchangeBbBinding binding;

    private String price;
    private String amount;
    private String total;
    private String type;

    public static BBConfirmDialogFragment getInstance(String price, String amount, String total, String type) {
        BBConfirmDialogFragment fragment = new BBConfirmDialogFragment();
        Bundle bundle = new Bundle();
        bundle.putString("price", price);
        bundle.putString("amount", amount);
        bundle.putString("total", total);
        bundle.putString("type", type);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.dialog_fragment_exchange_bb;
    }

    @Override
    protected void initLayout() {
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.windowAnimations = R.style.bottomDialog;
        lp.gravity = Gravity.BOTTOM;
        window.setAttributes(lp);
        window.setBackgroundDrawableResource(android.R.color.transparent);
    }

    private OperateCallback callback;

    public void setCallback(OperateCallback callback) {
        this.callback = callback;
    }

    @Override
    protected void initView() {
        binding.tvCancle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        binding.tvConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    ((OperateCallback) getTargetFragment()).confirm();
                } catch (Exception e) {
                    if (callback != null) {
                        callback.confirm();
                    }
                }
                dismiss();
            }
        });
    }

    @Override
    protected void fillWidget() {
        binding = DialogFragmentExchangeBbBinding.bind(rootView);
        binding.tvPrice.setText(getArguments().getString("price"));
        binding.tvAmount.setText(getArguments().getString("amount"));
        binding.tvTotal.setText(getArguments().getString("total"));

        if (getArguments().getString("type").equals("BUY")) {
            binding.tvType.setText(WonderfulToastUtils.getString(getActivity(), R.string.text_buy));
            binding.tvTitle.setText(WonderfulToastUtils.getString(getActivity(), R.string.dialog_two_title_buy));
//            binding.tvConfirm.setBackgroundColor(ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen));
//            binding.tvConfirm.setBackgroundResource(R.drawable.bg_green);
//            binding.tvPrice.setTextColor(ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen));
//            binding.tvAmount.setTextColor(ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen));
//            binding.tvTotal.setTextColor(ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen));
        } else {
            binding.tvType.setText(WonderfulToastUtils.getString(getActivity(), R.string.text_sale));
            binding.tvTitle.setText(WonderfulToastUtils.getString(getActivity(), R.string.dialog_two_title_sell));
//            binding.tvConfirm.setBackgroundColor(ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
//            binding.tvConfirm.setBackgroundResource(R.drawable.bg_red);
//            binding.tvPrice.setTextColor(ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
//            binding.tvAmount.setTextColor(ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
//            binding.tvTotal.setTextColor(ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
        }
    }

    @Override
    protected void loadData() {

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (binding != null) {
            binding = null;
        }
    }

    public interface OperateCallback {
        void confirm();
    }
}