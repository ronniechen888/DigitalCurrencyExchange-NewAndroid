package com.bizzan.ui.seller;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.bizzan.databinding.ActivitySellerApplyBinding;
import com.bizzan.databinding.TextviewPopBinding;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.R;
import com.bizzan.ui.message_detail.MessageHelpActivity;
import com.bizzan.app.GlobalConstant;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.dialog.BuyOrSellDialogFragment;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.app.Injection;
import com.gyf.immersionbar.ImmersionBar;

public class SellerApplyActivity extends BaseActivity implements SellerApplyContract.View, View.OnClickListener {

    private ActivitySellerApplyBinding binding;
    TextView[] indicators;
    private BuyOrSellDialogFragment buyOrSellDialogFragment;

    private SellerApplyContract.Presenter presenter;
    private String status;

    private int[] resources;
    private int[] pageTitles;
    private int[] pageNotes;

    private int codeLaunage = SharedPreferenceInstance.getInstance().getLanguageCode();


    public static void actionStart(Context context, String certifiedBusinessStatus, String reason) {
        Intent intent = new Intent(context, SellerApplyActivity.class);
        intent.putExtra("status", certifiedBusinessStatus);
        intent.putExtra("reason", reason);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_seller_apply;
    }


    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivitySellerApplyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        new SellerApplyPresent(Injection.provideTasksRepository(getApplicationContext()), this);
        indicators= new TextView[]{
                binding.tvIndicator0,
                binding.tvIndicator1,
                binding.tvIndicator2
        };
        resources =  new int[]{R.drawable.icon_bs1, R.drawable.icon_bs2, R.drawable.icon_bs3};
        pageTitles = new int[]{R.string.exclusive_b,R.string.exclusive_c,R.string.exclusive_d};
        pageNotes = new int[]{R.string.exclusiveOne,R.string.exclusiveTwo,R.string.exclusiveThree};
        status = getIntent().getStringExtra("status");
        binding.ivSellerApplyProcess.setImageResource(R.drawable.icon_apply_seller_process_wait_en);
        setViewByState(status);
        binding.ivBack.setOnClickListener(this);
        binding.viewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        binding.tvCommit.setOnClickListener(this);
        binding.tvReleaseAdvertisement.setOnClickListener(this);
        binding.ivCheckBox.setOnClickListener(this);
        binding.tvRetry.setOnClickListener(this);
        initViewPagerAndIndicator();
        setIndicator(0);
        binding.textShangjia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MessageHelpActivity.actionStart(SellerApplyActivity.this, GlobalConstant.SELLER_AGREEMENT_ID);
            }
        });
    }

    private void setIndicator(int position) {
        for (int i = 0; i < indicators.length; i++) {
            indicators[i].setSelected(i == position);
        }
    }

    private void initViewPagerAndIndicator() {
        binding.vpSellerApply.setAdapter(new PagerAdapter() {
            @Override
            public int getCount() {
                return 3;
            }

            @Override
            public void destroyItem(ViewGroup container, int position, Object object) {
                container.removeView((View) object);
            }

            @Override
            public boolean isViewFromObject(View view, Object o) {
                return view == o;
            }

            @Override
            public Object instantiateItem(ViewGroup container, int position) {
               /* ImageView imageView = new ImageView(SellerApplyActivity.this);
                ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                imageView.setLayoutParams(params);
                int code = SharedPreferenceInstance.getInstance().getLanguageCode();
                int[] resources;
                if (code == -1 || code == 1) {
                    resources = new int[]{R.drawable.icon_seller_apply_1, R.drawable.icon_seller_apply_2, R.drawable.icon_seller_apply_3};
                } else {
                    resources = new int[]{R.drawable.icon_seller_apply_1_en, R.drawable.icon_seller_apply_2_en, R.drawable.icon_seller_apply_3_en};
                }
                imageView.setImageResource(resources[position]);
                container.addView(imageView);
                return imageView;*/

                LayoutInflater inflater = LayoutInflater.from(SellerApplyActivity.this);
                View view = inflater.inflate(R.layout.card_item, container, false);
                // 设置卡片内容（不同位置显示不同的文本）
                ImageView imgLogo = view.findViewById(R.id.imgLogo);
                TextView tvTitle = view.findViewById(R.id.exclusiveB);
                TextView tvNote = view.findViewById(R.id.exclusiveNote);
                imgLogo.setImageResource(resources[position]);
                tvTitle.setText(pageTitles[position]);
                tvNote.setText(pageNotes[position]);
                // 将卡片视图添加到 ViewPager 中
                container.addView(view);
                // 返回视图对象
                return view;

            }
        });
        binding.vpSellerApply.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int i, float v, int i1) {

            }

            @Override
            public void onPageSelected(int i) {
                setIndicator(i);
            }

            @Override
            public void onPageScrollStateChanged(int i) {

            }
        });
    }


    /**
     * NOT_CERTIFIED("未认证"),//0
     * AUDITING("认证-待审核"), //1
     * VERIFIED("认证-审核成功"),//2
     * FAILED("认证-审核失败"),  //3
     * DEPOSIT_LESS("保证金不足"), //4
     * CANCEL_AUTH("退保-待审核"), //5
     * RETURN_FAILED("退保-审核失败"), //6
     * RETURN_SUCCESS("退保-审核成功") //7
     */
    private void setViewByState(String state) {
        switch (state) {

            case "0"://未成为商家
                binding.llApplySellerProcess.setVisibility(View.GONE);
                binding.llApplySellerBottom.setVisibility(View.VISIBLE);
                break;
            case "1"://已申请审核中
                binding.llApplySellerProcess.setVisibility(View.VISIBLE);
                binding.tvReleaseAdvertisement.setVisibility(View.GONE);
                binding.llApplySellerBottom.setVisibility(View.GONE);
                break;
            case "2"://审核通过
                binding.llApplySellerBottom.setVisibility(View.GONE);
                if (codeLaunage == -1 || codeLaunage == 1) {
                    binding.ivSellerApplyProcess.setImageResource(R.drawable.icon_apply_seller_process_success);
                }else {
                    binding.ivSellerApplyProcess.setImageResource(R.drawable.icon_apply_seller_process_success_en);
                }

                binding.tvReleaseAdvertisement.setVisibility(View.VISIBLE);
                break;
            case "3"://审核拒绝
                binding.llApplySellerBottom.setVisibility(View.GONE);
                if (codeLaunage == -1 || codeLaunage == 1) {
                    binding.ivSellerApplyProcess.setImageResource(R.drawable.icon_seller_apply_failed);
                }else {
                    binding.ivSellerApplyProcess.setImageResource(R.drawable.icon_seller_apply_failed_en);
                }
                binding.tvReleaseAdvertisement.setVisibility(View.GONE);
                binding.llFailed.setVisibility(View.VISIBLE);
                binding.tvFailedReason.setText(WonderfulToastUtils.getString(this, R.string.cause) + ":" + getIntent().getStringExtra("reason"));
                break;
            case "4"://保证金不足
                binding.llApplySellerBottom.setVisibility(View.GONE);
                if (codeLaunage == -1 || codeLaunage == 1) {
                    binding.ivSellerApplyProcess.setImageResource(R.drawable.icon_seller_apply_failed);
                }else {
                    binding.ivSellerApplyProcess.setImageResource(R.drawable.icon_seller_apply_failed_en);
                }
                binding.tvReleaseAdvertisement.setVisibility(View.GONE);
                binding.llFailed.setVisibility(View.VISIBLE);
                binding.tvFailedReason.setText(WonderfulToastUtils.getString(this, R.string.cause) + ":" + getIntent().getStringExtra("reason"));
                break;
            case "5"://"退保-待审核"
                if (codeLaunage == -1 || codeLaunage == 1) {
                    binding.ivSellerApplyProcess.setImageResource(R.drawable.icon_apply_seller_process_success);
                }else {
                    binding.ivSellerApplyProcess.setImageResource(R.drawable.icon_apply_seller_process_success_en);
                }
                binding.tvReleaseAdvertisement.setVisibility(View.GONE);
                binding.llApplySellerBottom.setVisibility(View.GONE);
                break;
            case "6"://"退保-审核失败"
                if (codeLaunage == -1 || codeLaunage == 1) {
                    binding.ivSellerApplyProcess.setImageResource(R.drawable.icon_apply_seller_process_success);
                }else {
                    binding.ivSellerApplyProcess.setImageResource(R.drawable.icon_apply_seller_process_success_en);
                }
                binding.tvReleaseAdvertisement.setVisibility(View.VISIBLE);
                binding.llApplySellerBottom.setVisibility(View.GONE);
                break;
            case "7"://"退保-审核成功"
                binding.tvReleaseAdvertisement.setVisibility(View.VISIBLE);
                binding.llApplySellerBottom.setVisibility(View.VISIBLE);
                break;
            default:
        }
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
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }


    @Override
    public void setPresenter(SellerApplyContract.Presenter presenter) {
        this.presenter = presenter;
    }

    private void showBottomDialog() {
        if (buyOrSellDialogFragment == null)
            buyOrSellDialogFragment = new BuyOrSellDialogFragment();
        buyOrSellDialogFragment.show(getSupportFragmentManager(), "bottom");
    }

    @Override
    public void onClick(View v) {
        if (v == binding.ivBack) {
            finish();
        } else if (v == binding.tvCommit) {
            /*****************去掉协议选择 2025-11-08 start*****************/
           /* if (binding.ivCheckBox.isSelected()) {
                SellerApplyCommitActivity.actionStart(this);
                finish();
            } else {
                WonderfulToastUtils.showToast(WonderfulToastUtils.getString(this, R.string.read_agreement));
            }*/
            /*****************去掉协议选择 2025-11-08 end*****************/
            SellerApplyCommitActivity.actionStart(this);
            finish();
        } else if (v == binding.tvReleaseAdvertisement) {
            showBottomDialog();
        } else if (v == binding.ivCheckBox) {
            if (binding.ivCheckBox.isSelected()) {
                binding.ivCheckBox.setSelected(false);
            } else {
                binding.ivCheckBox.setSelected(true);
            }
        } else if (v == binding.tvRetry) {
            SellerApplyCommitActivity.actionStart(this);
            finish();
        }
    }
}
