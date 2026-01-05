package com.bizzan.ui.reason.contract;


import com.bizzan.data.DataSource;
import com.bizzan.ui.reason.model.AllPositionsBean;
import com.bizzan.ui.reason.model.RegularBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public class AllPositionPresenter implements AllPositionContract.Presenter {
    private final DataSource dataRepository;
    private final AllPositionContract.View view;

    public AllPositionPresenter(DataSource dataRepository, AllPositionContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void goingOrderList(String token, int pageNo, int pageSize) {
        view.displayLoadingPopup();
        dataRepository.goingOrderList(token, pageNo, pageSize, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.goingOrderListSuccess((List<AllPositionsBean>) obj);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.goingOrderListFail(code, toastMessage);

            }
        });
    }
}
