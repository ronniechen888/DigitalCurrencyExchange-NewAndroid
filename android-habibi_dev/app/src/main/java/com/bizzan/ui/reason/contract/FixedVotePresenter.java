package com.bizzan.ui.reason.contract;


import com.bizzan.data.DataSource;
import com.bizzan.ui.reason.model.FixedVoteBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public class FixedVotePresenter implements FixedVoteContract.Presenter {
    private final DataSource dataRepository;
    private final FixedVoteContract.View view;

    public FixedVotePresenter(DataSource dataRepository, FixedVoteContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void FixedVoteList(String token, int pageNo, int pageSize) {
        view.displayLoadingPopup();
        dataRepository.fixedVoteList(token, pageNo, pageSize, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.FixedVoteListSuccess((List<FixedVoteBean>) obj);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.FixedVoteListFail(code, toastMessage);

            }
        });
    }
}
