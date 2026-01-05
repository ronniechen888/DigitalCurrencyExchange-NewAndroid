package com.bizzan.ui.home;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.bizzan.R;
import com.bizzan.databinding.FragmentOneBinding;
import com.bizzan.entity.CoinEntity;
import com.bizzan.ui.aboutus.CustomerServiceActivity;
import com.bizzan.ui.innovation.InnovationLabActivity;
import com.bizzan.ui.wallet.WalletListActivity;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import com.bizzan.entity.Coin;
import com.bizzan.entity.WalletConstract;
import com.bizzan.ui.chatlist.ChatListActivity;
import com.bizzan.ui.ctc.CTCActivity;
import com.bizzan.ui.home.presenter.CommonPresenter;
import com.bizzan.ui.home.presenter.ICommonView;
import com.bizzan.ui.kline.KlineActivity;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.ui.message_detail.MessageDetailActivity;
import com.bizzan.ui.myinfo.MyInfoActivity;
import com.bizzan.ui.setting.GongGaoActivity;
import com.bizzan.ui.setting.HelpActivity;
import com.bizzan.adapter.BannerImageLoader;
import com.bizzan.adapter.HomeAdapter;
import com.bizzan.adapter.HomeOneAdapter;
import com.bizzan.app.GlobalConstant;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseTransFragment;
import com.bizzan.entity.BannerEntity;
import com.bizzan.entity.Currency;
import com.bizzan.entity.LunBoBean;
import com.bizzan.entity.Message;
import com.bizzan.app.UrlFactory;
import com.bizzan.ui.wallet.WalletActivity;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulMathUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smart.refresh.header.MaterialHeader;
import com.scwang.smart.refresh.layout.api.RefreshLayout;
import com.scwang.smart.refresh.layout.listener.OnRefreshListener;
import com.sunfusheng.marqueeview.MarqueeView;
import com.youth.banner.Banner;
import com.youth.banner.BannerConfig;
import com.youth.banner.Transformer;
import com.youth.banner.listener.OnBannerListener;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.bizzan.app.Injection;

import okhttp3.Request;

/**
 * Created by Administrator on 2018/1/7.
 */

public class OneFragment extends BaseTransFragment implements com.bizzan.ui.home.MainContract.OneView, ICommonView {
    public static final String TAG = OneFragment.class.getSimpleName();

    private FragmentOneBinding binding;

    private List<String> imageUrls = new ArrayList<>();
    private List<LunBoBean> banners = new ArrayList<>();
    private List<Integer> localImageUrls = new ArrayList<Integer>() {{
        add(R.mipmap.icon_banner);
    }};
    private List<Currency> currencies = new ArrayList<>();
    private List<Currency> currenciesTwo = new ArrayList<>();
    private List<Currency> showCurrencies = new ArrayList<>();
    private HomeOneAdapter adapter;
    private MainContract.OnePresenter presenter;

    private CommonPresenter commonPresenter;
    private String sysAdvertiseLocation = "1";

    private List<Coin> coins = new ArrayList<>();
    private List<WalletConstract> contract = new ArrayList<>();
    double sumUsd = 0;
    double sumCny = 0;
    double sumUsd_c = 0;
    double sumCny_c = 0;
    // 加载框
    private PopupWindow loadingPopup;
    private HomeAdapter mHomeAdapter;
    private int showCurrenciesFlag=1;

    private Map<String, List<CoinEntity>> mRWCoins = new HashMap<>(); //  充值，提现 的币种列表
    private boolean isHide =false;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_one;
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
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called");

        // 检查 View 是否已经创建
        if (getView() != null && binding != null) {
            if (binding.banner != null) {
                binding.banner.startAutoPlay();
            }
            if (binding.marqueeView != null && !binding.marqueeView.isFlipping()) {
                binding.marqueeView.startFlipping();
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "onPause called");

        // 检查 View 是否已经创建
        if (getView() != null && binding != null) {
            if (binding.banner != null) {
                binding.banner.stopAutoPlay();
            }
            if (binding.marqueeView != null) {
                binding.marqueeView.stopFlipping();
            }
        }
    }

    private void loginingViewText() {
        try {
            binding.textLoginbtn.setVisibility(View.GONE);
            binding.textTotalassets.setVisibility(View.VISIBLE);
            String showTotalAsset = "$ " + WonderfulMathUtils.getRundNumber(sumUsd + sumUsd_c, 4, null);
            binding.textTotalassets.setText(showTotalAsset);
            binding.textLogin.setText(getActivity().getResources().getText(R.string.login_assets));
        } catch (Exception e) {

        }
    }

    private void notLoginViewText() {
        try {
            binding.textLoginbtn.setVisibility(View.VISIBLE);
            binding.textTotalassets.setVisibility(View.GONE);
            binding.textLogin.setText(getActivity().getResources().getText(R.string.login_view));
        } catch (Exception e) {

        }
    }

    @Override
    protected String getmTag() {
        return TAG;
    }

    private void dialogShow2() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), R.style.custom_dialog);
        final Dialog dialog = builder.create();
        dialog.show();
        LayoutInflater inflater = LayoutInflater.from(getActivity());
        View v = inflater.inflate(R.layout.dialog_lock, null);
        dialog.getWindow().setContentView(v);
        TextView content = v.findViewById(R.id.text_quxiao);
        final CheckBox checkbox = v.findViewById(R.id.checkbox);
        content.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkbox.isChecked()) {
                    SharedPreferenceInstance.getInstance().saveTishi(checkbox.isChecked());
                }
                dialog.dismiss();
            }
        });
        TextView text_queding = v.findViewById(R.id.text_queding);
        text_queding.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getApp().isLogin()) {
                    if (checkbox.isChecked()) {
                        SharedPreferenceInstance.getInstance().saveTishi(checkbox.isChecked());
                    }
                    dialog.dismiss();
                    MyInfoActivity.actionStart(getActivity());
                } else {
                    startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
                }
            }
        });

    }

//    @Override
//    protected boolean isImmersionBarEnabled() {
//        return false;
//    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentOneBinding.bind(rootView);
//        立即初始化必要的视图
        initBanner();
        initMarqueeView();

        initLoadingPopup();
        getMessage();
        new CommonPresenter(Injection.provideTasksRepository(getActivity().getApplicationContext()), this);


        isHide = SharedPreferenceInstance.getInstance().getUserAssetStatus();
        setAssetStatusImg();

        binding.lineZichan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MyApplication.getApp().isLogin()) {
                    WalletActivity.actionStart(getActivity());
                } else {
                    startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
                }
            }
        });

        binding.lineCtc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CTCActivity.actionStart(getmActivity());
            }
        });

        binding.lineHelp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HelpActivity.actionStart(getmActivity());
            }
        });

        binding.textGengduo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                GongGaoActivity.actionStart(getmActivity());
            }
        });

        binding.lineGonggao.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                GongGaoActivity.actionStart(getmActivity());
            }
        });

        binding.llInnovation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                InnovationLabActivity.actionStart(getmActivity());
            }
        });

        binding.ibMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.ivchatTip.setVisibility(View.INVISIBLE);
                ChatListActivity.actionStart(getActivity());
            }
        });

        binding.tvService.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getmActivity(), CustomerServiceActivity.class));
            }
        });
        binding.layHot.setOnClickListener(view -> {
            clickLine(1);
        });

        binding.layGainer.setOnClickListener(view -> {
            clickLine(2);
        });

        //去掉手势密码设置提示
        /*if (MyApplication.getApp().isLogin()) {
            if (WonderfulStringUtils.isEmpty(SharedPreferenceInstance.getInstance().getLockPwd())) {
                if (SharedPreferenceInstance.getInstance().getTishi()) {
                    return;
                }
                dialogShow2();
            }
        }*/

        MaterialHeader header = new MaterialHeader(getContext());
        header.setColorSchemeResources(R.color.grgray, R.color.grgray, R.color.grgray, R.color.grgray);
        binding.refreshLayout.setRefreshHeader(header);
        binding.refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                loadData();
                refreshLayout.finishRefresh();
            }
        });
        binding.imgShowAsset.setOnClickListener(view -> {
            isHide = !isHide;
            setAssetStatusImg();
            SharedPreferenceInstance.getInstance().saveUserAssetStatus(isHide);
            setTotalAsset();
        });

        binding.imgMore.setOnClickListener(view -> {
            GongGaoActivity.actionStart(getmActivity());
        });
        binding.layDeposit.setOnClickListener(view -> {
            if (MyApplication.getApp().isLogin()) {
                WalletListActivity.actionStart(getmActivity(), mRWCoins, 1);
            } else {
                startActivityForResult(new Intent(getActivity(), NewLoginActivity.class), NewLoginActivity.RETURN_LOGIN);
            }
        });

        binding.layBuyCrypto.setOnClickListener(view -> {
            MainActivity.actionStart(getmActivity(), 1, "BTC/USDT", 2);
        });

    }
    private void setAssetStatusImg(){
        if (isHide) {
            //隐藏
            binding.imgShowAsset.setImageResource(R.drawable.icon_data_hide);
        } else {
            binding.imgShowAsset.setImageResource(R.drawable.icon_data_show);
        }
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
    private void clickLine(int i) {
        this.showCurrenciesFlag = i;
        if (i==1){
            binding.tvHot.setTextColor(getActivity().getResources().getColor(R.color.color_20));
            binding.viewHot.setBackgroundColor(getActivity().getResources().getColor(R.color.color_FCD436));
            binding.tvGainer.setTextColor(getActivity().getResources().getColor(R.color.color_777));
            binding.viewGainer.setBackgroundColor(getActivity().getResources().getColor(R.color.white));
        }else{
            binding.tvGainer.setTextColor(getActivity().getResources().getColor(R.color.color_20));
            binding.viewGainer.setBackgroundColor(getActivity().getResources().getColor(R.color.color_FCD436));
            binding.tvHot.setTextColor(getActivity().getResources().getColor(R.color.color_777));
            binding.viewHot.setBackgroundColor(getActivity().getResources().getColor(R.color.white));
        }
        notifyShowCurrencies();
    }

    private void notifyShowCurrencies() {
        if (showCurrenciesFlag==1){
            showCurrencies.clear();
            showCurrencies.addAll(currenciesTwo);
        }else{
            showCurrencies.clear();
            showCurrencies.addAll(currencies);
        }
        mHomeAdapter.notifyDataSetChanged();
    }

    @Override
    protected void obtainData() {
    }

    @Override
    protected void fillWidget() {
        initRvContent();
    }

    class MyAdapter extends PagerAdapter {
        private List<Currency> lists = new ArrayList<>();

        private int colorA = Color.parseColor("#1F2833");
        private int colorC = Color.parseColor("#1A212A");

        @Override
        public int getCount() {
            int size = currenciesTwo.size();
            if (size == 0) {
                return 0;
            }
            int i = size % 3;
            int a = size / 3;
            if (i > 0) {
                a = a + 1;
            }
            return a;
        }

        @Override
        public boolean isViewFromObject(View view, Object object) {
            return view == object;
        }

        @Override
        public void destroyItem(ViewGroup container, int position, Object object) {
            container.removeView((View) object);
        }

        @Override
        public int getItemPosition(Object object) {
            return POSITION_NONE;
        }

        @Override
        public Object instantiateItem(ViewGroup container, int position) {
            View inflate = LayoutInflater.from(getActivity()).inflate(R.layout.adapter_home_viewpage, null, false);
            LinearLayout line = inflate.findViewById(R.id.line);
            //第一组
            LinearLayout line_one = inflate.findViewById(R.id.line_one);
            TextView tvCurrencyName = inflate.findViewById(R.id.tvCurrencyName);
            ImageView ivCollect = inflate.findViewById(R.id.ivCollect);
            TextView tvClose = inflate.findViewById(R.id.tvClose);
            String oldClose = tvClose.getText().toString();
            TextView tvAddPercent = inflate.findViewById(R.id.tvAddPercent);
            TextView tvVol = inflate.findViewById(R.id.tvVol);

            //第二组
            LinearLayout line_two = inflate.findViewById(R.id.line_two);
            TextView tvCurrencyName1 = inflate.findViewById(R.id.tvCurrencyName1);
            ImageView ivCollect1 = inflate.findViewById(R.id.ivCollect1);
            TextView tvClose1 = inflate.findViewById(R.id.tvClose1);
            String oldClose1 = tvClose1.getText().toString();
            TextView tvAddPercent1 = inflate.findViewById(R.id.tvAddPercent1);
            TextView tvVol1 = inflate.findViewById(R.id.tvVol1);
            //第三组
            LinearLayout line_three = inflate.findViewById(R.id.line_three);
            TextView tvCurrencyName2 = inflate.findViewById(R.id.tvCurrencyName2);
            ImageView ivCollect2 = inflate.findViewById(R.id.ivCollect2);
            TextView tvClose2 = inflate.findViewById(R.id.tvClose2);
            String oldClose2 = tvClose2.getText().toString();
            TextView tvAddPercent2 = inflate.findViewById(R.id.tvAddPercent2);
            TextView tvVol2 = inflate.findViewById(R.id.tvVol2);

            int star = position * 3;
            int end = (position + 1) * 3;
            lists.clear();
            for (int i = 0; i <= currenciesTwo.size(); i++) {
                if (i >= star && i < end && i < currenciesTwo.size()) {
                    lists.add(currenciesTwo.get(i));
                }
            }
            for (int i = 0; i < lists.size(); i++) {
                if (i == 0) {
                    final Currency currency = lists.get(i);
                    line_one.setVisibility(View.VISIBLE);
                    ivCollect.setImageResource(currency.isCollect() ? R.mipmap.icon_collect_yes : R.mipmap.icon_collect_no);
                    tvCurrencyName.setText(currency.getSymbol());
                    String newClose = WonderfulMathUtils.getRundNumber(currency.getClose(), 2, null);

                    tvClose.setText(newClose);
                    tvAddPercent.setText((currency.getChg() >= 0 ? "+" : "") + WonderfulMathUtils.getRundNumber(currency.getChg() * 100, 2, "########0.") + "%");
                    tvVol.setText("≈" + WonderfulMathUtils.getRundNumber(currency.getClose() * currency.getBaseUsdRate() * MainActivity.rate, 2, null) + "CNY");
                    tvClose.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) : ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
                    tvAddPercent.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) : ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
                    line_one.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            KlineActivity.actionStart(getActivity(), currency.getSymbol(), "1");
                        }
                    });
                }
                if (i == 1) {
                    final Currency currency = lists.get(i);
                    line_two.setVisibility(View.VISIBLE);
                    ivCollect1.setImageResource(currency.isCollect() ? R.mipmap.icon_collect_yes : R.mipmap.icon_collect_no);
                    tvCurrencyName1.setText(currency.getSymbol());
                    String newClose = WonderfulMathUtils.getRundNumber(currency.getClose(), 2, null);

                    tvClose1.setText(newClose);
                    tvAddPercent1.setText((currency.getChg() >= 0 ? "+" : "") + WonderfulMathUtils.getRundNumber(currency.getChg() * 100, 2, "########0.") + "%");
                    tvVol1.setText("≈" + WonderfulMathUtils.getRundNumber(currency.getClose() * currency.getBaseUsdRate() * MainActivity.rate, 2, null) + "CNY");
                    tvClose1.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) : ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
                    tvAddPercent1.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) : ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
                    line_two.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            KlineActivity.actionStart(getActivity(), currency.getSymbol(), "1");
                        }
                    });
                }
                if (i == 2) {
                    final Currency currency = lists.get(i);
                    line_three.setVisibility(View.VISIBLE);
                    ivCollect2.setImageResource(currency.isCollect() ? R.mipmap.icon_collect_yes : R.mipmap.icon_collect_no);
                    tvCurrencyName2.setText(currency.getSymbol());
                    String newClose = WonderfulMathUtils.getRundNumber(currency.getClose(), 2, null);

                    tvClose2.setText(newClose);
                    tvAddPercent2.setText((currency.getChg() >= 0 ? "+" : "") + WonderfulMathUtils.getRundNumber(currency.getChg() * 100, 2, "########0.") + "%");
                    tvVol2.setText("≈" + WonderfulMathUtils.getRundNumber(currency.getClose() * currency.getBaseUsdRate() * MainActivity.rate, 2, null) + "CNY");
                    tvClose2.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) : ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
                    tvAddPercent2.setTextColor(currency.getChg() >= 0 ? ContextCompat.getColor(MyApplication.getApp(), R.color.typeGreen) : ContextCompat.getColor(MyApplication.getApp(), R.color.typeRed));
                    line_three.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            KlineActivity.actionStart(getActivity(), currency.getSymbol(), "1");
                        }
                    });
                }

            }
            container.addView(inflate);
            return inflate;
        }

    }

    private void initRvContent() {
        // 涨幅榜的适配器
        binding.mRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        //mHomeAdapter = new HomeAdapter(currencies);
        mHomeAdapter = new HomeAdapter(showCurrencies);
        mHomeAdapter.openLoadAnimation(BaseQuickAdapter.SCALEIN);
        mHomeAdapter.isFirstOnly(true);
        mHomeAdapter.setLoad(true);
        binding.mRecyclerView.setAdapter(mHomeAdapter);
        binding.mRecyclerView.setHasFixedSize(true);
        binding.mRecyclerView.setNestedScrollingEnabled(false);
        mHomeAdapter.setOnItemClickListener((adapter, view, position) -> KlineActivity.actionStart(getActivity(), OneFragment.this.mHomeAdapter.getData().get(position).getSymbol(), "1"));
    }

    @Override
    protected void loadData() {
        notifyData();
        if (imageUrls == null || imageUrls.size() == 0) {
            presenter.banners(sysAdvertiseLocation);
        }

        if (MyApplication.getApp().isLogin()) {
            presenter.myWallet(getmActivity().getToken());
            presenter.getCoinList(getmActivity().getToken());
            presenter.myWallet_Constract(getmActivity().getToken());
        } else {
            notLoginViewText();
        }
    }

    @Override
    public void myWalletSuccess(List<Coin> obj) {
        if (obj == null) return;
        this.coins.clear();
        this.coins.addAll(obj);
        calcuTotal();
    }

    @Override
    public void myWalletSuccess_Constract(List<WalletConstract> obj) {
        if (obj == null) return;
        this.contract.clear();
        this.contract.addAll(obj);
        calcuTotal();
    }

    @Override
    public void myWalletFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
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

    private void calcuTotal() {
        if (coins.size() != 0 || contract.size() != 0) {
            sumUsd = 0;
            sumCny = 0;
            sumUsd_c = 0;
            sumCny_c = 0;
            for (Coin coin : coins) {
                // 总额计算包含可用余额与冻结余额的总和
                sumUsd += ((coin.getBalance() + coin.getFrozenBalance()) * coin.getCoin().getUsdRate());
                sumCny += ((coin.getBalance() + coin.getFrozenBalance()) * coin.getCoin().getCnyRate());
            }
            for (WalletConstract constract : contract) {
                // 总额计算包含可用余额与冻结余额的总和
                sumUsd_c += (constract.getUsdtBalance() + constract.getUsdtFrozenBalance() + constract.getUsdtBuyPrincipalAmount()
                        + constract.getUsdtSellPrincipalAmount() + constract.getUsdtTotalProfitAndLoss());

                sumCny_c += (constract.getUsdtBalance() + constract.getUsdtFrozenBalance() + constract.getUsdtBuyPrincipalAmount()
                        + constract.getUsdtSellPrincipalAmount() + constract.getUsdtTotalProfitAndLoss()) * constract.getContractCoin().getUsdtRate();
            }
//            loginingViewText();
            setTotalAsset();

        }
    }

    @Override
    public void setPresenter(MainContract.OnePresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void setPresenter(CommonPresenter presenter) {
        this.commonPresenter = presenter;
    }

    private MyAdapter adapter2;

    public void dataLoaded(List<Currency> currencies, List<Currency> tow) {
        this.currencies.clear();
        this.currencies.addAll(currencies);
        this.currenciesTwo.clear();
        this.currenciesTwo.addAll(tow);
        adapter2 = new MyAdapter();
        binding.viewPager.setAdapter(adapter2);
        int size = currenciesTwo.size();
        int i1 = size % 3;
        int a = size / 3;
        if (i1 > 0) {
            a = a + 1;
        }
        binding.mainLinear.removeAllViews();
        WonderfulLogUtils.logi("miao", "a:" + a);
        for (int c = 0; c < a; c++) {
            View view = new View(getActivity());
            view.setBackgroundResource(R.drawable.zhishiqi);
            if (c == 0) {
                view.setEnabled(true);
            } else {
                view.setEnabled(false);
            }

            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(35, 3);
            layoutParams.leftMargin = 10;
            binding.mainLinear.addView(view, layoutParams);
        }
//        mHomeAdapter.notifyDataSetChanged();
        notifyShowCurrencies();
        binding.viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {}
            @Override
            public void onPageSelected(int position) {
                binding.mainLinear.getChildAt(mNum).setEnabled(false);
                binding.mainLinear.getChildAt(position).setEnabled(true);
                mNum = position;
            }
            @Override
            public void onPageScrollStateChanged(int state) {}
        });
    }

    private int mNum = 0;

    public void setChatTip(boolean hasNew) {
        if (hasNew) {
            binding.ivchatTip.setVisibility(View.VISIBLE);
        } else {
            binding.ivchatTip.setVisibility(View.INVISIBLE);
        }
    }

    @Override
    public void deleteFail(Integer code, String toastMessage) {
        if (code == GlobalConstant.TOKEN_DISABLE1) {
            NewLoginActivity.actionStart(getActivity());
        } else {
            WonderfulCodeUtils.checkedErrorCode(getmActivity(), code, toastMessage);
        }
    }

    @Override
    public void deleteSuccess(String obj, int position) {
        this.currencies.get(position).setCollect(false);
        adapter.notifyDataSetChanged();
        if (adapter2 != null) {
            adapter2.notifyDataSetChanged();
        }
    }

    @Override
    public void addFail(Integer code, String toastMessage) {
        if (code == GlobalConstant.TOKEN_DISABLE1) {
            NewLoginActivity.actionStart(getActivity());
        } else {
            WonderfulCodeUtils.checkedErrorCode(getmActivity(), code, toastMessage);
        }
    }

    @Override
    public void addSuccess(String obj, int position) {
        this.currencies.get(position).setCollect(true);
        adapter.notifyDataSetChanged();
        if (adapter2 != null) {
            adapter2.notifyDataSetChanged();
        }
    }

    public void notifyData() {
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        if (adapter2 != null) {
            adapter2.notifyDataSetChanged();
        }
    }

    @Override
    public void bannersSuccess(final List<BannerEntity> obj) {
        if (obj == null) {
            return;
        }
        if (imageUrls != null && imageUrls.size() > 1) {
            return;
        }
        for (BannerEntity bannerEntity : obj) {
            imageUrls.add(bannerEntity.getUrl());
        }
        if (imageUrls.size() == 0) {
            binding.banner.setImages(localImageUrls);
        } else {
            if (binding.banner == null) {
                return;
            }
            binding.banner.setImages(imageUrls);
        }
        if (imageUrls.size() > 0) {
            // 设置图片集合
            binding.banner.setImages(imageUrls);
        }
        // 设置样式
        binding.banner.setBannerStyle(BannerConfig.CIRCLE_INDICATOR).setIndicatorGravity(BannerConfig.CENTER)
                .setImageLoader(new BannerImageLoader(binding.banner.getWidth(), binding.banner.getHeight()));
        binding.banner.setOnBannerListener(new OnBannerListener() {
            @Override
            public void OnBannerClick(int position) {
                if (obj.size() <= position) {
                    position = obj.size() - 1;
                }
                if (obj.size() == 0) {
                    return;
                }
                if (obj.get(position).getLinkUrl() == null) {
                    return;
                }
                if (!verifyUrl(obj.get(position).getLinkUrl())) {
                    return;
                }
                Intent intent = new Intent();
                intent.setData(Uri.parse(obj.get(position).getLinkUrl()));
                intent.setAction(Intent.ACTION_VIEW);
                getmActivity().startActivity(intent);
            }
        });
        //设置轮播时间
        binding.banner.setDelayTime(3000);
        binding.banner.setBannerAnimation(Transformer.Default);
        binding.banner.start();
    }

    /**
     * 验证是否是URL
     *
     * @param url
     * @return
     */
    private boolean verifyUrl(String url) {
        // URL验证规则
        String regEx = "[a-zA-z]+://[^\\s]*";
        // 编译正则表达式
        Pattern pattern = Pattern.compile(regEx);
        // 忽略大小写的写法
        // Pattern pat = Pattern.compile(regEx, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(url);
        // 字符串是否与正则表达式相匹配
        boolean rs = matcher.matches();
        return rs;

    }

    @Override
    public void bannersFail(Integer code, String toastMessage) {
        //do nothing
    }

    // 核心时间参数
    private long lastUpdateTime = 0L;
    private long timeThreshold = 3000L; // 时间阈值，单位毫秒

    public void tcpNotify() {
        // 时间差大于阈值，立即刷新
        long currentTime = System.currentTimeMillis();
        long timeDiff = currentTime - lastUpdateTime;
        if (timeDiff >= timeThreshold) {
//            if (adapter != null) {
//                adapter.notifyDataSetChanged();
//            }
            if (mHomeAdapter != null) {
//                mHomeAdapter.notifyDataSetChanged();
                notifyShowCurrencies();
            }
            if (adapter2 != null) {
                adapter2.notifyDataSetChanged();
            }
            lastUpdateTime = System.currentTimeMillis(); // 更新最后刷新时间
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView called");

        // 停止所有动画和清理资源
        if (binding != null) {
            if (binding.banner != null) {
                binding.banner.stopAutoPlay();
            }
            if (binding.marqueeView != null) {
                binding.marqueeView.stopFlipping();
            }
            binding = null; // 重要：防止内存泄漏
        }

        hideLoadingPopup();
    }

    @Override
    public void onStart() {
        super.onStart();
        hideLoadingPopup();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        Log.d(TAG, "onHiddenChanged: hidden = " + hidden + ", view = " + (getView() != null));

        // 重要：检查 View 是否已经创建
        if (getView() == null || binding == null) {
            Log.w(TAG, "onHiddenChanged called before view creation, skipping...");
            return;
        }

        try {
            if (hidden) {
                // Fragment 被隐藏
                if (binding.marqueeView != null) {
                    binding.marqueeView.stopFlipping();
                }
                if (binding.banner != null) {
                    binding.banner.stopAutoPlay();
                }
            } else {
                // Fragment 被显示
                if (binding.marqueeView != null && !binding.marqueeView.isFlipping()) {
                    binding.marqueeView.startFlipping();
                }
                if (binding.banner != null) {
                    binding.banner.startAutoPlay();
                }
                // 重新加载数据
                loadData();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onHiddenChanged: " + e.getMessage());
        }
    }

    private void initBanner() {
        if (binding.banner != null) {
            // 设置 banner 默认配置
            binding.banner.setBannerStyle(BannerConfig.CIRCLE_INDICATOR)
                    .setImageLoader(new BannerImageLoader(binding.banner.getWidth(), binding.banner.getHeight()))
                    .setDelayTime(3000)
                    .setBannerAnimation(Transformer.Default);
        }
    }

    private void initMarqueeView() {
        if (binding.marqueeView != null) {
            binding.marqueeView.setOnItemClickListener((position, textView) -> {
                if (messageList != null && infoss != null && position < infoss.size()) {
                    int actualPosition = infoss.get(position);
                    if (actualPosition < messageList.size()) {
                        MessageDetailActivity.actionStart(getActivity(), messageList.get(actualPosition).getId());
                    }
                }
            });
        }

    }

    private void getMessage() {
        WonderfulOkhttpUtils.post().url(UrlFactory.getMessageUrl())
                .addParams("pageNo", 1 + "").addParams("pageSize", "8")
                .build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {

                    }

                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject object = new JSONObject(response);
                            if (object.optInt("code") == 0) {
                                List<Message> messages = new Gson().fromJson(object.getJSONObject("data").getJSONArray("content").toString(), new TypeToken<List<Message>>() {
                                }.getType());
                                messageList.clear();
                                messageList.addAll(messages);
                                setMarqueeView(messageList);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    private List<Message> messageList = new ArrayList<>();
    private List<String> info = new ArrayList<>();
    private List<Integer> infoss = new ArrayList<>();

    private void setMarqueeView(List<Message> messageList) {
        info.clear();
        int code = SharedPreferenceInstance.getInstance().getLanguageCode();
        if (code == 1) {
            //中文
            for (int i = 0; i < messageList.size(); i++) {
                Message message = messageList.get(i);
                if (isContainChinese(message.getTitle())) {
                    String str = "";
                    if (message.getTitle().length() > 20) {
                        str = message.getTitle();
                        str = str.substring(0, 20);
                        info.add(str + "...");
                    } else {
                        info.add(message.getTitle());
                    }

                    infoss.add(i);
                }
            }

        } else {
            for (int i = 0; i < messageList.size(); i++) {
                Message message = messageList.get(i);
                if (!isContainChinese(message.getTitle())) {
                    info.add(message.getTitle());
                    infoss.add(i);
                }
            }
        }
        binding.marqueeView.startWithList(info);
    }

    static Pattern p = Pattern.compile("[\u4e00-\u9fa5]");

    public static boolean isContainChinese(String str) {
        Matcher m = p.matcher(str);
        return m.find();
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(getActivity(), binding.llTitle);
            isSetTitle = true;
        }
    }
}