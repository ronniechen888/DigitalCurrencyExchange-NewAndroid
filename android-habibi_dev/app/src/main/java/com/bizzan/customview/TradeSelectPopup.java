package com.bizzan.customview;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.PopupWindow;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bizzan.R;
import com.bizzan.adapter.HomeAdapter;
import com.bizzan.entity.Currency;
import com.chad.library.adapter.base.BaseQuickAdapter;
import java.util.ArrayList;
import java.util.List;


/**
 * 交易对选择
 * @date 2025-11-27
 */
public class TradeSelectPopup extends PopupWindow implements View.OnClickListener {

    private Context mContext;
    private View view;
    private RecyclerView recyclerView;
    private HomeAdapter adapter;
    private List<Currency> currencyListAll = new ArrayList<>();

    public TradeSelectPopup(Context context){
        this.mContext = context;
        initView(context);
    }

    private void initView(Context context){
        this.view = LayoutInflater.from(context).inflate(R.layout.trade_select_popup, null);
        recyclerView = view.findViewById(R.id.recyclerView);
        initListener();
        initRvContent();
        this.setContentView(view);
        this.setWidth(ViewGroup.LayoutParams.MATCH_PARENT);
        this.setHeight(ViewGroup.LayoutParams.MATCH_PARENT);
        this.setBackgroundDrawable(null);
        this.setFocusable(true);//解决点击view重新打开popwindow的问题
        this.setOutsideTouchable(true);//点击外部popupwindow消失
        this.setAnimationStyle(R.style.appAnimStyle);
    }

    private void initListener() {
    }

    private void initRvContent() {
        // 涨幅榜的适配器
        recyclerView.setLayoutManager(new LinearLayoutManager(mContext));
        adapter = new HomeAdapter(currencyListAll);
        adapter.openLoadAnimation(BaseQuickAdapter.SCALEIN);
        adapter.isFirstOnly(true);
        adapter.setLoad(true);
        recyclerView.setAdapter(adapter);
        recyclerView.setHasFixedSize(true);
        recyclerView.setNestedScrollingEnabled(false);
        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                Currency item = currencyListAll.get(position);
               if (null != callBackListener){
                   callBackListener.itemClick(item);
               }
               dismiss();
            }
        });
    }

    public void showPopup(View view){
        this.showAtLocation(view, Gravity.BOTTOM, 0, 0);
        Handler handler = new Handler();
        handler.postDelayed(() -> TradeSelectPopup.this.showAlphaBG(), 200);
    }

    /**
     * 点击popupWindow让背景变暗
     */
    private void showAlphaBG(){
        final WindowManager.LayoutParams lp = ((Activity)mContext).getWindow().getAttributes();
        lp.alpha = 0.2f;//代表透明程度，范围为0 - 1.0f
        ((Activity)mContext).getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        ((Activity)mContext).getWindow().setAttributes(lp);
        TradeSelectPopup.this.setOnDismissListener(new OnDismissListener() {
            //退出popupWindow时取消暗背景
            @Override
            public void onDismiss() {
                lp.alpha = 1.0f;
                ((Activity)mContext).getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                ((Activity)mContext).getWindow().setAttributes(lp);
            }
        });
    }

    public void setData(List<Currency> currencys){
        currencyListAll.clear();
        currencyListAll.addAll(currencys);
        adapter.notifyDataSetChanged();
    }

    private CallBackListener callBackListener;
    public void setCallBackListener(CallBackListener callBackListener) {
        this.callBackListener = callBackListener;
    }

    @Override
    public void onClick(View v) {
    }

    private void clickItem(Currency item){
        if (null != callBackListener)
            callBackListener.itemClick(item);
        dismiss();
    }

    public interface CallBackListener{
        void itemClick(Currency item);
    }

}
