package com.bizzan.ui.setting;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.bizzan.utils.SharedPreferenceInstance;
import com.gyf.immersionbar.ImmersionBar;
import com.bizzan.R;
import com.bizzan.ui.message_detail.MessageHelpActivity;
import com.bizzan.adapter.GongGaoAdapter;
import com.bizzan.base.BaseActivity;
import com.bizzan.base.LinListView;
import com.bizzan.entity.Message;
import com.bizzan.app.UrlFactory;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.bizzan.databinding.ActivityHelpChangjianBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.Request;

/**
 * Created by Administrator on 2018/8/9.
 */
public class HelpChangjianActivity extends BaseActivity {
    private ActivityHelpChangjianBinding binding;
    private GongGaoAdapter adapter;
    private int page = 1;
    private List<Message> messageList = new ArrayList<>();

    @Override
    protected int getActivityLayoutId() {
        return R.layout.activity_help_changjian;
    }

    public static void actionStart(Context context) {
        Intent intent = new Intent(context, HelpChangjianActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = ActivityHelpChangjianBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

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

        binding.listviewXinshou.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                MessageHelpActivity.actionStart(HelpChangjianActivity.this, messageList.get(position).getId());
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
        int code = SharedPreferenceInstance.getInstance().getLanguageCode();
        String lang = "en_US";
        switch (code) {
            case -1:
                lang = "zh_HK";
                break;
            case 1:
                lang = "zh_CN";
                break;
            case 2:
                lang = "en_US";
                break;
            case 3:
                lang = "ja_JP";
                break;
            case 4:
                lang = "ko_KR";
                break;
            case 5:
                lang = "de_DE";
                break;
            case 6:
                lang = "fr_FR";
                break;
            case 7:
                lang = "it_IT";
                break;
            case 8:
                lang = "es_ES";
                break;
        }
        WonderfulOkhttpUtils.post().url(UrlFactory.getHelpXinShou())
                .addParams("cate", "1")
                .addParams("lang", lang)
                .addParams("pageNo", page + "")
                .addParams("pageSize", "20")
                .build().execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {
                        hideLoadingPopup();
                        binding.listviewXinshou.stopFreshing();
                    }

                    @Override
                    public void onResponse(String response) {
                        WonderfulLogUtils.logi("miao", response);
                        hideLoadingPopup();
                        binding.listviewXinshou.stopFreshing();
                        if (binding.listviewXinshou == null){
                            return;
                        }
                        try {
                            JSONObject object = new JSONObject(response);
                            JSONObject jsonObject2 = object.optJSONObject("data");
                            JSONArray jsonArray1 = jsonObject2.optJSONArray("content");
                            if (jsonArray1.length() > 0) {
                                for (int i = 0; i < jsonArray1.length(); i++) {
                                    JSONObject jsonObject1 = jsonArray1.optJSONObject(i);
                                    Message bean = new Message();
                                    bean.setContent(jsonObject1.optString("content"));
                                    bean.setCreateTime(jsonObject1.optString("createTime"));
                                    bean.setIsTop(jsonObject1.optString("isTop"));
                                    bean.setId(jsonObject1.optString("id"));
                                    bean.setTitle(jsonObject1.optString("title"));
                                    messageList.add(bean);
                                }
                                adapter = new GongGaoAdapter(HelpChangjianActivity.this, messageList);
                                binding.listviewXinshou.setEveryPageItemCount(20);
                                binding.listviewXinshou.setAdapter(adapter);
                                binding.listviewXinshou.setOnRefreshListener(new LinListView.OnRefreshListener() {
                                    @Override
                                    public void onLoadMore() {
                                        page=page+1;
                                        getMessage();
                                    }

                                    @Override
                                    public void onRefresh() {
                                        messageList.clear();
                                        page=1;
                                        getMessage();
                                    }
                                });
                                adapter.notifyDataSetChanged();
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
            ImmersionBar.setTitleBar(HelpChangjianActivity.this, binding.llTitle);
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