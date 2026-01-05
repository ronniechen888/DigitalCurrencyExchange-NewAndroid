package com.bizzan.customview;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bizzan.R;
import com.bizzan.adapter.HomeAdapter;
import com.bizzan.entity.Currency;
import com.bizzan.utils.WonderfulCommonUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;


/**
 * 邀请码展现
 * @date 2025-11-30
 */
public class ReferrLinkPopup extends PopupWindow implements View.OnClickListener {

    private Context mContext;
    private View view;

    private TextView tvCopy;
    private ImageView imgLink;
    private Bitmap saveBitmap;

    private String sharkLink;
    public ReferrLinkPopup(Context context){
        this.mContext = context;
        initView(context);
    }

    private void initView(Context context){
        this.view = LayoutInflater.from(context).inflate(R.layout.referr_link_popup, null);
        tvCopy = view.findViewById(R.id.tvCopyLink);
        imgLink = view.findViewById(R.id.ivLink);

        initListener();
        this.setContentView(view);
        this.setWidth(ViewGroup.LayoutParams.MATCH_PARENT);
        this.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        this.setBackgroundDrawable(null);
        this.setFocusable(true);//解决点击view重新打开popwindow的问题
        this.setOutsideTouchable(true);//点击外部popupwindow消失
        this.setAnimationStyle(R.style.appAnimStyle);
    }

    private void initListener() {
        tvCopy.setOnClickListener(this);
    }

    public void showPopup(View view){
        this.showAtLocation(view, Gravity.BOTTOM, 0, 0);
        Handler handler = new Handler();
        handler.postDelayed(() -> ReferrLinkPopup.this.showAlphaBG(), 200);
    }

    /**
     * 点击popupWindow让背景变暗
     */
    private void showAlphaBG(){
        final WindowManager.LayoutParams lp = ((Activity)mContext).getWindow().getAttributes();
        lp.alpha = 0.2f;//代表透明程度，范围为0 - 1.0f
        ((Activity)mContext).getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        ((Activity)mContext).getWindow().setAttributes(lp);
        ReferrLinkPopup.this.setOnDismissListener(new OnDismissListener() {
            //退出popupWindow时取消暗背景
            @Override
            public void onDismiss() {
                lp.alpha = 1.0f;
                ((Activity)mContext).getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                ((Activity)mContext).getWindow().setAttributes(lp);
            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v == tvCopy){
            WonderfulCommonUtils.copyText(mContext, sharkLink);
            WonderfulToastUtils.showToast(R.string.copy_success);
        }
    }

    public void setQrcode(String url){
        this.sharkLink = url;
        imgLink.post(() -> {
            saveBitmap = createQRCode(url, Math.min(imgLink.getWidth(), imgLink.getHeight()));
            imgLink.setImageBitmap(saveBitmap);
        });
    }


    public static Bitmap createQRCode(String text, int size) {
        try {
            Hashtable<EncodeHintType, Object> hints = new Hashtable<>();
            hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
            hints.put(EncodeHintType.MARGIN, 2);   //设置白边大小 取值为 0- 4 越大白边越大
            BitMatrix bitMatrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size, hints);
            int[] pixels = new int[size * size];
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    if (bitMatrix.get(x, y)) {
                        pixels[y * size + x] = 0xff000000;
                    } else {
                        pixels[y * size + x] = 0xffffffff;
                    }
                }
            }
            Bitmap bitmap = Bitmap.createBitmap(size, size,
                    Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, size, 0, 0, size, size);
            return bitmap;
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }
}
