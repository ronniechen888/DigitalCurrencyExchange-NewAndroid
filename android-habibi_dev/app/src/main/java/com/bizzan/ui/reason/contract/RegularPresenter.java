package com.bizzan.ui.reason.contract;


import com.bizzan.data.DataSource;
import com.bizzan.entity.Order;
import com.bizzan.ui.my_order.OrderContract;
import com.bizzan.ui.reason.model.RegularBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public class RegularPresenter implements RegularContract.Presenter {
    private final DataSource dataRepository;
    private final RegularContract.View view;

    public RegularPresenter(DataSource dataRepository, RegularContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void activityList(String token, int pageNo, int pageSize) {
        view.displayLoadingPopup();
        dataRepository.activityList(token, pageNo, pageSize, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.activityListSuccess((List<RegularBean>) obj);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.activityListFail(code, toastMessage);

            }
        });
    }
}
