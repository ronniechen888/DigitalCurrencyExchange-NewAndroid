package com.bizzan.ui.reason.contract;


import com.bizzan.data.DataSource;
import com.bizzan.ui.reason.model.AllPositionsBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public class RegularHistoryPresenter implements RegularHistoryContract.Presenter {
    private final DataSource dataRepository;
    private final RegularHistoryContract.View view;

    public RegularHistoryPresenter(DataSource dataRepository, RegularHistoryContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }


    @Override
    public void doneOrderList(String token, int pageNo, int pageSize) {
        view.displayLoadingPopup();
        dataRepository.doneOrderList(token, pageNo, pageSize, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.doneOrderListSuccess((List<AllPositionsBean>) obj);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.doneOrderListFail(code, toastMessage);

            }
        });
    }
}
