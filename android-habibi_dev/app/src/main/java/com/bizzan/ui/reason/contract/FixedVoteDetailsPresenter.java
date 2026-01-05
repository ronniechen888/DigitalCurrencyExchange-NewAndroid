
package com.bizzan.ui.reason.contract;


import com.bizzan.data.DataSource;
import com.bizzan.entity.CoinInfoBean;
import com.bizzan.ui.reason.model.FixedVoteBean;
import com.bizzan.ui.reason.model.RegularBean;
import com.google.gson.Gson;

/**
 * Created by Administrator on 2017/9/25.
 */

public class FixedVoteDetailsPresenter implements FixedVoteDetailsContract.Presenter {
    private final DataSource dataRepository;
    private final FixedVoteDetailsContract.View view;

    public FixedVoteDetailsPresenter(DataSource dataRepository, FixedVoteDetailsContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void fixedVoteDetail(String token, String id) {
        view.displayLoadingPopup();
        dataRepository.fixedVoteDetail(token, id, new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                Gson gson = new Gson();
                FixedVoteBean bean = gson.fromJson(obj.toString(), FixedVoteBean.class);
                view.fixedVoteDetailSuccess(bean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.fixedVoteDetailFail(code, toastMessage);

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
    public void fixedVoteAdd(String token, String aid,String startTime, String cycle, String amount) {
        view.displayLoadingPopup();
        dataRepository.fixedVoteAdd(token, aid,startTime, cycle,amount,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                view.fixedVoteAddSuccess(obj.toString());
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.fixedVoteAddFail(code, toastMessage);

            }
        });
    }
}
