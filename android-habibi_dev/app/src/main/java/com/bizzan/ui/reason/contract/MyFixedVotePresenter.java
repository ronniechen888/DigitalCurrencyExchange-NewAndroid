package com.bizzan.ui.reason.contract;


import com.bizzan.data.DataSource;
import com.bizzan.ui.reason.model.AllPositionsBean;
import com.bizzan.ui.reason.model.AllScheduledVoteBean;
import com.google.gson.Gson;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public class MyFixedVotePresenter implements MyFixedVoteContract.Presenter {
    private final DataSource dataRepository;
    private final MyFixedVoteContract.View view;

    public MyFixedVotePresenter(DataSource dataRepository, MyFixedVoteContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }


    @Override
    public void planDetail(String token, String id) {
        view.displayLoadingPopup();
        dataRepository.planDetail(token, id, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                //TODO
//                Gson gson = new Gson();
//                AllScheduledVoteBean bean = gson.fromJson(obj.toString(), AllScheduledVoteBean.class);
//                view.planDetailSuccess(bean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.planDetailFail(code, toastMessage);

            }
        });
    }
}
