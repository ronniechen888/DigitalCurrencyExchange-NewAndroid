package com.bizzan.ui.dialog;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.LayoutInflater;

import com.bizzan.R;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseDialogFragment;
import com.bizzan.entity.CurrentEntrust;
import com.bizzan.utils.WonderfulDpPxUtils;
import com.bizzan.databinding.DialogFragmentEntrustConstractBinding;

public class EntrustConstractDialogFragment extends BaseDialogFragment {

    private DialogFragmentEntrustConstractBinding binding;
    private CurrentEntrust.ContentBean entrust;
    private OperateCallback callback;

    public static EntrustConstractDialogFragment getInstance(CurrentEntrust.ContentBean entrust) {
        EntrustConstractDialogFragment bottomCustomFragment = new EntrustConstractDialogFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("entrust", entrust);
        bottomCustomFragment.setArguments(bundle);
        return bottomCustomFragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.dialog_fragment_entrust_constract;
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

    @Override
    protected void initView() {
        binding.tvCancle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        binding.tvCancleOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    ((OperateCallback) getTargetFragment()).cancleOrder(entrust.getId() + "");
                } catch (Exception e) {
                    if (callback != null) callback.cancleOrder(entrust.getId() + "");
                }
                dismiss();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    public void setCallback(OperateCallback callback) {
        this.callback = callback;
    }

    @Override
    protected void fillWidget() {
        binding = DialogFragmentEntrustConstractBinding.bind(rootView);
        Bundle bundle = getArguments();
        entrust = (CurrentEntrust.ContentBean) bundle.getSerializable("entrust");
        if (entrust == null) {
            dismiss();
            return;
        }
    }

    @Override
    protected void loadData() {
        // 加载数据逻辑
    }

    public interface OperateCallback {
        void cancleOrder(String orderId);
    }
}