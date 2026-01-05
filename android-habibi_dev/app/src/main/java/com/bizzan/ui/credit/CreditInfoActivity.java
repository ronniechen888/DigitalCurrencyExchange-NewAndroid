package com.bizzan.ui.credit;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;

import com.bizzan.databinding.ActivityCreditInfoBinding;
import com.bizzan.app.Injection;
import com.gyf.immersionbar.ImmersionBar;

public class CreditInfoActivity extends BaseActivity implements View.OnClickListener, CreditContract.InfoView {

    private ActivityCreditInfoBinding binding;

    public static final int AUDITING_SUCCESS = 6;//已实名
    public static final int AUDITING_ING = 7;//审核中
    public static final int AUDITING_FILED = 8;//认证失败
    public static final int UNAUDITING = 9;//未实名
    private CreditContract.InfoPresenter presenter;

    public static void actionStart(Context context, int type, String notice) {
        Intent intent = new Intent(context, CreditInfoActivity.class);
        intent.putExtra("notice",notice);
        intent.putExtra("type",type);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_credit_info;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityCreditInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new CreditInfoPresenter(Injection.provideTasksRepository(CreditInfoActivity.this), this);
        int type = getIntent().getExtras().getInt("type");
        if (type==8){
            binding.lineWei.setVisibility(View.VISIBLE);
            String notice = getIntent().getExtras().getString("notice");
            binding.textYuanyin.setText(notice);
        }else {
            binding.lineWei.setVisibility(View.GONE);
        }

        binding.viewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        binding.ibBack.setOnClickListener(this);
        binding.tvSave.setOnClickListener(this);
        binding.llIdCardPhoto.setOnClickListener(this);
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

    static int REQUEST_CODE_UPLOAD_PHOTO = 1001;

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.ll_id_card_photo) {
            startActivityForResult(new Intent(this, CreditActivity.class), REQUEST_CODE_UPLOAD_PHOTO);
        } else if (id == R.id.ibBack) {
            finish();
        } else if (id == R.id.tv_save) {
            commitRealName();
        }

//        switch (v.getId()) {
//            case R.id.ll_id_card_photo:
//                startActivityForResult(new Intent(this, CreditActivity.class), REQUEST_CODE_UPLOAD_PHOTO);
//                break;
//            case R.id.ibBack:
//                finish();
//                break;
//            case R.id.tv_save:
//                commitRealName();
//                break;
//            default:
//        }
    }

    String idCardFront = "";
    String idCardBack = "";
    String handHeldIdCard = "";

    private void commitRealName() {
        String realName = binding.etName.getText().toString();
        String idCard = binding.etIdCardNo.getText().toString();
        if (WonderfulStringUtils.isEmpty(realName, idCard, idCardFront, idCardBack, handHeldIdCard)) {
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this,R.string.tishi));
            return;
        }
        presenter.commitRealName(getToken(), realName, idCard, idCardFront, idCardBack, handHeldIdCard);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == REQUEST_CODE_UPLOAD_PHOTO) {
            binding.tvPhotoState.setText(WonderfulToastUtils.getString(this,R.string.tv_uploading));
            idCardFront = data.getStringExtra("idCardFront");
            idCardBack = data.getStringExtra("idCardBack");
            handHeldIdCard = data.getStringExtra("handHeldIdCard");
        } else {
            binding.tvPhotoState.setText("");
            idCardFront = "";
            idCardBack = "";
            handHeldIdCard = "";
        }
    }

    @Override
    public void setPresenter(CreditContract.InfoPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void commitSuccess(String result) {
        WonderfulToastUtils.showToast(result);
        finish();
    }

    @Override
    public void commitError(Integer code, String toastMessage) {
        WonderfulToastUtils.showToast(toastMessage);
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }
}