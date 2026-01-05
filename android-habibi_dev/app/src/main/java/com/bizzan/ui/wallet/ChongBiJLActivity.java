package com.bizzan.ui.wallet;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;

import com.bizzan.utils.LogUtil;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.ui.entrust.DropdownLayout;
import com.bizzan.adapter.ChongBiAdapter;
import com.bizzan.adapter.ShaiXuanAdapter;
import com.bizzan.base.BaseActivity;
import com.bizzan.base.LinListView;
import com.bizzan.entity.ChongBiBean;
import com.bizzan.app.UrlFactory;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.bizzan.databinding.ActivityChongbijiluBinding; // 添加 ViewBinding 导入

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.Request;

/**
 * Created by Administrator on 2018/8/8.
 */
public class ChongBiJLActivity extends BaseActivity {
    private ActivityChongbijiluBinding binding;

    private List<String> lists = new ArrayList<>();
    private List<ChongBiBean.ContentBean> beans = new ArrayList<>();
    private int page = 0;
    private String bizhong = "";
    private ChongBiAdapter adapter;

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_chongbijilu;
    }

    public static void actionStart(Context context, List<String> list) {
        Intent intent = new Intent(context, ChongBiJLActivity.class);
        intent.putStringArrayListExtra("list", (ArrayList<String>) list);
        context.startActivity(intent);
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

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityChongbijiluBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.viewXianshi.setVisibility(View.GONE);
        ArrayList<String> list = getIntent().getStringArrayListExtra("list");
        lists = list;
        for (int i = 0; i < lists.size(); i++) {
            WonderfulLogUtils.logi("miao", lists.get(i));
        }

        // 使用 binding 访问视图
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.viewXianshi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.dropdownLayout.hide();
                Drawable drawable = getResources().getDrawable(R.drawable.icon_filter_no);
                binding.ibCalendar.setBackgroundDrawable(drawable);
                binding.listview.setVisibility(View.GONE);
                binding.viewXianshi.setVisibility(View.GONE);
            }
        });

        binding.ibCalendar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (binding.dropdownLayout.isOpen()) {
                    binding.dropdownLayout.hide();
                    Drawable drawable = getResources().getDrawable(R.drawable.icon_filter_no);
                    binding.ibCalendar.setBackgroundDrawable(drawable);
                    binding.listview.setVisibility(View.GONE);
                    binding.viewXianshi.setVisibility(View.GONE);
                } else {
                    binding.dropdownLayout.show();
                    Drawable drawable = getResources().getDrawable(R.drawable.icon_filter_orange);
                    binding.ibCalendar.setBackgroundDrawable(drawable);
                    binding.listview.setVisibility(View.VISIBLE);
                    binding.viewXianshi.setVisibility(View.VISIBLE);
                }
            }
        });

        binding.listview.setAdapter(new ShaiXuanAdapter(ChongBiJLActivity.this, lists));
        binding.listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String s = lists.get(position);
                bizhong = s;
                binding.dropdownLayout.hide();
                Drawable drawable = getResources().getDrawable(R.drawable.icon_filter_no);
                binding.ibCalendar.setBackgroundDrawable(drawable);
                binding.listview.setVisibility(View.GONE);
                binding.viewXianshi.setVisibility(View.GONE);
                page = 1;
                qingQiu(s);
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
        qingQiu("");
    }

    private void qingQiu(String symbol) {
        int id1 = SharedPreferenceInstance.getInstance().getID();
        WonderfulOkhttpUtils.post().url(UrlFactory.getCha())
                .addHeader("x-auth-token", SharedPreferenceInstance.getInstance().getTOKEN())
                .addParams("memberId", id1 + "")
                .addParams("page", page + "")
                .addParams("pageSize", "40")
                .addParams("type", "0")
                .addParams("symbol",symbol)
                .build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        hideLoadingPopup();
                        binding.listview1.stopFreshing();
                        binding.listview1.setVisibility(View.GONE);
                        binding.tvMessage.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onResponse(String response) {
                        LogUtil.printE("充币记录====>" + response);
                        if (page == 1) {
                            beans.clear();
                        }
                        if (binding.listview1 == null) {
                            return;
                        }
                        binding.listview1.stopFreshing();
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            Gson gson = new Gson();
                            ChongBiBean chongBiBean = gson.fromJson(jsonObject.optString("data"), ChongBiBean.class);
                            List<ChongBiBean.ContentBean> contentBeanList = chongBiBean.getContent();
                            if (contentBeanList.size() == 0 && page == 1) {
                                binding.listview1.setVisibility(View.GONE);
                                binding.tvMessage.setVisibility(View.VISIBLE);
                                return;
                            }
                            beans.addAll(contentBeanList);
                            binding.tvMessage.setVisibility(View.GONE);
                            binding.listview1.setVisibility(View.VISIBLE);
                            adapter = new ChongBiAdapter(ChongBiJLActivity.this, beans);
                            binding.listview1.setEveryPageItemCount(40);
                            binding.listview1.setAdapter(adapter);
                            adapter.notifyDataSetChanged();
                            binding.listview1.setOnRefreshListener(new LinListView.OnRefreshListener() {
                                @Override
                                public void onLoadMore() {
                                    page = page + 1;
                                    qingQiu(bizhong);
                                }

                                @Override
                                public void onRefresh() {
                                    page = 0;
                                    beans.clear();
                                    qingQiu(bizhong);
                                }
                            });

                        } catch (Exception e) {
                            binding.listview1.setVisibility(View.GONE);
                            binding.tvMessage.setVisibility(View.VISIBLE);
                            e.printStackTrace();
                        }
                    }
                });
    }
}