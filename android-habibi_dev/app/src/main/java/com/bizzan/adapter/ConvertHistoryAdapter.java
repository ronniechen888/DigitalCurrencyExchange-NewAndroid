package com.bizzan.adapter;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.entity.ConvertHistoryEntity;
import com.bizzan.utils.LogUtil;
import com.bizzan.utils.WonderfulMathUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

public class ConvertHistoryAdapter extends BaseQuickAdapter<ConvertHistoryEntity, BaseViewHolder> {
    public ConvertHistoryAdapter(@LayoutRes int layoutResId, @Nullable List<ConvertHistoryEntity> data) {
        super(layoutResId, data);
    }


    @Override
    protected void convert(final BaseViewHolder helper, ConvertHistoryEntity item) {
        LogUtil.printE("item.getCreateTime==>"+item.getCreateTime());
        helper.setText(R.id.tv_from, WonderfulMathUtils.formatIntegerDecimal(item.getFromAmount())+" "+item.getFromUnit());
        helper.setText(R.id.tv_to, WonderfulMathUtils.formatIntegerDecimal(item.getToAmount())+" "+item.getToUnit());
        helper.setText(R.id.tv_time, item.getCreateTime());
    }
}
