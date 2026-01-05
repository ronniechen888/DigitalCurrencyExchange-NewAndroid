package com.bizzan.ui.referral;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bizzan.R;
import com.bizzan.adapter.MyReferralAdapter;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityReferralListBinding;
import com.bizzan.entity.PromotionRecord;
import com.bizzan.utils.LogUtil;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import okhttp3.Request;

public class ReferralsListActivity extends BaseActivity {
    private ActivityReferralListBinding binding; // 添加 ViewBinding 变量
    private MyReferralAdapter myReferralAdapter;
    private List<PromotionRecord> promotionRecords = new ArrayList<>();//所有资产

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, ReferralsListActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_referral_list;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 使用 ViewBinding 初始化视图
        binding = ActivityReferralListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initRvWallet();
        getPromotion();
        binding.ibBack.setOnClickListener(v -> finish());

    }


    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {
    }

    @Override
    protected void loadData() {

    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle); // 修改为使用 binding
            isSetTitle = true;
        }
    }

    private void initRvWallet() {
        LinearLayoutManager manager = new LinearLayoutManager(ReferralsListActivity.this, LinearLayoutManager.VERTICAL, false);
        binding.mRecyclerView.setLayoutManager(manager);
        myReferralAdapter = new MyReferralAdapter(R.layout.adapter_referrals, promotionRecords);
        myReferralAdapter.openLoadAnimation(BaseQuickAdapter.SCALEIN);
        myReferralAdapter.isFirstOnly(true);
        binding.mRecyclerView.setAdapter(myReferralAdapter);
        binding.mRecyclerView.setHasFixedSize(true);
        binding.mRecyclerView.setNestedScrollingEnabled(false);
    }

    private void getPromotion(){
        WonderfulOkhttpUtils.post().url(UrlFactory.getPromotionUrl())
                .addHeader("x-auth-token", getToken())
                .addParams("pageNo", "1").addParams("pageSize", "30")
                .build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        LogUtil.printE( "推广好友记录出错==>" + e.getMessage());
                    }

                    @Override
                    public void onResponse(String response) {
                        LogUtil.printE("推广好友记录回执===>" + response);
                        try {
                            JSONObject object = new JSONObject(response);
                            if (object.optInt("code") == 0) {
                                List<PromotionRecord> objs = gson.fromJson(object.getJSONArray("data").toString(), new TypeToken<List<PromotionRecord>>() {}.getType());
                                setPromotionRecord(objs);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    private void setPromotionRecord(List<PromotionRecord> objs) {
    if (null!= objs && !objs.isEmpty()){
        this.promotionRecords.clear();
        this.promotionRecords.addAll(objs);
        binding.tvEmpty.setVisibility(View.GONE);
        binding.mRecyclerView.setVisibility(View.VISIBLE);
        myReferralAdapter.notifyDataSetChanged();
    }else{
        binding.tvEmpty.setVisibility(View.VISIBLE);
        binding.mRecyclerView.setVisibility(View.GONE);
    }

    }

}