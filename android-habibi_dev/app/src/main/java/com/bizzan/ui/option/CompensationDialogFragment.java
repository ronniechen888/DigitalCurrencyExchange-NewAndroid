package com.bizzan.ui.option;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bizzan.R;
import com.bizzan.databinding.DialogFragmentCompensationBinding;
import com.bizzan.base.BaseDialogFragment;

/**
 * Created by Administrator on 2018/1/31.
 */

@SuppressLint("ValidFragment")
public class CompensationDialogFragment extends BaseDialogFragment {

    private DialogFragmentCompensationBinding binding;

    private OptionViewModel optionViewModel;
    private CompensationAdapter adapterCurrent;
    private String token = "";

    @SuppressLint("ValidFragment")
    public CompensationDialogFragment(String token){
        this.token = token;
    }

    @Override
    public void onStart() {
        super.onStart();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.dialog_fragment_compensation;
    }

    @Override
    protected void initLayout() {
        window.setGravity(Gravity.CENTER);
    }

    @Override
    protected void initView() {
        getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        optionViewModel = new ViewModelProvider(getViewModelStore(), ViewModelProvider.AndroidViewModelFactory.getInstance(getActivity().getApplication())).get(OptionViewModel.class);

        // 使用 binding 访问视图
        binding.btnCancel.setOnClickListener(v -> dismiss());
        binding.rvCurrent.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        adapterCurrent = new CompensationAdapter(R.layout.adapter_compensation, optionViewModel.getCompensationBeanS().getValue());
        binding.rvCurrent.setAdapter(adapterCurrent);
        optionViewModel.getCompensationBeanS().observe(this, it -> {
            if (it != null) {
                adapterCurrent.addData(it);
                adapterCurrent.notifyDataSetChanged();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    protected void fillWidget() {
        binding = DialogFragmentCompensationBinding.bind(rootView);
    }

    @Override
    protected void loadData() {
        optionViewModel.getSecondOptionAllSets(token);
    }
}