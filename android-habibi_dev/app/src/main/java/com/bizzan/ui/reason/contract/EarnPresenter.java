package com.bizzan.ui.reason.contract;


import com.bizzan.data.DataSource;
import com.bizzan.ui.reason.model.AllPositionsBean;
import com.bizzan.ui.reason.model.EarnAssetsBean;
import com.google.gson.Gson;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public class EarnPresenter implements EarnContract.Presenter {
    private final DataSource dataRepository;
    private final EarnContract.View view;

    public EarnPresenter(DataSource dataRepository, EarnContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void assetsTotal(String token) {
        view.displayLoadingPopup();
        dataRepository.assetsTotal(token, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                Gson gson = new Gson();
                EarnAssetsBean bean = gson.fromJson(obj.toString(), EarnAssetsBean.class);
                view.assetsTotalSuccess(bean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.assetsTotaltFail(code, toastMessage);

            }
        });
    }
}
