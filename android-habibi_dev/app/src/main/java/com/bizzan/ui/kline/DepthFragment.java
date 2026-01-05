package com.bizzan.ui.kline;

import android.app.Activity;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.bizzan.R;
import com.bizzan.adapter.DepthAdapter;
import com.bizzan.base.BaseFragment;
import com.bizzan.entity.DepthResult;
import com.bizzan.app.UrlFactory;
import com.bizzan.socket.ISocket;
import com.bizzan.serivce.SocketMessage;
import com.bizzan.serivce.SocketResponse;
import com.bizzan.utils.WonderfulLogUtils;
import com.bizzan.utils.okhttp.StringCallback;
import com.bizzan.utils.okhttp.WonderfulOkhttpUtils;
import com.bizzan.databinding.FragmentDepthBinding;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONObject;

import java.util.ArrayList;

import okhttp3.Request;

/**
 * kline_深度
 * Created by daiyy on 2018/6/4 0004.
 */

public class DepthFragment extends BaseFragment {
    private FragmentDepthBinding binding;

    private String symbol;
    private DepthAdapter adapter;
    private ArrayList<DepthResult.DepthListInfo> objBuyList;
    private ArrayList<DepthResult.DepthListInfo> objSellList;
    private Activity activity;
    private Gson gson;
    private String type_constract;

    public static DepthFragment getInstance(String symbol, String type_constract) {
        DepthFragment depthFragment = new DepthFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("symbol", symbol);
        bundle.putString("type_constract", type_constract);
        depthFragment.setArguments(bundle);
        return depthFragment;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        // 取消订阅
        if (type_constract.equals("1")) {
            EventBus.getDefault().post(new SocketMessage(0, ISocket.CMD.UNSUBSCRIBE_EXCHANGE_TRADE, buildGetBodyJson(symbol).toString().getBytes()));
        } else if (type_constract.equals("2") || type_constract.equals("3")) {
            EventBus.getDefault().post(new SocketMessage(1, ISocket.CMD.UNSUBSCRIBE_EXCHANGE_TRADE_CONTRACT, buildGetBodyJson(symbol).toString().getBytes()));
        }

        EventBus.getDefault().unregister(this);
    }

    private void startTCP() {
        // 开始订阅
        if (type_constract.equals("1")) {
            EventBus.getDefault().post(new SocketMessage(0, ISocket.CMD.SUBSCRIBE_EXCHANGE_TRADE, buildGetBodyJson(symbol).toString().getBytes()));
        } else if (type_constract.equals("2") || type_constract.equals("3")) {
            EventBus.getDefault().post(new SocketMessage(1, ISocket.CMD.SUBSCRIBE_EXCHANGE_TRADE_CONTRACT, buildGetBodyJson(symbol).toString().getBytes()));
        }
    }

    private JSONObject buildGetBodyJson(String symbol) {
        JSONObject obj = new JSONObject();
        try {
            obj.put("symbol", symbol);
            return obj;
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * socket 推送过来的信息
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onSocketMessage(SocketResponse response) {
        if (type_constract.equals("1")) {
            if (response.getCmd() == ISocket.CMD.PUSH_EXCHANGE_DEPTH) {
                try {
                    WonderfulLogUtils.logi("tag", "深度图 推送过来的信息==" + response.getResponse());
                    if (gson == null)
                        gson = new Gson();
                    DepthResult.DepthList result = gson.fromJson(response.getResponse(), new TypeToken<DepthResult.DepthList>() {
                    }.getType());
                    String strSymbol = result.getSymbol();
                    if (strSymbol != null && strSymbol.equals(symbol)) {
                        ArrayList<DepthResult.DepthListInfo> depthListInfos = result.getItems();
                        String direct = result.getDirection();
                        if (direct.equals("SELL")) {
                            objSellList.removeAll(objSellList);
                            objSellList = initData(depthListInfos);
                            adapter.setObjSellList(objSellList);
                            adapter.notifyDataSetChanged();
                        } else {
                            objBuyList.removeAll(objBuyList);
                            objBuyList = initData(depthListInfos);
                            adapter.setObjBuyList(objBuyList);
                            adapter.notifyDataSetChanged();
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } else if (type_constract.equals("2") || type_constract.equals("3")) {
            if (response.getCmd() == ISocket.CMD.CONTRACT_PUSH_EXCHANGE_DEPTH) {
                try {
                    WonderfulLogUtils.logi("tag", "深度图 推送过来的信息==" + response.getResponse());
                    if (gson == null)
                        gson = new Gson();
                    DepthResult.DepthList result = gson.fromJson(response.getResponse(), new TypeToken<DepthResult.DepthList>() {
                    }.getType());
                    String strSymbol = result.getSymbol();
                    if (strSymbol != null && strSymbol.equals(symbol)) {
                        ArrayList<DepthResult.DepthListInfo> depthListInfos = result.getItems();
                        String direct = result.getDirection();
                        if (direct.equals("SELL")) {
                            objSellList.removeAll(objSellList);
                            objSellList = initData(depthListInfos);
                            adapter.setObjSellList(objSellList);
                            adapter.notifyDataSetChanged();
                        } else {
                            objBuyList.removeAll(objBuyList);
                            objBuyList = initData(depthListInfos);
                            adapter.setObjBuyList(objBuyList);
                            adapter.notifyDataSetChanged();
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_depth;
    }

    @Override
    protected void initViews(Bundle savedInstanceState) {
        binding = FragmentDepthBinding.bind(rootView);
        intLv();
        binding.rvDepth.setNestedScrollingEnabled(false);
    }

    /**
     * 初始化列表数据
     */
    private void intLv() {
        activity = getActivity();
        objBuyList = new ArrayList<>();
        objSellList = new ArrayList<>();
        LinearLayoutManager manager = new LinearLayoutManager(activity, LinearLayoutManager.VERTICAL, false);
        manager.setStackFromEnd(false);
        binding.rvDepth.setLayoutManager(manager);
    }

    @Override
    protected void obtainData() {
        Bundle bundle = getArguments();
        if (bundle != null) {
            symbol = bundle.getString("symbol");
            type_constract = bundle.getString("type_constract");
            String[] strings = symbol.split("/");
            binding.tvNumber.setText(getResources().getString(R.string.number) + "(" + strings[0] + ")");
            binding.tvNumberR.setText(getResources().getString(R.string.number) + "(" + strings[0] + ")");
            binding.tvPrice.setText(getResources().getString(R.string.price) + "(" + strings[1] + ")");
            startTCP();
            if (type_constract.equals("1")) {
                getDepth();
            } else if (type_constract.equals("2")) {
                getDepth_constract();
            } else if (type_constract.equals("3")) {
                getDepth_ConstractFoBi();
            }
        }
    }

    @Override
    protected void fillWidget() {
    }

    @Override
    protected void loadData() {
    }

    /**
     * 获取深度图数据
     */
    private void getDepth() {
        if (binding.depthBar != null)
            binding.depthBar.setVisibility(View.VISIBLE);
        WonderfulOkhttpUtils.post().url(UrlFactory.getDepth()).addParams("symbol", symbol).build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {

                    }

                    @Override
                    public void onResponse(String response) {
                        WonderfulLogUtils.logi("tag123", "深度图 返回数据==" + response);
                        doLogicData(response);
                    }
                });
    }

    private void getDepth_constract() {
        if (binding.depthBar != null)
            binding.depthBar.setVisibility(View.VISIBLE);
        WonderfulOkhttpUtils.post().url(UrlFactory.getDepth_Constract()).addParams("symbol", symbol).build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {

                    }

                    @Override
                    public void onResponse(String response) {
                        WonderfulLogUtils.logi("tag123", "深度图 返回数据==" + response);
                        doLogicData(response);
                    }
                });
    }

    private void getDepth_ConstractFoBi() {
        if (binding.depthBar != null)
            binding.depthBar.setVisibility(View.VISIBLE);
        WonderfulOkhttpUtils.post().url(UrlFactory.getDepth_ConstractFoBi()).addParams("symbol", symbol).build()
                .execute(new StringCallback() {
                    @Override
                    public void onError(Request request, Exception e) {

                    }

                    @Override
                    public void onResponse(String response) {
                        WonderfulLogUtils.logi("tag123", "深度图 返回数据==" + response);
                        doLogicData(response);
                    }
                });
    }

    /**
     * 解析数据
     *
     * @param response
     */
    private void doLogicData(String response) {
        if (binding.depthBar != null)
            binding.depthBar.setVisibility(View.GONE);
        try {
            gson = new Gson();
            DepthResult result = gson.fromJson(response, new TypeToken<DepthResult>() {
            }.getType());
            DepthResult.DepthList ask = result.getAsk();
            ArrayList<DepthResult.DepthListInfo> askItems = ask.getItems();
            objSellList = initData(askItems);
            DepthResult.DepthList bid = result.getBid();
            ArrayList<DepthResult.DepthListInfo> bidItems = bid.getItems();
            objBuyList = initData(bidItems);
            if (adapter == null) {
                DisplayMetrics dm = getResources().getDisplayMetrics();
                int width = dm.widthPixels;
                adapter = new DepthAdapter(activity);
                adapter.setObjBuyList(objBuyList);
                adapter.setObjSellList(objSellList);
                adapter.setWidth(width / 2);
                binding.rvDepth.setAdapter(adapter);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 填充数据
     */
    private ArrayList<DepthResult.DepthListInfo> initData(ArrayList<DepthResult.DepthListInfo> objList) {
        ArrayList<DepthResult.DepthListInfo> depthListInfos = new ArrayList<>();
        if (objList != null) {
            for (int i = 0; i < 20; i++) {
                if (i < objList.size()) { // list里有数据
                    depthListInfos.add(objList.get(i));
                } else {
                    DepthResult.DepthListInfo depthListInfo = new DepthResult().new DepthListInfo();
                    depthListInfo.setAmount(-1);
                    depthListInfo.setPrice(-1);
                    depthListInfos.add(depthListInfo);
                }
            }
        } else {
            for (int i = 0; i < 20; i++) {
                DepthResult.DepthListInfo depthListInfo = new DepthResult().new DepthListInfo();
                depthListInfo.setAmount(-1);
                depthListInfo.setPrice(-1);
                depthListInfos.add(depthListInfo);
            }
        }
        return depthListInfos;
    }
}