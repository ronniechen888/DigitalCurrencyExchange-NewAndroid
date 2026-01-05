package com.bizzan.ui.home;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.drawerlayout.widget.DrawerLayout;

import com.bizzan.R;
import com.bizzan.adapter.DrawerListener;
import com.bizzan.adapter.PagerAdapter;
import com.bizzan.app.GlobalConstant;
import com.bizzan.app.Injection;
import com.bizzan.app.MyApplication;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseFragment;
import com.bizzan.base.BaseTransFragmentActivity;
import com.bizzan.databinding.ActivityMainBinding;
import com.bizzan.entity.ChatTable;
import com.bizzan.entity.ChatTipEvent;
import com.bizzan.entity.Currency;
import com.bizzan.entity.Favorite;
import com.bizzan.entity.OptionBean;
import com.bizzan.entity.SafeSetting;
import com.bizzan.entity.Vision;
import com.bizzan.serivce.MyService;
import com.bizzan.serivce.MyTextService;
import com.bizzan.serivce.MyTextService_contract;
import com.bizzan.serivce.MyTextService_contract_Bi;
import com.bizzan.serivce.SocketMessage;
import com.bizzan.serivce.SocketResponse;
import com.bizzan.socket.ISocket;
import com.bizzan.ui.contract.ContractFragment;
import com.bizzan.ui.home.presenter.FivePresenter;
import com.bizzan.ui.home.presenter.FourPresenter;
import com.bizzan.ui.home.presenter.MainPresenter;
import com.bizzan.ui.home.presenter.MarketPresenter;
import com.bizzan.ui.home.presenter.OnePresenter;
import com.bizzan.ui.home.presenter.ThreePresenter;
import com.bizzan.ui.kline.KlineActivity;
import com.bizzan.ui.option.OptionFragment;
import com.bizzan.utils.LoadDialog;
import com.bizzan.utils.LogUtil;
import com.bizzan.utils.PermissionUtil;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulDatabaseUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulPermissionUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Request;

public class MainActivity extends BaseTransFragmentActivity implements MainContract.View, MarketBaseFragment.MarketOperateCallback {

    private ActivityMainBinding binding;
    private String[] titles;

    private int currentPage;
    private List<Currency> currencies = new ArrayList<>();
    private List<Currency> currenciesTwo = new ArrayList<>();
    private List<Currency> currenciesContract = new ArrayList<>();



    private List<Currency> currenciesContractForBi = new ArrayList<>();
    private List<OptionBean.DataBean> currenciesOption = new ArrayList<>();
    private String coin_type = "0";

    private List<Currency> currencyListAll = new ArrayList<>();
    private List<Currency> baseUsdt = new ArrayList<>();
    private List<Currency> baseBtc = new ArrayList<>();
    private List<Currency> baseEth = new ArrayList<>();
    private List<BaseFragment> menusFragments = new ArrayList<>();
    private List<BaseFragment> menusFragments2 = new ArrayList<>();
    private List<BaseFragment> menusFragments_constract = new ArrayList<>();
    private List<BaseFragment> menusFragments_constractForBi = new ArrayList<>();
    private List<BaseFragment> menusFragments_option = new ArrayList<>();

    private OneFragment oneFragment;
//    private TwoFragment twoFragment;
    private MarketFragment marketFragment;
    private ThreeTextFragment threeFragment;
    private FourFragment fourFragment;
    private FiveFragment fiveFragment;


//    private SixFragment sixFragment;
//    private SevenFragment sevenFragment;
//

    private ContractFragment contractFragmentNew;

    private USDTMarketFragment usdtMarketFragment;
    private BTCMarketFragment btcMarketFragment;
    private ETHMarketFragment ethMarketFragment;
    private FavoriteFragment favoriteFragment;
    private USDTMarket2Fragment usdtMarketFragment2;
    private BTCMarket2Fragment btcMarketFragment2;
    private ETHMarket2Fragment ethMarketFragment2;
    private Favorite2Fragment favoriteFragment2;
    private ConstractFragment constractFragment;
    private ConstractFragmentForBi constractFragmentForBi;
    private OptionFragment optionFragment;

    private MainContract.Presenter presenter;
    private long lastPressTime = 0;
    private int type;// 1 去买币  2 去卖币
    private LinearLayout[] lls;

    private Gson gson = new Gson();
    private boolean hasNew = false;
    private byte[] groupBody;
    //private byte[] groupBody;
    private WonderfulDatabaseUtils databaseUtils;
    private List<ChatTable> list;
    private List<ChatTable> findByOrderList;
    private Vision vision;
    private ProgressDialog progressDialog;

    //private Intent intentTcp;

    // 新的权限相关字段
    private ActivityResultLauncher<String[]> permissionLauncher;
    private int currentPermissionRequestCode = 0;
    private Vision permissionCallbackData; // 用于传递回调数据


    private void tcpNotify() {
        oneFragment.tcpNotify();
        marketFragment.tcpNotify();
//        twoFragment.tcpNotify();
        threeFragment.tcpNotify();
        usdtMarketFragment.tcpNotify();
        btcMarketFragment.tcpNotify();
        ethMarketFragment.tcpNotify();
        favoriteFragment.tcpNotify();
        usdtMarketFragment2.tcpNotify();
        btcMarketFragment2.tcpNotify();
        ethMarketFragment2.tcpNotify();
        favoriteFragment2.tcpNotify();

    }

    private void tcpNotify_constract() {
        try {
            constractFragment.tcpNotify();
            constractFragmentForBi.tcpNotify();
//        sixFragment.tcpNotify();
            contractFragmentNew.tcpNotify();
        }catch (Exception ex){
            ex.printStackTrace();
        }

    }

    private void tcpNotify_option() {
        optionFragment.tcpNotify();
//        sevenFragment.tcpNotify();
    }

    /**
     * socket 推送过来的信息
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onSocketMessage(SocketResponse response) {
        if (response.getCmd() == ISocket.CMD.PUSH_SYMBOL_THUMB) {
            // 如果是盘口返回的信息
            try {
                Currency temp = gson.fromJson(response.getResponse(), Currency.class);
                if (temp == null) return;
                for (Currency currency : currencies) {
                    if (temp.getSymbol().equals(currency.getSymbol())) {
                        Currency.shallowClone(currency, temp);
                        break;
                    }
                }
                for (Currency currency : currenciesTwo) {
                    if (temp.getSymbol().equals(currency.getSymbol())) {
                        Currency.shallowClone(currency, temp);
                        break;
                    }
                }
                for (Currency currency : currencyListAll) {
                    if (temp.getSymbol().equals(currency.getSymbol())) {
                        Currency.shallowClone(currency, temp);
                        break;
                    }
                }
                tcpNotify();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (response.getCmd() == ISocket.CMD.CONTRACT_PUSH_SYMBOL_THUMB) {
            // 如果是合约盘口返回的信息
            try {
                Currency temp = gson.fromJson(response.getResponse(), Currency.class);
                if (temp == null) return;
                for (Currency currency : currenciesContract) {
                    if (temp.getSymbol().equals(currency.getSymbol())) {
                        Currency.shallowClone(currency, temp);
                        break;
                    }
                }
                tcpNotify_constract();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /*private void storageData(String response) {
            ChatEntity chatEntity = gson.fromJson(response, ChatEntity.class);
            if (chatEntity == null) return;
            hasNew = true;
            oneFragment.setChatTip(hasNew);
            databaseUtils = new WonderfulDatabaseUtils();
            list = databaseUtils.findAll();
            if (list == null || list.size() == 0) {
                ChatTable table = new ChatTable();
                table.setContent(chatEntity.getContent());
                table.setFromAvatar(chatEntity.getFromAvatar());
                table.setNameFrom(chatEntity.getNameFrom());
                table.setNameTo(chatEntity.getNameTo());
                table.setUidFrom(chatEntity.getUidFrom());
                table.setUidTo(chatEntity.getUidTo());
                table.setOrderId(chatEntity.getOrderId());
                table.setRead(false);
                databaseUtils.saveChat(table);
                return;
            }
            ChatTable table = new ChatTable();
            for (int i = 0; i < list.size(); i++) {
                if (chatEntity.getOrderId().equals(list.get(i).getOrderId())) {
                    findByOrderList = databaseUtils.findByOrder(chatEntity.getOrderId());
                    table = findByOrderList.get(findByOrderList.size()-1);
                    table.setContent(chatEntity.getContent());
                    databaseUtils.update(table);
                    return;
                }
            }
            table.setContent(chatEntity.getContent());
            table.setFromAvatar(chatEntity.getFromAvatar());
            table.setNameFrom(chatEntity.getNameFrom());
            table.setNameTo(chatEntity.getNameTo());
            table.setUidFrom(chatEntity.getUidFrom());
            table.setUidTo(chatEntity.getUidTo());
            table.setOrderId(chatEntity.getOrderId());
            table.setRead(false);
            databaseUtils.saveChat(table);

    }*/

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void getGroupChatEvent(ChatTipEvent tipEvent) {
        oneFragment.setChatTip(tipEvent.isHasNew());
    }

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, MainActivity.class);
        context.startActivity(intent);
    }

    //重载启动方法 在K线 页面用到
    public static void actionStart(Context context, int type, String symbol, int page) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra("type", type);
        intent.putExtra("symbol", symbol);
        intent.putExtra("page", page);
        context.startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        long now = System.currentTimeMillis();
//        if (lastPressTime == 0 || now - lastPressTime > 2 * 1000) {
//            WonderfulToastUtils.showToast(getResources().getText(R.string.exit_again) + "");
//            lastPressTime = now;
//        } else if (now - lastPressTime < 2 * 1000) super.onBackPressed();

        if (getOnBackPressedDispatcher().hasEnabledCallbacks()) {
            super.onBackPressed();  // 如果有其他的回调在处理返回事件，调用父类方法
        } else {
            // 自定义你的返回操作
            if (lastPressTime == 0 || now - lastPressTime > 2 * 1000){
                WonderfulToastUtils.showToast(getResources().getText(R.string.exit_again) + "");
                lastPressTime = now;
            }else{
                super.onBackPressed();
            }
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            // 手动触发返回事件
            onBackPressed();
            return true; // 防止系统继续处理
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    private LoadDialog mDialog = null;

    private void show() {
        //if (mDialog == null) mDialog = new LoadDialog(this);
        //mDialog.show();

    }

    private void hideDialog() {
        //if (mDialog != null && mDialog.isShowing()) mDialog.dismiss();
    }

    private void getHttpCode() {
        show();
        WonderfulOkhttpUtils.post().url(UrlFactory.getAllCurrency()).build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        hideDialog();
                    }

                    @Override
                    public void onResponse(String response) {
                        WonderfulLogUtils.logi("miao", "所有币种" + response.toString());
                        // 获取所有币种
                        hideDialog();
                        try {
                            List<Currency> obj = new Gson().fromJson(response, new TypeToken<List<Currency>>() {
                            }.getType());
                            setCurrency(obj);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    public void getHttpCode_constract() {
        WonderfulOkhttpUtils.post().url(UrlFactory.getAllCurrency_Constract()).build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        hideDialog();
                        WonderfulLogUtils.logi("miao", "所有合约币种" + e.getMessage());
                    }

                    @Override
                    public void onResponse(String response) {
                        WonderfulLogUtils.logi("miao", "所有合约币种" + response.toString());
                        // 获取所有币种
                        hideDialog();
                        try {
                            List<Currency> obj = new Gson().fromJson(response, new TypeToken<List<Currency>>() {
                            }.getType());
//                            setCurrency_constract(obj);
                            setCurrency_constractForU(obj);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    public void getHttpCode_constractForBi() {
        WonderfulOkhttpUtils.post().url(UrlFactory.getAllCurrency_ConstractForBi()).build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        hideDialog();
                        WonderfulLogUtils.logi("miao", "所有合约币种" + e.getMessage());
                    }

                    @Override
                    public void onResponse(String response) {
                        WonderfulLogUtils.logi("miao", "所有合约币种" + response.toString());
                        // 获取所有币种
                        hideDialog();
                        try {
                            List<Currency> obj = new Gson().fromJson(response, new TypeToken<List<Currency>>() {
                            }.getType());
//                            setCurrency_constract(obj);
                            setCurrency_constractForBi(obj);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    public void getHttpCode_option() {
        WonderfulOkhttpUtils.post().url(UrlFactory.getAllCurrency_Option()).build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        hideDialog();
                        WonderfulLogUtils.logi("miao", "所有期权币种" + e.getMessage());
                    }

                    @Override
                    public void onResponse(String response) {
                        WonderfulLogUtils.logi("miao", "所有期权币种" + response.toString());
                        // 获取所有币种
                        hideDialog();
                        try {
                            JSONObject object = new JSONObject(response);
                            if (object.optInt("code") == 0) {
                                List<OptionBean.DataBean> obj = gson.fromJson(object.getJSONArray("data").toString(), new TypeToken<List<OptionBean.DataBean>>() {
                                }.getType());
                                setCurrency_option(obj);
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_main;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 使用原生方式获取数组资源
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        titles = getResources().getStringArray(R.array.home_two_top_tab);
        // 获取当前版本号
        versionName = getAppVersionName(this);
        initPermissionLauncher();
        // 请求版本更新
        initProgressDialog();
        getNewVision();

        startService(new Intent(MainActivity.this, MyTextService.class)); // 开启服务
        startService(new Intent(MainActivity.this, MyTextService_contract.class)); // 开启合约
        startService(new Intent(MainActivity.this, MyTextService_contract_Bi.class)); // 开启合约

        //groupBody = buildGetBodyJson("").toString().getBytes();
//        lls = new LinearLayout[]{llOne, llTwo, llThree, llFour, llFive, llSix, llSeven,llContractNew};
//        lls = new LinearLayout[]{binding.llOne, binding.llMarket,binding.llThree, binding.llFour, binding.llFive,binding.llContractNew};
        lls = new LinearLayout[]{binding.llOne, binding.llMarket,binding.llThree, binding.llFour, binding.llFive};
        new MainPresenter(Injection.provideTasksRepository(getApplicationContext()), this);
        binding.llOne.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selecte(v, 0);
            }
        });
//        llTwo.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                selecte(v, 1);
//            }
//        });
        binding.llMarket.setOnClickListener(view -> {
            show_coins();
            selecte(view, 1);
        });
        binding.llThree.setOnClickListener(v -> {
            show_coins();
            selecte(v, 2);
        });
        binding.llFour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selecte(v, 3);
            }
        });
        binding.llFive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selecte(v, 4);
            }
        });
//        llSix.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                show_constract();
//                selecte(v, 5);
//            }
//        });
//        llSeven.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                show_option();
//                selecte(v, 6);
//            }
//        });

//        binding.llContractNew.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                show_constract();
//                selecte(v, 5);
//            }
//        });
        binding.dlRoot.addDrawerListener(new DrawerListener() {
            @Override
            public void onDrawerOpened(View drawerView) {
                usdtMarketFragment.notifyData();
                usdtMarketFragment2.notifyData();
            }

            @Override
            public void onDrawerClosed(View drawerView) {
                oneFragment.notifyData();
            }
        });
        binding.ibClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.dlRoot.closeDrawers();
            }
        });
        binding.ibCloseConstract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.dlRoot.closeDrawers();
            }
        });
        binding.ibCloseConstractBi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.dlRoot.closeDrawers();
            }
        });
        binding.ibCloseOption.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.dlRoot.closeDrawers();
            }
        });
        if (fragments.size() == 0) recoverFragment();
        if (savedInstanceState == null) {
            hideFragment(oneFragment);
//            selecte(llThree, 2);
            selecte(binding.llOne, 0);
            addFragments();
        } else{
            recoverMenuFragment();
        }
//        binding.vpMenu.setOffscreenPageLimit(1);
//        List<String> titles = Arrays.asList(this.titles);
//        binding.vpMenu.setAdapter(new PagerAdapter(getSupportFragmentManager(), menusFragments2, titles));
        binding.vpConstract.setAdapter(new PagerAdapter(getSupportFragmentManager(), menusFragments_constract));
        binding.vpConstractBi.setAdapter(new PagerAdapter(getSupportFragmentManager(), menusFragments_constractForBi));
        binding.vpOption.setAdapter(new PagerAdapter(getSupportFragmentManager(), menusFragments_option));
//        binding.tab.setupWithViewPager(binding.vpMenu);
//        binding.tab.getTabAt(1).select();
        new OnePresenter(Injection.provideTasksRepository(getApplicationContext()), oneFragment);
        new MarketPresenter(Injection.provideTasksRepository(getApplicationContext()), marketFragment);
//        new TwoPresenter(Injection.provideTasksRepository(getApplicationContext()), twoFragment);
        new ThreePresenter(Injection.provideTasksRepository(getApplicationContext()), threeFragment);
        new FourPresenter(Injection.provideTasksRepository(getApplicationContext()), fourFragment);
        new FivePresenter(Injection.provideTasksRepository(getApplicationContext()), fiveFragment);
//        new SixPresenter(Injection.provideTasksRepository(getApplicationContext()), sixFragment);
//        new EightPresenter(Injection.provideTasksRepository(getApplicationContext()), contractFragmentNew);
//        new SevenPresenter(Injection.provideTasksRepository(getApplicationContext()), sevenFragment);
    }


    /**
     * 初始化权限申请器
     */
    private void initPermissionLauncher() {
        permissionLauncher = PermissionUtil.initPermissionLauncher(this, new PermissionUtil.PermissionCallback() {
            @Override
            public void onAllGranted() {
                handlePermissionGranted();
            }

            @Override
            public void onDenied(List<String> grantedPermissions, List<String> deniedPermissions) {
                handlePermissionDenied(deniedPermissions);
            }

            @Override
            public void onPermanentlyDenied(List<String> permanentlyDeniedPermissions) {
                handlePermanentlyDenied(permanentlyDeniedPermissions);
            }
        });
    }

    /**
     * 申请存储权限
     */
    private void requestStoragePermission(Vision visionData) {
        currentPermissionRequestCode = GlobalConstant.PERMISSION_STORAGE;
        this.permissionCallbackData = visionData;

        String[] permissions = PermissionUtil.getStoragePermissions();

        if (PermissionUtil.hasAllPermissions(this, permissions)) {
            handlePermissionGranted();
        } else {
            permissionLauncher.launch(permissions);
        }
    }


    private void initProgressDialog() {
        //创建进度条对话框
        progressDialog = new ProgressDialog(this);
        //设置标题
        progressDialog.setTitle(getResources().getText(R.string.versionUpdateTip4));
        //设置信息
        progressDialog.setMessage(getResources().getText(R.string.versionUpdateTip5));
        progressDialog.setProgress(0);
        //设置显示的格式
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
    }

    private void recoverMenuFragment() {
        favoriteFragment = (FavoriteFragment) getSupportFragmentManager().findFragmentByTag(BaseFragment.makeFragmentName(binding.vpMenu.getId(), 0));
        usdtMarketFragment = (USDTMarketFragment) getSupportFragmentManager().findFragmentByTag(BaseFragment.makeFragmentName(binding.vpMenu.getId(), 1));
        btcMarketFragment = (BTCMarketFragment) getSupportFragmentManager().findFragmentByTag(BaseFragment.makeFragmentName(binding.vpMenu.getId(), 2));
        ethMarketFragment = (ETHMarketFragment) getSupportFragmentManager().findFragmentByTag(BaseFragment.makeFragmentName(binding.vpMenu.getId(), 3));
        menusFragments.add(favoriteFragment);
        menusFragments.add(usdtMarketFragment);
        menusFragments.add(btcMarketFragment);
        menusFragments.add(ethMarketFragment);

        favoriteFragment2 = (Favorite2Fragment) getSupportFragmentManager().findFragmentByTag(BaseFragment.makeFragmentName(binding.vpMenu.getId(), 0));
        usdtMarketFragment2 = (USDTMarket2Fragment) getSupportFragmentManager().findFragmentByTag(BaseFragment.makeFragmentName(binding.vpMenu.getId(), 1));
        btcMarketFragment2 = (BTCMarket2Fragment) getSupportFragmentManager().findFragmentByTag(BaseFragment.makeFragmentName(binding.vpMenu.getId(), 2));
        ethMarketFragment2 = (ETHMarket2Fragment) getSupportFragmentManager().findFragmentByTag(BaseFragment.makeFragmentName(binding.vpMenu.getId(), 3));
        menusFragments2.add(favoriteFragment2);
        menusFragments2.add(usdtMarketFragment2);
        menusFragments2.add(btcMarketFragment2);
        menusFragments2.add(ethMarketFragment2);

//        favoriteFragment2 = (Favorite2Fragment) getSupportFragmentManager().findFragmentByTag(BaseFragment.makeFragmentName(vpMenu.getId(), 0));
        constractFragment = (ConstractFragment) getSupportFragmentManager().findFragmentByTag(BaseFragment.makeFragmentName(binding.vpConstract.getId(), 0));
        constractFragmentForBi = (ConstractFragmentForBi) getSupportFragmentManager().findFragmentByTag(BaseFragment.makeFragmentName(binding.vpConstractBi.getId(), 0));
        menusFragments_constract.add(constractFragment);
        menusFragments_constractForBi.add(constractFragmentForBi);

        optionFragment = (OptionFragment) getSupportFragmentManager().findFragmentByTag(BaseFragment.makeFragmentName(binding.vpOption.getId(), 0));
        menusFragments_option.add(optionFragment);
    }

    private void addFragments() {
        int type = MarketBaseFragment.MarketOperateCallback.TYPE_SWITCH_SYMBOL;

        if (favoriteFragment == null) {
            menusFragments.add(favoriteFragment = FavoriteFragment.getInstance(type));
            menusFragments2.add(favoriteFragment2 = Favorite2Fragment.getInstance(type));
        }
        if (usdtMarketFragment == null) {
            menusFragments.add(usdtMarketFragment = USDTMarketFragment.getInstance(type));
            menusFragments2.add(usdtMarketFragment2 = USDTMarket2Fragment.getInstance(type));
        }
        if (btcMarketFragment == null) {
            menusFragments.add(btcMarketFragment = BTCMarketFragment.getInstance(type));
            menusFragments2.add(btcMarketFragment2 = BTCMarket2Fragment.getInstance(type));
        }
        if (ethMarketFragment == null) {
            menusFragments.add(ethMarketFragment = ETHMarketFragment.getInstance(type));
            menusFragments2.add(ethMarketFragment2 = ETHMarket2Fragment.getInstance(type));
        }
        if (constractFragment == null) {
            menusFragments_constract.add(constractFragment = ConstractFragment.getInstance(type));
        }
        if (constractFragmentForBi == null) {
            menusFragments_constractForBi.add(constractFragmentForBi = ConstractFragmentForBi.getInstance(type));
        }
        if (optionFragment == null) {
            menusFragments_option.add(optionFragment = OptionFragment.getInstance(type));
        }
    }

    public void selecte(View v, int page) {
        currentPage = page;
        binding.llOne.setSelected(false);
        binding.llMarket.setSelected(false);
//        llTwo.setSelected(false);
        binding.llThree.setSelected(false);
        binding.llFour.setSelected(false);
        binding.llFive.setSelected(false);
//        llSix.setSelected(false);
//        llSeven.setSelected(false);
//        binding.llContractNew.setSelected(false);
        v.setSelected(true);
        showFragment(fragments.get(page));
//        if (currentFragment == fragments.get(2) || currentFragment == fragments.get(5) || currentFragment == fragments.get(6)|| currentFragment == fragments.get(7)) {
        if (currentFragment == fragments.get(2)) {
            binding.dlRoot.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
        } else binding.dlRoot.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
    }

    @Override
    protected void obtainData() {
        getRate();
        getHttpCode();
        //获取合约币种-U本位
        getHttpCode_constract();
        //获取合约币种-币本位
        getHttpCode_constractForBi();
        //获取期权币种
        getHttpCode_option();
    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        presenter.allCurrency();
    }

    @Override
    protected void initFragments() {
        if (oneFragment == null) fragments.add(oneFragment = new OneFragment());
        if (marketFragment == null) fragments.add(marketFragment = new MarketFragment());
//        if (twoFragment == null) fragments.add(twoFragment = new TwoFragment());
        if (threeFragment == null) fragments.add(threeFragment = new ThreeTextFragment());
        if (fourFragment == null) fragments.add(fourFragment = new FourFragment());
        if (fiveFragment == null) fragments.add(fiveFragment = new FiveFragment());
//        if (sixFragment == null) fragments.add(sixFragment = new SixFragment());
//        if (sevenFragment == null) fragments.add(sevenFragment = new SevenFragment());

//        if (contractFragmentNew == null) fragments.add(contractFragmentNew = new ContractFragment()); //去掉合约
    }

    @Override
    protected void recoverFragment() {
        oneFragment = (OneFragment) getSupportFragmentManager().findFragmentByTag(OneFragment.TAG);
        marketFragment = (MarketFragment) getSupportFragmentManager().findFragmentByTag(MarketFragment.TAG);
//        twoFragment = (TwoFragment) getSupportFragmentManager().findFragmentByTag(TwoFragment.TAG);
        threeFragment = (ThreeTextFragment) getSupportFragmentManager().findFragmentByTag(ThreeTextFragment.TAG);
        fourFragment = (FourFragment) getSupportFragmentManager().findFragmentByTag(FourFragment.TAG);
        fiveFragment = (FiveFragment) getSupportFragmentManager().findFragmentByTag(FiveFragment.TAG);
//        sixFragment = (SixFragment) getSupportFragmentManager().findFragmentByTag(SixFragment.TAG);
//        sevenFragment = (SevenFragment) getSupportFragmentManager().findFragmentByTag(SevenFragment.TAG);
//        contractFragmentNew = (ContractFragment) getSupportFragmentManager().findFragmentByTag(ContractFragment.TAG);

        if (oneFragment == null) fragments.add(oneFragment = new OneFragment());
        else fragments.add(oneFragment);
        if (marketFragment == null) fragments.add(marketFragment = new MarketFragment());
        else fragments.add(marketFragment);
//        if (twoFragment == null) fragments.add(twoFragment = new TwoFragment());
//        else fragments.add(twoFragment);
        if (threeFragment == null) fragments.add(threeFragment = new ThreeTextFragment());
        else fragments.add(threeFragment);
        if (fourFragment == null) fragments.add(fourFragment = new FourFragment());
        else fragments.add(fourFragment);
        if (fiveFragment == null) fragments.add(fiveFragment = new FiveFragment());
        else fragments.add(fiveFragment);
//        if (sixFragment == null) fragments.add(sixFragment = new SixFragment());
//        else fragments.add(sixFragment);
//        if (sevenFragment == null) fragments.add(sevenFragment = new SevenFragment());
//        else fragments.add(sevenFragment);
//        if (contractFragmentNew == null) fragments.add(contractFragmentNew = new ContractFragment());
//        else fragments.add(contractFragmentNew);
    }

    @Override
    public int getContainerId() {
        return R.id.flContainer;
    }

    public DrawerLayout getDlRoot() {
        return binding.dlRoot;
    }

    public void show_coins() {
        binding.llCoins.setVisibility(View.VISIBLE);
        binding.llContract.setVisibility(View.GONE);
        binding.llContractBi.setVisibility(View.GONE);
        binding.llOption.setVisibility(View.GONE);
        coin_type = "1";
    }

    public void show_constract() {
        binding.llCoins.setVisibility(View.GONE);
        binding.llContract.setVisibility(View.VISIBLE);
        binding.llContractBi.setVisibility(View.GONE);
        binding.llOption.setVisibility(View.GONE);
        coin_type = "2";
    }

    public void show_constractForBi() {
        binding.llCoins.setVisibility(View.GONE);
        binding.llContract.setVisibility(View.GONE);
        binding.llContractBi.setVisibility(View.VISIBLE);
        binding.llOption.setVisibility(View.GONE);
        coin_type = "4";
    }

    public void show_option() {
        binding.llCoins.setVisibility(View.GONE);
        binding.llContract.setVisibility(View.GONE);
        binding.llContractBi.setVisibility(View.GONE);
        binding.llOption.setVisibility(View.VISIBLE);
        coin_type = "3";
    }

    public static boolean isAgain = false;

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
        if (isAgain) {
            isAgain = false;
            if (!TextUtils.isEmpty(getToken())) presenter.find(getToken());
        }
        if (MyApplication.app.isLogin()) {
            isRenZheng();
            Intent intent = new Intent(MainActivity.this, MyService.class);
            //intent.putExtra("uid",buildGetBodyJson("").toString().getBytes());
            startService(intent);
        }
        // 开启服务
        /*
        Intent intentTcp = new Intent(MainActivity.this, MyBindService.class);
        intentTcp.putExtra("type",MyBindService.MARKET);
        startService(intentTcp);
        */
        startService(new Intent(MainActivity.this, MyTextService.class)); // 开启服务
        startService(new Intent(MainActivity.this, MyTextService_contract.class)); // 开启合约
        startService(new Intent(MainActivity.this, MyTextService_contract_Bi.class)); // 开启合约
        startTCP();

        hasNew = SharedPreferenceInstance.getInstance().getHasNew();
        oneFragment.setChatTip(hasNew);
        SharedPreferenceInstance.getInstance().saveHasNew(false);

        //startGroup();
        //退出登录后 刷新展示未登录状态的数据
        if (!MyApplication.getApp().isLogin() && currencyListAll != null && currencyListAll.size() != 0) {
            notLoginCurrencies();
        }
        //登录回来，刷新展示登录状态的数据
        if (MyApplication.getApp().isLoginStatusChange()) {
            presenter.allCurrency();
            MyApplication.getApp().setLoginStatusChange(false);
        }
        //以下是点击了 K线页面的买入 卖出 后的页面跳转逻辑
        type = getIntent().getIntExtra("type", 0);
        String symbol = getIntent().getStringExtra("symbol");
        if (type == 0) return;//默认值 或是 不需要跳转 就返回
        int page = getIntent().getIntExtra("page", 0);
        if (page == 2) {
            selecte(binding.llThree, 2);
        } else if (page == 5) {
//            selecte(llSix, 5);
//            selecte(binding.llContractNew, 5);
        }
        //当type=1 就显示交易fragment就显示买入，对应的page就是0 （即type -1），当type=2，同理！
        if (threeFragment != null) threeFragment.showPageFragment(symbol, type - 1);
//        if (sixFragment != null) sixFragment.showPageFragment(symbol, type - 1);
        if (contractFragmentNew != null) contractFragmentNew.showPageFragment(symbol, type - 1);
        getIntent().putExtra("type", 0);
    }

    public void isRenZheng() {
        WonderfulOkhttpUtils.post().url(UrlFactory.getSafeSettingUrl()).addHeader("x-auth-token", getToken()).build().execute(new StringCallback() {
            @Override
            public void onError(Request request, Exception e) {
                super.onError(request, e);
                WonderfulLogUtils.logi("账户设置出错", "账户设置出错：" + e.getMessage());
            }

            @Override
            public void onResponse(String response) {
                WonderfulLogUtils.logi("账户设置回执：", "账户设置回执：" + response.toString());
                try {
                    JSONObject object = new JSONObject(response);
                    if (object.optInt("code") == 0) {
                        SafeSetting obj = gson.fromJson(object.getJSONObject("data").toString(), SafeSetting.class);
                        MyApplication.realVerified = obj.getRealVerified();
                    } else {
                    }
                } catch (JSONException e) {
                    e.printStackTrace();

                }
            }
        });
    }


    @Override
    protected void onRestart() {
        super.onRestart();
        hasNew = SharedPreferenceInstance.getInstance().getHasNew();
        oneFragment.setChatTip(hasNew);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        hideDialog();
        // MainActivity销毁则停止
        stopService(new Intent(MainActivity.this, MyTextService.class));
        stopService(new Intent(MainActivity.this, MyTextService_contract.class));
        stopService(new Intent(MainActivity.this, MyTextService_contract_Bi.class));
    }

    @Override
    protected void onStop() {
        super.onStop();
        // 取消订阅
        EventBus.getDefault().post(new SocketMessage(0, ISocket.CMD.UNSUBSCRIBE_SYMBOL_THUMB, null));
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    private JSONObject buildGetBodyJson(String content) {
        JSONObject obj = new JSONObject();
        try {
            //obj.put("orderId", orderDetial.getOrderSn());
            //obj.put("uid", orderDetial.getMyId());
            obj.put("uid", MyApplication.getApp().getCurrentUser().getId());
            return obj;
        } catch (Exception ex) {
            return null;
        }
    }

    private void notLoginCurrencies() {
        for (Currency currency : currencyListAll) {
            currency.setCollect(false);
        }
    }

    @Override
    public void setPresenter(MainContract.Presenter presenter) {
        this.presenter = presenter;
    }

    private void setCurrency(List<Currency> currencies) {
        if (currencies == null || currencies.size() == 0) return;
        this.currencyListAll.clear();
        this.currencyListAll.addAll(currencies);
        MyApplication.list.clear();
        MyApplication.list.addAll(currencies);
        baseUsdt = Currency.baseCurrencies(currencyListAll, "USDT");

        baseBtc = Currency.baseCurrencies(currencyListAll, "BTC");
        baseEth = Currency.baseCurrencies(currencyListAll, "ETH");
        WonderfulLogUtils.logi("miao", "baseUsdt:" + baseUsdt.size());
        if (MyApplication.getApp().isLogin()) {
            presenter.find(getToken());
            WonderfulLogUtils.logi("miao", "2baseUsdt:" + baseUsdt.size());
            setData();
        } else {
            WonderfulLogUtils.logi("miao", "3baseUsdt:" + baseUsdt.size());
            setData();
            // 请求成功为前三个模块设置数据
            //重要提示： 这里所有数据源都是这里的currencies，几个fragment共用，这段内存数据 一改全改
        }
        // 当请求成功 为交易fragment设置初始交易对 即symbol值
        if (threeFragment != null) threeFragment.setCurrencyInfo(currencyListAll);
    }

//    private void setCurrency_constract(List<Currency> currencies) {
//        if (currencies == null || currencies.size() == 0) return;
//        this.currenciesContract.clear();
//        this.currenciesContract.addAll(currencies);
//
////        constract = Currency.baseCurrencies(currencyListAll, "USDT");
//
//        if (MyApplication.getApp().isLogin()) {
////            presenter.find(getToken());
//            WonderfulLogUtils.logi("miao", "2baseUsdt:" + currenciesContract.size());
//            setData_constract(currenciesContract);
//        } else {
//            WonderfulLogUtils.logi("miao", "3baseUsdt:" + currenciesContract.size());
//            setData_constract(currenciesContract);
//            // 请求成功为前三个模块设置数据
//            //重要提示： 这里所有数据源都是这里的currencies，几个fragment共用，这段内存数据 一改全改
//        }
//        if (sixFragment != null) sixFragment.setCurrencyInfo(currenciesContract);
//    }

    private void setCurrency_constractForU(List<Currency> currencies) {
        if (currencies == null || currencies.size() == 0) return;
        this.currenciesContract.clear();
        this.currenciesContract.addAll(currencies);

//        constract = Currency.baseCurrencies(currencyListAll, "USDT");

        if (MyApplication.getApp().isLogin()) {
//            presenter.find(getToken());
            WonderfulLogUtils.logi("miao", "2baseUsdt:" + currenciesContract.size());
            setData_constract(currenciesContract);
        } else {
            WonderfulLogUtils.logi("miao", "3baseUsdt:" + currenciesContract.size());
            setData_constract(currenciesContract);
            // 请求成功为前三个模块设置数据
            //重要提示： 这里所有数据源都是这里的currencies，几个fragment共用，这段内存数据 一改全改
        }
        if (contractFragmentNew != null) contractFragmentNew.setCurrencyInfoForU(currenciesContract);

    }


    private void setCurrency_constractForBi(List<Currency> currencies) {
        if (currencies == null || currencies.size() == 0) return;
        this.currenciesContractForBi.clear();
        this.currenciesContractForBi.addAll(currencies);

//        constract = Currency.baseCurrencies(currencyListAll, "USDT");

        if (MyApplication.getApp().isLogin()) {
//            presenter.find(getToken());
            WonderfulLogUtils.logi("miao", "2baseUsdt:" + currenciesContractForBi.size());
            setData_constractForBi(currenciesContractForBi);
        } else {
            WonderfulLogUtils.logi("miao", "3baseUsdt:" + currenciesContractForBi.size());
            setData_constractForBi(currenciesContractForBi);
            // 请求成功为前三个模块设置数据
            //重要提示： 这里所有数据源都是这里的currencies，几个fragment共用，这段内存数据 一改全改
        }
        if (contractFragmentNew != null) contractFragmentNew.setCurrencyInfoForBi(currenciesContractForBi);

    }

    private void setCurrency_option(List<OptionBean.DataBean> currencies) {
        if (currencies == null || currencies.size() == 0) return;
        this.currenciesOption.clear();
        this.currenciesOption.addAll(currencies);

//        constract = Currency.baseCurrencies(currencyListAll, "USDT");

        if (MyApplication.getApp().isLogin()) {
//            presenter.find(getToken());
            WonderfulLogUtils.logi("miao", "2baseUsdt:" + currenciesOption.size());
            setData_Option(currenciesOption);
        } else {
            WonderfulLogUtils.logi("miao", "3baseUsdt:" + currenciesOption.size());
            setData_Option(currenciesOption);
            // 请求成功为前三个模块设置数据
            //重要提示： 这里所有数据源都是这里的currencies，几个fragment共用，这段内存数据 一改全改
        }
//        if (sevenFragment != null) sevenFragment.setCurrencyInfo(currenciesOption);
        if (contractFragmentNew != null) contractFragmentNew.setQiquanCurrencyInfo(currenciesOption);

    }

    @Override
    public void allCurrencySuccess(Object obj) {
        try {
            JsonObject object = new JsonParser().parse((String) obj).getAsJsonObject();
            JsonArray array = object.getAsJsonArray("changeRank").getAsJsonArray();
            List<Currency> objs = gson.fromJson(array, new TypeToken<List<Currency>>() {
            }.getType());

            JsonArray array1 = object.getAsJsonArray("recommend").getAsJsonArray();
            List<Currency> currency1 = gson.fromJson(array1, new TypeToken<List<Currency>>() {
            }.getType());
            this.currenciesTwo.clear();
            this.currenciesTwo.addAll(currency1);
            this.currencies.clear();
            this.currencies.addAll(objs);
            if (oneFragment != null) oneFragment.dataLoaded(currencies, currenciesTwo);
        } catch (Exception e) {
            e.printStackTrace();
        }

        //setCurrency( objs);
        /*if (obj == null && obj.size() == 0) return;
        this.currencies.clear();
        this.currencies.addAll(obj);
        baseUsdt = Currency.baseCurrencies(currencies, "USDT");
        baseBtc = Currency.baseCurrencies(currencies, "BTC");
        baseEth = Currency.baseCurrencies(currencies, "ETH");
        if (MyApplication.getApp().isLogin()) {
            setData();
            presenter.find(getToken());
        } else {
            *//* 请求成功为前三个模块设置数据*//*
         *//* 重要提示： 这里所有数据源都是这里的currencies，几个fragment共用，这段内存数据 一改全改*//*
            setData();
        }
        *//*当请求成功 为交易fragment设置初始交易对 即symbol值*//*
        threeFragment.setViewContent(currencies);*/
    }

    private void startTCP() {
        EventBus.getDefault().post(new SocketMessage(0, ISocket.CMD.SUBSCRIBE_SYMBOL_THUMB, null)); // 开始订阅
    }

    private void setData() {
        oneFragment.dataLoaded(currencies, currenciesTwo);
//        twoFragment.dataLoaded(baseUsdt, baseBtc, baseEth, currencyListAll);

//        usdtMarketFragment.dataLoaded(baseUsdt);
//        usdtMarketFragment2.dataLoaded(baseUsdt);
//        WonderfulLogUtils.logi("miao", "11baseUsdt:" + baseUsdt.size());
//        btcMarketFragment.dataLoaded(baseBtc);
//        ethMarketFragment.dataLoaded(baseEth);
//        favoriteFragment.dataLoaded(currencyListAll);
//        btcMarketFragment2.dataLoaded(baseBtc);
//        ethMarketFragment2.dataLoaded(baseEth);
//        favoriteFragment2.dataLoaded(currencyListAll);
    }

    private void setData_constract(List<Currency> currenciescontract) {
        if (null!=constractFragment){
            constractFragment.dataLoaded(currenciescontract);
        }
//        twoFragment.dataLoadedForU(currenciescontract);
    }

   private void setData_constractForBi(List<Currency> currenciescontract) {
       if (null!=constractFragmentForBi){
           constractFragmentForBi.dataLoaded(currenciescontract);
       }
//       twoFragment.dataLoadedForBi(currenciescontract);
    }

    private void setData_Option(List<OptionBean.DataBean> currenciesoption) {
        if (null!=optionFragment){
            optionFragment.dataLoaded(currenciesoption);
        }
    }

    @Override
    public void allCurrencyFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    public static List<Favorite> mFavorte = new ArrayList<>();

    public void Find() {
        presenter.find(getToken());
    }

    @Override
    public void findSuccess(List<Favorite> obj) {
        //登录
        if (obj == null) return;
        mFavorte.clear();
        mFavorte.addAll(obj);
//        Log.d("jiejie", "我的收藏" + obj.size());
        for (Currency currency : currencyListAll) {
            currency.setCollect(false);
        }
        for (Currency currency : currencyListAll) {
            for (Favorite favorite : mFavorte) {
                if (favorite.getSymbol().equals(currency.getSymbol())) {
                    currency.setCollect(true);
//                    Log.d("jiejie", "我的收藏collect  " + currency.getSymbol());
                }
            }
        }
//        if (twoFragment != null)
//            twoFragment.dataLoaded(baseUsdt, baseBtc, baseEth, currencyListAll);
//        if (favoriteFragment != null) favoriteFragment.dataLoaded(currencyListAll);
    }

    @Override
    public void findFail(Integer code, String toastMessage) {

    }

    //交易接口跳转
    @Override
    public void itemClick(Currency currency, int type) {


//        Log.i("miao","执行点击");
        if (type == MarketBaseFragment.MarketOperateCallback.TYPE_SWITCH_SYMBOL) {
            binding.dlRoot.closeDrawers();
            if (coin_type.equals("1")) {
                threeFragment.resetSymbol(currency);
            } else if (coin_type.equals("2")) {
//                sixFragment.resetSymbol(currency);
                contractFragmentNew.resetSymbol(currency);
            }else if (coin_type.equals("4")) {
//                sixFragment.resetSymbol(currency);
                contractFragmentNew.resetSymbolForBi(currency);
            }
        } else if (type == MarketBaseFragment.MarketOperateCallback.TYPE_TO_KLINE) {
            KlineActivity.actionStart(this, currency.getSymbol(), "1");
        }
    }

    @Override
    public void itemClick2(OptionBean.DataBean optionBean, int type) {
        binding.dlRoot.closeDrawers();
        //TODO
//        sevenFragment.resetSymbol(optionBean);
        if (null!=contractFragmentNew){
            contractFragmentNew.resetQiQuanSymbol(optionBean);
        }

    }

    @Override
    public void onRestoreInstanceState(Bundle savedInstanceState) {
        int page = savedInstanceState.getInt("page");
        selecte(lls[page], page);
        super.onRestoreInstanceState(savedInstanceState);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt("page", currentPage);
        super.onSaveInstanceState(outState);
    }

    /**
     * 获取汇率的接口
     */
    public static double rate = 1.0;

    private void getRate() {
        WonderfulOkhttpUtils.post().url(UrlFactory.getRateUrl()).build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        rate = 0;
                    }

                    @Override
                    public void onResponse(String response) {
                        JsonObject object = new JsonParser().parse(response).getAsJsonObject();
                        rate = object.getAsJsonPrimitive("data").getAsDouble();
                        WonderfulLogUtils.logi("miao", rate + "汇率");
                    }
                });
    }

    // 获取版本信息
    private void getNewVision() {
        WonderfulOkhttpUtils.post().url(UrlFactory.getNewVision()).build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                    }

                    @Override
                    public void onResponse(String response) {
                        Log.d("jiejie", versionName + "  " + response);
                        try {
                            JSONObject object = new JSONObject(response);
                            if (object.optInt("code") == 0) {
                                vision = gson.fromJson(object.toString(), new TypeToken<Vision>() {
                                }.getType());
                                if (!WonderfulPermissionUtils.isCanUseStorage(MainActivity.this)){
                                    //  checkPermission(GlobalConstant.PERMISSION_STORAGE, Permission.STORAGE);
//                                    String[] storagePermissions = PermissionUtil.getStoragePermissions();
//                                    requestPermissions(GlobalConstant.PERMISSION_STORAGE, storagePermissions, vision);
                                    requestStoragePermission(vision);
                                } else showUpDialog(vision);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    /**
     * 新的权限申请方法 - 替换旧的 checkPermission 方法
     */
    private void requestPermissions(int requestCode, String[] permissions, Vision callbackData) {
        currentPermissionRequestCode = requestCode;
        this.permissionCallbackData = callbackData;

        // 检查是否已经拥有所有权限
        if (PermissionUtil.hasAllPermissions(this, permissions)) {
            handlePermissionGranted();
        } else {
            PermissionUtil.requestPermissions(permissionLauncher, permissions,
                    new PermissionUtil.PermissionCallback() {
                        @Override
                        public void onAllGranted() {
                            handlePermissionGranted();
                        }

                        @Override
                        public void onDenied(List<String> grantedPermissions, List<String> deniedPermissions) {
                            handlePermissionDenied(deniedPermissions);
                        }

                        @Override
                        public void onPermanentlyDenied(List<String> permanentlyDeniedPermissions) {
                            handlePermanentlyDenied(permanentlyDeniedPermissions);
                        }
                    });
        }
    }

    /**
     * 简化版本 - 不需要回调数据时使用
     */
    private void requestPermissions(int requestCode, String[] permissions) {
        requestPermissions(requestCode, permissions, null);
    }


    /**
     * 权限全部授予的处理
     */
    private void handlePermissionGranted() {
        switch (currentPermissionRequestCode) {
            case GlobalConstant.PERMISSION_STORAGE:
                if (permissionCallbackData != null) {
                    showUpDialog(permissionCallbackData);
                } else {
                    // 如果没有传入数据，使用默认的 vision
                    showUpDialog(vision);
                }
                break;
            // 可以添加其他权限请求的处理
        }
        // 清理回调数据
        permissionCallbackData = null;
    }


    /**
     * 权限被拒绝的处理
     */
    private void handlePermissionDenied(List<String> deniedPermissions) {
        switch (currentPermissionRequestCode) {
            case GlobalConstant.PERMISSION_STORAGE:
                WonderfulToastUtils.showToast(getString(R.string.storage_permission_denied));
                break;
            // 可以添加其他权限请求的处理
        }
        // 清理回调数据
        permissionCallbackData = null;
    }

    /**
     * 权限被永久拒绝的处理
     */
    private void handlePermanentlyDenied(List<String> permanentlyDeniedPermissions) {
        String message;
        switch (currentPermissionRequestCode) {
            case GlobalConstant.PERMISSION_STORAGE:
                message = getString(R.string.storage_permission_permanently_denied);
                break;
            default:
                message = getString(R.string.permission_permanently_denied);
        }

        // 显示引导用户去设置页面的对话框
        showPermissionRationaleDialog(message);
    }

    /**
     * 显示权限说明对话框
     */
    private void showPermissionRationaleDialog(String message) {
        PermissionUtil.showPermissionRationale(this, message, () -> {
            PermissionUtil.openAppSettings(this);
        });
    }

//    private void checkPermission(int requestCode, String[] permissions) {
//        AndPermission.with(MainActivity.this).requestCode(requestCode).permission(permissions).callback(permissionListener).start();
//    }

//    private PermissionListener permissionListener = new PermissionListener() {
//        @Override
//        public void onSucceed(int requestCode, @NonNull List<String> grantPermissions) {
//            switch (requestCode) {
//                case GlobalConstant.PERMISSION_STORAGE:
//                    showUpDialog(vision);
//                    break;
//            }
//        }
//
//        @Override
//        public void onFailed(int requestCode, @NonNull List<String> deniedPermissions) {
//            switch (requestCode) {
//                case GlobalConstant.PERMISSION_STORAGE:
//                    WonderfulToastUtils.showToast(getResources().getText(R.string.storage_permission) + "");
//                    break;
//            }
//        }
//    };

    //判断文件是否存在
    public boolean fileIsExists(String strFile) {
        try {
            File f = new File(strFile);
            if (!f.exists()) {
                return false;
            }

        } catch (Exception e) {
            return false;
        }

        return true;
    }

    /**
     * 显示版本更新对话框
     */
    private void showUpDialog(final Vision obj) {
        if (obj == null || obj.getData() == null) return;
        if (!versionName.equals(obj.getData().getVersion())) {
            new android.app.AlertDialog.Builder(MainActivity.this, R.style.custom_dialog)
                    .setIcon(null)
                    .setMessage(getString(R.string.versionUpdateTip2) + "" + getString(R.string.up_app))
                    .setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            if (obj.getData().getDownloadUrl() == null || "".equals(obj.getData().getDownloadUrl())) {
                                WonderfulToastUtils.showToast(getString(R.string.versionUpdateTip3) + "");
                            } else {
                                Intent intent = new Intent();
                                intent.setData(Uri.parse(obj.getData().getDownloadUrl()));
                                intent.setAction(Intent.ACTION_VIEW);
                                startActivity(intent); //启动浏览器
                            }
                        }
                    })
                    .setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                            finish();
                        }
                    })
                    .show().setCancelable(false);
        }
    }

//    private void showUpDialog(final Vision obj) {
//        if (obj.getData() == null) return;
//        if (!versionName.equals(obj.getData().getVersion())) {
//            new AlertDialog.Builder(MainActivity.this, R.style.custom_dialog)
//                    .setIcon(null)
//                    .setMessage(getResources().getText(R.string.versionUpdateTip2) + "" + getResources().getText(R.string.up_app))
//                    .setPositiveButton(getResources().getText(R.string.yes), new DialogInterface.OnClickListener() {
//
//                        @Override
//                        public void onClick(DialogInterface dialog, int which) {
//                            if (obj.getData().getDownloadUrl() == null || "".equals(obj.getData().getDownloadUrl())) {
//                                WonderfulToastUtils.showToast(getResources().getText(R.string.versionUpdateTip3) + "");
//                            } else {
//                                Intent intent = new Intent();
//                                intent.setData(Uri.parse(obj.getData().getDownloadUrl()));//Url 就是你要打开的网址
//                                intent.setAction(Intent.ACTION_VIEW);
//                                startActivity(intent); //启动浏览器
//                            }
//                        }
//                    })
//                    .setNegativeButton(getResources().getText(R.string.no), new DialogInterface.OnClickListener() {
//                        @Override
//                        public void onClick(DialogInterface dialog, int which) {
//                            dialog.dismiss();
//                            finish();
//                        }
//                    })
//                    .show().setCancelable(false);
//            ;
//        }
//    }
//    private void download(String url) {
//            String name=getString(R.string.app_name)+versionCode+".apk";
//            WonderfulOkhttpUtils.get().url(url).build().execute(new FileCallback(WonderfulFileUtils.getCacheSaveFile(this, name).getAbsolutePath()) {
//            @Override
//            public void inProgress(float progress) {
//                progressDialog.show();
//                progressDialog.setProgress((int) (progress * 100));
//            }
//
//            @Override
//            public void onError(Request request, Exception e) {
//                WonderfulLogUtils.logi("下载失败：", e.getMessage());
//                progressDialog.dismiss();
//                WonderfulCodeUtils.checkedErrorCode(MainActivity.this, GlobalConstant.OKHTTP_ERROR, "null");
//            }
//
//            @TargetApi(26)
//            @Override
//            public void onResponse(File response) {
//                progressDialog.dismiss();
//                respons2e=response;
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
//                    if (getPackageManager().canRequestPackageInstalls()){
//                        installAPk(response);
//                    }else {
//                        Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
//                        startActivityForResult(intent, 10086);
//                    }
//                }else {
//                    installAPk(response);
//                }
//
//
//            }
//        });
//    }
//    private File respons2e;
//    @TargetApi(26)
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (requestCode ==10086){
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
//                if (getPackageManager().canRequestPackageInstalls()){
//                    installAPk(respons2e);
//                }else {
//                    WonderfulToastUtils.showToast("安装应用需要打开未知来源权限，请去设置中开启权限");
//                }
//            }else {
//                installAPk(respons2e);
//            }
//
//        }
//
//    }

//    //普通安装
//    private void installAPk(File apkPath) {
//        Intent intent = new Intent(Intent.ACTION_VIEW);
//        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//        Uri apkUri = WonderfulFileUtils.getUriForFile(this, apkPath);
//        intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
//        startActivity(intent);
//    }

    /**
     * 返回当前程序版本名
     */
    private String versionName;
    private int versionCode;

    public String getAppVersionName(Context context) {
        versionName = "";
        try {
            // ---get the package info---
            PackageManager pm = context.getPackageManager();
            PackageInfo pi = pm.getPackageInfo(context.getPackageName(), 0);
            versionName = pi.versionName;
            versionCode = pi.versionCode;
            //versioncode = pi.versionCode;
            if (versionName == null || versionName.length() <= 0) {
                return "";
            }
        } catch (Exception e) {
            Log.e("VersionInfo", "Exception", e);
        }
        return versionName;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        binding = ActivityMainBinding.inflate(getLayoutInflater());
//        setContentView(binding.getRoot());
    }

    public static void reStart(Context context) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }
}
