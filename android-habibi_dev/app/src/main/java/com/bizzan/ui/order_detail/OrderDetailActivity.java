package com.bizzan.ui.order_detail;

import android.app.Dialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.ui.collection.AddPaymentMethodActivity;
import com.bizzan.ui.collection.OrderPaymentDetailsActivity;
import com.bizzan.ui.collection.PaymentMethodActivity;
import com.bizzan.ui.collection.adapter.OrderPayAdapter;
import com.bizzan.ui.collection.adapter.PaymentMethodAdapter;
import com.bizzan.ui.collection.model.PaymentMethodBean;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.ui.appeal.AppealActivity;
import com.bizzan.ui.chat.ChatActivity;
import com.bizzan.ui.my_order.MyOrderActivity;
import com.bizzan.ui.my_order.OrderFragment;
import com.bizzan.app.GlobalConstant;
import com.bizzan.app.MyApplication;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.OrderDetial;
import com.bizzan.socket.ISocket;
import com.bizzan.socket.SocketFactory;
import com.bizzan.utils.PermissionUtil;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulDateUtils;
import com.bizzan.utils.WonderfulDialogUtils;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.databinding.ActivityOrderDetialBinding;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import com.bizzan.app.Injection;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class OrderDetailActivity extends BaseActivity implements OrderDetailContract.View, ISocket.TCPCallback {
    private ActivityOrderDetialBinding binding;
    private String orderSn;
    private OrderDetailContract.Presenter presenter;
    private OrderDetial orderDetial;
    private Intent intent;
    private String downloadUrl;
    private CountDownTimer timer;
    private boolean isZham = false;

    private OrderPayAdapter orderPayAdapter;
    private List<PaymentMethodBean> orderPayList = new ArrayList<>();

    private String dir = Environment.getExternalStorageDirectory().getAbsolutePath() + "/ATC/";//图片/
    private Handler handler = new Handler(new Handler.Callback() {
        @Override
        public boolean handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    Toast.makeText(OrderDetailActivity.this, getString(R.string.Download_failed), Toast.LENGTH_SHORT).show();
                    break;
                case 2:
                    popWnd.dismiss();
                    Toast.makeText(OrderDetailActivity.this, getString(R.string.success), Toast.LENGTH_SHORT).show();
                    break;
            }
            return true;
        }
    });
    private PopupWindow popWnd;
    private PopupWindow popWnd2;

    // 新的权限相关字段
    private ActivityResultLauncher<String[]> permissionLauncher;

    public static void actionStart(Context context, String orderSn) {
        Intent intent = new Intent(context, OrderDetailActivity.class);
        intent.putExtra("orderSn", orderSn);
        context.startActivity(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) presenter.orderDetail(getToken(), orderSn);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_order_detial;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityOrderDetialBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 初始化权限申请器
        initPermissionLauncher();

        new OrderDetailPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

        // 设置点击监听器
        binding.ibBack.setOnClickListener(v -> finish());
        binding.viewBack.setOnClickListener(v -> finish());
        binding.tvPayDone.setOnClickListener(v -> payDone());
        binding.tvCancle.setOnClickListener(v -> cancle());
        binding.tvRelease.setOnClickListener(v -> release());
        binding.tvAppeal.setOnClickListener(v -> appeal());
        binding.ibDetail.setOnClickListener(v -> {
            if (orderDetial == null) {
                WonderfulToastUtils.showToast(getString(R.string.order_details_failed));
                presenter.orderDetail(getToken(), orderSn);
                return;
            }
            ChatActivity.actionStart(OrderDetailActivity.this, orderDetial);
        });
        binding.lineZhankai.setOnClickListener(v -> {
            if (TextUtils.isEmpty(binding.tvBankNo.getText())) {
                return;
            }
            isZham = !isZham;
            Drawable no = getResources().getDrawable(R.drawable.yinhang_shouqi);
            Drawable yes = getResources().getDrawable(R.drawable.yinhang_zhankai);
            if (isZham) {
                //点击显示
                binding.lineXingming.setVisibility(View.VISIBLE);
                binding.imgZhankai.setBackground(no);
            } else {
                binding.lineXingming.setVisibility(View.GONE);
                binding.imgZhankai.setBackground(yes);
            }
        });

        binding.tvrealName.setOnClickListener(v -> {
            if (TextUtils.isEmpty(binding.tvrealName.getText())) {
                return;
            }
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setText(binding.tvrealName.getText());
            WonderfulToastUtils.showToast(getString(R.string.replicated));
        });
        binding.tvBranch.setOnClickListener(v -> {
            if (TextUtils.isEmpty(binding.tvBranch.getText())) {
                return;
            }
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setText(binding.tvBranch.getText());
            WonderfulToastUtils.showToast(getString(R.string.replicated));
        });
        binding.tvBankNo.setOnClickListener(v -> {
            if (TextUtils.isEmpty(binding.tvBankNo.getText())) {
                return;
            }
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setText(binding.tvBankNo.getText());
            WonderfulToastUtils.showToast(getString(R.string.replicated));
        });

        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.recycleViewPay.setLayoutManager(manager);
        orderPayAdapter = new OrderPayAdapter(R.layout.adapter_payment_order, orderPayList);
        binding.recycleViewPay.setAdapter(orderPayAdapter);

        orderPayAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                int viewId = view.getId();
                if (viewId == R.id.iv_1) {
                    showPop(orderPayList.get(position).getField_1());
                } else if (viewId == R.id.iv_2) {
                    showPop(orderPayList.get(position).getField_2());
                } else if (viewId == R.id.iv_3) {
                    showPop(orderPayList.get(position).getField_3());
                } else if (viewId == R.id.iv_4) {
                    showPop(orderPayList.get(position).getField_4());
                } else if (viewId == R.id.iv_5) {
                    showPop(orderPayList.get(position).getField_5());
                } else if (viewId == R.id.iv_6) {
                    showPop(orderPayList.get(position).getField_6());
                } else if (viewId == R.id.iv_7) {
                    showPop(orderPayList.get(position).getField_7());
                }
            }
        });

        orderPayAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                OrderPaymentDetailsActivity.actionStartTwo(mContext,orderPayList.get(position).getType(),orderPayList.get(position));
            }
        });
    }

    /**
     * 初始化权限申请器
     */
    private void initPermissionLauncher() {
        permissionLauncher = PermissionUtil.initPermissionLauncher(this, new PermissionUtil.PermissionCallback() {
            @Override
            public void onAllGranted() {
                handlePermissionGranted();
            }

            @Override
            public void onDenied(List<String> grantedPermissions, List<String> deniedPermissions) {
                handlePermissionDenied(deniedPermissions);
            }

            @Override
            public void onPermanentlyDenied(List<String> permanentlyDeniedPermissions) {
                handlePermanentlyDenied(permanentlyDeniedPermissions);
            }
        });
    }

    /**
     * 权限全部授予的处理
     */
    private void handlePermissionGranted() {
        if (downloadUrl != null) {
            download(downloadUrl);
        }
    }

    /**
     * 权限被拒绝的处理
     */
    private void handlePermissionDenied(List<String> deniedPermissions) {
        WonderfulToastUtils.showToast(getString(R.string.storage_permission_denied));
    }

    /**
     * 权限被永久拒绝的处理
     */
    private void handlePermanentlyDenied(List<String> permanentlyDeniedPermissions) {
        String message = getString(R.string.storage_permission_permanently_denied);
        showPermissionRationaleDialog(message);
    }

    /**
     * 显示权限说明对话框
     */
    private void showPermissionRationaleDialog(String message) {
        PermissionUtil.showPermissionRationale(this, message, () -> {
            PermissionUtil.openAppSettings(this);
        });
    }

    /**
     * 申请存储权限
     */
    private void requestStoragePermission(String url) {
        downloadUrl = url;
        String[] permissions = PermissionUtil.getStoragePermissions();

        if (PermissionUtil.hasAllPermissions(this, permissions)) {
            handlePermissionGranted();
        } else {
            PermissionUtil.requestPermissions(permissionLauncher, permissions,
                    new PermissionUtil.PermissionCallback() {
                        @Override
                        public void onAllGranted() {
                            handlePermissionGranted();
                        }

                        @Override
                        public void onDenied(List<String> grantedPermissions, List<String> deniedPermissions) {
                            handlePermissionDenied(deniedPermissions);
                        }

                        @Override
                        public void onPermanentlyDenied(List<String> permanentlyDeniedPermissions) {
                            handlePermanentlyDenied(permanentlyDeniedPermissions);
                        }
                    });
        }
    }

    private void showPop(String url) {
        AlertDialog.Builder builder = new AlertDialog.Builder(OrderDetailActivity.this, R.style.custom_dialog_transparent);
        final Dialog dialog = builder.create();
        dialog.show();
        LayoutInflater inflater = LayoutInflater.from(OrderDetailActivity.this);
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

    private void appeal() {
        String payTime = orderDetial.getPayTime();
        long payTimeMillis = WonderfulDateUtils.getTimeMillis("", payTime);
        long currentTime = System.currentTimeMillis();
        if (currentTime - payTimeMillis > 30 * 60 * 1000) {
            AppealActivity.actionStart(this, orderSn);
        } else {
            WonderfulToastUtils.showToast(getString(R.string.up_appeal));
        }
    }

    private void release() {
        if (orderDetial != null) {
            showReleaseDialog();
        } else presenter.orderDetail(getToken(), orderSn);
    }

    private void showReleaseDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_jypassword, null);
        TextView tvRelease = view.findViewById(R.id.tvRelease);
        final EditText etPassword = view.findViewById(R.id.etPassword);
        final AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();
        dialog.show();
        tvRelease.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String jyPassword = etPassword.getText().toString();
                if (WonderfulStringUtils.isEmpty(jyPassword)) {
                    WonderfulToastUtils.showToast(getString(R.string.paymentTip6));
                    return;
                }
                presenter.release(getToken(), orderSn, jyPassword);
                dialog.dismiss();
            }
        });
    }

    private void cancle() {
        if (orderDetial != null) {
            WonderfulDialogUtils.showDefaultDialog(this, getString(R.string.Warm_prompt), getString(R.string.paymentTip7), getString(R.string.cancle), getString(R.string.confirm), null, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    presenter.cancle(getToken(), orderSn);
                }
            });
        } else presenter.orderDetail(getToken(), orderSn);
    }

    private void payDone() {
        if (orderDetial != null) {
            WonderfulDialogUtils.showDefaultDialog(this, getString(R.string.Warm_prompt), getString(R.string.paymentTip8), getString(R.string.cancle), getString(R.string.confirm), null, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    presenter.payDone(getToken(), orderSn);
                }
            });
        } else presenter.orderDetail(getToken(), orderSn);
    }

    private JSONObject buildBodyJson() {
        JSONObject obj = new JSONObject();
        try {
            obj.put("orderId", orderDetial.getOrderSn());
            obj.put("uidFrom", MyApplication.getApp().getCurrentUser().getId());
            obj.put("uidTo", orderDetial.getHisId());
            obj.put("nameTo", orderDetial.getOtherSide());
            obj.put("nameFrom", MyApplication.getApp().getCurrentUser().getUsername());
            obj.put("messageType", 1);
            obj.put("content", "");
            obj.put("avatar", MyApplication.getApp().getCurrentUser().getAvatar());
            return obj;
        } catch (Exception ex) {
            return null;
        }
    }

    @Override
    protected void obtainData() {
        orderSn = getIntent().getStringExtra("orderSn");
    }

    @Override
    protected void fillWidget() {

    }

    @Override
    protected void loadData() {
        presenter.orderDetail(getToken(), orderSn);
        presenter.getRecords(getToken());
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            isSetTitle = true;
            ImmersionBar.setTitleBar(this, binding.llTitle);
        }
    }

    @Override
    public void setPresenter(OrderDetailContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void orderDetailSuccess(OrderDetial obj) {
        if (obj == null) return;
        this.orderDetial = obj;

        try {
            setViews();
        } catch (Exception e) {

        }
    }

    private void setViews() {
        binding.tvOtherSide.setText(orderDetial.getOtherSide());
        binding.tvOrderSn.setText(orderDetial.getOrderSn());
        binding.tvPrice.setText(orderDetial.getPrice() + " "+orderDetial.getCurrency());
        binding.tvCount.setText(orderDetial.getAmount() + " " + orderDetial.getUnit());
        binding.tvTotal.setText(orderDetial.getMoney() + " "+orderDetial.getCurrency());
        binding.tvTime.setText(orderDetial.getCreateTime());
        binding.tvrealName.setText(orderDetial.getPayInfo().getRealName() + "");
        OrderDetial.PayInfoBean payInfoBean1 = orderDetial.getPayInfo();
        if (payInfoBean1.getBankInfo() != null) {
            binding.tvBank.setText(orderDetial.getPayInfo().getBankInfo().getBank() + "");
        }

        if (orderDetial.getType() == 0) {
            final OrderDetial.PayInfoBean payInfoBean = orderDetial.getPayInfo();
            if (payInfoBean != null) {
                if (payInfoBean.getAlipay() == null) {
                    binding.tvZhifubao.setText("");
                    binding.ivZhifubaoQR.setVisibility(View.GONE);
                } else {
                    binding.tvZhifubao.setText(payInfoBean.getAlipay().getAliNo());
                    binding.tvZhifubao.setOnClickListener(v -> {
                        if (TextUtils.isEmpty(binding.tvZhifubao.getText())) {
                            return;
                        }
                        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        cm.setText(binding.tvZhifubao.getText());
                        WonderfulToastUtils.showToast(getString(R.string.replicated));
                    });
                    binding.ivZhifubaoQR.setVisibility(View.VISIBLE);
                    binding.ivZhifubaoQR.setOnClickListener(v -> {
                        if (payInfoBean.getAlipay().getQrCodeUrl() != null && !("".equals(payInfoBean.getAlipay().getQrCodeUrl()))) {
                            showPopWindow(payInfoBean.getAlipay().getQrCodeUrl());
                        } else {
                            WonderfulToastUtils.showToast(getString(R.string.No_qrcode));
                        }
                    });
                }
                if (payInfoBean.getWechatPay() == null) {
                    binding.tvWeChat.setText("");
                    binding.ivWeChatQR.setVisibility(View.GONE);
                } else {
                    binding.tvWeChat.setText(payInfoBean.getWechatPay().getWechatNo());
                    binding.tvWeChat.setOnClickListener(v -> {
                        if (TextUtils.isEmpty(binding.tvWeChat.getText())) {
                            return;
                        }
                        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        cm.setText(binding.tvWeChat.getText());
                        WonderfulToastUtils.showToast(getString(R.string.replicated));
                    });
                    binding.ivWeChatQR.setVisibility(View.VISIBLE);
                    binding.ivWeChatQR.setOnClickListener(v -> {
                        if (payInfoBean.getWechatPay().getQrCodeUrl() != null) {
                            showPopWindow2(payInfoBean.getWechatPay().getQrCodeUrl());
                        } else
                            WonderfulToastUtils.showToast(getString(R.string.No_qrcode));
                    });
                }
                if (payInfoBean.getBankInfo() != null) {
                    binding.tvBankNo.setText(payInfoBean.getBankInfo().getCardNo() + "");
                    binding.tvBranch.setText(payInfoBean.getBankInfo().getBranch() + "");
                } else {
                    binding.tvBranch.setVisibility(View.GONE);
                    binding.tvBankNo.setText("");
                }
            }
        } else binding.llPayInfo.setVisibility(View.GONE);
        OrderFragment.Status status = OrderFragment.Status.values()[orderDetial.getStatus()];
        binding.tvStatus.setText(status.getStatusStr());
        int type = orderDetial.getType();
        showWhichViews(type, status);
    }

    public void showPopWindow(String url) {
        downloadUrl = url;
        View contentView = LayoutInflater.from(OrderDetailActivity.this).inflate(R.layout.pop_order_detail, null);

        if (popWnd != null) {

        } else {
            popWnd = new PopupWindow(OrderDetailActivity.this);
            popWnd.setContentView(contentView);
            popWnd.setWidth(ViewGroup.LayoutParams.WRAP_CONTENT);
            popWnd.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
            popWnd.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            // 设置PopupWindow是否能响应外部点击事件
            popWnd.setOutsideTouchable(true);
            // 设置PopupWindow是否能响应点击事件
            popWnd.setTouchable(true);
        }
        darkenBackground(0.4f);
        ImageView ivQR = contentView.findViewById(R.id.ivQR);

        Glide.with(this).load(url).into(ivQR);
        ivQR.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                WonderfulToastUtils.showToast(getString(R.string.Start_downloading));
                requestStoragePermission(downloadUrl);
                return true;
            }
        });
        View rootview = LayoutInflater.from(OrderDetailActivity.this).inflate(R.layout.activity_order_detial, null);
        popWnd.showAtLocation(rootview, Gravity.CENTER, 0, 0);
        popWnd.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                darkenBackground(1f);
            }
        });
    }

    public void showPopWindow2(String url) {
        downloadUrl = url;
        View contentView = LayoutInflater.from(OrderDetailActivity.this).inflate(R.layout.pop_order_detail, null);

        if (popWnd2 != null) {

        } else {
            popWnd2 = new PopupWindow(OrderDetailActivity.this);
            popWnd2.setContentView(contentView);
            popWnd2.setWidth(ViewGroup.LayoutParams.WRAP_CONTENT);
            popWnd2.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
            popWnd2.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            // 设置PopupWindow是否能响应外部点击事件
            popWnd2.setOutsideTouchable(true);
            // 设置PopupWindow是否能响应点击事件
            popWnd2.setTouchable(true);
        }
        darkenBackground(0.4f);
        ImageView ivQR = contentView.findViewById(R.id.ivQR);

        Glide.with(this).load(url).into(ivQR);
        ivQR.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                WonderfulToastUtils.showToast(getString(R.string.Start_downloading));
                requestStoragePermission(downloadUrl);
                return true;
            }
        });
        View rootview = LayoutInflater.from(OrderDetailActivity.this).inflate(R.layout.activity_order_detial, null);
        popWnd2.showAtLocation(rootview, Gravity.CENTER, 0, 0);
        popWnd2.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                darkenBackground(1f);
            }
        });
    }

    /**
     * 改变背景颜色
     */
    private void darkenBackground(Float bgcolor) {
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.alpha = bgcolor;

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        getWindow().setAttributes(lp);
    }

    private void download(String url) {
        if (url == null || url.equals("")) {
            return;
        }
        OkHttpClient okHttpClient = new OkHttpClient();
        Request request = new Request.Builder()
                .get()
                .url(url)
                .build();
        Call call = okHttpClient.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Message message = Message.obtain();
                message.what = 1;
                handler.sendMessage(message);
                WonderfulLogUtils.logi("OrderDetailDialogFragment   ", "下载失败" + e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                InputStream inputStream = response.body().byteStream();
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                Calendar now = new GregorianCalendar();
                SimpleDateFormat simpleDate = new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault());
                String fileName = simpleDate.format(now.getTime());
                File folderFile = new File(dir);
                if (!folderFile.exists()) {
                    folderFile.mkdirs();
                }
                File file = new File(dir + fileName + ".jpg");
                try {
                    if (file.exists()) {
                        file.delete();
                    }
                    file.createNewFile();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                FileOutputStream out = new FileOutputStream(file);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                out.flush();
                out.close();
                Uri uri = Uri.fromFile(file);
                sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, uri));
                Message message = Message.obtain();
                message.what = 2;
                handler.sendMessage(message);
            }
        });
    }

    private void showWhichViews(int type, OrderFragment.Status status) {
        switch (status) {
            case CANC:
                binding.llOperate.setVisibility(View.GONE);
                binding.llAppeal.setVisibility(View.GONE);
                break;
            case UNPAID:
                binding.llAppeal.setVisibility(View.GONE);
                if (type == 0) {
                    binding.llOperate.setVisibility(View.VISIBLE);
                    binding.tvPayDone.setVisibility(View.VISIBLE);
                    binding.tvCancle.setVisibility(View.VISIBLE);
                    binding.llLastTime.setVisibility(View.VISIBLE);
                    getTime();
                    binding.tvRelease.setVisibility(View.GONE);
                } else if (type == 1) {
                    binding.llOperate.setVisibility(View.GONE);
                }
                break;
            case PAID:
                binding.llOperate.setVisibility(View.VISIBLE);
                if (type == 0) {
                    binding.llAppeal.setVisibility(View.VISIBLE);
                    binding.llOperate.setVisibility(View.GONE);
                } else if (type == 1) {
                    binding.tvPayDone.setVisibility(View.GONE);
                    binding.tvCancle.setVisibility(View.GONE);
                    binding.llAppeal.setVisibility(View.VISIBLE);
                    binding.tvRelease.setVisibility(View.VISIBLE);
                }
                break;
            case DONE:
                binding.llOperate.setVisibility(View.GONE);
                binding.llAppeal.setVisibility(View.GONE);
                break;
            case COMPLAINING:
                binding.llOperate.setVisibility(View.GONE);
                binding.llAppeal.setVisibility(View.GONE);
                break;
        }
    }

    private void getTime() {
        long createTime = WonderfulDateUtils.getTimeMillis("", orderDetial.getCreateTime());
        long timeLimit = (long) (orderDetial.getTimeLimit() * 60 * 1000);
        long currentTime = System.currentTimeMillis();
        if (createTime + timeLimit - currentTime > 0) {
            fillCodeView(createTime + timeLimit - currentTime);
        } else binding.tvLastTime.setText("00:00:00");
        WonderfulLogUtils.logi("OrderDetailActivity", "减减  " + (createTime + timeLimit - currentTime));
    }

    private void fillCodeView(long time) {
        WonderfulLogUtils.logi("OrderDetailActivity", "time  " + time);
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        timer = new CountDownTimer(time, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                SimpleDateFormat formatter = new SimpleDateFormat("HH:mm:ss");
                formatter.setTimeZone(TimeZone.getTimeZone("GMT+00:00"));
                String hms = formatter.format(millisUntilFinished);
                if (!WonderfulStringUtils.isEmpty(hms)) {
                    binding.tvLastTime.setText(formatter.format(millisUntilFinished));
                }
            }

            @Override
            public void onFinish() {
                binding.tvLastTime.setText("00:00:00");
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

    @Override
    public void orderDetaileFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void payDoneSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                presenter.orderDetail(getToken(), orderSn);
            }
        }, 500);
        MyOrderActivity.actionStart(OrderDetailActivity.this, 1);
        JSONObject json = buildBodyJson();
        SocketFactory.produceSocket(ISocket.C2C).sendRequest(ISocket.CMD.SEND_CHAT, json.toString().getBytes(), OrderDetailActivity.this);
    }

    @Override
    public void payDoneFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void cancleSuccess(String obj) {
        WonderfulToastUtils.showToast(obj);
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                presenter.orderDetail(getToken(), orderSn);
            }
        }, 500);
    }

    @Override
    public void cancleFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void releaseSuccess(String obj) {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                presenter.orderDetail(getToken(), orderSn);
            }
        }, 500);
    }

    @Override
    public void releaseFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void getRecordsSuccess(List<PaymentMethodBean> paymentMethodBeanList) {
        orderPayList.clear();
        orderPayList.addAll(paymentMethodBeanList);
        orderPayAdapter.setNewData(orderPayList);
    }

    @Override
    public void getRecordsFail(Integer code, String toastMessage) {

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void dataSuccess(ISocket.CMD cmd, String response) {
        WonderfulLogUtils.logi(cmd + "  发送订单成功的回执：", response);
    }

    @Override
    public void dataFail(int code, ISocket.CMD cmd, String errorInfo) {
        WonderfulLogUtils.logi(cmd + "  发送订单出错的回执：", errorInfo);
    }
}