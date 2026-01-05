package com.bizzan.ui.change_phone;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.databinding.ActivityChangeLeadBinding;

public class ChangeLeadActivity extends BaseActivity {

    private ActivityChangeLeadBinding binding;
    private String phone;

    public static void actionStart(Context context, String phone) {
        Intent intent = new Intent(context, ChangeLeadActivity.class);
        intent.putExtra("phone", phone);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_change_lead;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityChangeLeadBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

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
        binding.llCanReceive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                canReceive();
            }
        });
        binding.llCannotReceive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cannotReceive();
            }
        });
    }

    private void cannotReceive() {
        Toast.makeText(this, WonderfulToastUtils.getString(this, R.string.unReceivePhoneCodeTip), Toast.LENGTH_LONG).show();
    }

    private void canReceive() {
        ChangePhoneActivity.actionStart(this, phone);
    }

    @Override
    protected void obtainData() {
        phone = getIntent().getStringExtra("phone");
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
            isSetTitle = true;
            ImmersionBar.setTitleBar(this, binding.llTitle);
        }
    }
}