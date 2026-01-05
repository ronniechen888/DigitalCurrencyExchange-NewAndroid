package com.bizzan.ui.collection;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseActivity;
import com.bizzan.databinding.ActivityChoosePaymentMethodBinding;
import com.bizzan.ui.collection.adapter.ChoosePaymentAdapter;
import com.bizzan.ui.collection.model.ChoosePaymentBean;
import com.bizzan.ui.collection.presenter.ChoosePaymentContract;
import com.bizzan.ui.collection.presenter.ChoosePaymentPresenter;
import com.bizzan.utils.EventBusMsgType;
import com.bizzan.utils.MessageEvent;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;

public class ChoosePaymentMethodActivity extends BaseActivity implements ChoosePaymentContract.View {

    private ChoosePaymentContract.Presenter presenter;

    // 添加 ViewBinding
    private ActivityChoosePaymentMethodBinding binding;

    private ChoosePaymentAdapter choosePaymentAdapter;
    private List<ChoosePaymentBean> list = new ArrayList<>();
    private List<ChoosePaymentBean> ShowPayment = new ArrayList<>();


    public static void actionStart(Context context) {
        Intent intent = new Intent(context, ChoosePaymentMethodActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_choose_payment_method;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityChoosePaymentMethodBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        EventBus.getDefault().register(this);
        presenter = new ChoosePaymentPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.recycleView.setLayoutManager(manager);
        choosePaymentAdapter = new ChoosePaymentAdapter(R.layout.adapter_choose_payment, ShowPayment);
        binding.recycleView.setAdapter(choosePaymentAdapter);

        choosePaymentAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                AddPaymentMethodActivity.actionStart(ChoosePaymentMethodActivity.this, ShowPayment.get(position).getId(), ShowPayment.get(position).getCode(), 1);
            }
        });

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void afterTextChanged(Editable editable) {
                searchPayment(editable.toString());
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
        presenter.getPaymentList(getToken());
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
    public void getPaymentListSuccess(List<ChoosePaymentBean> choosePaymentBeanList) {
        list.clear();
        list.addAll(choosePaymentBeanList);
        ShowPayment.clear();
        ShowPayment.addAll(choosePaymentBeanList);
//        choosePaymentAdapter.setNewData(list);
        choosePaymentAdapter.notifyDataSetChanged();
    }

    @Override
    public void getPaymentListFail(Integer code, String toastMessage) {

    }

    @Override
    public void setPresenter(ChoosePaymentContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(MessageEvent event) {
        if (event.getEventType() == EventBusMsgType.ADD_PAYMENT_METHOD_SUCCESS) {
            //关闭页面
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }


    private void searchPayment(String search){
        ShowPayment.clear();
        if (TextUtils.isEmpty(search)||TextUtils.isEmpty(search.trim())){
            ShowPayment.addAll(list);
        }else{
            String searchCountry = search.trim();
            for (ChoosePaymentBean choosePaymentBean:list){
                if (choosePaymentBean.getCode().contains(searchCountry)){
                    ShowPayment.add(choosePaymentBean);
                }
            }
        }
        choosePaymentAdapter.notifyDataSetChanged();
    }
}