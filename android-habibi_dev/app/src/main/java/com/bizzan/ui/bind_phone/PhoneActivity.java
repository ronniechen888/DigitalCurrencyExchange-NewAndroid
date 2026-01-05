package com.bizzan.ui.bind_phone;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.ui.change_phone.ChangeLeadActivity;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityPhoneBinding; // 添加 ViewBinding 导入

public class PhoneActivity extends BaseActivity {

    private ActivityPhoneBinding binding;

    private String phone;

    public static void actionStart(Context context, String phone) {
        Intent intent = new Intent(context, PhoneActivity.class);
        intent.putExtra("phone", phone);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_phone;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityPhoneBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 使用 binding 访问视图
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

        binding.tvEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                edit();
            }
        });
    }

    private void edit() {
        ChangeLeadActivity.actionStart(this, phone);
    }

    @Override
    protected void obtainData() {
        phone = getIntent().getStringExtra("phone");
    }

    @Override
    protected void fillWidget() {
        // 使用 binding 设置文本
        binding.tvPhone.setText(phone);
    }

    @Override
    protected void loadData() {

    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            isSetTitle = true;
            // 使用 binding 访问标题布局
            ImmersionBar.setTitleBar(this, binding.llTitle);
        }
    }
}