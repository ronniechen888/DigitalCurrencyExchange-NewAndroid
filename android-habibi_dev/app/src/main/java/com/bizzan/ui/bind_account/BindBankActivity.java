package com.bizzan.ui.bind_account;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.adapter.BankNameAdapter;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.AccountSetting;
import com.bizzan.entity.BankName;
import com.bizzan.utils.WonderfulCodeUtils;
import com.bizzan.utils.WonderfulStringUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.databinding.ActivityBindBankBinding;
import com.bizzan.app.Injection;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Administrator on 2018/5/2 0002.
 */

public class BindBankActivity extends BaseActivity implements BindAccountContact.BankView {

    private ActivityBindBankBinding binding;
    private BindAccountContact.BankPresenter presenter;
    private AccountSetting setting;

    private View coinInfoView;
    private RecyclerView rvCoinInfo;
    private BankNameAdapter adapter;
    private AlertDialog dialog;
    private String[] bankNames;
    private List<String> nameList = new ArrayList<>();
    private BankName bankName;

    public static void actionStart(Context context, AccountSetting accountSetting) {
        Intent intent = new Intent(context, BindBankActivity.class);
        Bundle bundle = new Bundle();
        bundle.putSerializable("accountSetting", accountSetting);
        intent.putExtras(bundle);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_bind_bank;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityBindBankBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new BindBankPresenter(Injection.provideTasksRepository(getApplicationContext()), this);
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
        setting = (AccountSetting) getIntent().getSerializableExtra("accountSetting");
        binding.etName.setText(setting.getRealName());
        binding.etName.setEnabled(false);
        if (setting.getBankVerified() == 1) {
            binding.etBank.setText(setting.getBankInfo().getBank());
            binding.etBranch.setText(setting.getBankInfo().getBranch());
            binding.etAccount.setText(setting.getBankInfo().getCardNo());
            binding.tvTitle.setText(WonderfulToastUtils.getString(this,R.string.text_change) + WonderfulToastUtils.getString(this,R.string.unionpay_account));
        } else
            binding.tvTitle.setText(WonderfulToastUtils.getString(this,R.string.binding) + WonderfulToastUtils.getString(this,R.string.unionpay_account));
        bankNames = getResources().getStringArray(R.array.bank_name);
        for (int i = 0; i < bankNames.length; i++) {
            BankName name = new BankName();
            name.setBankName(bankNames[i]);
            nameList.add(name.getBankName());
        }
        binding.llBank.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                showDialog();
            }
        });
        binding.tvConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirm();
            }
        });
    }

    private void confirm() {
        String name = binding.etName.getText().toString();
        String bank = binding.etBank.getText().toString();
        String branch = binding.etBranch.getText().toString();
        String account = binding.etAccount.getText().toString();
        String reaccount = binding.etConfirmAccount.getText().toString();
        String pwd = binding.etNewPwd.getText().toString();
        if (!WonderfulStringUtils.isEmpty(name, bank, branch, account, reaccount, pwd)) {
            if (account.equals(reaccount)) {
                if (setting.getAliVerified() == 1) {
                    presenter.getUpdateBank(getToken(), bank, branch, pwd, name, account);
                } else presenter.getBindBank(getToken(), bank, branch, pwd, name, account);
            } else
                WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this,R.string.diff_cardnumber));
        } else
            WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this,R.string.Incomplete_information));
    }

//    private void showDialog() {
////        if (coinInfoView == null) {
////            coinInfoView = getLayoutInflater().inflate(R.layout.dialog_coins_view, null);
////            rvCoinInfo = coinInfoView.findViewById(R.id.rvCoinList);
////            LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
////            rvCoinInfo.setLayoutManager(manager);
////            adapter = new BankNameAdapter(R.layout.adapter_dialog_coininfo,nameList);
////            adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
////                @Override
////                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
////                    ItemClick(position);
////                }
////            });
////            rvCoinInfo.setAdapter(adapter);
////            dialog = new AlertDialog.Builder(this).setTitle(WonderfulToastUtils.getString(this,R.string.bank)).setView(coinInfoView)
////                    .setPositiveButton(WonderfulToastUtils.getString(this,R.string.confirm), new DialogInterface.OnClickListener() {
////                        @Override
////                        public void onClick(DialogInterface dialog, int which) {
////                            Confirm();
////                        }
////                    }).setNegativeButton(WonderfulToastUtils.getString(this,R.string.cancle), null).create();
////        }
////        dialog.show();
//        //条件选择器
//        OptionsPickerView pvOptions = new OptionsPickerBuilder(BindBankActivity.this, new OnOptionsSelectListener() {
//            @Override
//            public void onOptionsSelect(int options1, int option2, int options3, View v) {
//                binding.tvBank.setText(nameList.get(options1));
//            }
//        }).setSubmitColor(Color.parseColor("#f0a70a"))//确定按钮文字颜色
//                .setTitleText(WonderfulToastUtils.getString(this,R.string.bank)).setTitleColor(Color.WHITE)
//                .setCancelColor(Color.parseColor("#666666"))
//                .setTextColorCenter(Color.parseColor("#f0a70a"))
//                .setTitleBgColor(getResources().getColor(R.color.primaryBackNormal))
//                .setBgColor(getResources().getColor(R.color.primaryBackNormal))
//                .build();
//        pvOptions.setPicker(nameList);//取消按钮文字颜色;
//        pvOptions.show();
//    }

//    private void ItemClick(int position) {
//        for (int i = 0, len = nameList.size(); i < len; i++) {
//            nameList.get(i).setSelected(false);
//        }
//        nameList.get(position).setSelected(true);
//        adapter.notifyDataSetChanged();
//    }
//
//    private void Confirm() {
//        for (BankName bankName : nameList) {
//            if (bankName.isSelected()) {
//                this.bankName = bankName;
//                binding.tvBank.setText(bankName.getBankName());
//                break;
//            }
//        }
//    }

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
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void setPresenter(BindAccountContact.BankPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void getBindBankSuccess(String obj) {
        WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this,R.string.Upload_success));
        finish();
    }

    @Override
    public void getBindBankFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    public void getUpdateBankSuccess(String obj) {
        WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this,R.string.Upload_success));
        finish();
    }

    @Override
    public void getUpdateBankFail(Integer code, String toastMessage) {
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