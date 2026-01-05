package com.bizzan.ui.setting;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;

import com.bizzan.R;
import com.bizzan.adapter.GongGaoAdapter;
import com.bizzan.app.UrlFactory;
import com.bizzan.base.BaseActivity;
import com.bizzan.base.LinListView;
import com.bizzan.databinding.ActivityGonggaoBinding;
import com.bizzan.entity.Message;
import com.bizzan.ui.message_detail.MessageDetailActivity;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.Request;

/**
 * Created by Administrator on 2018/8/9.
 */
public class GongGaoActivity extends BaseActivity {
    private ActivityGonggaoBinding binding;
    private GongGaoAdapter adapter;
    private List<Message> messageList = new ArrayList<>();

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_gonggao;
    }

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, GongGaoActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        // 初始化 ViewBinding
        binding = ActivityGonggaoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 更新所有视图引用
        binding.ibBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.listview1.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                MessageDetailActivity.actionStart(GongGaoActivity.this, messageList.get(position).getId());
            }
        });

        binding.viewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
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
        displayLoadingPopup();
        getMessage();
    }

    private void getMessage() {
        WonderfulOkhttpUtils.post().url(UrlFactory.getMessageUrl())
                .addParams("pageNo", 1 + "").addParams("pageSize", "100")
                .build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        hideLoadingPopup();
                    }

                    @Override
                    public void onResponse(String response) {
                        WonderfulLogUtils.logi("miao", response);
                        hideLoadingPopup();
                        try {
                            JSONObject object = new JSONObject(response);
                            if (object.optInt("code") == 0) {
                                List<Message> messages = new Gson().fromJson(object.getJSONObject("data").getJSONArray("content").toString(), new TypeToken<List<Message>>() {}.getType());
                                messageList.clear();
                                messageList.addAll(messages);
                                adapter = new GongGaoAdapter(GongGaoActivity.this, messageList);
                                binding.listview1.setEveryPageItemCount(100);
                                binding.listview1.setAdapter(adapter);
                                adapter.notifyDataSetChanged();
                                binding.listview1.setOnRefreshListener(new LinListView.OnRefreshListener() {
                                    @Override
                                    public void onLoadMore() {
                                        binding.listview1.setNotMore();
                                    }

                                    @Override
                                    public void onRefresh() {
                                        binding.listview1.stopFreshing();
                                        getMessage();
                                    }
                                });
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });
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
        // 清理 ViewBinding 引用
        binding = null;
    }
}