package com.bizzan.ui.reason.contract;


import com.bizzan.data.DataSource;
import com.bizzan.ui.reason.model.AllScheduledVoteBean;
import com.bizzan.ui.reason.model.FixedVoteHistoryBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public class FixedVoteHistoryPresenter implements FixedVoteHistoryContract.Presenter {
    private final DataSource dataRepository;
    private final FixedVoteHistoryContract.View view;

    public FixedVoteHistoryPresenter(DataSource dataRepository, FixedVoteHistoryContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void autoInvestOrderList(String token, int pageNo, int pageSize) {
        view.displayLoadingPopup();
        dataRepository.autoInvestOrderList(token, pageNo, pageSize, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.autoInvestOrderListSuccess((List<FixedVoteHistoryBean>) obj);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.autoInvestOrderListFail(code, toastMessage);

            }
        });

    }
}
