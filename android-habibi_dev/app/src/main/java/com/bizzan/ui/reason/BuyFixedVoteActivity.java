package com.bizzan.ui.reason;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bizzan.R;
import com.bizzan.adapter.TextWatcher;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.CoinInfoBean;
import com.bizzan.ui.reason.contract.FixedVoteDetailsContract;
import com.bizzan.ui.reason.contract.FixedVoteDetailsPresenter;
import com.bizzan.ui.reason.model.FixedVoteBean;
import com.bizzan.utils.BigDecimalUtil;
import com.bizzan.utils.IPSectionFilter;
import com.bizzan.databinding.ActivityBuyFixedVoteBinding;
import com.gyf.immersionbar.ImmersionBar;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * 定投
 */
public class BuyFixedVoteActivity extends BaseActivity implements FixedVoteDetailsContract.View {

    private ActivityBuyFixedVoteBinding binding;

    private FixedVoteDetailsContract.Presenter presenter;

    private FixedVoteBean fixedVoteBean;
    private String id = "";
    //USDT余额
    private String usdtBlance = "";

    //第二天凌晨时间
    private String timeData = "";
    //时分秒
    private String minutesAndSeconds = "00:00:00";

    private String baseUnit = "";

    //周期 0每天 1每周  2每月
    private int seletedCycle = 0;

    public static void actionStart(Context context, FixedVoteBean fixedVoteBean) {
        Intent intent = new Intent(context, BuyFixedVoteActivity.class);
        intent.putExtra("fixedVoteBean", fixedVoteBean);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_buy_fixed_vote;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityBuyFixedVoteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new FixedVoteDetailsPresenter(Injection.provideTasksRepository(getApplicationContext()), this);
        fixedVoteBean = (FixedVoteBean) getIntent().getSerializableExtra("fixedVoteBean");
        id = fixedVoteBean.getId();
        baseUnit = fixedVoteBean.getBaseUnit();
        binding.tvBaseUnit.setText(baseUnit);
        binding.tvTouNum.setText("0 " + baseUnit);

        binding.etCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                super.beforeTextChanged(s, start, count, after);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                super.afterTextChanged(s);
                String trim = binding.etCount.getText().toString().trim();
                if (!TextUtils.isEmpty(trim)) {
                    binding.tvTouNum.setText(trim + " " + baseUnit);
                } else {
                    binding.tvTouNum.setText("0 " + baseUnit);
                }
            }
        });

        binding.etBendiTime.setFilters(new InputFilter[]{new IPSectionFilter()});
        binding.etBendiTime.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                super.beforeTextChanged(s, start, count, after);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
            }

            @Override
            public void afterTextChanged(Editable s) {
                super.afterTextChanged(s);
                String trim = binding.etBendiTime.getText().toString().trim();
                if (!TextUtils.isEmpty(trim)) {
                    int time = Integer.parseInt(trim);
                    if (time < 10) {
                        minutesAndSeconds = "0" + time + ":00:00";
                    } else {
                        minutesAndSeconds = time + ":00:00";
                    }
                } else {
                    minutesAndSeconds = "00:00:00";
                }
                binding.tvTimeData.setText(timeData + " " + minutesAndSeconds);
                binding.tvTimeHint.setText(getResources().getString(R.string.your_first_scheduled_investment_will_be_at) + timeData + " " + minutesAndSeconds + getResources().getString(R.string.string_start));
            }
        });

        // 设置点击监听器
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.tvOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buyFixedVote();
            }
        });

        binding.tvMeiTian.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (seletedCycle == 0) {
                    return;
                }
                seletedCycle = 0;
                setCycleStatus();
            }
        });

        binding.tvMeiZhou.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (seletedCycle == 1) {
                    return;
                }
                seletedCycle = 1;
                setCycleStatus();
            }
        });

        binding.tvMeiYue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (seletedCycle == 2) {
                    return;
                }
                seletedCycle = 2;
                setCycleStatus();
            }
        });

        setData();
        getTimeData();
    }

    private void setData() {
        if (fixedVoteBean != null) {
            binding.tvCoinName.setText(fixedVoteBean.getCoinUnit());
            binding.tvMinNum.setText(fixedVoteBean.getNum() + " " + baseUnit);
            binding.tvCreateTime.setText(fixedVoteBean.getCreateTime());
            binding.tvTitle.setText(fixedVoteBean.getCoinUnit() + " " + getResources().getString(R.string.string_title_ding_tou));
        }
    }

    private void getTimeData() {
        Date now = new Date(); //获取当前时间
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.add(Calendar.DAY_OF_MONTH, +1);//+1今天的时间加一天
        timeData = sdf.format(calendar.getTime()); //得到明天凌晨的时间
        binding.tvTimeData.setText(timeData + " " + minutesAndSeconds);
        binding.tvTimeHint.setText(getResources().getString(R.string.your_first_scheduled_investment_will_be_at) + timeData + " " + minutesAndSeconds + " " + getResources().getString(R.string.string_start));
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        presenter.fixedVoteDetail(getToken(), id);
        presenter.getAssetWallet(baseUnit);
    }

    private void buyFixedVote() {
        String trim = binding.etCount.getText().toString().trim();
        if (TextUtils.isEmpty(trim)) {
            Toast.makeText(this, getResources().getString(R.string.please_enter_the_application_amount), Toast.LENGTH_SHORT).show();
            return;
        }

        if (!TextUtils.isEmpty(fixedVoteBean.getNum())) {
            int compareTo = BigDecimalUtil.compareTo(new BigDecimal(trim), new BigDecimal(fixedVoteBean.getNum()));
            if (compareTo == -1) {
                Toast.makeText(this, getResources().getString(R.string.the_minimum_application_amount_is) + " " + fixedVoteBean.getNum(), Toast.LENGTH_SHORT).show();
                return;
            }
        }

        presenter.fixedVoteAdd(getToken(), id, minutesAndSeconds, seletedCycle + "", trim);
    }

    private void setCycleStatus() {
        switch (seletedCycle) {
            case 0:
                binding.tvMeiTian.setBackgroundResource(R.drawable.shape_white_yellow);
                binding.tvMeiZhou.setBackgroundResource(R.drawable.shape_white_gray);
                binding.tvMeiYue.setBackgroundResource(R.drawable.shape_white_gray);
                break;
            case 1:
                binding.tvMeiTian.setBackgroundResource(R.drawable.shape_white_gray);
                binding.tvMeiZhou.setBackgroundResource(R.drawable.shape_white_yellow);
                binding.tvMeiYue.setBackgroundResource(R.drawable.shape_white_gray);
                break;
            case 2:
                binding.tvMeiTian.setBackgroundResource(R.drawable.shape_white_gray);
                binding.tvMeiZhou.setBackgroundResource(R.drawable.shape_white_gray);
                binding.tvMeiYue.setBackgroundResource(R.drawable.shape_white_yellow);
                break;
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
    public void setPresenter(FixedVoteDetailsContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void fixedVoteDetailFail(Integer code, String toastMessage) {

    }

    @Override
    public void fixedVoteDetailSuccess(FixedVoteBean obj) {
        this.fixedVoteBean = obj;
        setData();
    }

    @Override
    public void getAssetWalletSuccess(CoinInfoBean obj) {
        DecimalFormat df = new DecimalFormat("#");
        usdtBlance = df.format(obj.getBalance());
        binding.tvUsdtBalance.setText(usdtBlance + " " + baseUnit);
    }

    @Override
    public void getAssetWalletFail(Integer code, String toastMessage) {

    }

    @Override
    public void fixedVoteAddFail(Integer code, String toastMessage) {
        Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void fixedVoteAddSuccess(String obj) {
        Toast.makeText(this, obj, Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (binding != null) {
            binding = null;
        }
    }
}