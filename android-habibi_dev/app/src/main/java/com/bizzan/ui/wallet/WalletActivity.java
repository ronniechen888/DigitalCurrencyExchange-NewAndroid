package com.bizzan.ui.wallet;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.adapter.OptionWalletAdapter;
import com.bizzan.adapter.TextWatcher;
import com.bizzan.adapter.WalletAdapter;
import com.bizzan.adapter.WalletContractAdapter;
import com.bizzan.adapter.WalletContractForBiAdapter;
import com.bizzan.app.Injection;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityWalletBinding;
import com.bizzan.entity.Coin;
import com.bizzan.entity.CoinEntity;
import com.bizzan.entity.GccMatch;
import com.bizzan.entity.WalletConstract;
import com.bizzan.ui.login.NewLoginActivity;
import com.bizzan.ui.reason.FinancialManagementActivity;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulDpPxUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulMathUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WalletActivity extends BaseActivity implements WalletContract.View, WalletDialogFragment.OperateCallback, View.OnClickListener {

    private ActivityWalletBinding binding; // 添加 ViewBinding 变量

    private Map<String, List<CoinEntity>> mRWCoins = new HashMap<>(); //  充值，体现 的币种列表
    private List<Coin> coins = new ArrayList<>();
    private List<Coin> removeCoins = new ArrayList<>();
    private List<Coin> keepCoins = new ArrayList<>();
    private List<Coin> zeroCoins = new ArrayList<>();
    private List<WalletConstract> contract = new ArrayList<>();
    private List<WalletConstract> contractForBi = new ArrayList<>();
    private WalletAdapter adapter;
    private WalletContractAdapter contractAdapter;
    private WalletContractForBiAdapter contractForBiAdapter;
    private OptionWalletAdapter optionAdapter;
    double sumUsd = 0;
    double sumCny = 0;
    double sumUsd_c = 0;
    double sumCny_c = 0;

    double sumUsd_c_bi = 0;
    double sumCny_c_bi = 0;
    private WalletContract.Presenter presenter;
    private WalletDialogFragment walletDialogFragment;
    private PopupWindow popWnd;
    private List<String> lists_chong = new ArrayList<>();
    private List<String> lists_ti = new ArrayList<>();
    private WalletViewModel viewModel;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, WalletActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_wallet;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((keyCode == KeyEvent.KEYCODE_BACK)) {
            displayLoadingPopup();
            finish();
            return false;
        } else {
            return super.onKeyDown(keyCode, event);
        }

    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 使用 ViewBinding 初始化视图
        binding = ActivityWalletBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(getViewModelStore(), ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication())).get(WalletViewModel.class);
        new WalletPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

        binding.ibBack.setOnClickListener(this);
        binding.viewBack.setOnClickListener(this);
        binding.ivSee.setOnClickListener(this);
        binding.llCoinsTab.setOnClickListener(this);
        binding.llConstractTab.setOnClickListener(this);
        binding.llConstractTabBi.setOnClickListener(this);
        binding.llOptionTab.setOnClickListener(this);
        binding.llLiCai.setOnClickListener(this);
        binding.tvCharge.setOnClickListener(this);
        binding.tvMention.setOnClickListener(this);
        binding.txRightBt.setOnClickListener(this);

        binding.cbHide.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    hideZero();
                } else {
                    cancalHide();
                }
            }
        });
        viewModel.getWalletInfo().observe(this, it -> {
            if (it != null) {
                optionAdapter.replaceData(it);
            }
        });
        viewModel.getBalance().observe(this, it -> {
            if (SharedPreferenceInstance.getInstance().getMoneyShowType() == 1) {
                binding.tvAmount.setText(WonderfulMathUtils.getRundNumber(sumUsd + sumUsd_c + sumUsd_c_bi + it, 4, null));
                binding.tvCnyAmount.setText("≈" + WonderfulMathUtils.getRundNumber(sumCny + sumCny_c + sumCny_c_bi + it, 2, null) + "CNY");
            } else if (SharedPreferenceInstance.getInstance().getMoneyShowType() == 2) {
                binding.tvAmount.setText("********");
                binding.tvCnyAmount.setText("*****");
            }
        });
    }

    private void hideZero() {
        zeroCoins.clear();
        for (int i = 0; i < coins.size(); i++) {
            if (coins.get(i).getBalance() == 0) {
                zeroCoins.add(coins.get(i));
            }
        }
        WonderfulLogUtils.logi("WalletActivity  ", "zeroCoins" + zeroCoins.size());
        coins.removeAll(zeroCoins);
        adapter.notifyDataSetChanged();
    }

    private void cancalHide() {
        WonderfulLogUtils.logi("WalletActivity  ", "cancalHide");
        coins.addAll(zeroCoins);
        adapter.notifyDataSetChanged();
    }

    private void switchSee() {
        if (!"*****".equals(binding.tvCnyAmount.getText())) {
            binding.tvCnyAmount.setText("*****");
            binding.tvAmount.setText("********");
            Drawable drawable = getResources().getDrawable(R.drawable.icon_eye_guan);
            binding.ivSee.setImageDrawable(drawable);
            SharedPreferenceInstance.getInstance().saveMoneyShowtype(2);
        } else {
            binding.tvAmount.setText(WonderfulMathUtils.getRundNumber(sumUsd + sumUsd_c + sumUsd_c_bi + viewModel.getBalance().getValue(), 4, null));
            binding.tvCnyAmount.setText("≈" + WonderfulMathUtils.getRundNumber(sumCny + sumCny_c + sumCny_c_bi + viewModel.getBalance().getValue(), 2, null) + "CNY");
            Drawable drawable = getResources().getDrawable(R.drawable.icon_eye_open);
            binding.ivSee.setImageDrawable(drawable);
            SharedPreferenceInstance.getInstance().saveMoneyShowtype(1);
        }
    }

    @Override
    protected ViewGroup getEmptyView() {
        return binding.llContainer;
    }

    @Override
    protected void obtainData() {
        viewModel.getSecondWalletList(getToken());
        viewModel.getSecondWalletBalance(getToken(), "USDT");
    }

    @Override
    protected void fillWidget() {
        initRvWallet();
        initRvWalletConstract();
        initRvWalletConstractForBi();
        initRvWalletOption();
    }

    private void initRvWalletOption() {
        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.rvWalletOption.setLayoutManager(manager);
        optionAdapter = new OptionWalletAdapter(R.layout.adapter_wallet, viewModel.getWalletInfo().getValue());
        optionAdapter.openLoadAnimation(BaseQuickAdapter.SCALEIN);
        optionAdapter.isFirstOnly(true);
        optionAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                List<CoinEntity> coin = mRWCoins.get(coins.get(position).getCoin().getName());
                boolean can = false;
                if (coin != null) {
                    for (CoinEntity item : coin) {
                        if ("IS_TRUE".equals(item.getIsRecharge())) {
                            can = true;
                        }
                        if ("IS_TRUE".equals(item.getIsWithdraw())) {
                            can = true;
                        }
                    }
                }
                if (!can) {
                    WonderfulToastUtils.showToast(WonderfulToastUtils.getString(WalletActivity.this, R.string.notRaiseMoneyTip));
                } else {
                    // 使用 FragmentTransaction 确保正确显示
                    FragmentManager fragmentManager = getSupportFragmentManager();
                    WalletDialogFragment dialogFragment = WalletDialogFragment.getInstance(coin, false);

                    // 确保没有重复显示
                    Fragment prevFragment = fragmentManager.findFragmentByTag("WalletDialog");
                    if (prevFragment != null) {
                        FragmentTransaction ft = fragmentManager.beginTransaction();
                        ft.remove(prevFragment);
                        ft.commit();
                    }
                    // 显示对话框
                    dialogFragment.show(fragmentManager, "WalletDialog");
                }
            }
        });
        binding.rvWalletOption.setAdapter(optionAdapter);
    }

    private void initRvWalletConstract() {
        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.rvWalletConstract.setLayoutManager(manager);
        contractAdapter = new WalletContractAdapter(R.layout.adapter_wallet_contract, contract, this);
        contractAdapter.openLoadAnimation(BaseQuickAdapter.SCALEIN);
        contractAdapter.isFirstOnly(true);
        contractAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
            }
        });
        binding.rvWalletConstract.setAdapter(contractAdapter);
    }

    private void initRvWalletConstractForBi() {
        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.rvWalletConstractBi.setLayoutManager(manager);
        contractForBiAdapter = new WalletContractForBiAdapter(R.layout.adapter_wallet_contract_bi, contractForBi, this);
        contractForBiAdapter.openLoadAnimation(BaseQuickAdapter.SCALEIN);
        contractForBiAdapter.isFirstOnly(true);
        contractForBiAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
            }
        });
        binding.rvWalletConstractBi.setAdapter(contractForBiAdapter);
    }

    private void initRvWallet() {
        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.rvWallet.setLayoutManager(manager);
        adapter = new WalletAdapter(R.layout.adapter_wallet, coins);
        adapter.openLoadAnimation(BaseQuickAdapter.SCALEIN);
        adapter.isFirstOnly(true);
        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                List<CoinEntity> coin = mRWCoins.get(coins.get(position).getCoin().getName());
                boolean can = false;
                if (coin != null) {
                    for (CoinEntity item : coin) {
                        if ("IS_TRUE".equals(item.getIsRecharge())) {
                            can = true;
                        }
                        if ("IS_TRUE".equals(item.getIsWithdraw())) {
                            can = true;
                        }
                    }
                }
                if (!can) {
                    WonderfulToastUtils.showToast(WonderfulToastUtils.getString(WalletActivity.this, R.string.notRaiseMoneyTip));
                } else {
                    // 使用 FragmentTransaction 确保正确显示
                    FragmentManager fragmentManager = getSupportFragmentManager();
                    WalletDialogFragment dialogFragment = WalletDialogFragment.getInstance(coin, false);

                    // 确保没有重复显示
                    Fragment prevFragment = fragmentManager.findFragmentByTag("WalletDialog");
                    if (prevFragment != null) {
                        FragmentTransaction ft = fragmentManager.beginTransaction();
                        ft.remove(prevFragment);
                        ft.commit();
                    }
                    // 显示对话框
                    dialogFragment.show(fragmentManager, "WalletDialog");
                }
            }
        });
        binding.rvWallet.setAdapter(adapter);
    }

    @Override
    protected void loadData() {
        binding.ibDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                View popupView = getLayoutInflater().inflate(R.layout.popupwindow_ctb, null);
                LinearLayout my_chong = popupView.findViewById(R.id.my_chong);
                my_chong.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ChongBiJLActivity.actionStart(WalletActivity.this, lists_chong);
                    }
                });
                LinearLayout my_ti = popupView.findViewById(R.id.my_ti);
                my_ti.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        TiBiJLActivity.actionStart(WalletActivity.this, lists_ti);
                    }
                });
                PopupWindow window = new PopupWindow(popupView, WonderfulDpPxUtils.dip2px(WalletActivity.this, 120), WonderfulDpPxUtils.dip2px(WalletActivity.this, 80));
                window.setOutsideTouchable(true);
                window.setTouchable(true);
                window.setFocusable(true);
                window.setBackgroundDrawable(WalletActivity.this.getResources().getDrawable(R.drawable.my_bg));
                window.update();
                window.getContentView().measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
                int i = window.getWidth();
                int width = binding.ibDetail.getWidth();
                WonderfulLogUtils.logi("miao", width + "便宜度");
                WonderfulLogUtils.logi("miao", i + "便宜度");
                window.showAsDropDown(binding.ibDetail, -(i - width), 0);
            }
        });
        if (MyApplication.getApp().isLogin()) {
            binding.ibDetail.setEnabled(true);
            presenter.myWallet(getToken());
            presenter.myWallet_Constract(getToken());
            presenter.myWallet_ConstractForBi(getToken());
            presenter.getCoinList(getToken());
        } else {
            binding.ibDetail.setEnabled(false);
            showToLoginView();
        }
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case NewLoginActivity.RETURN_LOGIN:
                if (resultCode == Activity.RESULT_OK) {
                    hideToLoginView();
                    loadData();
                }
                break;
            case 1000:
                if (MyApplication.getApp().isLogin()) {
                    viewModel.getSecondWalletList(getToken());
                    viewModel.getSecondWalletBalance(getToken(), "USDT");
                    binding.ibDetail.setEnabled(true);
                    presenter.myWallet(getToken());
                    presenter.myWallet_Constract(getToken());
                    presenter.myWallet_ConstractForBi(getToken());
                } else {
                    binding.ibDetail.setEnabled(false);
                    showToLoginView();
                }
                break;
            default:
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    public void setPresenter(WalletContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void myWalletSuccess(List<Coin> obj) {
        Log.e("@@@","---obj---"+obj.toString());
        if (binding.evSearch == null) {
            return;
        }
        if (obj == null) return;
        this.coins.clear();
//        this.coins.addAll(obj);
//        keepCoins.addAll(obj);

        /***************根据图片URL过滤不显示的资产 2025-11-06 start*************/
        for (Coin itemC : obj){
            if (null!=itemC.getCoin() &&!TextUtils.isEmpty(itemC.getCoin().getIconUrl())){
                this.coins.add(itemC);
                keepCoins.add(itemC);
            }
        }
        /***************根据图片URL过滤不显示的资产 2025-11-06 end*************/
        lists_chong.clear();
        lists_ti.clear();
        for (int i = 0; i < coins.size(); i++) {
            if (coins.get(i).getCoin().getCanRecharge() == 1) {
                lists_chong.add(coins.get(i).getCoin().getUnit());
            } else if (coins.get(i).getCoin().getCanWithdraw() == 1) {
                lists_ti.add(coins.get(i).getCoin().getUnit());
            }
        }
        adapter.notifyDataSetChanged();
        binding.evSearch.addTextChangedListener(localChangeWatcher);
        calcuTotal();
    }

    private void calcuTotal() {
        if (coins.size() != 0 && contract.size() != 0) {
            sumUsd = 0;
            sumCny = 0;
            sumUsd_c = 0;
            sumCny_c = 0;

            sumUsd_c_bi = 0;
            sumCny_c_bi = 0;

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

            for (WalletConstract constractBi : contractForBi) {
                // 总额计算包含可用余额与冻结余额的总和
                sumUsd_c_bi += (constractBi.getUsdtBalance() + constractBi.getUsdtFrozenBalance() + constractBi.getUsdtBuyPrincipalAmount()
                        + constractBi.getUsdtSellPrincipalAmount() + constractBi.getUsdtTotalProfitAndLoss());

                sumCny_c_bi += (constractBi.getUsdtBalance() + constractBi.getUsdtFrozenBalance() + constractBi.getUsdtBuyPrincipalAmount()
                        + constractBi.getUsdtSellPrincipalAmount() + constractBi.getUsdtTotalProfitAndLoss()) * constractBi.getContractCoin().getUsdtRate();
            }

            if (SharedPreferenceInstance.getInstance().getMoneyShowType() == 1) {
                try {
                    binding.tvAmount.setText(WonderfulMathUtils.getRundNumber(sumUsd + sumUsd_c + sumUsd_c_bi + viewModel.getBalance().getValue(), 4, null));
                    binding.tvCnyAmount.setText("≈" + WonderfulMathUtils.getRundNumber(sumCny + sumCny_c + sumCny_c_bi + viewModel.getBalance().getValue(), 2, null) + " CNY");
                } catch (Exception e) {
                    e.printStackTrace();
                    binding.tvAmount.setText(WonderfulMathUtils.getRundNumber(sumUsd + sumUsd_c + sumUsd_c_bi, 4, null));
                    binding.tvCnyAmount.setText("≈" + WonderfulMathUtils.getRundNumber(sumCny + sumCny_c + sumCny_c_bi, 2, null) + " CNY");
                }

            } else if (SharedPreferenceInstance.getInstance().getMoneyShowType() == 2) {
                binding.tvAmount.setText("********");
                binding.tvCnyAmount.setText("*****");
            }
        }
    }

    @Override
    public void myWalletFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void getCheckMatchSuccess(GccMatch obj) {
        showPopWindow(obj.getData());
    }

    private void showPopWindow(final double data) {
        View contentView = LayoutInflater.from(WalletActivity.this).inflate(R.layout.pop_gcc, null);
        popWnd = new PopupWindow(WalletActivity.this);
        popWnd.setContentView(contentView);
        popWnd.setWidth(ViewGroup.LayoutParams.MATCH_PARENT);
        popWnd.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        popWnd.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        // 设置PopupWindow是否能响应外部点击事件
        popWnd.setOutsideTouchable(true);
        // 设置PopupWindow是否能响应点击事件
        popWnd.setTouchable(true);
        popWnd.setFocusable(true);
        popWnd.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        darkenBackground(0.4f);
        TextView confirm = contentView.findViewById(R.id.tvGccConfirm);
        TextView maxAmount = contentView.findViewById(R.id.tvMaxMatcchAmount);
        final EditText matchAmount = contentView.findViewById(R.id.evMatcchAmount);

        maxAmount.setText(String.valueOf(data));
        confirm.requestFocus();
        confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String amount = matchAmount.getText().toString();
                if (!WonderfulStringUtils.isEmpty(amount)) {
                    if (Double.valueOf(amount) > 0 && Double.valueOf(amount) <= data) {
                        presenter.getStartMatch(getToken(), amount);
                    }
                }
            }
        });
        View rootview = LayoutInflater.from(WalletActivity.this).inflate(R.layout.activity_wallet, null);
        popWnd.showAtLocation(rootview, Gravity.BOTTOM, 0, 0);
        popWnd.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                darkenBackground(1f);
            }
        });
    }

    /**
     * 改变背景颜色
     */
    private void darkenBackground(Float bgcolor) {
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.alpha = bgcolor;

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        getWindow().setAttributes(lp);

    }

    @Override
    public void getCheckMatchFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void getStartMatchSuccess(String obj) {
        popWnd.dismiss();
        WonderfulToastUtils.showToast(obj);
    }

    @Override
    public void getStartMatchFail(Integer code, String toastMessage) {
        popWnd.dismiss();
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void myWalletSuccess_Constract(List<WalletConstract> obj) {
        if (obj == null) return;
        contract.clear();
        contract.addAll(obj);
        contractAdapter.notifyDataSetChanged();
        calcuTotal();
    }

    @Override
    public void myWalletSuccess_ConstractForBi(List<WalletConstract> obj) {
        if (obj == null) return;
        contractForBi.clear();
        contractForBi.addAll(obj);
        contractForBiAdapter.notifyDataSetChanged();
        calcuTotal();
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

    private TextWatcher localChangeWatcher = new TextWatcher() {
        @Override
        public void afterTextChanged(Editable s) {
            removeCoins.clear();
            localCoinChange();
        }
    };

    private void localCoinChange() {
        String str = binding.evSearch.getText().toString().toUpperCase();
        if (str.isEmpty()) {
            coins.clear();
            coins.addAll(keepCoins);
            adapter.notifyDataSetChanged();
        } else {
            for (int i = 0; i < coins.size(); i++) {
                if (!coins.get(i).getCoin().getUnit().contains(str)) {
                    removeCoins.add(coins.get(i));
                }
            }
            coins.removeAll(removeCoins);
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void toMatch() {
        presenter.getCheckMatch(getToken());
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == binding.ibBack.getId()) {
            displayLoadingPopup();
            finish();
        } else if (view.getId() == binding.viewBack.getId()) {
            displayLoadingPopup();
            finish();
        } else if (view.getId() == binding.ivSee.getId()) {
            switchSee();
        } else if (view.getId() == binding.llCoinsTab.getId()) {
            binding.tvCoins.setSelected(true);
            binding.tvConstract.setSelected(false);
            binding.tvConstractBi.setSelected(false);
            binding.tvOption.setSelected(false);
            binding.coinsUnderline.setVisibility(View.VISIBLE);
            binding.constractUnderline.setVisibility(View.GONE);
            binding.constractUnderlineBi.setVisibility(View.GONE);
            binding.optionUnderline.setVisibility(View.GONE);
            binding.llCoins.setVisibility(View.VISIBLE);
            binding.llConstract.setVisibility(View.GONE);
            binding.llConstractBi.setVisibility(View.GONE);
            binding.llOption.setVisibility(View.GONE);
        } else if (view.getId() == binding.llConstractTab.getId()) {
            binding.tvCoins.setSelected(false);
            binding.tvConstract.setSelected(true);
            binding.tvConstractBi.setSelected(false);
            binding.tvOption.setSelected(false);
            binding.coinsUnderline.setVisibility(View.GONE);
            binding.constractUnderline.setVisibility(View.VISIBLE);
            binding.constractUnderlineBi.setVisibility(View.GONE);
            binding.optionUnderline.setVisibility(View.GONE);
            binding.llCoins.setVisibility(View.GONE);
            binding.llConstract.setVisibility(View.VISIBLE);
            binding.llConstractBi.setVisibility(View.GONE);
            binding.llOption.setVisibility(View.GONE);
        } else if (view.getId() == binding.llConstractTabBi.getId()) {
            binding.tvCoins.setSelected(false);
            binding.tvConstract.setSelected(false);
            binding.tvConstractBi.setSelected(true);
            binding.tvOption.setSelected(false);
            binding.coinsUnderline.setVisibility(View.GONE);
            binding.constractUnderline.setVisibility(View.GONE);
            binding.constractUnderlineBi.setVisibility(View.VISIBLE);
            binding.optionUnderline.setVisibility(View.GONE);
            binding.llCoins.setVisibility(View.GONE);
            binding.llConstract.setVisibility(View.GONE);
            binding.llConstractBi.setVisibility(View.VISIBLE);
            binding.llOption.setVisibility(View.GONE);
        } else if (view.getId() == binding.llOptionTab.getId()) {
            binding.tvCoins.setSelected(false);
            binding.tvConstract.setSelected(false);
            binding.tvConstractBi.setSelected(false);
            binding.tvOption.setSelected(true);
            binding.coinsUnderline.setVisibility(View.GONE);
            binding.constractUnderline.setVisibility(View.GONE);
            binding.constractUnderlineBi.setVisibility(View.GONE);
            binding.optionUnderline.setVisibility(View.VISIBLE);
            binding.llCoins.setVisibility(View.GONE);
            binding.llConstract.setVisibility(View.GONE);
            binding.llConstractBi.setVisibility(View.GONE);
            binding.llOption.setVisibility(View.VISIBLE);
        } else if (view.getId() == binding.llLiCai.getId()) {
            FinancialManagementActivity.actionStart(this);
        } else if (view.getId() == binding.tvCharge.getId()) {
            //充币
//            WalletListActivity.actionStart(this, mRWCoins, 1);
        } else if (view.getId() == binding.tvMention.getId()) {
            //提币
//            WalletListActivity.actionStart(this, mRWCoins, 2);
        } else if (view.getId() == binding.txRightBt.getId()) {
            //划转
            Intent intent = new Intent(this, OverturnActivity.class);
            startActivityForResult(intent, 1000);
        }
    }
}