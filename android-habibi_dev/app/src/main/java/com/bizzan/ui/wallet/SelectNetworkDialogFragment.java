package com.bizzan.ui.wallet;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.List;

import com.bizzan.R;
import com.bizzan.base.BaseDialogFragment;
import com.bizzan.entity.CoinEntity;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.databinding.DialogFragmentChangeNetWorkBinding;
import com.bizzan.databinding.ItemSelectNetworkBinding;

/**
 * Created by Administrator on 2018/4/14 0014.
 */

public class SelectNetworkDialogFragment extends BaseDialogFragment {
    private static Context context1;
    private DialogFragmentChangeNetWorkBinding binding;
    private List<CoinEntity> coin;

    public static SelectNetworkDialogFragment getInstance(List<CoinEntity> coins, Context context) {
        SelectNetworkDialogFragment fragment = new SelectNetworkDialogFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("coins", (Serializable) coins);
        fragment.setArguments(bundle);
        context1 = context;
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.dialog_fragment_change_net_work;
    }

    @Override
    protected void initLayout() {
        window.setWindowAnimations(R.style.bottomDialog);
        window.setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.transparent)));

        WindowManager.LayoutParams params = window.getAttributes();
        params.gravity = Gravity.BOTTOM;
        params.width = ViewGroup.LayoutParams.MATCH_PARENT;
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        window.setAttributes(params);
    }

    /**
     * 获取 虚拟按键的高度
     * @param context
     * @return
     */
    public static int getBottomStatusHeight(Context context) {
        int totalHeight = getDpi(context);
        int contentHeight = getScreenHeight(context);
        return totalHeight - contentHeight;
    }

    //获取屏幕原始尺寸高度，包括虚拟功能键高度
    public static int getDpi(Context context) {
        int dpi = 0;
        WindowManager windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = windowManager.getDefaultDisplay();
        DisplayMetrics displayMetrics = new DisplayMetrics();
        @SuppressWarnings("rawtypes")
        Class c;
        try {
            c = Class.forName("android.view.Display");
            @SuppressWarnings("unchecked")
            Method method = c.getMethod("getRealMetrics", DisplayMetrics.class);
            method.invoke(display, displayMetrics);
            dpi = displayMetrics.heightPixels;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dpi;
    }

    /**
     * 获得屏幕高度
     *
     * @param context
     * @return
     */
    public static int getScreenHeight(Context context) {
        WindowManager wm = (WindowManager) context
                .getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics outMetrics = new DisplayMetrics();
        wm.getDefaultDisplay().getMetrics(outMetrics);
        return outMetrics.heightPixels;
    }

    @Override
    protected void initView() {
        // 原有的点击事件代码已注释，保持不变
    }

    public void huoQu() {
        // 原有的网络请求代码已注释，保持不变
    }

    @Override
    protected void fillWidget() {
        binding = DialogFragmentChangeNetWorkBinding.bind(rootView);
    }

    @Override
    protected void loadData() {
        coin = (List<CoinEntity>) getArguments().getSerializable("coins");
        if (coin != null) {
            for (final CoinEntity item : coin) {
                // 使用 ViewBinding 初始化 item 布局
                ItemSelectNetworkBinding itemBinding = ItemSelectNetworkBinding.inflate(LayoutInflater.from(context1), binding.llContainer, false);
                itemBinding.tvNet.setText(item.getProtocolName());
                itemBinding.tvNet.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        ((OperateCallback) getActivity()).onChange(item);
                        dismiss();
                    }
                });
                binding.llContainer.addView(itemBinding.getRoot());
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // 清理 ViewBinding 引用，不需要再调用 unbinder.unbind()
        binding = null;
    }

    public interface OperateCallback {
        void onChange(CoinEntity entity);
    }
}