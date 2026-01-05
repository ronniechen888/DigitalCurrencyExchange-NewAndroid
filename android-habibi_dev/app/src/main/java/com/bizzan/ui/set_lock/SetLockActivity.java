package com.bizzan.ui.set_lock;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.base.BaseActivity;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.customview.lock.LockPatternIndicator;
import com.bizzan.customview.lock.LockPatternView;
import com.bizzan.utils.EncryUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.databinding.ActivitySetLockBinding;

import java.util.ArrayList;
import java.util.List;

public class SetLockActivity extends BaseActivity {

    public static final int RETURN_SET_LOCK = 0;
    private ActivitySetLockBinding binding;

    private String password = "";
    private List<LockPatternView.Cell> cells = null;
    private int type; //0  设置  1  关闭

    public static void actionStart(Activity activity, int type) {
        Intent intent = new Intent(activity, SetLockActivity.class);
        intent.putExtra("type", type);
        activity.startActivityForResult(intent, RETURN_SET_LOCK);
    }

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_set_lock;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivitySetLockBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        isNeedChecke = false;
        password = EncryUtils.getInstance().decryptString(SharedPreferenceInstance.getInstance().getLockPwd(), "spark");

        // 使用 binding 访问视图
        binding.lockView.setOnPatternListener(new LockPatternView.OnPatternListener() {
            @Override
            public void onPatternStart() {
                binding.lockView.removePostClearPatternRunnable();
                binding.lockView.setPattern(LockPatternView.DisplayMode.DEFAULT);
            }

            @Override
            public void onPatternComplete(List<LockPatternView.Cell> cells) {
                patternComplete(cells);
            }
        });

        binding.tvCancle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void patternComplete(List<LockPatternView.Cell> cells) {
        if (cells.size() < 4) {
            binding.lockView.setPattern(LockPatternView.DisplayMode.DEFAULT);
            binding.tvMessage.setText(WonderfulToastUtils.getString(this, R.string.gesturesPassThirdPartTip6));
        }
        if (type == 0) {//设置
            if (this.cells == null && cells.size() >= 4) {
                this.cells = new ArrayList<>(cells);
                binding.tvMessage.setText(WonderfulToastUtils.getString(this, R.string.gesturesPassThirdPartTip7));
                binding.lockView.setPattern(LockPatternView.DisplayMode.DEFAULT);
                updateLockPatternIndicator();
                return;
            }
        }
        if (this.cells != null) {
            if (isSame(this.cells, cells)) {
                if (type == 0) {
                    binding.tvMessage.setText(WonderfulToastUtils.getString(this, R.string.set_up_success));
                    saveCells(cells);
                    binding.lockView.setPattern(LockPatternView.DisplayMode.DEFAULT);
                } else if (type == 1) {
                    binding.tvMessage.setText(WonderfulToastUtils.getString(this, R.string.Abolish_success));
                    clearCells();
                }
                finish();

            } else {
                binding.lockView.setPattern(LockPatternView.DisplayMode.ERROR);
                binding.lockView.postClearPatternRunnable(500);
                if (type == 0) {
                    binding.tvMessage.setText(WonderfulToastUtils.getString(this, R.string.pwd_diff));
                } else if (type == 1) {
                    binding.tvMessage.setText(WonderfulToastUtils.getString(this, R.string.Password_error));
                }
            }
        }
    }

    private boolean isSame(List<LockPatternView.Cell> cells, List<LockPatternView.Cell> cells1) {
        if (cells.size() != cells1.size()) return false;
        for (int i = 0, len = cells.size(); i < len; i++) {
            if (cells.get(i).getIndex() != cells1.get(i).getIndex()) return false;
        }
        return true;
    }

    private void updateLockPatternIndicator() {
        if (cells != null) binding.indicator.setIndicator(cells);
    }

    private void clearCells() {
        SharedPreferenceInstance.getInstance().saveLockPwd("");
    }

    private void saveCells(List<LockPatternView.Cell> cells) {
        String str = "";
        for (LockPatternView.Cell cell : cells) {
            str += cell.getIndex();
        }
        SharedPreferenceInstance.getInstance().saveLockPwd(EncryUtils.getInstance().encryptString(str, "spark"));
    }

    @Override
    protected void obtainData() {
        type = getIntent().getIntExtra("type", -1);
        if (type == 1) {
            password = EncryUtils.getInstance().decryptString(SharedPreferenceInstance.getInstance().getLockPwd(), "spark");
            cells = new ArrayList<>(password.length());
            for (int i = 0, len = password.length(); i < len; i++) {
                LockPatternView.Cell cell = binding.lockView.new Cell(0, 0, 0, 0, Integer.parseInt(password.charAt(i) + ""));
                cells.add(cell);
            }
        }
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
            // 使用 binding 访问标题布局
            ImmersionBar.setTitleBar(this, binding.llTitle);
            isSetTitle = true;
        }
    }
}