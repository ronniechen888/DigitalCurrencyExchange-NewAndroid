package com.bizzan.ui.wallet;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.View;
import android.widget.LinearLayout;

import com.gyf.immersionbar.ImmersionBar;

import java.io.Serializable;
import java.util.List;

import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.WalletConstract;
import com.bizzan.databinding.ActivitySelectAccountBinding; // 添加 ViewBinding 导入

public class SelectAccountActivity extends BaseActivity {

    // 添加 ViewBinding
    private ActivitySelectAccountBinding binding;

    private List<WalletConstract> constracts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_select_account;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivitySelectAccountBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        constracts = (List<WalletConstract>) getIntent().getSerializableExtra("constract");

        // 设置点击事件监听器
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.llConstract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 永续合约
                Intent intent = new Intent();
                intent.putExtra("accountType", 1);
                setResult(101, intent);
                finish();
            }
        });

        binding.llConstractBi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 币币合约
                Intent intent2 = new Intent();
                intent2.putExtra("accountType", 3);
                setResult(101, intent2);
                finish();
            }
        });

        binding.llWealthManagement.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent1 = new Intent();
                intent1.putExtra("accountType", 2);
                setResult(101, intent1);
                finish();
            }
        });
    }

    @Override
    protected void obtainData() {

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
            // 使用 binding 访问标题布局
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }

    // 移除 @OnClick 注解，使用直接设置点击监听器的方式
    // @OnClick({R.id.ibBack, R.id.ll_constract, R.id.ll_constract_bi, R.id.ll_wealth_management})
    // public void onViewClicked(View view) {
    //     switch (view.getId()) {
    //         case R.id.ibBack:
    //             finish();
    //             break;
    //         case R.id.ll_constract://永续合约
    //             Intent intent = new Intent();
    //             intent.putExtra("accountType", 1);
    //             setResult(101, intent);
    //             finish();
    //             break;
    //         case R.id.ll_constract_bi://币币合约
    //             Intent intent2 = new Intent();
    //             intent2.putExtra("accountType", 3);
    //             setResult(101, intent2);
    //             finish();
    //             break;
    //         case R.id.ll_wealth_management:
    //             Intent intent1 = new Intent();
    //             intent1.putExtra("accountType", 2);
    //             setResult(101, intent1);
    //             finish();
    //             break;
    //     }
    // }
}