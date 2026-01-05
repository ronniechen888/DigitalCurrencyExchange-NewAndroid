package com.bizzan.ui.recharge;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.view.View;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseActivity;
import com.bizzan.data.DataSource;
import com.bizzan.databinding.ActivityRechargeBinding;
import com.bizzan.entity.CoinEntity;
import com.bizzan.ui.wallet.DepositListActivity;
import com.bizzan.ui.wallet.SelectNetworkDialogFragment;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.TextUtil;
import com.bizzan.utils.WonderfulBitmapUtils;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulCommonUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.gyf.immersionbar.ImmersionBar;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.Hashtable;
import java.util.List;

public class RechargeActivity extends BaseActivity implements SelectNetworkDialogFragment.OperateCallback {
    private ActivityRechargeBinding binding;
    private List<CoinEntity> coin;
    private CoinEntity mCurrentCoin;// 选中的协议
    private Bitmap saveBitmap;
    private DataSource dataRepository;
    private int biaoshi = 0;

    public static void actionStart(Context context, List<CoinEntity> coin) {
        Intent intent = new Intent(context, RechargeActivity.class);
        intent.putExtra("coin", (Serializable) coin);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_recharge;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityRechargeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dataRepository = Injection.provideTasksRepository(getApplicationContext());
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        binding.viewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        binding.llCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copy();
            }
        });
        binding.llAlbum.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                save();
            }
        });
        this.coin = (List<CoinEntity>) getIntent().getSerializableExtra("coin");
        if (coin.size() > 0) {
            String name = coin.get(0).getCoinName();
            binding.tvTitle.setText(getString(R.string.recharge_title, name));
        }
        binding.llChangeNetwork.setOnClickListener(view -> SelectNetworkDialogFragment.getInstance(coin, RechargeActivity.this)
                .show(getSupportFragmentManager(), "network_select"));
        binding.llAddressGet.setOnClickListener(view -> {
            getAddress();
        });
        binding.ivCopy.setOnClickListener(view -> copy());
        binding.layHistory.setOnClickListener(view -> {
            DepositListActivity.actionStart(RechargeActivity.this);
        });
        onCoinChange(null);
    }

    private void getAddress(){
        displayLoadingPopup();
        dataRepository.chargeAddress(getToken(), mCurrentCoin.getProtocol() + "",
                new DataSource.DataCallback() {
                    @Override
                    public void onDataLoaded(Object obj) {
                        hideLoadingPopup();
                        String address = (String) obj;
                        mCurrentCoin.setMemoAddress(address);
                        onCoinChange(mCurrentCoin);
                    }
                    @Override
                    public void onDataNotAvailable(Integer code, String toastMessage) {
                        hideLoadingPopup();
                        WonderfulCodeUtils.checkedErrorCode(RechargeActivity.this, code, toastMessage);
                    }
                });
    }

    private void onCoinChange(CoinEntity entity) {
        SharedPreferenceInstance.getInstance().saveUserAddressIsPost(true);
        mCurrentCoin = entity;
        if (entity == null) {
            binding.llTwoCode.setVisibility(View.GONE);
            binding.llAddress.setVisibility(View.GONE);
            binding.llAddressGet.setVisibility(View.GONE);
            binding.llTip.setVisibility(View.GONE);
            binding.tvNoRechage.setVisibility(View.GONE);
        } else {
            if ("IS_FALSE".equals(mCurrentCoin.getIsRecharge())) {
                binding.tvNoRechage.setVisibility(View.VISIBLE);
                binding.llAddressGet.setVisibility(View.GONE);
                binding.llAddressShow.setVisibility(View.GONE);
            } else {
                binding.tvNoRechage.setVisibility(View.GONE);
                if (!TextUtils.isEmpty(mCurrentCoin.getMemoAddress())) {
                    binding.llAddressGet.setVisibility(View.GONE);
                    binding.llTwoCode.setVisibility(View.VISIBLE);
                    binding.llAddressShow.setVisibility(View.VISIBLE);
                    binding.tvAddress.setText(mCurrentCoin.getMemoAddress());
                    binding.ivAddress.post(new Runnable() {
                        @SuppressLint("CheckResult")
                        @Override
                        public void run() {
                            saveBitmap = createQRCode(mCurrentCoin.getMemoAddress(), Math.min(binding.ivAddress.getWidth(), binding.ivAddress.getHeight()));
                            binding.ivAddress.setImageBitmap(saveBitmap);
                        }
                    });
                } else {
                    binding.llTwoCode.setVisibility(View.GONE);
                    binding.llAddressShow.setVisibility(View.GONE);

                    binding.llAddressGet.setVisibility(View.VISIBLE);
                    binding.tvGetAddressTip.setText(getString(R.string.binance_smart_chain, mCurrentCoin.getProtocolName()));
                }
            }

            binding.llAddress.setVisibility(View.VISIBLE);
            binding.llTip.setVisibility(View.VISIBLE);
            binding.tvNet.setText(mCurrentCoin.getProtocolName());
            binding.textDeposit.setText(getString(R.string.charge_tip_bottom,
                    TextUtil.formatNum(mCurrentCoin.getMinRecharge(), 6) + mCurrentCoin.getCoinName()));
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
    }

    private void save() {
        File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/ATC/" + System.currentTimeMillis() + ".jpg");
        if (!file.getParentFile().exists()) {
            file.mkdirs();
        }
        if (!file.exists()) try {
            file.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        if (saveBitmap != null) try {
            WonderfulBitmapUtils.saveBitmapToFile(saveBitmap, file, 100);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        WonderfulToastUtils.showToast(getString(R.string.tip_qj_6));
    }

    private void copy() {
        WonderfulCommonUtils.copyText(this, binding.tvAddress.getText().toString());
        WonderfulToastUtils.showToast(R.string.copy_success);
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    private void erciLoad() {
        if (binding.tvTitle == null) {
            return;
        }
    }

    @Override
    protected void loadData() {

    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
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

    @Override
    public void onChange(CoinEntity entity) {
//        onCoinChange(entity);
        if (SharedPreferenceInstance.getInstance().getUserAddressIsPost()){
            mCurrentCoin = entity;
            getAddress();
        }else{
            onCoinChange(entity);
        }
    }
}