package com.bizzan.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.entity.ApiKeyEntity;
import com.bizzan.utils.WonderfulCommonUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;


public class ApiKeyAdapter extends BaseQuickAdapter<ApiKeyEntity, BaseViewHolder> {
    private Context mContext;

    public ApiKeyAdapter(Context context, @LayoutRes int layoutResId, @Nullable List<ApiKeyEntity> data) {
        super(layoutResId, data);
        this.mContext = context;

    }
    @Override
    protected void convert(final BaseViewHolder helper, ApiKeyEntity item) {
        helper.setText(R.id.tvApiKey, item.getApiKey());
        String permission = TextUtils.join(",", item.getPermissions());
        String[] bindIps = item.getBindIps();
        String ips ="";
        if (null != bindIps && bindIps.length>0) {
            ips = TextUtils.join(",", bindIps);
        }
        helper.setText(R.id.tvPermission, permission);
        helper.setText(R.id.tvIpWhitelist, ips);

        ImageView imgCopy = helper.getView(R.id.imgCopy);
        ImageView imgDelete = helper.getView(R.id.imgDelete);
        imgCopy.setOnClickListener(view -> {
            WonderfulCommonUtils.copyText(mContext, item.getApiKey());
            WonderfulToastUtils.showToast(R.string.copy_success);
        });

        imgDelete.setOnClickListener(view -> {
            if (null!=deleteCallback){
                deleteCallback.deleteApi(item);
            }
        });
    }

    public DeleteCallback deleteCallback;
    public void setDeleteCallback(DeleteCallback deleteCallback) {
        this.deleteCallback = deleteCallback;
    }

    public interface DeleteCallback {
        void deleteApi(ApiKeyEntity item);
    }



}
