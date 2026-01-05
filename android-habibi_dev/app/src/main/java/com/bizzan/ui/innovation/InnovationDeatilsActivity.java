package com.bizzan.ui.innovation;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Html;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.bizzan.R;
import com.bizzan.databinding.ActivityInnovationDetailsBinding;
import com.bizzan.app.Injection;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.CoinInfoBean;
import com.bizzan.entity.MemberRecordBean;
import com.bizzan.entity.QueryActivityBean;
import com.bizzan.ui.home.MainActivity;
import com.bizzan.ui.innovation.presenter.InnovationDateilsContract;
import com.bizzan.ui.innovation.presenter.InnovationDetailsPresenter;
import com.bizzan.utils.BigDecimalUtil;
import com.bizzan.utils.WonderfulToastUtils;
import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class InnovationDeatilsActivity extends BaseActivity implements InnovationDateilsContract.View {

    private InnovationDateilsContract.Presenter presenter;
    private ActivityInnovationDetailsBinding binding;

    private QueryActivityBean.ContentBean contentBean;

    //是否在活动时间内
    private boolean isHaveActivityTime = false;

    //余额
    private String balance = "0";

    private int temAlreadyAttendTimes = 0;
    private List<MemberRecordBean> memberRecordBeanList = new ArrayList<>();

    AlertDialog codeDialog;
    TextView tvSendCode;
    private CountDownTimer timer;

    public static void actionStart(Context context, QueryActivityBean.ContentBean contentBean) {
        Intent intent = new Intent(context, InnovationDeatilsActivity.class);
        intent.putExtra("contentBean", (Serializable) contentBean);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_innovation_details;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityInnovationDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new InnovationDetailsPresenter(Injection.provideTasksRepository(getApplicationContext()), this);
        contentBean = (QueryActivityBean.ContentBean) getIntent().getSerializableExtra("contentBean");

        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        setData();
        //立即参与
        binding.tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (contentBean.getStep() == 1 && isHaveActivityTime) {
                    setButtonOnclick();
                }
            }
        });
    }

    private void setButtonOnclick() {
        if (contentBean.getType() == 1 || contentBean.getType() == 2) {
            //跳转到币币交易页面
            MainActivity.actionStart(this, 1, "BTC/USDT", 3);
            return;
        }
        if (!MyApplication.getApp().isLogin()) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.text_xian_login));
            return;
        }
        String trim = binding.etNum.getText().toString().trim();
        if (TextUtils.isEmpty(trim)) {
            switch (contentBean.getType()) {
                case 3:
                    WonderfulToastUtils.showToast(getResources().getString(R.string.please_enter_the_locked_position));
                    break;
                case 4:
                    WonderfulToastUtils.showToast(getResources().getString(R.string.please_enter_the_exchange_amount));
                    break;
                default:
                    WonderfulToastUtils.showToast(getResources().getString(R.string.please_enter_the_quantity));
                    break;
            }
            return;
        }
        BigDecimal bigDecimal1 = new BigDecimal(trim);
        BigDecimal bigDecimal2 = new BigDecimal("0");
        if (bigDecimal1.compareTo(bigDecimal2) == 0) {
            WonderfulToastUtils.showToast(getResources().getString(R.string.quantity_cannot_be_0));
            return;
        }

        // 余额检查
        if (contentBean.getType() == 4) {
            BigDecimal multiply = BigDecimalUtil.multiply(new BigDecimal(trim), new BigDecimal(contentBean.getPrice()), 0);
            if (BigDecimalUtil.compareTo(multiply, new BigDecimal(balance)) == 1) {
                WonderfulToastUtils.showToast(contentBean.getAcceptUnit() + getResources().getString(R.string.insufficient_balance));
                return;
            }
        }

        int temAlreadyAttendAmount = 0;
        for (int i = 0; i < memberRecordBeanList.size(); i++) {
            if (contentBean.getType() == 3) {
                temAlreadyAttendAmount += memberRecordBeanList.get(i).getFreezeAmount();
            } else if (contentBean.getType() == 4) {
                temAlreadyAttendAmount += memberRecordBeanList.get(i).getAmount();
            }
        }

        // 最小起兑量检查
        if (contentBean.getMinLimitAmout() > 0 && BigDecimalUtil.compareTo(new BigDecimal(trim), new BigDecimal(contentBean.getMinLimitAmout())) == -1) {
            WonderfulToastUtils.showToast(getResources().getString(R.string.the_exchange_amount_cannot_be_minimum_exchange_amount));
            return;
        }

        // 最大兑换量检查
        BigDecimal add = BigDecimalUtil.add(new BigDecimal(temAlreadyAttendAmount), new BigDecimal(trim), 0);
        if (contentBean.getMaxLimitAmout() > 0 && BigDecimalUtil.compareTo(add, new BigDecimal(contentBean.getMaxLimitAmout())) == 1) {
            WonderfulToastUtils.showToast(getResources().getString(R.string.cannot_be_greater_than_the_maximum_purchase_limit));
            return;
        }

        // 个人限购次数检查
        if (contentBean.getLimitTimes() > 0 && BigDecimalUtil.compareTo(new BigDecimal(temAlreadyAttendTimes + 1), new BigDecimal(contentBean.getLimitTimes())) == 1) {
            WonderfulToastUtils.showToast(getResources().getString(R.string.maximum_number_of_personal_purchase_limits));
            return;
        }

        showSmsDialog();
    }

    private void setData() {
        binding.tvText.setText(Html.fromHtml(contentBean.getContent()));
        if (contentBean.getType() == 3) {
            switch (contentBean.getStep()) {
                case 1:
                    binding.tvProgress.setText("50%");
                    binding.progressBar.setProgress(50);
                    break;
                case 2:
                    binding.tvProgress.setText("75%");
                    binding.progressBar.setProgress(75);
                    break;
                case 3:
                    binding.tvProgress.setText("100%");
                    binding.progressBar.setProgress(100);
                    break;
                default:
                    binding.tvProgress.setText("0%");
                    binding.progressBar.setProgress(0);
                    break;
            }
        } else {
            binding.tvProgress.setText(contentBean.getProgress() + "%");
            binding.progressBar.setProgress(contentBean.getProgress());
        }

        binding.tvTotalNum.setText(contentBean.getTotalSupply() + contentBean.getUnit());
        Glide.with(this).load(contentBean.getSmallImageUrl()).into(binding.ivImage);
        switch (contentBean.getStep()) {
            case 0:
                binding.tvStatus.setText(getResources().getString(R.string.about_to_start));
                break;
            case 1:
                binding.tvStatus.setText(getResources().getString(R.string.string_in_progress));
                break;
            case 2:
                binding.tvStatus.setText(getResources().getString(R.string.string_distributing));
                break;
            case 3:
                binding.tvStatus.setText(getResources().getString(R.string.string_completed));
                break;
        }

        switch (contentBean.getType()) {
            case 1:
                binding.tvSubscriptionType.setText(getResources().getString(R.string.first_online_rush_to_buy));
                break;
            case 2:
                binding.tvSubscriptionType.setText(getResources().getString(R.string.first_online_even_split));
                break;
            case 3:
                binding.tvSubscriptionType.setText(getResources().getString(R.string.hold_positions_to_share));
                break;
            case 4:
                binding.tvSubscriptionType.setText(getResources().getString(R.string.free_subscription));
                break;
            case 5:
                binding.tvSubscriptionType.setText(getResources().getString(R.string.cloud_mining_machine_subscription));
                break;
            case 6:
                binding.tvSubscriptionType.setText(getResources().getString(R.string.string_lock_release));
                break;
            default:
                binding.tvSubscriptionType.setText(getResources().getString(R.string.unknown));
                break;
        }

        if (contentBean.getType() == 6) {
            binding.llShiFangType.setVisibility(View.VISIBLE);
            switch (contentBean.getReleaseType()) {
                case 0:
                    binding.tvShiFangType.setText(getResources().getString(R.string.string_equal_releasee));
                    break;
                case 1:
                    binding.tvShiFangType.setText(getResources().getString(R.string.proportional_release));
                    break;
            }

            binding.llShiFangDatails.setVisibility(View.VISIBLE);
            switch (contentBean.getLockedPeriod()) {
                case 0:
                    binding.tvShiFangDatails.setText(getResources().getString(R.string.rlease_date));
                    break;
                case 1:
                    binding.tvShiFangDatails.setText(getResources().getString(R.string.periodic_release));
                    break;
                case 2:
                    binding.tvShiFangDatails.setText(getResources().getString(R.string.monthly_release));
                    break;
                case 3:
                    binding.tvShiFangDatails.setText(getResources().getString(R.string.years_of_release));
                    break;
            }

            binding.llLockMenkan.setVisibility(View.VISIBLE);
            binding.tvLockMenkan.setText(contentBean.getLockedFee() + contentBean.getLockedUnit());

            binding.llShifangBeishu.setVisibility(View.VISIBLE);
            binding.tvShifangBeishu.setText(contentBean.getReleaseTimes() + getResources().getString(R.string.string_bei));
        }

        if (contentBean.getType() == 6 && contentBean.getReleaseType() == 1) {
            BigDecimal bigDecimal1 = new BigDecimal(contentBean.getReleasePercent());
            BigDecimal bigDecimal2 = new BigDecimal(100);
            String string = bigDecimal1.multiply(bigDecimal2).toPlainString();
            binding.tvShiFangBili.setText(string + "%");
        }

        binding.tvHuodongZongliang.setText(contentBean.getTotalSupply() + contentBean.getUnit());

        if (contentBean.getType() != 3 && contentBean.getType() != 6) {
            binding.llSubscriptionPrice.setVisibility(View.VISIBLE);
            binding.tvSubscriptionPrice.setVisibility(View.VISIBLE);
        }

        if (contentBean.getType() != 5 && contentBean.getType() != 6) {
            binding.llActivityCurrency.setVisibility(View.VISIBLE);
            binding.tvActivityCurrency.setText(contentBean.getUnit());
        }

        if (contentBean.getType() != 3 && contentBean.getType() != 6) {
            binding.tvJieshouBizhong.setText(getResources().getString(R.string.accept_currency));
        } else {
            binding.tvJieshouBizhong.setText(getResources().getString(R.string.currency_required_to_hold_positions));
        }
        binding.tvAcceptCurrency.setText(contentBean.getAcceptUnit());

        if (contentBean.getLimitTimes() > 0) {
            binding.tvPurchaseLimit.setText(contentBean.getLimitTimes() + getResources().getString(R.string.string_ci));
        } else {
            binding.tvPurchaseLimit.setText(getResources().getString(R.string.string_bu_xian));
        }

        if (contentBean.getMinLimitAmout() > 0 && contentBean.getMaxLimitAmout() > 0) {
            binding.tvLimitedPurchaseQuantity.setText(contentBean.getMinLimitAmout() + "~" + contentBean.getMaxLimitAmout());
        } else if (contentBean.getMinLimitAmout() > 0 && contentBean.getMaxLimitAmout() == 0) {
            binding.tvLimitedPurchaseQuantity.setText(contentBean.getMinLimitAmout() + "");
        } else if (contentBean.getMinLimitAmout() == 0 && contentBean.getMaxLimitAmout() > 0) {
            binding.tvLimitedPurchaseQuantity.setText(contentBean.getMaxLimitAmout() + "");
        } else {
            binding.tvPurchaseLimit.setText(getResources().getString(R.string.string_bu_xian));
        }

        if (contentBean.getLeveloneCount() > 0) {
            binding.tvHavaFriendNum.setText(contentBean.getLeveloneCount() + "");
        } else {
            binding.tvPurchaseLimit.setText(getResources().getString(R.string.string_bu_xian));
        }

        binding.tvStartTime.setText(contentBean.getStartTime());
        binding.tvEndTime.setText(contentBean.getEndTime());

        if (contentBean.getType() == 4 || contentBean.getType() == 5) {
            binding.constraintLayout.setVisibility(View.VISIBLE);
            binding.tvQuantityPurchased.setText(contentBean.getTradedAmount() + contentBean.getUnit());
            BigDecimal num1 = new BigDecimal(contentBean.getTotalSupply());
            BigDecimal num2 = new BigDecimal(contentBean.getTradedAmount());
            String result = num1.subtract(num2).toPlainString();
            binding.tvRemainingAmount.setText(result + contentBean.getUnit());
        }

        if (contentBean.getType() == 3) {
            binding.llChicangGuafen.setVisibility(View.VISIBLE);
            binding.tvAllPosition.setText(contentBean.getFreezeAmount() + contentBean.getAcceptUnit());
        }

        if (contentBean.getType() == 3 || contentBean.getType() == 4 || contentBean.getType() == 5 || contentBean.getType() == 6) {
            binding.constrainLayoutInput.setVisibility(View.VISIBLE);
            switch (contentBean.getType()) {
                case 3:
                    binding.tvShuRu.setText(getResources().getString(R.string.enter_the_number_of_locked_positions));
                    binding.tvUnitName.setText(contentBean.getAcceptUnit());
                    break;
                case 4:
                    binding.tvShuRu.setText(getResources().getString(R.string.enter_the_number_of_exchanges));
                    binding.tvUnitName.setText(contentBean.getUnit());
                    break;
                case 5:
                    binding.tvShuRu.setText(getResources().getString(R.string.enter_the_number_of_miners_purchased));
                    binding.tvUnitName.setText(contentBean.getUnit());
                    break;
                case 6:
                    binding.tvShuRu.setText(getResources().getString(R.string.enter_the_number_of_locked_positions));
                    binding.tvUnitName.setText(contentBean.getLockedUnit());
                    break;
            }
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            long startTime = sdf.parse(contentBean.getStartTime()).getTime();
            long endTime = sdf.parse(contentBean.getEndTime()).getTime();
            long currentTime = System.currentTimeMillis();
            if (currentTime >= startTime && currentTime <= endTime) {
                isHaveActivityTime = true;
            } else {
                isHaveActivityTime = false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (contentBean.getStep() == 1 && isHaveActivityTime) {
            binding.tvLogin.setBackgroundResource(R.drawable.shape_c2c_tv_buy);
        } else {
            binding.tvLogin.setBackgroundResource(R.drawable.shape_gray_15);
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
        presenter.getActivityDetail(contentBean.getId() + "");
        presenter.getAssetWallet(contentBean.getAcceptUnit());
        if (contentBean.getType() == 3) {
            presenter.getMemberRecords(contentBean.getId() + "");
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
    public void getActivityDetailSuccess(QueryActivityBean.ContentBean obj) {
        this.contentBean = obj;
        setData();
    }

    @Override
    public void getActivityDetailFail(Integer code, String toastMessage) {

    }

    @Override
    public void getAssetWalletSuccess(CoinInfoBean obj) {
        balance = obj.getBalance() + "";
        binding.tvAvailableBalance.setText(balance + contentBean.getAcceptUnit());
    }

    @Override
    public void getAssetWalletFail(Integer code, String toastMessage) {
        binding.tvAvailableBalance.setText("0" + contentBean.getAcceptUnit());
    }

    @Override
    public void getMemberRecordsSuccess(List<MemberRecordBean> obj) {
        temAlreadyAttendTimes = obj.size();
        memberRecordBeanList.clear();
        memberRecordBeanList.addAll(obj);
        if (contentBean.getType() == 3) {
            int amout = 0;
            for (int i = 0; i < obj.size(); i++) {
                amout += obj.get(i).getFreezeAmount();
            }
            binding.tvMyPosition.setText(amout + contentBean.getAcceptUnit());
            if (amout == 0) {
                binding.tvGuafenNum.setText(getResources().getString(R.string.my_current_position_can_be_shared)+"0" + contentBean.getUnit());
            } else {
                int num = amout / contentBean.getFreezeAmount();
                BigDecimal bigDecimal1 = new BigDecimal(num);
                BigDecimal bigDecimal2 = new BigDecimal(contentBean.getTotalSupply());
                String multiply = bigDecimal1.multiply(bigDecimal2).toPlainString();
                binding.tvGuafenNum.setText(getResources().getString(R.string.my_current_position_can_be_shared) + multiply + contentBean.getUnit());
            }
        }
    }

    @Override
    public void getMemberRecordsFail(Integer code, String toastMessage) {

    }

    @Override
    public void sendActivityCodeSuccess() {
        if (tvSendCode!=null){
            tvSendCode.setEnabled(false);
        }
        fillCodeView(60 * 1000);
    }

    @Override
    public void sendActivityCodeFail(Integer code, String toastMessage) {
        WonderfulToastUtils.showToast(toastMessage);
    }

    @Override
    public void activityAttendSuccess(String obj) {
        codeDialog.dismiss();
        WonderfulToastUtils.showToast(obj);
        presenter.getActivityDetail(contentBean.getId() + "");
        presenter.getAssetWallet(contentBean.getAcceptUnit());
        if (contentBean.getType() == 3) {
            presenter.getMemberRecords(contentBean.getId() + "");
        }
    }

    @Override
    public void activityAttendFail(Integer code, String toastMessage) {
        WonderfulToastUtils.showToast(toastMessage);
    }

    @Override
    public void setPresenter(InnovationDateilsContract.Presenter presenter) {
        this.presenter = presenter;
    }

    private void showSmsDialog() {
        View payWayView = getLayoutInflater().inflate(R.layout.dialog_send_sms, null);
        ImageView ivClose = payWayView.findViewById(R.id.iv_close);
        TextView tvEmail = payWayView.findViewById(R.id.tv_email);
        final EditText etCode = payWayView.findViewById(R.id.et_code);
        tvSendCode = payWayView.findViewById(R.id.tv_send_code);
        TextView tvSubmit = payWayView.findViewById(R.id.tvSubmit);
        codeDialog = new AlertDialog.Builder(this, R.style.custom_dialog).setView(payWayView).create();
        codeDialog.show();

        tvEmail.setText(MyApplication.getApp().getCurrentUser().getUsername());

        ivClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                codeDialog.dismiss();
            }
        });

        tvSendCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                presenter.sendActivityCode();
            }
        });

        tvSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (TextUtils.isEmpty(etCode.getText().toString().trim())) {
                    WonderfulToastUtils.showToast(getResources().getString(R.string.please_enter_verification_code));
                    return;
                }
                presenter.activityAttend(binding.etNum.getText().toString().trim(),contentBean.getId()+"",etCode.getText().toString().trim(),MyApplication.getApp().getCurrentUser().getUsername());
            }
        });
    }

    private void fillCodeView(long time) {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        timer = new CountDownTimer(time, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (tvSendCode!=null){
                    tvSendCode.setText(millisUntilFinished / 1000 + getResources().getString(R.string.string_miao));
                }
            }

            @Override
            public void onFinish() {
                if (tvSendCode!=null){
                    tvSendCode.setText(R.string.send_code);
                    tvSendCode.setEnabled(true);
                }
                timer.cancel();
                timer = null;
            }
        };
        timer.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
}