package com.bizzan.ui.home;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ParseException;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bizzan.R;
import com.bizzan.adapter.WalletCoinAdapter;
import com.bizzan.adapter.shareApkImageAdapter;
import com.bizzan.app.MyApplication;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseTransFragment;
import com.bizzan.databinding.FragmentFiveBinding;
import com.bizzan.entity.Coin;
import com.bizzan.entity.CoinEntity;
import com.bizzan.entity.SafeSetting;
import com.bizzan.entity.User;
import com.bizzan.entity.WalletConstract;
import com.bizzan.ui.account_pwd.AccountPwdActivity;
import com.bizzan.ui.account_pwd.EditAccountPwdActivity;
import com.bizzan.ui.collection.PaymentMethodActivity;
import com.bizzan.ui.ctc.CTCActivity;
import com.bizzan.ui.entrust.TrustListActivity;
import com.bizzan.ui.exchange.FlashExchangeActivity;
import com.bizzan.ui.innovation.KuangJiActivity;
import com.bizzan.ui.kline.KlineActivity;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.ui.my_ads.AdsActivity;
import com.bizzan.ui.my_order.MyOrderActivity;
import com.bizzan.ui.myinfo.MyInfoActivity;
import com.bizzan.ui.referral.ReferralsActivity;
import com.bizzan.ui.setting.SettingActivity;
import com.bizzan.ui.wallet.WalletActivity;
import com.bizzan.ui.wallet.WalletListActivity;
import com.bizzan.ui.wallet_detail.WalletDetailActivity;
import com.bizzan.utils.LogUtil;
import com.bizzan.utils.SavePhoto;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCommonUtils;
import com.bizzan.utils.WonderfulMathUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.bizzan.widget.FivePopInvite;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.gyf.immersionbar.ImmersionBar;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

import okhttp3.Request;

/**
 * Created by Administrator on 2018/1/29.
 */

public class FiveFragment extends BaseTransFragment implements MainContract.FiveView, View.OnClickListener {
    public static final String TAG = FiveFragment.class.getSimpleName();
    // ViewBinding 实例
    private FragmentFiveBinding binding;
    public static double sumUsd = 0;
    double sumUsd_c = 0;
    double sumCny = 0;
    private MainContract.FivePresenter presenter;
    private SafeSetting safeSetting;
    private PopupWindow loadingPopup;
    private FivePopInvite fivePopInvite;
    private String dir = Environment.getExternalStorageDirectory().getAbsolutePath() + "/ATC/";//图片/
    private shareApkImageAdapter adapter;
    private WalletCoinAdapter walletAdapter; //资产列表
    private ArrayList<Integer> imagebitmap;
    private Map<String, List<CoinEntity>> mRWCoins = new HashMap<>(); //  充值，提现 的币种列表
    private List<Coin> showCoins = new ArrayList<>();//所有资产
    private List<Coin> assetCoins = new ArrayList<>();//所有资产
    private List<Coin> frozenCoins = new ArrayList<>();//冻结资产
    private List<Coin> availabelCoins = new ArrayList<>();//有效资产


    private boolean isHide =false;
    @Override
    protected int getLayoutId() {
        return R.layout.fragment_five;
    }

    /**
     * 初始化加载dialog
     */
    private void initLoadingPopup() {
        View loadingView = getLayoutInflater().inflate(R.layout.pop_loading, null);
        loadingPopup = new PopupWindow(loadingView, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        loadingPopup.setFocusable(true);
        loadingPopup.setClippingEnabled(false);
        loadingPopup.setBackgroundDrawable(new ColorDrawable());
    }

    /**
     * 显示加载框
     */
    @Override
    public void displayLoadingPopup() {
        loadingPopup.showAtLocation(getActivity().getWindow().getDecorView(), Gravity.CENTER, 0, 0);
    }

    /**
     * 隐藏加载框
     */
    @Override
    public void hideLoadingPopup() {
        if (loadingPopup != null) {
            loadingPopup.dismiss();
        }
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding =  FragmentFiveBinding.bind(rootView);
        biaoshi = -1;
        initLoadingPopup();

        binding.lineTop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //toLoginOrCenter();
                if (MyApplication.getApp().isLogin()) {
                    SettingActivity.actionStart(getmActivity());
                }

            }
        });

        binding.lineShoukuan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getApp().isLogin()) {
                    displayLoadingPopup();
                    accountClick();
                } else {
                    startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
                }
            }
        });

        binding.lineKuang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toKuangJi();
            }
        });

        binding.lineJypwd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getApp().isLogin()) {
                    displayLoadingPopup();
                    jyPwdClick();
                } else {
                    startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
                }
            }
        });

        binding.llAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getApp().isLogin()) {
                    displayLoadingPopup();
                    WalletActivity.actionStart(getActivity());
                } else {
                    startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
                }
            }
        });

        binding.lineZican.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getApp().isLogin()) {
                    displayLoadingPopup();
                    WalletDetailActivity.actionStart(getmActivity());
                } else {
                    startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
                }
            }
        });

        binding.lineCtc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CTCActivity.show(getActivity());
            }
        });

        binding.lineBibi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getApp().isLogin()) {
                    displayLoadingPopup();
                    TrustListActivity.show(getActivity(),1);
                } else {
                    startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
                }
            }
        });

        binding.lineSecurity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toLoginOrCenter();
            }
        });

        binding.llOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getApp().isLogin()) {
                    displayLoadingPopup();
                    MyOrderActivity.actionStart(getActivity(), 0);
                } else {
                    startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
                }
            }
        });
        binding.tvLogin.setOnClickListener(view -> {
            startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
        });

        binding.llAds.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getApp().isLogin()) {
                    if (MyApplication.realVerified == 1) {
                        WonderfulOkhttpUtils.get().url(UrlFactory.getShangjia())
                                .addHeader("x-auth-token", SharedPreferenceInstance.getInstance().getTOKEN())
                                .build().execute(new StringCallback() {
                                    @Override
                                    public void onError(Request request, Exception e) {

                                    }

                                    @Override
                                    public void onResponse(String response) {
                                        Log.i("miao", "商家认证" + response);
                                        try {
                                            JSONObject jsonObject = new JSONObject(response);
                                            int code = jsonObject.optInt("code");
                                            if (code == 0) {
                                                JSONObject jsonObject1 = jsonObject.optJSONObject("data");
                                                int certifiedBusinessStatus = jsonObject1.optInt("certifiedBusinessStatus");
                                                if (certifiedBusinessStatus == 2) {
                                                    displayLoadingPopup();
                                                    AdsActivity.actionStart(getActivity(), MyApplication.getApp().getCurrentUser().getUsername(), MyApplication.getApp().getCurrentUser().getAvatar());
                                                } else {
                                                    WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.shangjia) + "");
                                                }
                                            } else {
                                                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.unknown_error) + "");
                                            }
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                });
                    }
                } else {
                    startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
                }
            }
        });

        binding.llSafe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toLoginOrCenter();
            }
        });

        binding.llSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getApp().isLogin()) {
                    SettingActivity.actionStart(getmActivity());
                }
            }
        });

        binding.layDespoit.setOnClickListener(view -> {
            if (MyApplication.getApp().isLogin()) {
                WalletListActivity.actionStart(getmActivity(), mRWCoins, 1);
            } else {
                startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
            }
        });
        binding.layWithdraw.setOnClickListener(view -> {
            if (MyApplication.getApp().isLogin()) {
                WalletListActivity.actionStart(getmActivity(), mRWCoins, 2);
            } else {
                startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
            }
        });
        binding.layExchange.setOnClickListener(view -> {
            if (MyApplication.getApp().isLogin()) {
                FlashExchangeActivity.actionStart(getActivity());
            } else {
                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            }
        });
        binding.layHistory.setOnClickListener(v -> {
            if (MyApplication.getApp().isLogin()) {
                displayLoadingPopup();
                TrustListActivity.show(getActivity(),1);
            } else {
                startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
            }
        });
        binding.layReferral.setOnClickListener(view -> {
            if (MyApplication.getApp().isLogin()) {
                ReferralsActivity.actionStart(getActivity());
            } else {
                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.text_xian_login) + "");
            }

        });
        binding.layAssets.setOnClickListener(this);
        binding.layFrozen.setOnClickListener(this);
        binding.layAvailable.setOnClickListener(this);

        binding.imgShowAsset.setOnClickListener(this);
        binding.tvMyPromotionCode.setOnClickListener(this);
        imagebitmap = new ArrayList<>();
        imagebitmap.add(R.drawable.invite1);
        imagebitmap.add(R.drawable.invite2);
        imagebitmap.add(R.drawable.invite3);

        isHide = SharedPreferenceInstance.getInstance().getUserAssetStatus();
        setAssetStatusImg();
    }

    private void toKuangJi(){
        if (MyApplication.getApp().isLogin()) {
            KuangJiActivity.actionStart(getActivity());
        } else {
            startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        hideLoadingPopup();
    }

    @Override
    public void onStart() {
        super.onStart();
        hideLoadingPopup();
    }

    private void toLoginOrCenter() {
        if (MyApplication.getApp().isLogin()) {
            MyInfoActivity.actionStart(getActivity());
        } else {
            startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
        }
    }

    @Override
    protected void obtainData() {
    }

    @Override
    protected void fillWidget() {
    }

    private void initRvWallet() {
        LinearLayoutManager manager = new LinearLayoutManager(getmActivity(), LinearLayoutManager.VERTICAL, false);
        binding.mRecyclerView.setLayoutManager(manager);
        walletAdapter = new WalletCoinAdapter(R.layout.adapter_wallet_coin, showCoins);
        walletAdapter.openLoadAnimation(BaseQuickAdapter.SCALEIN);
        walletAdapter.isFirstOnly(true);
        binding.mRecyclerView.setAdapter(walletAdapter);
        binding.mRecyclerView.setHasFixedSize(true);
        binding.mRecyclerView.setNestedScrollingEnabled(false);
        walletAdapter.setOnItemClickListener((adapter, view, position) -> {
            String coinName =FiveFragment.this.walletAdapter.getData().get(position).getCoin().getName();
            if (!TextUtils.isEmpty(coinName)&&!TextUtils.equals(coinName,"USDT")){
                KlineActivity.actionStart(getActivity(), coinName+"/USDT", "1");
            }
        });
    }

    @Override
    protected void loadData() {
        if (MyApplication.getApp().isLogin()) {
            loginingViewText();
        } else {
            notLoginViewText();
            appIsLogin(false);
        }
        initRvWallet();
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(getActivity(), binding.llMyinfo);
            isSetTitle = true;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case NewLoginActivity.RETURN_LOGIN:
                if (resultCode == Activity.RESULT_OK && getUserVisibleHint() && MyApplication.getApp().isLogin()) {
                    loginingViewText();
                } else if (resultCode == Activity.RESULT_CANCELED) {
                    notLoginViewText();
                }
                break;
            default:
        }
    }

    private void notLoginViewText() {
        try {
            sumCny = 0.00;
            sumUsd = 0.000000;
            binding.tvNickName.setText(getActivity().getResources().getText(R.string.not_logged_in));
            binding.tvLevelOneCount.setText("—");
            binding.tvLevelTwoCount.setText("—");
            binding.tvEstimatedReward.setText("—");
            binding.tvCurrentLevel.setText("—");
//            Glide.with(getActivity().getApplicationContext()).load(R.mipmap.icon_default_header).into(binding.ivHeader);
        } catch (Exception e) {

        }
    }

    private void loginingViewText() {
        try {
            appIsLogin(true);
            presenter.myWallet(getmActivity().getToken());//获取现货资产
            presenter.myWallet_Constract(getmActivity().getToken());//合区合约资产
            presenter.getCoinList(getmActivity().getToken());//获取资产列表
            presenter.safeSetting(getmActivity().getToken());
            User user = MyApplication.getApp().getCurrentUser();
            binding.tvNickName.setText(user.getUsername());
            binding.tvLevelOneCount.setText(String.valueOf(user.getFirstLevel()));
            binding.tvLevelTwoCount.setText(String.valueOf(user.getSecondLevel()));
            binding.tvCurrentLevel.setText(this.getPartnerNameByCount(user.getFirstLevel()));
            binding.tvEstimatedReward.setText("0");
            if (!WonderfulStringUtils.isEmpty(user.getAvatar())) {
                Glide.with(getActivity().getApplicationContext()).load(user.getAvatar()).error(R.mipmap.icon_default_header).into(binding.ivHeader);
            } else {
                //Glide.with(getActivity().getApplicationContext()).load(R.mipmap.icon_default_header).into(binding.ivHeader);
            }
            this.presenter.myPromotion(getmActivity().getToken());
        } catch (Exception e) {

        }
    }

    private String getPartnerNameByCount(int count) {
        if (count > 0) {
            return "L1";
        }
        if (count > 10) {
            return "L2";
        }
        if (count > 100) {
            return "L3";
        }
        if (count > 500) {
            return "L4";
        }
        if (count > 1500) {
            return "L5";
        }
        if (count > 3000) {
            return "L6";
        }
        return "L0";
    }

    @Override
    public void setPresenter(MainContract.FivePresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void myPromotionSuccess(JSONObject ret) {
        if (ret == null) {
            return;
        }
        try {
            binding.tvEstimatedReward.setText(ret.getString("estimatedReward"));
            binding.tvLevelOneCount.setText(ret.getString("levelOne"));
            binding.tvLevelTwoCount.setText(ret.getString("levelTwo"));
        } catch (JSONException e) {
            binding.tvEstimatedReward.setText("—");
        }
    }

    @Override
    public void myPromotionFail(Integer code, String toastMessage) {
        binding.tvEstimatedReward.setText("-");
    }

    @Override
    public void onGetCoins(List<CoinEntity> datas) {
        mRWCoins.clear();
        for (int i = 0; i < datas.size(); i++) {
            CoinEntity item = datas.get(i);
            if (TextUtils.isEmpty(datas.get(i).getCoinName())) {
                continue;
            }
            if (!mRWCoins.containsKey(item.getCoinName())) {
                List<CoinEntity> items = new ArrayList<>();
                mRWCoins.put(item.getCoinName(), items);
            }
            mRWCoins.get(item.getCoinName()).add(item);
        }
    }

    @Override
    public void myWalletSuccess(List<Coin> obj) {
        LogUtil.printE("钱包资产获取结果==>"+obj);
        if (obj == null) {
            return;
        }
        calcuTotal(obj);
        /***************根据图片URL过滤不显示的资产 2025-11-06 start*************/
        this.assetCoins.clear();
        this.frozenCoins.clear();
        this.availabelCoins.clear();
        for (Coin itemC : obj){
            if (null!=itemC.getCoin() &&!TextUtils.isEmpty(itemC.getCoin().getIconUrl())){
                this.assetCoins.add(itemC);
                if (itemC.getBalance()>0){
                    this.availabelCoins.add(itemC);
                }
                if (itemC.getFrozenBalance()>0){
                    this.frozenCoins.add(itemC);
                }
            }
        }
        /***************根据图片URL过滤不显示的资产 2025-11-06 end*************/
        setAssetsSelected();

    }

    @Override
    public void myWalletSuccess_Constract(List<WalletConstract> obj) {
        if (obj == null) return;
        calcuConsTotal(obj);
    }

    private void calcuTotal(List<Coin> coins) {
        sumUsd = 0;
        sumCny = 0;
        for (Coin coin : coins) {
            sumUsd += ((coin.getBalance()+coin.getFrozenBalance())* coin.getCoin().getUsdRate());
//            sumCny += (coin.getBalance() * coin.getCoin().getCnyRate());
        }
        setTotalAsset();
    }

    private void calcuConsTotal(List<WalletConstract> contract) {
        sumUsd_c = 0;
        for (WalletConstract constract : contract) {
            // 总额计算包含可用余额与冻结余额的总和
            sumUsd_c += (constract.getUsdtBalance() + constract.getUsdtFrozenBalance() + constract.getUsdtBuyPrincipalAmount()
                    + constract.getUsdtSellPrincipalAmount() + constract.getUsdtTotalProfitAndLoss());
        }
        setTotalAsset();
    }

    private void setTotalAsset() {
        try {
            if ( MyApplication.getApp().isLogin()){
                String showTotalAsset = "$ " + WonderfulMathUtils.processAmount(WonderfulMathUtils.getRundNumber(sumUsd + sumUsd_c, 2, null));
                binding.tvTotalAssets.setText(isHide?"****":showTotalAsset);
            }else{
                binding.tvTotalAssets.setText(isHide?"****":"$0.0");
            }
        } catch (Exception e) {
            binding.tvTotalAssets.setText("$0.0");
        }
    }


    @Override
    public void myWalletFail(Integer code, String toastMessage) {
        biaoshi = 1;
        MyApplication.getApp().setCurrentUser(null);
        notLoginViewText();
        if (code == 4000) {
            SharedPreferenceInstance.getInstance().saveaToken("");
            SharedPreferenceInstance.getInstance().saveTOKEN("");
        }
    }

    private void accountClick() {
        if (safeSetting == null) {
            return;
        }
        hideLoadingPopup();
        if (safeSetting.getRealVerified() == 1 && safeSetting.getFundsVerified() == 1) {
            PaymentMethodActivity.actionStart(getActivity());
        } else {
            WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.password_realname) + "");
        }
    }

    public void jyPwdClick() {
        if (safeSetting == null) return;
        if (safeSetting.getFundsVerified() == 0) AccountPwdActivity.actionStart(getmActivity());
        else if (safeSetting.getFundsVerified() == 1)
            EditAccountPwdActivity.actionStart(getmActivity());
    }

    private int biaoshi = -1;

    @Override
    public void safeSettingSuccess(SafeSetting obj) {
        if (obj == null) {
            return;
        }
        this.safeSetting = obj;
        MyApplication.number = safeSetting.getMobilePhone();
    }

    @Override
    public void safeSettingFail(Integer code, String toastMessage) {
        if (code == 4000) {
            MyApplication.getApp().setCurrentUser(null);
            SharedPreferenceInstance.getInstance().saveaToken("");
            SharedPreferenceInstance.getInstance().saveTOKEN("");
            notLoginViewText();
        }
        //do nothing
    }

    @Override
    protected String getmTag() {
        return TAG;
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onClick(View view) {
        // 使用 ViewBinding 生成的 ID 常量
        if (view.getId() == binding.tvMyPromotionCode.getId()) {
            if (MyApplication.getApp().isLogin()) {
                User user = MyApplication.getApp().getCurrentUser();
                adapter = new shareApkImageAdapter(R.layout.item_pop_five_invite, imagebitmap, user.getPromotionCode(), user.getPromotionPrefix());
                fivePopInvite = new FivePopInvite(getActivity(), adapter, this);
                fivePopInvite.showAtLocation(getActivity().findViewById(R.id.llRoot), Gravity.BOTTOM, 0, 0);
            } else {
                startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
            }
        } else if (view.getId() == R.id.tv_copy) {
            User user = MyApplication.getApp().getCurrentUser();
            String myInviteLink = user.getPromotionPrefix() + user.getPromotionCode();
            WonderfulCommonUtils.copyText(getActivity(), myInviteLink);
            WonderfulToastUtils.showToast(R.string.copy_success);
            if (fivePopInvite != null && fivePopInvite.isShowing()) {
                fivePopInvite.dismiss();
            }
        } else if (view.getId() == R.id.tv_save) {
            if (fivePopInvite != null && fivePopInvite.index == 9) {
                WonderfulToastUtils.showToast(R.string.posters);
                return;
            }
            saveImage();
            if (fivePopInvite != null && fivePopInvite.isShowing()) {
                fivePopInvite.dismiss();
            }
        } else if (view.getId() == R.id.tv_cancel) {
            if (fivePopInvite != null && fivePopInvite.isShowing()) {
                fivePopInvite.dismiss();
            }
        }else if (view.getId()== R.id.imgShowAsset){
            isHide = !isHide;
            setAssetStatusImg();
            SharedPreferenceInstance.getInstance().saveUserAssetStatus(isHide);
            setTotalAsset();
        }else if (view.getId()==R.id.layAssets){
            setAssetsSelected();
        }else if (view.getId()==R.id.layFrozen){
            setFrozenSelected();
        }else if (view.getId()==R.id.layAvailable){
            setAvailableSelected();
        }
    }

    private void setAssetStatusImg(){
        if (isHide) {
            //隐藏
            binding.imgShowAsset.setImageResource(R.drawable.icon_data_hide);
        } else {
            binding.imgShowAsset.setImageResource(R.drawable.icon_data_show);
        }
    }

    private void saveImage() {
        binding.img.setImageBitmap(selectimage());
        binding.img.setVisibility(View.VISIBLE);
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    //创建savephoto类保存图片
                    SavePhoto savePhoto = new SavePhoto(getActivity());
                    savePhoto.SaveBitmapFromView(binding.img, dir);
                    binding.img.setVisibility(View.GONE);
                    WonderfulToastUtils.showToast(R.string.savelocally);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        }, 50);
    }

    private Bitmap selectimage() {
        int index = fivePopInvite.index;
        User user = MyApplication.getApp().getCurrentUser();
        LayoutInflater inflater = (LayoutInflater) getActivity().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View inflate = inflater.inflate(R.layout.item_pop_five_invite, null);
        RelativeLayout rl_img = inflate.findViewById(R.id.rl_img);
        ImageView img = inflate.findViewById(R.id.img);
        ImageView iv_code_address = inflate.findViewById(R.id.iv_code_address);
        iv_code_address.setImageBitmap(createQRCodeBitmap(user.getPromotionPrefix()+user.getPromotionCode(), 150, 150, "UTF-8", "H", "1", Color.BLACK, Color.WHITE));
        switch (index) {
            case 0:
                img.setImageResource(R.drawable.invite1);
                break;
            case 1:
                img.setImageResource(R.drawable.invite2);
                break;
            case 2:
                img.setImageResource(R.drawable.invite3);
                break;
            default:
                WonderfulToastUtils.showToast(R.string.posters);
                break;
        }
        return generatBitmap(rl_img);
    }

    /**
     * @param relativeLayout 要转化为图片的布局
     */
    private static Bitmap generatBitmap(RelativeLayout relativeLayout) {
        relativeLayout.setDrawingCacheEnabled(true);
        relativeLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        relativeLayout.layout(0, 0, relativeLayout.getMeasuredWidth(), relativeLayout.getMeasuredHeight());
        relativeLayout.buildDrawingCache();
        Bitmap bitmap = Bitmap.createBitmap(relativeLayout.getDrawingCache());
        relativeLayout.setDrawingCacheEnabled(false);
        relativeLayout.setGravity(Gravity.BOTTOM);//因为刚刚重新测量布局一次，需要重新设置view最x

        return bitmap;
    }

    public Bitmap createQRCodeBitmap(String content, int width, int height,
                                     String character_set, String error_correction_level,
                                     String margin, int color_black, int color_white) {
        // 字符串内容判空
        if (TextUtils.isEmpty(content)) {
            return null;
        }
        // 宽和高>=0
        if (width < 0 || height < 0) {
            return null;
        }
        try {
            /** 1.设置二维码相关配置 */
            Hashtable<EncodeHintType, String> hints = new Hashtable<>();
            // 字符转码格式设置
            if (!TextUtils.isEmpty(character_set)) {
                hints.put(EncodeHintType.CHARACTER_SET, character_set);
            }
            // 容错率设置
            if (!TextUtils.isEmpty(error_correction_level)) {
                hints.put(EncodeHintType.ERROR_CORRECTION, error_correction_level);
            }
            // 空白边距设置
            if (!TextUtils.isEmpty(margin)) {
                hints.put(EncodeHintType.MARGIN, margin);
            }
            /** 2.将配置参数传入到QRCodeWriter的encode方法生成BitMatrix(位矩阵)对象 */
            BitMatrix bitMatrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, width, height, hints);

            /** 3.创建像素数组,并根据BitMatrix(位矩阵)对象为数组元素赋颜色值 */
            int[] pixels = new int[width * height];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    //bitMatrix.get(x,y)方法返回true是黑色色块，false是白色色块
                    if (bitMatrix.get(x, y)) {
                        pixels[y * width + x] = color_black;//黑色色块像素设置
                    } else {
                        pixels[y * width + x] = color_white;// 白色色块像素设置
                    }
                }
            }
            /** 4.创建Bitmap对象,根据像素数组设置Bitmap每个像素点的颜色值,并返回Bitmap对象 */
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            return bitmap;
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void appIsLogin(boolean isLogin){
        binding.layNotLogin.setVisibility(isLogin?View.GONE:View.VISIBLE);
        binding.mRecyclerView.setVisibility(isLogin?View.VISIBLE:View.GONE);

    }


    private void setAssetsSelected() {
        this.showCoins.clear();
        this.showCoins.addAll(this.assetCoins);
        binding.tvAssets.setSelected(true);
        binding.assetUnderline.setVisibility(View.VISIBLE);
        binding.tvFrozen.setSelected(false);
        binding.frozenUnderline.setVisibility(View.INVISIBLE);
        binding.tvAvailable.setSelected(false);
        binding.availableUnderline.setVisibility(View.INVISIBLE);
        binding.tvNoData.setVisibility(View.GONE);
        binding.mRecyclerView.setVisibility(View.VISIBLE);
        walletAdapter.setAssetType(1);
        walletAdapter.notifyDataSetChanged();
    }

    private void setFrozenSelected() {
        this.showCoins.clear();
        this.showCoins.addAll(this.frozenCoins);
        binding.tvAssets.setSelected(false);
        binding.assetUnderline.setVisibility(View.INVISIBLE);
        binding.tvFrozen.setSelected(true);
        binding.frozenUnderline.setVisibility(View.VISIBLE);
        binding.tvAvailable.setSelected(false);
        binding.availableUnderline.setVisibility(View.INVISIBLE);
        binding.tvNoData.setVisibility(this.frozenCoins.isEmpty()?View.VISIBLE:View.GONE);
        binding.mRecyclerView.setVisibility(this.frozenCoins.isEmpty()?View.GONE:View.VISIBLE);
        walletAdapter.setAssetType(2);
        walletAdapter.notifyDataSetChanged();
    }

    private void setAvailableSelected() {
        this.showCoins.clear();
        this.showCoins.addAll(this.availabelCoins);
        binding.tvAssets.setSelected(false);
        binding.assetUnderline.setVisibility(View.INVISIBLE);
        binding.tvFrozen.setSelected(false);
        binding.frozenUnderline.setVisibility(View.INVISIBLE);
        binding.tvAvailable.setSelected(true);
        binding.availableUnderline.setVisibility(View.VISIBLE);
        binding.tvNoData.setVisibility(this.availabelCoins.isEmpty()?View.VISIBLE:View.GONE);
        binding.mRecyclerView.setVisibility(this.availabelCoins.isEmpty()?View.GONE:View.VISIBLE);
        walletAdapter.setAssetType(3);
        walletAdapter.notifyDataSetChanged();
    }


}