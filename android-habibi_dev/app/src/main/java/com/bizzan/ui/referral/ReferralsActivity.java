package com.bizzan.ui.referral;

import static com.bizzan.app.GlobalConstant.JSON_ERROR;
import static com.bizzan.app.GlobalConstant.OKHTTP_ERROR;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.text.TextUtils;
import android.view.View;

import com.bizzan.R;
import com.bizzan.app.MyApplication;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseActivity;
import com.bizzan.customview.ReferrLinkPopup;
import com.bizzan.databinding.ActivityReferralBinding;
import com.bizzan.entity.ConvertHistoryEntity;
import com.bizzan.entity.PromotionMyReward;
import com.bizzan.entity.ReferralsEntity;
import com.bizzan.entity.SymbolPrice;
import com.bizzan.entity.User;
import com.bizzan.utils.LogUtil;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCommonUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;

import okhttp3.Request;

public class ReferralsActivity extends BaseActivity {
    private ActivityReferralBinding binding; // 添加 ViewBinding 变量

    private ReferrLinkPopup referrLinkPopup;
    private String referralMsg;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, ReferralsActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
        }
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_referral;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 使用 ViewBinding 初始化视图
        binding = ActivityReferralBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getReferralsLink();
        getMyPromotion();

        binding.ibBack.setOnClickListener(v -> finish());
        binding.tvTip.setText(Html.fromHtml(getString(R.string.earnLoyaltyRefer)));
        binding.imgCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.imgCopy.setImageResource(R.drawable.icon_copy_success);
                copySuccess();
            }
        });

        binding.imgCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (null == referrLinkPopup){
                    referrLinkPopup = new ReferrLinkPopup(ReferralsActivity.this);
                }
                referrLinkPopup.showPopup(binding.imgCode);
                referrLinkPopup.setQrcode(referralMsg);
            }
        });
        binding.tvMyReferralsList.setOnClickListener(view -> {
            ReferralsListActivity.actionStart(ReferralsActivity.this);
        });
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

    private void copySuccess(){
        String referrLink = binding.tvReferrLink.getText().toString();
        LogUtil.printE("referrLink===>"+referrLink);
        WonderfulCommonUtils.copyText(this, referrLink);
        new Handler(getMainLooper()).postDelayed(() -> binding.imgCopy.setImageResource(R.drawable.icon_copy_referral_link),3000);
    }

    /**
     * 推广链接
     */
    private void getReferralsLink(){
        WonderfulOkhttpUtils.post().url(UrlFactory.getReferralsLink()).addHeader("x-auth-token", getToken()).build().execute(new StringCallback() {
            @Override
            public void onError(Request request, Exception e) {
                super.onError(request, e);
                LogUtil.printE("getReferralsLink==>"+e.getMessage());
            }
            @Override
            public void onResponse(String response) {
                LogUtil.printE("getReferralsLink==>" + response);
                try {
                    JSONObject object = new JSONObject(response);
                    if (object.optInt("code") == 0) {
                        ReferralsEntity referralsEntity = gson.fromJson(object.getJSONObject("data").toString(), ReferralsEntity.class);
                        setReferrals(referralsEntity.getPromotionPrefix()+referralsEntity.getPromotionCode());
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * 推广奖励
     */
    private void getMyPromotion(){
        WonderfulOkhttpUtils.post().url(UrlFactory.getMyPromotion())
                .addHeader("x-auth-token", getToken())
                .build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                       LogUtil.printE("获取我的推广佣金出错==>"+e.getMessage());
                    }
                    @Override
                    public void onResponse(String response) {
                        LogUtil.printE("获取推广佣金==>"+ response);
                        try {
                            JSONObject object = new JSONObject(response);
                            if (object.optInt("code") == 0) {
                                String object1 = object.getString("data");
                                if (!TextUtils.isEmpty(object1)){
                                    PromotionMyReward referralsReward = gson.fromJson(object.getJSONObject("data").toString(), PromotionMyReward.class);
                                    setReferralsReward(referralsReward.getLevelOne());
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    private void setReferralsReward(int levelOne) {
        binding.tvFriendsReferred.setText(String.valueOf(levelOne));
    }

    private void setReferrals(String referralMsg) {
        this.referralMsg = referralMsg;
        LogUtil.printE("referralMsg==>"+referralMsg);
        binding.tvReferrLink.setText(referralMsg);
    }
}