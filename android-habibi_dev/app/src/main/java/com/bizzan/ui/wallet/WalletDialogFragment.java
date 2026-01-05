package com.bizzan.ui.wallet;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.bizzan.R;
import com.bizzan.databinding.DialogFragmentWalletBinding;
import com.bizzan.entity.CoinEntity;
import com.bizzan.ui.extract.ExtractActivity;
import com.bizzan.ui.recharge.RechargeActivity;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseDialogFragment;

import java.io.Serializable;
import java.util.List;

public class WalletDialogFragment extends DialogFragment {

    private DialogFragmentWalletBinding binding;
    private List<CoinEntity> coin;
    private boolean isMatch = false;

    public static WalletDialogFragment getInstance(List<CoinEntity> coins, Boolean isMatch) {
        WalletDialogFragment fragment = new WalletDialogFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("coins", (Serializable) coins);
        bundle.putBoolean("isMatch", isMatch);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 设置对话框样式
        setStyle(DialogFragment.STYLE_NORMAL, R.style.BottomFullDialogStyle);

        binding = DialogFragmentWalletBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initData();
        initView();
    }

    @Override
    public void onStart() {
        super.onStart();
        initDialog();
    }

    private void initDialog() {
        Dialog dialog = getDialog();
        if (dialog != null) {
            Window window = dialog.getWindow();
            if (window != null) {
                // 关键设置
                WindowManager.LayoutParams params = window.getAttributes();
                params.gravity = Gravity.BOTTOM;
                params.width = WindowManager.LayoutParams.MATCH_PARENT;
                params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                params.windowAnimations = R.style.BottomDialogAnimation;

                window.setAttributes(params);
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

                // 确保对话框不会被软键盘推起
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
            }
        }
    }

    private void initData() {
        Bundle args = getArguments();
        if (args != null) {
            coin = (List<CoinEntity>) args.getSerializable("coins");
            isMatch = args.getBoolean("isMatch", false);
        }

        // 设置按钮可见性
        binding.tvMatch.setVisibility(isMatch ? View.VISIBLE : View.GONE);

        boolean canRecharge = false;
        boolean canWithdraw = false;

        if (coin != null) {
            for (CoinEntity item : coin) {
                if ("IS_TRUE".equals(item.getIsRecharge())) {
                    canRecharge = true;
                }
                if ("IS_TRUE".equals(item.getIsWithdraw())) {
                    canWithdraw = true;
                }
            }
        }

        binding.tvRecharge.setVisibility(canRecharge ? View.VISIBLE : View.GONE);
        binding.tvExtract.setVisibility(canWithdraw ? View.VISIBLE : View.GONE);
    }

    private void initView() {
        binding.tvRecharge.setOnClickListener(v -> {
            dismiss();
            if (getActivity() != null) {
                RechargeActivity.actionStart(getActivity(), coin);
            }
        });

        binding.tvExtract.setOnClickListener(v -> {
            dismiss();
            if (getActivity() != null) {
                ExtractActivity.actionStart(getActivity(), coin);
            }
        });

        binding.tvMatch.setOnClickListener(v -> {
            if (getActivity() instanceof OperateCallback) {
                ((OperateCallback) getActivity()).toMatch();
            }
            dismiss();
        });

        // 点击空白区域关闭
        binding.getRoot().setOnClickListener(v -> dismiss());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    public interface OperateCallback {
        void toMatch();
    }
}