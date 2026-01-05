
package com.bizzan.ui.reason.contract;


import com.bizzan.data.DataSource;
import com.bizzan.entity.CoinInfoBean;
import com.bizzan.ui.reason.model.RegularBean;
import com.google.gson.Gson;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public class RegularDetailsPresenter implements RegularDetailsContract.Presenter {
    private final DataSource dataRepository;
    private final RegularDetailsContract.View view;

    public RegularDetailsPresenter(DataSource dataRepository, RegularDetailsContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }


    @Override
    public void activityDetail(String token, String id) {
        view.displayLoadingPopup();
        dataRepository.activityDetail(token, id, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                Gson gson = new Gson();
                RegularBean bean = gson.fromJson(obj.toString(), RegularBean.class);
                view.activityDetailSuccess(bean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.activityDetailFail(code, toastMessage);

            }
        });
    }

    @Override
    public void getAssetWallet(String coinName) {
        view.displayLoadingPopup();
        dataRepository.getAssetWallet(coinName,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                Gson gson = new Gson();
                CoinInfoBean coinInfoBean = gson.fromJson(obj.toString(), CoinInfoBean.class);
                view.getAssetWalletSuccess(coinInfoBean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.getAssetWalletFail(code, toastMessage);
            }
        });
    }

    @Override
    public void lockedAdd(String token, String aid, String amount) {
        view.displayLoadingPopup();
        dataRepository.lockedAdd(token, aid, amount,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.lockedAddSuccess(obj.toString());
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.lockedAddFail(code, toastMessage);

            }
        });
    }
}
