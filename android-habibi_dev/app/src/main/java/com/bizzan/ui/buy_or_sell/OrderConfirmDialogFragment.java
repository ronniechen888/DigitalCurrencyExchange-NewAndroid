package com.bizzan.ui.buy_or_sell;

import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import com.bizzan.R;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseDialogFragment;
import com.bizzan.utils.WonderfulDpPxUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.databinding.DialogFragmentOrderConfirmBinding; // 添加 ViewBinding 导入

import java.io.Serializable;

/**
 * Created by Administrator on 2018/3/7.
 */

public class OrderConfirmDialogFragment extends BaseDialogFragment {

    private DialogFragmentOrderConfirmBinding binding; // ViewBinding 实例

    private String type;
    private double price;
    private double count;
    private double total;
    private Serializable unit;

    private String localCurrency = "";

    public static OrderConfirmDialogFragment getInstance(String type, String unit, double price, double count, double total, String localCurrency) {
        OrderConfirmDialogFragment fragment = new OrderConfirmDialogFragment();
        Bundle bundle = new Bundle();
        bundle.putString("type", type);
        bundle.putDouble("price", price);
        bundle.putString("unit", unit);
        bundle.putDouble("count", count);
        bundle.putDouble("total", total);
        bundle.putString("localCurrency", localCurrency);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (!(getActivity() instanceof OperateCallback)) {
            throw new RuntimeException("The Activity which fragment is located must implement the OperateCallback interface!");
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.dialog_fragment_order_confirm;
    }

    @Override
    protected void initLayout() {
//        window.setGravity(Gravity.BOTTOM);
//        window.setWindowAnimations(R.style.bottomDialog);
//        window.setLayout(MyApplication.getApp().getmWidth(), WonderfulDpPxUtils.dip2px(getActivity(), 340));
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.windowAnimations = R.style.bottomDialog;
        lp.gravity = Gravity.BOTTOM;
        window.setAttributes(lp);
        window.setBackgroundDrawableResource(android.R.color.transparent);
    }

    @Override
    protected void initView() {
//        type = getArguments().getString("type");
//        price = getArguments().getDouble("price");
//        count = getArguments().getDouble("count");
//        total = getArguments().getDouble("total");
//        unit = getArguments().getSerializable("unit");
//        localCurrency = getArguments().getString("localCurrency");
        // 更新所有视图引用
        binding.tvCancle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        binding.tvConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((OperateCallback) getActivity()).buyOrSell();
                dismiss();
            }
        });
    }

    @Override
    protected void fillWidget() {
        binding = DialogFragmentOrderConfirmBinding.bind(rootView);
        if ("SELL".equals(type)) {
            binding.tvPriceText.setText(WonderfulToastUtils.getString(getActivity(), R.string.dialog_three_ones));
            binding.tvCountText.setText(WonderfulToastUtils.getString(getActivity(), R.string.dialog_three_twos));
            binding.tvTotalText.setText(WonderfulToastUtils.getString(getActivity(), R.string.dialog_three_threes));
        } else {
            binding.tvPriceText.setText(WonderfulToastUtils.getString(getActivity(), R.string.dialog_three_one));
            binding.tvCountText.setText(WonderfulToastUtils.getString(getActivity(), R.string.dialog_three_two));
            binding.tvTotalText.setText(WonderfulToastUtils.getString(getActivity(), R.string.dialog_three_three));
        }

        Bundle mBundle = getArguments();
        if (null!= mBundle){
            type = getArguments().getString("type");
            price = getArguments().getDouble("price");
            count = getArguments().getDouble("count");
            total = getArguments().getDouble("total");
            unit = getArguments().getSerializable("unit");
            localCurrency = getArguments().getString("localCurrency");
        }

        binding.tvPrice.setText(price + " " + localCurrency);
        binding.tvCount.setText(count + " " + unit);
        binding.tvTotal.setText(total + " " + localCurrency);
    }

    @Override
    protected void loadData() {

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // 清理 ViewBinding 引用
        binding = null;
    }

    public interface OperateCallback {
        void buyOrSell();
    }
}