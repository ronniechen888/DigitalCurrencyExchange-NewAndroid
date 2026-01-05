package com.bizzan.ui.innovation.presenter;

import com.bizzan.data.DataSource;
import com.bizzan.entity.ParticipatedBean;
import com.google.gson.Gson;

public class ParticipatedPresenter implements ParticipatedContract.Presenter {

    private final DataSource dataRepository;
    private final ParticipatedContract.View view;

    public ParticipatedPresenter(DataSource dataRepository, ParticipatedContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void getParticipated(int pageNo, int pageSize) {
        view.displayLoadingPopup();
        dataRepository.getParticipated(pageNo, pageSize, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                Gson gson = new Gson();
                ParticipatedBean participatedBean = gson.fromJson(obj.toString(), ParticipatedBean.class);
                view.getParticipatedSuccess(participatedBean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getParticipatedFail(code, toastMessage);
            }
        });
    }


}
