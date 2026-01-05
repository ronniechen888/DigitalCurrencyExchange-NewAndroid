package com.bizzan.ui.innovation.presenter;

import com.bizzan.data.DataSource;
import com.bizzan.entity.MyMiningBean;
import com.google.gson.Gson;

public class MiningPresenter implements MiningContract.Presenter {

    private final DataSource dataRepository;
    private final MiningContract.View view;

    public MiningPresenter(DataSource dataRepository, MiningContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }


    @Override
    public void getMyMining(int pageNo, int pageSize) {
        view.displayLoadingPopup();
        dataRepository.getMyMinings(pageNo, pageSize,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                Gson gson = new Gson();
                MyMiningBean myMiningBean = gson.fromJson(obj.toString(), MyMiningBean.class);
                view.getMyMiningSuccess(myMiningBean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getMyMiningFail(code, toastMessage);
            }
        });
    }
}
