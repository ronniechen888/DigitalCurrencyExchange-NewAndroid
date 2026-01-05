package com.bizzan.ui.extract;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.adapter.AddressAdapter;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.Address;
import com.bizzan.databinding.ActivityAddressBinding; // 添加 ViewBinding 导入

import java.util.ArrayList;

public class AddressActivity extends BaseActivity {
    public static final int RETURN_ADDRESS = 0;
    private ActivityAddressBinding binding;

    private AddressAdapter adapter;
    private ArrayList<Address> addresses;

    public static void actionStart(Context context, ArrayList<Address> addresses) {
        Intent intent = new Intent(context, AddressActivity.class);
        intent.putExtra("addresses", addresses);
        ((Activity) context).startActivityForResult(intent, RETURN_ADDRESS);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_address;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityAddressBinding.inflate(getLayoutInflater());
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
    }

    @Override
    protected void obtainData() {
        addresses = (ArrayList<Address>) getIntent().getSerializableExtra("addresses");
    }

    @Override
    protected void fillWidget() {
        initRvAddress();
    }

    private void initRvAddress() {
        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.rvAddress.setLayoutManager(manager);
        adapter = new AddressAdapter(R.layout.adapter_address, addresses);
        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                itemClick(position);
            }
        });
        adapter.bindToRecyclerView(binding.rvAddress);
        adapter.setEmptyView(R.layout.empty_address);
    }

    private void itemClick(int position) {
        Intent intent = new Intent();
        intent.putExtra("address", addresses.get(position));
        setResult(RESULT_OK, intent);
        finish();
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
}