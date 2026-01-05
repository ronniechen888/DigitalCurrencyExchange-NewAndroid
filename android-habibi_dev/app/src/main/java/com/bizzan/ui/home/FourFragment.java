package com.bizzan.ui.home;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.bizzan.entity.Country;
import com.bizzan.ui.country.CountryActivity;
import com.bizzan.utils.LogUtil;
import com.google.android.material.tabs.TabLayout;
import com.bizzan.R;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.ui.my_order.MyOrderActivity;
import com.bizzan.ui.releaseAd.ReleaseAdsActivity;
import com.bizzan.ui.seller.SellerApplyActivity;
import com.bizzan.adapter.PagerAdapter;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseFragment;
import com.bizzan.base.BaseNestingTransFragment;
import com.bizzan.entity.CoinInfo;
import com.bizzan.app.UrlFactory;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulDpPxUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.bizzan.databinding.FragmentFourBinding;
import com.gyf.immersionbar.ImmersionBar;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Request;

/**
 * Created by Administrator on 2018/1/29.
 */

public class FourFragment extends BaseNestingTransFragment implements MainContract.FourView {
    public static final String TAG = FourFragment.class.getSimpleName();

    private FragmentFourBinding binding;

    private MainContract.FourPresenter presenter;
    private List<CoinInfo> coinInfos = new ArrayList<>();
    private PagerAdapter adapter;
    private ArrayList<String> tabs = new ArrayList<>();
    private List<BaseFragment> fragments = new ArrayList<>();
    private List<CoinInfo> saveCoinInfos;

    private Country country;
    private String countryName = "美国";
    private String localCurrency = "USD";

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_four;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentFourBinding.bind(rootView);

        initTheme();
        binding.tvBuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                titleBuyClick();
            }
        });
        binding.tvSell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                titleSellClick();
            }
        });
        binding.ivGoOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MyOrderActivity.actionStart(getActivity(), 0);
            }
        });
        binding.llBanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getApp().isLogin()) {
                    if (MyApplication.realVerified == 1) {
                        WonderfulOkhttpUtils.get().url(UrlFactory.getShangjia())
                                .addHeader("x-auth-token", SharedPreferenceInstance.getInstance().getTOKEN())
                                .build().execute(new StringCallback() {
                                    @Override
                                    public void onError(Request request, Exception e) {}
                                    @Override
                                    public void onResponse(String response) {
                                        try {
                                            LogUtil.printE("uc/approve/certified/business/status==>"+response);
                                            JSONObject jsonObject = new JSONObject(response);
                                            int code = jsonObject.optInt("code");
                                            if (code == 0) {
                                                JSONObject data = jsonObject.optJSONObject("data");
                                                int certifiedBusinessStatus = data.optInt("certifiedBusinessStatus");
                                                String reason = data.getString("detail");
                                                SellerApplyActivity.actionStart(getActivity(), certifiedBusinessStatus + "", reason);
                                            } else {
                                                WonderfulToastUtils.showToast(jsonObject.getString("message"));
                                            }
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                });
                    } else {
                        WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.realname)+"");
                    }
                } else {
                    startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
                }

            }
        });
        binding.ivReleseAd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getApp().isLogin()) {
                    if (MyApplication.realVerified == 1) {
                        MyOrderActivity.actionStart(getActivity(), 0);
                        //改成查看订单
//                        WonderfulOkhttpUtils.get().url(UrlFactory.getShangjia())
//                                .addHeader("x-auth-token", SharedPreferenceInstance.getInstance().getTOKEN())
//                                .build().execute(new StringCallback() {
//                                    @Override
//                                    public void onError(Request request, Exception e) {
//
//                                    }
//                                    @Override
//                                    public void onResponse(String response) {
//                                        Log.i("miao", "商家认证" + response);
//                                        try {
//                                            JSONObject jsonObject = new JSONObject(response);
//                                            int code = jsonObject.optInt("code");
//                                            if (code == 0) {
//                                                JSONObject jsonObject1 = jsonObject.optJSONObject("data");
//                                                int certifiedBusinessStatus = jsonObject1.optInt("certifiedBusinessStatus");
//                                                if (certifiedBusinessStatus == 2) {
//                                                    showBottomDialog();
//                                                } else {
//                                                    JSONObject data = jsonObject.optJSONObject("data");
//                                                    String reason = data.getString("detail");
//                                                    SellerApplyActivity.actionStart(getActivity(), certifiedBusinessStatus + "", reason);
//                                                }
//                                            } else {
//                                                WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.unknown_error)+"");
//                                            }
//                                        } catch (JSONException e) {
//                                            e.printStackTrace();
//                                        }
//                                    }
//                                });
                    } else {
                        WonderfulToastUtils.showToast(getActivity().getResources().getText(R.string.realname)+"");
                    }
                } else {
                    startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
                }
            }
        });
        if (savedInstanceState == null) presenter.all(localCurrency);
        else {
            saveCoinInfos = (List<CoinInfo>) savedInstanceState.getSerializable("coinInfos");
            recoveryFragments();
        }

        binding.llSeletedCountry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CountryActivity.actionStart(FourFragment.this);
            }
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case CountryActivity.RETURN_COUNTRY:
                if (data == null) return;
                country = (Country) data.getSerializableExtra("country");
                countryName = country.getZhName();
                String name = country.getName();
                String enName = country.getEnName();
                localCurrency = country.getLocalCurrency();
                int code = SharedPreferenceInstance.getInstance().getLanguageCode();
                if (code==1){
                    binding.tvCountry.setText(countryName);
                }else {
                    binding.tvCountry.setText(enName);
                }
                if (fragments.size() != 0) ((C2CFragment) fragments.get(binding.vp.getCurrentItem())).setRefreshCountry(countryName,localCurrency);
                break;
        }
    }

    private void showBottomDialog() {
        View popupView = getmActivity().getLayoutInflater().inflate(R.layout.popupwindow_fabi, null);
        LinearLayout my_buy = popupView.findViewById(R.id.my_buy);
        my_buy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ReleaseAdsActivity.actionStart(getActivity(), "0", null);
            }
        });
        LinearLayout my_sell = popupView.findViewById(R.id.my_sell);
        my_sell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ReleaseAdsActivity.actionStart(getActivity(), "1", null);
            }
        });
        PopupWindow window = new PopupWindow(popupView, WonderfulDpPxUtils.dip2px(getmActivity(), 300), WonderfulDpPxUtils.dip2px(getmActivity(), 120));
        window.setOutsideTouchable(true);
        window.setTouchable(true);
        window.setFocusable(true);
        window.setBackgroundDrawable(getmActivity().getResources().getDrawable(R.drawable.my_bg));
        window.update();
        window.getContentView().measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        int i = window.getWidth();
        int width = binding.ivReleseAd.getWidth();
        window.showAsDropDown(binding.ivReleseAd, -(i - width), 0);
    }

    private void titleSellClick() {
        binding.tvBuy.setEnabled(true);
        binding.tvSell.setEnabled(false);
        for (BaseFragment fragment : fragments) ((C2CFragment) fragment).setAdvertiseType("SELL");
        if (fragments.size() != 0) ((C2CFragment) fragments.get(binding.vp.getCurrentItem())).loadData();
    }

    private void titleBuyClick() {
        binding.tvBuy.setEnabled(false);
        binding.tvSell.setEnabled(true);
        for (BaseFragment fragment : fragments) ((C2CFragment) fragment).setAdvertiseType("BUY");
        if (fragments.size() != 0) ((C2CFragment) fragments.get(binding.vp.getCurrentItem())).loadData();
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
            ImmersionBar.setTitleBar(getActivity(), binding.llTitle);
            isSetTitle = true;
        }
    }

    @Override
    public void setPresenter(MainContract.FourPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void allSuccess(List<CoinInfo> obj) {
        if (binding.tab == null) {
            return;
        }
        if (obj == null || obj.size() == 0) return;
        coinInfos.clear();
        coinInfos.addAll(obj);
        tabs.clear();
        fragments.clear();
        for (CoinInfo coinInfo : coinInfos) {
            tabs.add(coinInfo.getUnit());
            fragments.add(C2CFragment.getInstance(coinInfo,countryName,localCurrency));
        }
        if (fragments.size() > 4) binding.tab.setTabMode(TabLayout.MODE_SCROLLABLE);
        else binding.tab.setTabMode(TabLayout.MODE_FIXED);
        if (adapter == null) {
            binding.vp.setAdapter(adapter = new PagerAdapter(getChildFragmentManager(), fragments, tabs));
            binding.tab.setupWithViewPager(binding.vp);
            binding.vp.setOffscreenPageLimit(fragments.size() - 1);
        } else adapter.notifyDataSetChanged();
        isNeedLoad = false;
    }

    @Override
    public void allFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(getmActivity(), code, toastMessage);
    }

    @Override
    protected String getmTag() {
        return TAG;
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putSerializable("coinInfos", (Serializable) coinInfos);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void addFragments() {
        //do  nothing
    }

    @Override
    protected void recoveryFragments() {
        if (saveCoinInfos == null || saveCoinInfos.size() == 0) return;
        coinInfos.clear();
        coinInfos.addAll(saveCoinInfos);
        tabs.clear();
        fragments.clear();
        for (int i = 0; i < coinInfos.size(); i++) {
            tabs.add(coinInfos.get(i).getUnit());
            fragments.add((C2CFragment) getChildFragmentManager().findFragmentByTag(makeFragmentName(binding.vp.getId(), i)));
        }
        if (fragments.size() > 4) binding.tab.setTabMode(TabLayout.MODE_SCROLLABLE);
        else binding.tab.setTabMode(TabLayout.MODE_FIXED);
        if (adapter == null) {
            binding.vp.setAdapter(adapter = new PagerAdapter(getChildFragmentManager(), fragments, tabs));
            binding.tab.setupWithViewPager(binding.vp);
            binding.vp.setOffscreenPageLimit(fragments.size() - 1);
        } else adapter.notifyDataSetChanged();
        isNeedLoad = false;
    }

//    @Override
//    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
//        return binding.getRoot();
//    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (binding != null) {
            binding = null;
        }
    }

    private void initTheme() {
        int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (mode == Configuration.UI_MODE_NIGHT_YES) {
//            binding.llBanner.setBackgroundResource(R.drawable.ic_fabi_white);
            binding.llBanner.setBackgroundResource(R.drawable.bg_f3f5f7);
        } else {
//            binding.llBanner.setBackgroundResource(R.drawable.ic_fabi_black);
            binding.llBanner.setBackgroundResource(R.drawable.bg_f3f5f7);
        }
    }
}