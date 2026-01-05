package com.bizzan.ui.reason.contract;


import com.bizzan.data.DataSource;
import com.bizzan.ui.reason.model.AllPositionsBean;
import com.bizzan.ui.reason.model.AllScheduledVoteBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public class AllScheduledVotePresenter implements AllScheduledVoteContract.Presenter {
    private final DataSource dataRepository;
    private final AllScheduledVoteContract.View view;

    public AllScheduledVotePresenter(DataSource dataRepository, AllScheduledVoteContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }


    @Override
    public void planList(String token, int pageNo, int pageSize) {
        view.displayLoadingPopup();
        dataRepository.planList(token, pageNo, pageSize, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.planListSuccess((List<AllScheduledVoteBean>) obj);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.planListFail(code, toastMessage);

            }
        });
    }

    @Override
    public void planUpdateStatus(String token,String id, String status) {
        view.displayLoadingPopup();
        dataRepository.planUpdateStatus(token, id,status, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.planUpdateStatusSuccess(obj.toString());
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.planUpdateStatusFail(code, toastMessage);

            }
        });
    }
}
