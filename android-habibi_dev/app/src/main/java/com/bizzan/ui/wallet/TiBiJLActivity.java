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

import com.bizzan.utils.DateUtil;
import com.bizzan.utils.LogUtil;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.databinding.ActivityTibijiluBinding; // 添加 ViewBinding 导入
import com.bizzan.ui.entrust.DropdownLayout;
import com.bizzan.adapter.ShaiXuanAdapter;
import com.bizzan.adapter.TiBiAdapter;
import com.bizzan.base.BaseActivity;
import com.bizzan.base.LinListView;
import com.bizzan.entity.TiBiBean;
import com.bizzan.app.UrlFactory;
import com.bizzan.utils.SharedPreferenceInstance;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.WonderfulToastUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Request;

/**
 * Created by Administrator on 2018/8/8.
 */
public class TiBiJLActivity extends BaseActivity {

    private ActivityTibijiluBinding binding;

    private List<String> lists = new ArrayList<>();
    private List<TiBiBean> beans = new ArrayList<>();
    private int page = 0;
    private String bizhong = "";
    private TiBiAdapter adapter;

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_tibijilu;
    }

    public static void actionStart(Context context, List<String> list) {
        Intent intent = new Intent(context, TiBiJLActivity.class);
        intent.putStringArrayListExtra("list", (ArrayList<String>) list);
        context.startActivity(intent);
    }

    @Override
    protected void initImmersionBar() {
        super.initImmersionBar();
        if (!isSetTitle) {
            ImmersionBar.setTitleBar(this, binding.llTitle); // 修改为使用 binding
            isSetTitle = true;
        }
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityTibijiluBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.viewXianshi.setVisibility(View.GONE);
        ArrayList<String> list = getIntent().getStringArrayListExtra("list");
        lists = list;
        for (int i = 0; i < lists.size(); i++) {
            WonderfulLogUtils.logi("miao", lists.get(i));
        }

        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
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

        binding.listview.setAdapter(new ShaiXuanAdapter(TiBiJLActivity.this, lists));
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
                page = 0;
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
        WonderfulOkhttpUtils.post().url(UrlFactory.getChaTiBi())
                .addHeader("x-auth-token", SharedPreferenceInstance.getInstance().getTOKEN())
                .addParams("page", page + "")
                .addParams("pageSize", "40")
                .build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        super.onError(request, e);
                        hideLoadingPopup();
                        LogUtil.printE("withdraw error==>"+e.getMessage());
                        binding.listview1.stopFreshing();
                        binding.listview1.setVisibility(View.GONE);
                        binding.tvMessage.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onResponse(String response) {
                        WonderfulLogUtils.logi("miao", "提币记录：" + response);
                        if (page == 0) {
                            beans.clear();
                        }
                        if (binding.listview1 == null) {
                            return;
                        }
                        binding.listview1.stopFreshing();
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            JSONObject jsonObject1 = jsonObject.optJSONObject("data");
                            JSONArray content = jsonObject1.optJSONArray("content");

                            if (content.length() == 0 && page == 0) {
                                binding.listview1.setVisibility(View.GONE);
                                binding.tvMessage.setVisibility(View.VISIBLE);
                                return;
                            }
                            for (int i = 0; i < content.length(); i++) {
                                JSONObject jsonObject2 = content.optJSONObject(i);
                                TiBiBean bean = new TiBiBean();
                                bean.name = jsonObject2.optString("coinname");
                                bean.dizhi = jsonObject2.optString("address");
                                bean.time = DateUtil.formatyMdHms(jsonObject2.optString("addtime"));
                                bean.number = new BigDecimal(jsonObject2.optDouble("money")).setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
                                bean.shouxufei = new BigDecimal(jsonObject2.optDouble("fee")).setScale(8, BigDecimal.ROUND_DOWN).stripTrailingZeros().toPlainString();
                                bean.hash = jsonObject2.optString("hash");
                                bean.statue = jsonObject2.optInt("status");
                        /*if (status == 0) {
                            bean.zhuangtai = "审核中";
                        } else if (status == 1) {
                            bean.zhuangtai = "等待放币";
                        } else if (status == 2) {
                            bean.zhuangtai = "失败";
                        } else if (status == 3) {
                            bean.zhuangtai = "成功";
                        }*/

                                beans.add(bean);
                            }

                            binding.tvMessage.setVisibility(View.GONE);
                            binding.listview1.setVisibility(View.VISIBLE);
                            adapter = new TiBiAdapter(TiBiJLActivity.this, beans);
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