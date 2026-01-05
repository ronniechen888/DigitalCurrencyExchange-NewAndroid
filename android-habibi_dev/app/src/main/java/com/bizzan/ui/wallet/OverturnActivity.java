package com.bizzan.ui.wallet;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.app.MyApplication;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.WalletConstract;
import com.bizzan.entity.Wallet_Coin;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.databinding.ActivityOverturnBinding;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Request;

//划转
public class OverturnActivity extends BaseActivity implements OverturnContract.View {

    private ActivityOverturnBinding binding;

    private int switch_type = 1;//表示币币在上面  2表示币币现在在下面
    private int coin_type = 0;//获取现在显示的币种是列表的第几个
    private OverturnContract.Presenter presenter;
    private List<WalletConstract> constracts = new ArrayList<>();
    private List<WalletConstract> constractsBi = new ArrayList<>();
    private Wallet_Coin coin;

    /**
     * 账户类型
     * 1 永续合约-- U本位合约账户
     * 2 期权合约 -- 秒合约账户
     * 3 币币合约 -- 币本位合约账户
     */
    private int accountType = 1;

    private String seleCoinName = "BTC";

    private String qiQuanHeYueBalance = "";
    private String qiQuanBiBiBalance = "";

    private String biBiHeYueBalance = "";
    private String biBiAccountBalance = "";

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, OverturnActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventBus.getDefault().register(this);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_overturn;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityOverturnBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new OverturnPresenter(Injection.provideTasksRepository(getApplicationContext()), this);
        binding.rlTop.setEnabled(false);
        binding.tvTop2.setText(getResources().getText(R.string.tv_balance) + ": 0.0000 USDT");
        binding.tvBottom2.setText(getResources().getText(R.string.tv_balance) + ": 0.0000 USDT");

        // 设置点击监听器
        binding.ibBack.setOnClickListener(v -> finish());
        binding.llSwitch.setOnClickListener(v -> onSwitchClicked());
        binding.rlTop.setOnClickListener(v -> onAccountClicked());
        binding.rlBoottom.setOnClickListener(v -> onAccountClicked());
        binding.tvAll.setOnClickListener(v -> onAllClicked());
        binding.rlCoin.setOnClickListener(v -> onCoinClicked());
        binding.tvOverturn.setOnClickListener(v -> onOverturnClicked());
    }

    private void onSwitchClicked() {
        if (switch_type == 1) {//币币切换到下面
            switch_type = 2;
            setAccountType();
            binding.ivTop.setVisibility(View.VISIBLE);
            binding.ivBottom.setVisibility(View.GONE);
            binding.rlTop.setEnabled(true);
            binding.rlBoottom.setEnabled(false);
            binding.editNumber.setText("");
            switch (accountType) {
                case 1:
                    getCoin(coin);
                    getConstract(constracts);
                    break;
                case 2:
                    binding.tvTop2.setText(getResources().getText(R.string.tv_balance) + qiQuanHeYueBalance + seleCoinName);
                    binding.tvBottom2.setText(getResources().getText(R.string.tv_balance) + qiQuanBiBiBalance + seleCoinName);
                    break;
                case 3:
                    binding.tvTop2.setText(getResources().getText(R.string.tv_balance) + biBiHeYueBalance + seleCoinName);
                    binding.tvBottom2.setText(getResources().getText(R.string.tv_balance) + biBiAccountBalance + seleCoinName);
                    break;
            }
        } else if (switch_type == 2) {//币币切换到上面
            switch_type = 1;
            setAccountType();
            binding.ivTop.setVisibility(View.GONE);
            binding.ivBottom.setVisibility(View.VISIBLE);
            binding.rlTop.setEnabled(false);
            binding.rlBoottom.setEnabled(true);
            binding.editNumber.setText("");
            switch (accountType) {
                case 1:
                    getCoin(coin);
                    getConstract(constracts);
                    break;
                case 2:
                    binding.tvTop2.setText(getResources().getText(R.string.tv_balance) + qiQuanBiBiBalance + seleCoinName);
                    binding.tvBottom2.setText(getResources().getText(R.string.tv_balance) + qiQuanHeYueBalance + seleCoinName);
                    break;
                case 3:
                    binding.tvTop2.setText(getResources().getText(R.string.tv_balance) + biBiAccountBalance + seleCoinName);
                    binding.tvBottom2.setText(getResources().getText(R.string.tv_balance) + biBiHeYueBalance + seleCoinName);
                    break;
            }
        }
    }

    private void onAccountClicked() {
        Intent intent = new Intent(OverturnActivity.this, SelectAccountActivity.class);
        intent.putExtra("constract", (Serializable) constracts);
        startActivityForResult(intent, 100);
    }

    private void onAllClicked() {
        switch (accountType) {
            case 1://永续合约
                if (switch_type == 1) {
                    binding.editNumber.setText(ProcessPrice(coin.getBalance()));
                } else if (switch_type == 2) {
                    for (int i = 0; i < constracts.size(); i++) {
                        if (constracts.get(i).getContractCoin().getCoinSymbol().equals(seleCoinName)) {
                            binding.editNumber.setText(constracts.get(i).getUsdtBalance() + "");
                            return;
                        }
                    }
                }
                break;
            case 2://秒合约
                if (switch_type == 1) {
                    binding.editNumber.setText(qiQuanBiBiBalance);
                } else if (switch_type == 2) {
                    binding.editNumber.setText(qiQuanHeYueBalance);
                }
                break;
            case 3://币币合约
                if (switch_type == 1) {
                    binding.editNumber.setText(biBiAccountBalance);
                } else if (switch_type == 2) {
                    binding.editNumber.setText(biBiHeYueBalance);
                }
                break;
        }
    }

    private void onCoinClicked() {
        if (accountType == 1) {
            Intent intent2 = new Intent(this, SelectCoinActivity.class);
            intent2.putExtra("constract", (Serializable) constracts);
            startActivityForResult(intent2, 200);
        } else if (accountType == 2) {
            Intent intent3 = new Intent(this, SeleteOptionCoinActivity.class);
            startActivityForResult(intent3, 300);
        } else if (accountType == 3) {
            Intent intent2 = new Intent(this, SelectCoinActivity.class);
            intent2.putExtra("constract", (Serializable) constractsBi);
            startActivityForResult(intent2, 400);
        }
    }

    private void onOverturnClicked() {
        String trim = binding.editNumber.getText().toString().trim();
        if (!trim.equals("")) {
            switch (accountType) {
                case 1:
                    if (switch_type == 1) {
                        presenter.RequesTrans(getToken(), "USDT", "0", "1", coin.getId() + "", constracts.get(coin_type).getId() + "", trim);
                    } else if (switch_type == 2) {
                        presenter.RequesTrans(getToken(), "USDT", "1", "0", constracts.get(coin_type).getId() + "", coin.getId() + "", trim);
                    }
                    break;
                case 2:
                    if (switch_type == 1) {
                        walletTrans(seleCoinName, "0", "2", trim);
                    } else if (switch_type == 2) {
                        walletTrans(seleCoinName, "2", "0", trim);
                    }
                    break;
                case 3:
                    if (switch_type == 1) {
                        presenter.RequesTransForBi(getToken(), seleCoinName, "0", "1", coin.getId() + "", constractsBi.get(coin_type).getId() + "", trim);
                    } else if (switch_type == 2) {
                        presenter.RequesTransForBi(getToken(), seleCoinName, "1", "0", constractsBi.get(coin_type).getId() + "", coin.getId() + "", trim);
                    }
                    break;
            }
        } else {
            WonderfulToastUtils.showToast(getResources().getText(R.string.tv_input_overturn_number) + "");
        }
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        presenter.myWalletUsdt(getToken());
        presenter.myWalletList(getToken());
    }

    @Override
    public void setPresenter(OverturnContract.Presenter presenter) {
        this.presenter = presenter;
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
    public void myWalletUsdtSuccess(Wallet_Coin obj) {
        coin = obj;
        getCoin(coin);
    }

    @Override
    public void myWalletListSuccess(List<WalletConstract> obj) {
        constracts.clear();
        constracts.addAll(obj);
        seleCoinName = constracts.get(0).getContractCoin().getCoinSymbol();
        if (accountType == 1) {
            binding.tvCoins.setText(seleCoinName + "/USDT");
        } else {
            binding.tvCoins.setText(seleCoinName);
        }
        getConstract(constracts);
    }

    @Override
    public void myWalletListForBiSuccess(List<WalletConstract> obj) {
        constractsBi.clear();
        constractsBi.addAll(obj);
        getConstractForBi(constractsBi);
    }

    @Override
    public void myTransSuccess(String obj) {
        Toast.makeText(this, "" + obj, Toast.LENGTH_SHORT).show();
        binding.editNumber.setText("");
        presenter.myWalletUsdt(getToken());
        presenter.myWalletList(getToken());
    }

    @Override
    public void myTransForBiSuccess(String obj) {
        Toast.makeText(this, "" + obj, Toast.LENGTH_SHORT).show();
        binding.editNumber.setText("");
        getWalletForBi(getToken(), seleCoinName);
        presenter.myWalletListForBi(getToken());
    }

    @Override
    public void myWalletFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    //刷新币币资产
    private void getCoin(Wallet_Coin coin) {
        if (switch_type == 1) {
            binding.tvTop2.setText(getResources().getText(R.string.tv_balance) + ": " + ProcessPrice(coin.getBalance()) + " USDT");
        } else if (switch_type == 2) {
            binding.tvBottom2.setText(getResources().getText(R.string.tv_balance) + ": " + ProcessPrice(coin.getBalance()) + " USDT");
        }
    }

    //刷新其他账户资产
    private void getConstract(List<WalletConstract> constracts) {
        boolean isNoHavaCoin = true;
        for (int i = 0; i < constracts.size(); i++) {
            if (constracts.get(i).getContractCoin().getCoinSymbol().equals(seleCoinName)) {
                isNoHavaCoin = false;
                if (switch_type == 1) {
                    binding.tvBottom2.setText(getResources().getText(R.string.tv_balance) + ": " + ProcessPrice(constracts.get(i).getUsdtBalance()) + "USDT");
                    coin_type = i;
                } else if (switch_type == 2) {
                    binding.tvTop2.setText(getResources().getText(R.string.tv_balance) + ": " + ProcessPrice(constracts.get(i).getUsdtBalance()) + constracts.get(i).getContractCoin().getCoinSymbol());
                    coin_type = i;
                }
            }
        }

        if (isNoHavaCoin) {
            presenter.myWalletUsdt(getToken());
            presenter.myWalletList(getToken());
        }
    }

    private void getConstractForBi(List<WalletConstract> constracts) {
        boolean isNoHavaCoin = true;
        for (int i = 0; i < constracts.size(); i++) {
            if (constracts.get(i).getContractCoin().getCoinSymbol().equals(seleCoinName)) {
                isNoHavaCoin = false;
                if (switch_type == 1) {
                    biBiHeYueBalance = ProcessPrice(constracts.get(i).getCoinBalance());
                    binding.tvBottom2.setText(getResources().getText(R.string.tv_balance) + ": " + ProcessPrice(constracts.get(i).getCoinBalance()) + constracts.get(i).getContractCoin().getCoinSymbol());
                    coin_type = i;
                } else if (switch_type == 2) {
                    biBiHeYueBalance = ProcessPrice(constracts.get(i).getCoinBalance());
                    binding.tvTop2.setText(getResources().getText(R.string.tv_balance) + ": " + ProcessPrice(constracts.get(i).getCoinBalance()) + constracts.get(i).getContractCoin().getCoinSymbol());
                    coin_type = i;
                }
            }
        }

        if (isNoHavaCoin) {
            getWalletForBi(getToken(), seleCoinName);
            presenter.myWalletListForBi(getToken());
        }
    }

    private String ProcessPrice(double Price) {
        BigDecimal bigDecimal = new BigDecimal(Price);
        return bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).toPlainString();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == 101) {
            if (data != null) {
                binding.editNumber.setText("");
                accountType = data.getIntExtra("accountType", 1);
                switch (accountType) {
                    case 1:
                        binding.tvCoinAccount.setVisibility(View.GONE);
                        binding.rlCoin.setVisibility(View.GONE);
                        binding.tvCoins.setText(seleCoinName + "/USDT");
                        binding.tvCoin.setText("USDT");
                        getCoin(coin);
                        getConstract(constracts);
                        break;
                    case 2:
                        binding.tvCoinAccount.setVisibility(View.VISIBLE);
                        binding.rlCoin.setVisibility(View.VISIBLE);
                        binding.tvCoin.setText(seleCoinName);
                        binding.tvCoins.setText(seleCoinName);
                        getSecondWalletBalance(getToken(), seleCoinName);
                        getWallet(getToken(), seleCoinName);
                        break;
                    case 3:
                        binding.tvCoinAccount.setVisibility(View.VISIBLE);
                        binding.rlCoin.setVisibility(View.VISIBLE);
                        binding.tvCoins.setText(seleCoinName);
                        binding.tvCoin.setText(seleCoinName);
                        getConstractForBi(constractsBi);
                        getWalletForBi(getToken(), seleCoinName);
                        break;
                }
                setAccountType();
            }
        } else if (requestCode == 200 && resultCode == 201) {
            if (data != null) {
                seleCoinName = data.getStringExtra("coinSymbol");
                binding.tvCoins.setText(seleCoinName + "/USDT");
                binding.editNumber.setText("");
                getConstract(constracts);
            }
        } else if (requestCode == 300 && resultCode == 301) {
            if (data != null) {
                seleCoinName = data.getStringExtra("coinSymbol");
                binding.tvCoins.setText(seleCoinName);
                binding.editNumber.setText("");
                binding.tvCoin.setText(seleCoinName);
                switch (switch_type) {
                    case 1:
                        binding.tvBottom2.setText("");
                        break;
                    case 2:
                        binding.tvTop2.setText("");
                        break;
                }
                getSecondWalletBalance(getToken(), seleCoinName);
                getWallet(getToken(), seleCoinName);
            }
        } else if (requestCode == 400 && resultCode == 201) {
            if (data != null) {
                seleCoinName = data.getStringExtra("coinSymbol");
                binding.tvCoins.setText(seleCoinName);
                binding.tvCoin.setText(seleCoinName);
                binding.editNumber.setText("");
                getConstractForBi(constractsBi);
                getWalletForBi(getToken(), seleCoinName);
            }
        }
    }

    /**
     * 传过来的币种
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void WalletMessage(WalletMessage coin) {
        // 处理 EventBus 消息
    }

    private void setAccountType() {
        switch (accountType) {
            case 1:
                if (switch_type == 1) {
                    binding.tvTop1.setText(getResources().getText(R.string.tv_coins));
                    binding.tvBottom1.setText(getResources().getText(R.string.u_standard_ontract_ccount));
                } else {
                    binding.tvTop1.setText(getResources().getText(R.string.u_standard_ontract_ccount));
                    binding.tvBottom1.setText(getResources().getText(R.string.tv_coins));
                }
                break;
            case 2:
                if (switch_type == 1) {
                    binding.tvTop1.setText(getResources().getText(R.string.tv_coins));
                    binding.tvBottom1.setText(getResources().getText(R.string.option_contract_account));
                } else {
                    binding.tvTop1.setText(getResources().getText(R.string.option_contract_account));
                    binding.tvBottom1.setText(getResources().getText(R.string.tv_coins));
                }
                break;
            case 3:
                if (switch_type == 1) {
                    binding.tvTop1.setText(getResources().getText(R.string.tv_coins));
                    binding.tvBottom1.setText(getResources().getText(R.string.coin_margined_contract_account));
                } else {
                    binding.tvTop1.setText(getResources().getText(R.string.coin_margined_contract_account));
                    binding.tvBottom1.setText(getResources().getText(R.string.tv_coins));
                }
                break;
        }
    }

    /**
     * 查询期权账户币种可用余额
     */
    private void getSecondWalletBalance(String token, String coinSymbol) {
        WonderfulOkhttpUtils.post().url(UrlFactory.getSecondWalletBalance(coinSymbol))
                .addHeader("x-auth-token", token)
                .build()
                .execute(new StringCallback() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            int code = jsonObject.optInt("code");
                            if (code == 0) {
                                String data = new BigDecimal(jsonObject.optString("data")).toPlainString();
                                qiQuanHeYueBalance = data;
                                switch (switch_type) {
                                    case 1:
                                        binding.tvBottom2.setText(getResources().getText(R.string.tv_balance) + data + coinSymbol);
                                        break;
                                    case 2:
                                        binding.tvTop2.setText(getResources().getText(R.string.tv_balance) + data + coinSymbol);
                                        break;
                                }
                            } else if (code == 4000) {
                                MyApplication.getApp().loginAgain(OverturnActivity.this);
                                SharedPreferenceInstance.getInstance().saveaToken("");
                                SharedPreferenceInstance.getInstance().saveTOKEN("");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                    }
                });
    }

    public void getWalletForBi(String token, String coinName) {
        WonderfulOkhttpUtils.post().url(UrlFactory.getWalletUrl() + coinName)
                .addHeader("x-auth-token", token)
                .build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                    }

                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            int code = jsonObject.optInt("code");
                            if (code == 0) {
                                JSONObject data = jsonObject.optJSONObject("data");
                                String balance = new BigDecimal(data.optString("balance")).toPlainString();
                                biBiAccountBalance = balance;
                                switch (switch_type) {
                                    case 1:
                                        binding.tvTop2.setText(getResources().getText(R.string.tv_balance) + balance + coinName);
                                        break;
                                    case 2:
                                        binding.tvBottom2.setText(getResources().getText(R.string.tv_balance) + balance + coinName);
                                        break;
                                }
                            } else if (code == 4000) {
                                MyApplication.getApp().loginAgain(OverturnActivity.this);
                                SharedPreferenceInstance.getInstance().saveaToken("");
                                SharedPreferenceInstance.getInstance().saveTOKEN("");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    public void getWallet(String token, String coinName) {
        WonderfulOkhttpUtils.post().url(UrlFactory.getWalletUrl() + coinName)
                .addHeader("x-auth-token", token)
                .build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                    }

                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            int code = jsonObject.optInt("code");
                            if (code == 0) {
                                JSONObject data = jsonObject.optJSONObject("data");
                                String balance = new BigDecimal(data.optString("balance")).toPlainString();
                                qiQuanBiBiBalance = balance;
                                switch (switch_type) {
                                    case 1:
                                        binding.tvTop2.setText(getResources().getText(R.string.tv_balance) + balance + coinName);
                                        break;
                                    case 2:
                                        binding.tvBottom2.setText(getResources().getText(R.string.tv_balance) + balance + coinName);
                                        break;
                                }
                            } else if (code == 4000) {
                                MyApplication.getApp().loginAgain(OverturnActivity.this);
                                SharedPreferenceInstance.getInstance().saveaToken("");
                                SharedPreferenceInstance.getInstance().saveTOKEN("");
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    /**
     * 期权账户币种资金划转
     */
    private void walletTrans(String unit, String from, String to, String amount) {
        displayLoadingPopup();
        WonderfulOkhttpUtils.post().url(UrlFactory.getSecondWalletTrans())
                .addHeader("x-auth-token", getToken())
                .addParams("unit", unit)
                .addParams("from", from)
                .addParams("to", to)
                .addParams("amount", amount)
                .build().execute(new StringCallback() {
                    @Override
                    public void onResponse(String response) {
                        hideLoadingPopup();
                        binding.editNumber.setText("");
                        WonderfulToastUtils.showToast(R.string.success);
                        getSecondWalletBalance(getToken(), unit);
                        getWallet(getToken(), unit);
                    }

                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        hideLoadingPopup();
                    }
                });
    }
}