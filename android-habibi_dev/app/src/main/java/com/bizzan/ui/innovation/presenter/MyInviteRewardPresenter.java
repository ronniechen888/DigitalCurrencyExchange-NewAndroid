package com.bizzan.ui.innovation.presenter;

import com.bizzan.data.DataSource;
import com.bizzan.entity.MyInviteRewardBean;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MyInviteRewardPresenter implements MyInviteRewardContract.Presenter {

    private final DataSource dataRepository;
    private final MyInviteRewardContract.View view;

    public MyInviteRewardPresenter(DataSource dataRepository, MyInviteRewardContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void getMyRecord(int pageNo, int pageSize) {
        view.displayLoadingPopup();
        dataRepository.getMyRecord(pageNo, pageSize, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                try {
                    List<MyInviteRewardBean> list = new ArrayList<>();
                    Gson gson = new Gson();
                    JSONObject jsonObject = new JSONObject(obj.toString());
                    JSONArray jsonArray = jsonObject.optJSONArray("content");
                    for (int i = 0; i < jsonArray.length(); i++) {
                        MyInviteRewardBean myInviteRewardBean = gson.fromJson(jsonArray.get(i).toString(), MyInviteRewardBean.class);
                        list.add(myInviteRewardBean);
                    }
                    view.getMyRecordSuccess(list);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getMyRecordFail(code, toastMessage);
            }
        });
    }


//    @Override
//    public void getMyMining(int pageNo, int pageSize) {

//    }
}
