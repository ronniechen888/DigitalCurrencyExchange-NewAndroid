package com.bizzan.ui.collection;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.app.Injection;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.collection.adapter.PaymentMethodAdapter;
import com.bizzan.ui.collection.model.PaymentMethodBean;
import com.bizzan.ui.collection.presenter.PaymentMethodContract;
import com.bizzan.ui.collection.presenter.PaymentMethodPresenter;
import com.bizzan.utils.EventBusMsgType;
import com.bizzan.utils.MessageEvent;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;

import com.bizzan.databinding.ActivityPaymentMethodBinding; // 添加 ViewBinding 导入

public class PaymentMethodActivity extends BaseActivity implements PaymentMethodContract.View {
   private PaymentMethodContract.Presenter presenter;

   private ActivityPaymentMethodBinding binding; // 添加 ViewBinding 变量

   private PaymentMethodAdapter paymentMethodAdapter;
   private List<PaymentMethodBean> list = new ArrayList<>();

   @Override
   protected int getActivityLayoutId() {
      return R.layout.activity_payment_method;
   }

   public static void actionStart(Context context) {
      Intent intent = new Intent(context, PaymentMethodActivity.class);
      context.startActivity(intent);
   }

   @Override
   protected void initViews(Bundle savedInstanceState) {
      // 初始化 ViewBinding
      binding = ActivityPaymentMethodBinding.inflate(getLayoutInflater());
      setContentView(binding.getRoot());

      EventBus.getDefault().register(this);
      new PaymentMethodPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

      binding.ibBack.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View v) {
            finish();
         }
      });

      binding.tvAddPay.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View view) {
            ChoosePaymentMethodActivity.actionStart(PaymentMethodActivity.this);
         }
      });

      LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
      binding.recycleView.setLayoutManager(manager);
      paymentMethodAdapter = new PaymentMethodAdapter(R.layout.adapter_payment_method, list);
      binding.recycleView.setAdapter(paymentMethodAdapter);

      paymentMethodAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
         @Override
         public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
            int id = view.getId();

            if (id == R.id.iv_edit) {
               AddPaymentMethodActivity.actionStartTwo(mContext, list.get(position).getType(), 2, list.get(position));
            } else if (id == R.id.iv_1) {
               showPop(list.get(position).getField_1());
            } else if (id == R.id.iv_2) {
               showPop(list.get(position).getField_2());
            } else if (id == R.id.iv_3) {
               showPop(list.get(position).getField_3());
            } else if (id == R.id.iv_4) {
               showPop(list.get(position).getField_4());
            } else if (id == R.id.iv_5) {
               showPop(list.get(position).getField_5());
            } else if (id == R.id.iv_6) {
               showPop(list.get(position).getField_6());
            } else if (id == R.id.iv_7) {
               showPop(list.get(position).getField_7());
            }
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
      presenter.getRecords(getToken());
   }

   @Override
   public void getRecordsSuccess(List<PaymentMethodBean> paymentMethodBean) {
      list.clear();
      list.addAll(paymentMethodBean);
      paymentMethodAdapter.setNewData(list);
   }

   @Override
   public void getRecordsFail(Integer code, String toastMessage) {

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
   public void setPresenter(PaymentMethodContract.Presenter presenter) {
      this.presenter = presenter;
   }

   private void showPop(String url) {
      AlertDialog.Builder builder = new AlertDialog.Builder(PaymentMethodActivity.this, R.style.custom_dialog_transparent);
      final Dialog dialog = builder.create();
      dialog.show();
      LayoutInflater inflater = LayoutInflater.from(PaymentMethodActivity.this);
      View v = inflater.inflate(R.layout.dialog_payment, null);
      dialog.getWindow().setContentView(v);
      WindowManager windowManager = getWindowManager();
      Display display = windowManager.getDefaultDisplay();
      WindowManager.LayoutParams layoutParams = dialog.getWindow().getAttributes();
      layoutParams.width = (int) (display.getWidth() * 0.7);
      dialog.getWindow().setAttributes(layoutParams);
      ImageView ivImageUrl = v.findViewById(R.id.iv_image_url);
      Glide.with(mContext).load(url).into(ivImageUrl);
      ImageView cha = v.findViewById(R.id.cha);
      cha.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View v) {
            dialog.dismiss();
         }
      });
   }

   @Subscribe(threadMode = ThreadMode.MAIN)
   public void onMessageEvent(MessageEvent event) {
      if (event.getEventType() == EventBusMsgType.ADD_PAYMENT_METHOD_SUCCESS) {
         presenter.getRecords(getToken());
      }
   }

   @Override
   protected void onDestroy() {
      super.onDestroy();
      EventBus.getDefault().unregister(this);
      // 清理 binding 引用
      binding = null;
   }
}