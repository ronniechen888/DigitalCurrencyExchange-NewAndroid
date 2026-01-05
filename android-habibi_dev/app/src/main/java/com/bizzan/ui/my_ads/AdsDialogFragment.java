package com.bizzan.ui.my_ads;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bizzan.R;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseDialogFragment;
import com.bizzan.entity.Ads;
import com.bizzan.utils.WonderfulDpPxUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.databinding.DialogFragmentAdsBinding;

/**
 * Created by Administrator on 2018/3/6.
 */

public class AdsDialogFragment extends BaseDialogFragment {

    private DialogFragmentAdsBinding binding;

    private Ads ads;

    public static AdsDialogFragment getInstance(Ads ads) {
        AdsDialogFragment fragment = new AdsDialogFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("ads", ads);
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
        return R.layout.dialog_fragment_ads;
    }

    @Override
    protected void initLayout() {
        window.setGravity(Gravity.BOTTOM);
        window.setWindowAnimations(R.style.bottomDialog);
        window.setLayout(MyApplication.getApp().getmWidth(), WonderfulDpPxUtils.dip2px(getActivity(), 150));
    }

    @Override
    protected void initView() {
        ads = (Ads) getArguments().getSerializable("ads");
        binding.tvEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((OperateCallback) getActivity()).edit(ads);
                dismiss();
            }
        });
        binding.tvReleaseAgain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                releaseOrOffShelf(ads);
                dismiss();
            }
        });
        binding.tvDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((OperateCallback) getActivity()).delete(ads);
                dismiss();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void releaseOrOffShelf(Ads ads) {
        if (this.ads.getStatus() == 0) ((OperateCallback) getActivity()).offShelf(ads);
        else ((OperateCallback) getActivity()).releaseAgain(ads);
    }

    @Override
    protected void fillWidget() {
        binding = DialogFragmentAdsBinding.bind(rootView);
        Drawable shangjia = getResources().getDrawable(R.drawable.icon_up_ads);
        Drawable xiajia = getResources().getDrawable(R.drawable.icon_down_ads);
        binding.image.setBackground(ads.getStatus() == 0 ? xiajia : shangjia);
        binding.textShangjia.setText(ads.getStatus() == 0 ?
                WonderfulToastUtils.getString(getActivity(), R.string.down_shelf) :
                WonderfulToastUtils.getString(getActivity(), R.string.up_shelf));
        binding.tvEdit.setVisibility(ads.getStatus() == 0 ? View.INVISIBLE : View.VISIBLE);
        binding.tvDelete.setVisibility(ads.getStatus() == 0 ? View.INVISIBLE : View.VISIBLE);
    }

    @Override
    protected void loadData() {
        // 加载数据逻辑
    }

    public void setAds(Ads ads) {
        this.ads = ads;
        fillWidget();
    }

    public interface OperateCallback {
        void edit(Ads ads);
        void releaseAgain(Ads ads);
        void offShelf(Ads ads);
        void delete(Ads ads);
    }
}