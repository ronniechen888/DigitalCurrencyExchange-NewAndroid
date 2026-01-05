package com.bizzan.ui.collection;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.collection.adapter.PaymentDatailsAdapter;
import com.bizzan.ui.collection.model.AddPaymentBean;
import com.bizzan.ui.collection.model.PaymentMethodBean;
import com.bizzan.ui.collection.presenter.AddPaymentContract;
import com.bizzan.ui.collection.presenter.AddPaymentPresenter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.bizzan.databinding.ActivityPaymentDetailsBinding; // 添加 ViewBinding 导入
import com.gyf.immersionbar.ImmersionBar;

public class OrderPaymentDetailsActivity extends BaseActivity implements AddPaymentContract.View {
    private AddPaymentContract.Presenter presenter;

    private ActivityPaymentDetailsBinding binding; // 添加 ViewBinding 变量

    private PaymentDatailsAdapter paymentDatailsAdapter;
    private List<AddPaymentBean> list = new ArrayList<>();

    //收款方式类型id
    private String typeId = "";
    private String typeName = "";
    private PaymentMethodBean paymentMethodBean;

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_payment_details;
    }

    public static void actionStartTwo(Context context, String id, PaymentMethodBean paymentMethodBean) {
        Intent intent = new Intent(context, OrderPaymentDetailsActivity.class);
        intent.putExtra("id", id);
        intent.putExtra("paymentMethodBean", (Serializable) paymentMethodBean);
        context.startActivity(intent);
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityPaymentDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new AddPaymentPresenter(Injection.provideTasksRepository(getApplicationContext()), this);
        typeId = getIntent().getStringExtra("id");
        paymentMethodBean = (PaymentMethodBean) getIntent().getSerializableExtra("paymentMethodBean");
        typeName = paymentMethodBean.getTypeName();
        binding.tvTitle.setText(typeName);

        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.recycleView.setLayoutManager(manager);
        paymentDatailsAdapter = new PaymentDatailsAdapter(R.layout.adapter_payment_deatils, list);
        binding.recycleView.setAdapter(paymentDatailsAdapter);
        paymentDatailsAdapter.setPaymentMethodBean(paymentMethodBean);
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        presenter.findPaymentTypeConfigById(getToken(), typeId);
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            // 修改为使用 binding 引用
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }

    @Override
    public void findPaymentTypeConfigByIdSuccess(List<AddPaymentBean> addPaymentBeanList) {
        list.clear();
        list.addAll(addPaymentBeanList);
        paymentDatailsAdapter.setNewData(list);
    }

    @Override
    public void findPaymentTypeConfigByIdFail(Integer code, String toastMessage) {

    }

    @Override
    public void saveOrUpdateSuccess(String string) {

    }

    @Override
    public void saveOrUpdateFail(Integer code, String toastMessage) {

    }

    @Override
    public void delRecordByIdSuccess(String string) {

    }

    @Override
    public void delRecordByIdFail(Integer code, String toastMessage) {

    }

    @Override
    public void setPresenter(AddPaymentContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void uploadBase64PicFail(Integer code, String toastMessage) {

    }

    @Override
    public void uploadBase64PicSuccess(String obj) {

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 清理 binding 引用
        binding = null;
    }
}