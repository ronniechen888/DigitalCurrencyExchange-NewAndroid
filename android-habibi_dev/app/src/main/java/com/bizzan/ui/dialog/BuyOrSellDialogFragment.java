package com.bizzan.ui.dialog;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bizzan.R;
import com.bizzan.databinding.FragmentBottomShowBuySellBinding;
import com.bizzan.ui.releaseAd.ReleaseAdsActivity;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseDialogFragment;
import com.bizzan.utils.WonderfulDpPxUtils;

/**
 * Created by Administrator on 2018/1/31.
 */

public class BuyOrSellDialogFragment extends BaseDialogFragment {

    private FragmentBottomShowBuySellBinding binding;

    @Override
    public void onStart() {
        super.onStart();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_bottom_show_buy_sell;
    }

    @Override
    protected void initLayout() {
        window.setGravity(Gravity.BOTTOM);
        window.setWindowAnimations(R.style.bottomDialog);
        window.setLayout(MyApplication.getApp().getmWidth(), WonderfulDpPxUtils.dip2px(getActivity(), 200));
    }

    @Override
    protected void initView() {
        getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        // 设置点击监听器
        binding.tvBuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toBuy();
            }
        });

        binding.tvSell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toSell();
            }
        });

        binding.tvCancle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
    }

    private void toSell() {
        dismiss();
        ReleaseAdsActivity.actionStart(getActivity(), "1", null);
    }

    private void toBuy() {
        dismiss();
        ReleaseAdsActivity.actionStart(getActivity(), "0", null);
    }

    @Override
    protected void fillWidget() {
        // 初始化 ViewBinding
        binding = FragmentBottomShowBuySellBinding.bind(rootView);
    }

    @Override
    protected void loadData() {

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}