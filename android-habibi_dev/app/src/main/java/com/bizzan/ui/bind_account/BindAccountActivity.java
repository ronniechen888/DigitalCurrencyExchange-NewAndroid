package com.bizzan.ui.bind_account;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.AccountSetting;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.databinding.ActivityBindAccountBinding;
import com.bizzan.app.Injection;

/**
 * Created by Administrator on 2018/5/2 0002.
 */

public class BindAccountActivity extends BaseActivity implements BindAccountContact.View {

    private ActivityBindAccountBinding binding;
    private BindAccountContact.Presenter presenter;
    private AccountSetting accountSetting;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, BindAccountActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_bind_account;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityBindAccountBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new BindAccountPresenter(Injection.provideTasksRepository(getApplicationContext()), this);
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
        binding.llAliAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                aliClick();
            }
        });
        binding.llWeiChatAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                weichatClick();
            }
        });
        binding.llUnionPayAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bankClick();
            }
        });
    }

    private void weichatClick() {
        if (accountSetting == null) return;
        BindWeiChatActivity.actionStart(this,accountSetting);
    }

    private void bankClick() {
        if (accountSetting == null) return;
        BindBankActivity.actionStart(this,accountSetting);
    }

    private void aliClick() {
        if (accountSetting == null) return;
        BindAliActivity.actionStart(this,accountSetting);
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    @Override
    protected void loadData() {
        presenter.getAccountSetting(getToken());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void setPresenter(BindAccountContact.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void getAccountSettingSuccess(AccountSetting obj) {
        this.accountSetting = obj;
        if (accountSetting.getAliVerified() == 0) {
            binding.tvAli.setText(WonderfulToastUtils.getString(this,R.string.unbound));
        } else {
            binding.tvAli.setText(WonderfulToastUtils.getString(this,R.string.bound));
        }

        if (accountSetting.getWechatVerified() == 0) {
            binding.tvWeiChat.setText(WonderfulToastUtils.getString(this,R.string.unbound));
        } else {
            binding.tvWeiChat.setText(WonderfulToastUtils.getString(this,R.string.bound));
        }

        if (accountSetting.getBankVerified() == 0) {
            binding.tvUnionPay.setText(WonderfulToastUtils.getString(this,R.string.unbound));
        } else {
            binding.tvUnionPay.setText(WonderfulToastUtils.getString(this,R.string.bound));
        }
    }

    @Override
    public void getAccountSettingFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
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
    protected void onDestroy() {
        super.onDestroy();
        if (binding != null) {
            binding = null;
        }
    }
}