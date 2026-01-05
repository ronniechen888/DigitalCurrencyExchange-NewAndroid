package com.bizzan.ui.setting;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.bizzan.databinding.ActivitySettingBinding;
import com.bizzan.utils.SharedPreferenceInstance;
import com.gyf.immersionbar.ImmersionBar;

import com.bizzan.R;
import com.bizzan.databinding.ActivityLanguageBinding;
import com.bizzan.base.BaseActivity;
import com.bizzan.ui.home.MainActivity;

import java.util.Locale;

public class LanguageActivity extends BaseActivity implements View.OnClickListener {

    private ActivityLanguageBinding binding;

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, LanguageActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_language;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityLanguageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.btnEn.setOnClickListener(this);
        binding.btnZh.setOnClickListener(this);
        binding.btnJp.setOnClickListener(this);
        binding.btnKr.setOnClickListener(this);
        binding.btnDe.setOnClickListener(this);
        binding.btnFr.setOnClickListener(this);
        binding.btnHk.setOnClickListener(this);
        binding.btnIt.setOnClickListener(this);
        binding.btnEs.setOnClickListener(this);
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
    protected void switchLanguage(String language) {
        super.switchLanguage(language);
        switch (language){
            case "en":
                binding.imageEh.setVisibility(View.VISIBLE);
                break;
            case "zh":
                binding.imageZh.setVisibility(View.VISIBLE);
                break;
            case "ja":
                binding.imageJp.setVisibility(View.VISIBLE);
                break;
            case "ko":
                binding.imageKr.setVisibility(View.VISIBLE);
                break;
            case "de":
                binding.imageDe.setVisibility(View.VISIBLE);
                break;
            case "fr":
                binding.imageFr.setVisibility(View.VISIBLE);
                break;
            case "hk":
                binding.imageHk.setVisibility(View.VISIBLE);
                break;
            case "it":
                binding.imageIt.setVisibility(View.VISIBLE);
                break;
            case "es":
                binding.imageEs.setVisibility(View.VISIBLE);
                break;
        }
    }

    @Override
    public void onClick(View view) {
        int viewId = view.getId();
        if (viewId == R.id.btn_zh) {
            switchLanguage("zh");
            SharedPreferenceInstance.getInstance().saveLanguageCode(1);
            binding.imageEh.setVisibility(View.GONE);
            binding.imageJp.setVisibility(View.GONE);
            binding.imageKr.setVisibility(View.GONE);
            binding.imageDe.setVisibility(View.GONE);
            binding.imageFr.setVisibility(View.GONE);
            binding.imageHk.setVisibility(View.GONE);
            binding.imageIt.setVisibility(View.GONE);
            binding.imageEs.setVisibility(View.GONE);
        } else if (viewId == R.id.btn_en) {
            switchLanguage("en");
            SharedPreferenceInstance.getInstance().saveLanguageCode(2);
            binding.imageZh.setVisibility(View.GONE);
            binding.imageJp.setVisibility(View.GONE);
            binding.imageKr.setVisibility(View.GONE);
            binding.imageDe.setVisibility(View.GONE);
            binding.imageFr.setVisibility(View.GONE);
            binding.imageHk.setVisibility(View.GONE);
            binding.imageIt.setVisibility(View.GONE);
            binding.imageEs.setVisibility(View.GONE);
        } else if (viewId == R.id.btn_jp) {
            switchLanguage("ja");
            SharedPreferenceInstance.getInstance().saveLanguageCode(3);
            binding.imageZh.setVisibility(View.GONE);
            binding.imageEh.setVisibility(View.GONE);
            binding.imageKr.setVisibility(View.GONE);
            binding.imageDe.setVisibility(View.GONE);
            binding.imageFr.setVisibility(View.GONE);
            binding.imageHk.setVisibility(View.GONE);
            binding.imageIt.setVisibility(View.GONE);
            binding.imageEs.setVisibility(View.GONE);
        } else if (viewId == R.id.btn_kr) {
            switchLanguage("ko");
            SharedPreferenceInstance.getInstance().saveLanguageCode(4);
            binding.imageZh.setVisibility(View.GONE);
            binding.imageEh.setVisibility(View.GONE);
            binding.imageJp.setVisibility(View.GONE);
            binding.imageDe.setVisibility(View.GONE);
            binding.imageFr.setVisibility(View.GONE);
            binding.imageHk.setVisibility(View.GONE);
            binding.imageIt.setVisibility(View.GONE);
            binding.imageEs.setVisibility(View.GONE);
        } else if (viewId == R.id.btn_de) {
            switchLanguage("de");
            SharedPreferenceInstance.getInstance().saveLanguageCode(5);
            binding.imageZh.setVisibility(View.GONE);
            binding.imageEh.setVisibility(View.GONE);
            binding.imageKr.setVisibility(View.GONE);
            binding.imageJp.setVisibility(View.GONE);
            binding.imageFr.setVisibility(View.GONE);
            binding.imageHk.setVisibility(View.GONE);
            binding.imageIt.setVisibility(View.GONE);
            binding.imageEs.setVisibility(View.GONE);
        } else if (viewId == R.id.btn_fr) {
            switchLanguage("fr");
            SharedPreferenceInstance.getInstance().saveLanguageCode(6);
            binding.imageZh.setVisibility(View.GONE);
            binding.imageEh.setVisibility(View.GONE);
            binding.imageKr.setVisibility(View.GONE);
            binding.imageJp.setVisibility(View.GONE);
            binding.imageDe.setVisibility(View.GONE);
            binding.imageHk.setVisibility(View.GONE);
            binding.imageIt.setVisibility(View.GONE);
            binding.imageEs.setVisibility(View.GONE);
        } else if (viewId == R.id.btn_hk) {
            switchLanguage("hk");
            SharedPreferenceInstance.getInstance().saveLanguageCode(-1);
            binding.imageZh.setVisibility(View.GONE);
            binding.imageEh.setVisibility(View.GONE);
            binding.imageKr.setVisibility(View.GONE);
            binding.imageJp.setVisibility(View.GONE);
            binding.imageDe.setVisibility(View.GONE);
            binding.imageFr.setVisibility(View.GONE);
            binding.imageIt.setVisibility(View.GONE);
            binding.imageEs.setVisibility(View.GONE);
        } else if (viewId == R.id.btn_It) {
            switchLanguage("it");
            SharedPreferenceInstance.getInstance().saveLanguageCode(7);
            binding.imageZh.setVisibility(View.GONE);
            binding.imageEh.setVisibility(View.GONE);
            binding.imageKr.setVisibility(View.GONE);
            binding.imageJp.setVisibility(View.GONE);
            binding.imageDe.setVisibility(View.GONE);
            binding.imageFr.setVisibility(View.GONE);
            binding.imageHk.setVisibility(View.GONE);
            binding.imageEs.setVisibility(View.GONE);
        } else if (viewId == R.id.btn_es) {
            switchLanguage("es");
            SharedPreferenceInstance.getInstance().saveLanguageCode(8);
            binding.imageZh.setVisibility(View.GONE);
            binding.imageEh.setVisibility(View.GONE);
            binding.imageKr.setVisibility(View.GONE);
            binding.imageJp.setVisibility(View.GONE);
            binding.imageDe.setVisibility(View.GONE);
            binding.imageFr.setVisibility(View.GONE);
            binding.imageHk.setVisibility(View.GONE);
            binding.imageIt.setVisibility(View.GONE);
        }

        //更新语言后，destroy当前页面，重新绘制
        finish();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        this.startActivity(intent);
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