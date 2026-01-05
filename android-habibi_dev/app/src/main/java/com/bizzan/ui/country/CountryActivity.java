package com.bizzan.ui.country;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.databinding.ActivityCountryBinding; // 添加 ViewBinding 导入
import com.bizzan.R;
import com.bizzan.adapter.CountryAdapter;
import com.bizzan.base.BaseActivity;
import com.bizzan.entity.Country;
import com.bizzan.utils.WonderfulCodeUtils;

import java.util.ArrayList;
import java.util.List;

import com.bizzan.app.Injection;

public class CountryActivity extends BaseActivity implements CountryContract.View {

    public static final int RETURN_COUNTRY = 0;
    private ActivityCountryBinding binding; // ViewBinding 实例
    private List<Country> countries = new ArrayList<>();
    private CountryAdapter adapter;
    private CountryContract.Presenter presenter;
    private List<Country> showCountrys = new ArrayList<>();


    public static void actionStart(Activity activity) {
        Intent intent = new Intent(activity, CountryActivity.class);
        activity.startActivityForResult(intent, RETURN_COUNTRY);
    }

    public static void actionStart(Fragment fragment) {
        Intent intent = new Intent(fragment.getActivity(), CountryActivity.class);
        fragment.startActivityForResult(intent, RETURN_COUNTRY);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_country;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityCountryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new CountryPresenter(Injection.provideTasksRepository(getApplicationContext()), this);

        // 更新所有视图引用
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
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {}
            @Override
            public void afterTextChanged(Editable editable) {
                searchCountry(editable.toString());
            }
        });
    }

    @Override
    protected void obtainData() {

    }

    @Override
    protected void fillWidget() {
        initRvCountry();
    }

    private void initRvCountry() {
        LinearLayoutManager manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        binding.rvCountry.setLayoutManager(manager);
        adapter = new CountryAdapter(R.layout.adapter_country, showCountrys);
        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                Intent intent = new Intent();
                intent.putExtra("country", showCountrys.get(position));
                setResult(RESULT_OK, intent);
                finish();
            }
        });
        binding.rvCountry.setAdapter(adapter);
    }

    @Override
    protected void loadData() {
        presenter.country();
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
    public void setPresenter(CountryContract.Presenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void countrySuccess(List<Country> obj) {
        if (obj == null) return;
        this.countries.clear();
        this.countries.addAll(obj);
        this.showCountrys.clear();
        this.showCountrys.addAll(obj);//默认显示所有
        adapter.notifyDataSetChanged();
    }

    @Override
    public void countryFail(Integer code, String toastMessage) {
        WonderfulCodeUtils.checkedErrorCode(this, code, toastMessage);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 清理 ViewBinding 引用
        binding = null;
    }

    private void searchCountry(String search){
        showCountrys.clear();
        if (TextUtils.isEmpty(search)||TextUtils.isEmpty(search.trim())){
            showCountrys.addAll(countries);
        }else{
            String searchCountry = search.trim();
            for (Country country:countries){
                if (country.getName().contains(searchCountry)){
                    showCountrys.add(country);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }
}