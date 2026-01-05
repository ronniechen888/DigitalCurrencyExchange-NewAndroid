package com.bizzan.ui.reason;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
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
import com.bizzan.ui.reason.contract.RegularDetailsContract;
import com.bizzan.ui.reason.contract.RegularDetailsPresenter;
import com.bizzan.ui.reason.model.RegularBean;
import com.bizzan.utils.BigDecimalUtil;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.databinding.ActivityBuyRegularBinding; // 添加 ViewBinding 导入

import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * 定期
 */
public class BuyRegularActivity extends BaseActivity implements RegularDetailsContract.View {

    private ActivityBuyRegularBinding binding;

    private RegularDetailsContract.Presenter presenter;

    private String id = "";
    private RegularBean regularBean;

    //币种余额
    private String balance = "";

    public static void actionStart(Context context, RegularBean regularBean) {
        Intent intent = new Intent(context, BuyRegularActivity.class);
        intent.putExtra("regularBean", regularBean);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_buy_regular;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityBuyRegularBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new RegularDetailsPresenter(Injection.provideTasksRepository(getApplicationContext()), this);
        regularBean = (RegularBean) getIntent().getSerializableExtra("regularBean");
        id = regularBean.getId();

        // 更新所有视图引用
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
                    String string = BigDecimalUtil.multiply(new BigDecimal(trim), new BigDecimal(regularBean.getRate()), 4).stripTrailingZeros().toPlainString();
                    binding.tvShouyi.setText(string + regularBean.getCoinUnit());
                } else {
                    binding.tvShouyi.setText("0" + regularBean.getCoinUnit());
                }
            }
        });

        // 设置点击监听器
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.tvAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!TextUtils.isEmpty(balance)) {
                    binding.etCount.setText(balance);
                }
            }
        });

        binding.tvOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String trim = binding.etCount.getText().toString().trim();
                if (TextUtils.isEmpty(trim)) {
                    Toast.makeText(BuyRegularActivity.this, getResources().getString(R.string.number_hint), Toast.LENGTH_SHORT).show();
                    return;
                }
                presenter.lockedAdd(getToken(), id, trim);
            }
        });

        setData();
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        presenter.activityDetail(getToken(), id);
        presenter.getAssetWallet(regularBean.getCoinUnit());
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
    public void setPresenter(RegularDetailsContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void activityDetailFail(Integer code, String toastMessage) {

    }

    @Override
    public void activityDetailSuccess(RegularBean obj) {
        this.regularBean = obj;
        setData();
    }

    @Override
    public void getAssetWalletSuccess(CoinInfoBean obj) {
        DecimalFormat df = new DecimalFormat("#");
        balance = df.format(obj.getBalance());
        if (regularBean != null) {
            binding.tvAvailableBalance.setText(balance + " " + regularBean.getCoinUnit());
        } else {
            binding.tvAvailableBalance.setText(balance);
        }
    }

    @Override
    public void getAssetWalletFail(Integer code, String toastMessage) {

    }

    @Override
    public void lockedAddFail(Integer code, String toastMessage) {
        Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void lockedAddSuccess(String obj) {
        Toast.makeText(this, obj, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void setData() {
        if (regularBean != null) {
            binding.tvCoinName.setText(regularBean.getCoinUnit());
            binding.tvCycle.setText(regularBean.getDuration());
            binding.tvCreateTime.setText(regularBean.getCreateTime());
            String multiply = BigDecimalUtil.multiply(new BigDecimal(regularBean.getRate()), new BigDecimal("100"), 0).toPlainString();
            binding.tvNianhua.setText(" (" + multiply + getResources().getString(R.string.string_nian_hua) + ")");
            binding.tvShouyi.setText("0" + regularBean.getCoinUnit());
            binding.tvBuyMax.setText(regularBean.getNum() + " " + regularBean.getCoinUnit());

            binding.tvTitle.setText(regularBean.getCoinUnit() + " " + getResources().getString(R.string.string_title_ding_qi));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 清理 ViewBinding 引用
        binding = null;
    }
}