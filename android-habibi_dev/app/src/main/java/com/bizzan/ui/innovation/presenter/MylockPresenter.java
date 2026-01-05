package com.bizzan.ui.innovation.presenter;

import com.bizzan.data.DataSource;
import com.bizzan.entity.MyLockBean;
import com.google.gson.Gson;

public class MylockPresenter implements MyLockContract.Presenter {

    private final DataSource dataRepository;
    private final MyLockContract.View view;

    public MylockPresenter(DataSource dataRepository, MyLockContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void getMyLock(int pageNo, int pageSize) {
        view.displayLoadingPopup();
        dataRepository.getMyLock(pageNo, pageSize, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                Gson gson = new Gson();
                MyLockBean myLockBean = gson.fromJson(obj.toString(), MyLockBean.class);
                view.getMyLockSuccess(myLockBean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getMyLockFail(code, toastMessage);
            }
        });
    }


}
