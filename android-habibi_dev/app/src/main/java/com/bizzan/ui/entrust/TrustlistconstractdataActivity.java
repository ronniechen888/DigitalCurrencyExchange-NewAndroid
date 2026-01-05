package com.bizzan.ui.entrust;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.gyf.immersionbar.ImmersionBar;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Date;

import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.EntrustHistory_constract;
import com.bizzan.utils.WonderfulDateUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.databinding.ActivityTrustlistconstractdataBinding;

public class TrustlistconstractdataActivity extends BaseActivity {

    private ActivityTrustlistconstractdataBinding binding;
    private EntrustHistory_constract.ContentBean constract;

    public static void show(Activity activity, EntrustHistory_constract.ContentBean constract) {
        Intent intent = new Intent(activity, TrustlistconstractdataActivity.class);
        Bundle bundle = new Bundle();
        bundle.putSerializable("constract", constract);
        intent.putExtras(bundle);
        activity.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_trustlistconstractdata;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityTrustlistconstractdataBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Bundle bundle = getIntent().getExtras();
        constract = (EntrustHistory_constract.ContentBean) bundle.get("constract");

        //委托状态
        if (constract.getIsBlast() == 1) {
            binding.tvType.setText(R.string.ent_statusblast);
        } else {
            if (constract.getStatus().equals("ENTRUST_ING")) {
                binding.tvType.setText(R.string.ent_status1);
            } else if (constract.getStatus().equals("ENTRUST_CANCEL")) {
                binding.tvType.setText(R.string.ent_status2);
            } else if (constract.getStatus().equals("ENTRUST_FAILURE")) {
                binding.tvType.setText(R.string.ent_status3);
            } else if (constract.getStatus().equals("ENTRUST_SUCCESS")) {
                binding.tvType.setText(R.string.ent_status4);
            } else {
            }
        }
        //时间
        String[] times = WonderfulDateUtils.getFormatTime(null, new Date(constract.getCreateTime())).split(" ");
        binding.tvTime.setText(times[0] + " " + times[1]);
        //开仓/平仓
        if ("OPEN".equals(constract.getEntrustType())) {
            binding.tvOpenFlat.setText(R.string.text_open);
        } else {
            binding.tvOpenFlat.setText(R.string.text_flat);
        }
        //方向
        if ("OPEN".equals(constract.getEntrustType())) {
            if ("BUY".equals(constract.getDirection())) {
                binding.tvFangxiang.setText(R.string.buyOpenmore);
                binding.tvFangxiang.setTextColor(getResources().getColor(R.color.typeGreen));
            } else {
                binding.tvFangxiang.setText(R.string.sellOpennull);
                binding.tvFangxiang.setTextColor(getResources().getColor(R.color.typeRed));
            }
        } else {
            if ("BUY".equals(constract.getDirection())) {
                binding.tvFangxiang.setText(R.string.buyflatnull);
                binding.tvFangxiang.setTextColor(getResources().getColor(R.color.typeGreen));
            } else {
                binding.tvFangxiang.setText(R.string.sellflatmore);
                binding.tvFangxiang.setTextColor(getResources().getColor(R.color.typeRed));
            }
        }
        //委托类型    触发价
        if (constract.getIsFromSpot() == 1) {
            binding.tvEntrustType.setText(R.string.text_plan_entrust);
            binding.tvTriggerPrince.setText(getpoint(constract.getTriggerPrice()));
        } else {
            if (constract.getType().equals("LIMIT_PRICE")) {
                binding.tvEntrustType.setText(R.string.text_limit_entrust);
                binding.tvTriggerPrince.setText("--");
            } else if (constract.getType().equals("MARKET_PRICE")) {
                binding.tvEntrustType.setText(R.string.text_Market_entrust);
                binding.tvTriggerPrince.setText("--");
            }
        }
        //委托价
        binding.tvEnterPrice.setText(getpoint(constract.getEntrustPrice()));
        //成交价
        binding.tvTransactionPrice.setText(getpoint(constract.getTradedPrice()));
        //保证金
        binding.tvGuaranteeMoney.setText(getpoint(constract.getPrincipalAmount()) + "USDT");
        //委托数量
        binding.tvEntrustNumber.setText((int) constract.getVolume() + WonderfulToastUtils.getString(this, R.string.zhang));
        //手续费
        if (!constract.getStatus().equals("ENTRUST_CANCEL")) {
            if (constract.getEntrustType().equals("OPEN")) {
                binding.tvPoundage.setText(String.valueOf(constract.getOpenFee()));
            }
            if (constract.getEntrustType().equals("CLOSE")) {
                binding.tvPoundage.setText(String.valueOf(constract.getCloseFee()));
            }
        } else {
            binding.tvPoundage.setText("--");
        }

        //结算盈亏
        if (constract.getProfitAndLoss() == 0) {
            binding.tvCompute.setText("--");
        } else {
            if (constract.getProfitAndLoss() > 0) {
                binding.tvCompute.setText(getpoint(constract.getProfitAndLoss()));
                binding.tvCompute.setTextColor(getResources().getColor(R.color.typeGreen));
            } else {
                binding.tvCompute.setText(getpoint(constract.getProfitAndLoss()));
                binding.tvCompute.setTextColor(getResources().getColor(R.color.typeRed));
            }
        }
    }

    @Override
    protected void obtainData() {
        // 使用匿名内部类设置点击监听器
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // 或者使用 Lambda 表达式（如果项目支持 Java 8）
        // binding.ibBack.setOnClickListener(v -> finish());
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
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }

    public String getpoint(double data) {
        String format = new DecimalFormat("#.00").format(data);
        BigDecimal bg = new BigDecimal(format);
        String s = bg.setScale(2, BigDecimal.ROUND_DOWN).toPlainString();
        return s;
    }
}