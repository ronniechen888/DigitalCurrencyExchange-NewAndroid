package com.bizzan.ui.dialog;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;

import com.bizzan.R;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseDialogFragment;
import com.bizzan.databinding.FragmentBottomShowTradeSelectBinding;
import com.bizzan.utils.WonderfulDpPxUtils;

/**
 * Created by Administrator on 2018/1/31.
 */

public class TradeTypeDialog extends BaseDialogFragment {

    private FragmentBottomShowTradeSelectBinding binding;

    @Override
    public void onStart() {
        super.onStart();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_bottom_show_trade_select;
    }

    @Override
    protected void initLayout() {
        window.setGravity(Gravity.BOTTOM);
        window.setWindowAnimations(R.style.bottomDialog);
        window.setLayout(MyApplication.getApp().getmWidth(), WonderfulDpPxUtils.dip2px(getActivity(), 300));
    }

    @Override
    protected void initView() {
        getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        // 设置点击监听器
        binding.layLimitOrder.setOnClickListener(v -> {
            dismiss();
            if (null !=callBackSelect)
                callBackSelect.select(0);
        });

        binding.layMarketOrder.setOnClickListener(v -> {
            dismiss();
            if (null !=callBackSelect)
                callBackSelect.select(1);

        });
    }

    @Override
    protected void fillWidget() {
        // 初始化 ViewBinding
        binding = FragmentBottomShowTradeSelectBinding.bind(rootView);
    }

    @Override
    protected void loadData() {

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
   public callBackSelect callBackSelect;

    public void setCallBackSelect(callBackSelect callBackSelect) {
        this.callBackSelect = callBackSelect;
    }
    public interface  callBackSelect{
        void select(int type);
    }

}