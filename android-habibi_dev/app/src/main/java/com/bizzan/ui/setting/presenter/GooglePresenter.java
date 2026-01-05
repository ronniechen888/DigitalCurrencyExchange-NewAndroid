package com.bizzan.ui.setting.presenter;

import com.bizzan.utils.WonderfulLogUtils;
import com.google.gson.Gson;

import com.bizzan.data.DataSource;
import com.bizzan.ui.setting.data.SendGoogleBean;

public class GooglePresenter implements GoogleContract.Presenter {

    private final DataSource dataRepository;
    private final GoogleContract.View view;

    public GooglePresenter(DataSource dataRepository, GoogleContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void sendgoogle(String token) {
        view.displayLoadingPopup();
        dataRepository.sendgoogle(token,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
                Gson gson = new Gson();
                SendGoogleBean sendGoogleBean = gson.fromJson(obj.toString(), SendGoogleBean.class);
                view.sendgoogleSuccess(sendGoogleBean);
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.sendgoogleFail(code, toastMessage);
            }
        });
    }

    @Override
    public void googleAuth(String token, String codes, String secret) {
        view.displayLoadingPopup();
        dataRepository.googleAuth(token,codes,secret,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
//                Gson gson = new Gson();
//                SendGoogleBean sendGoogleBean = gson.fromJson(obj.toString(), SendGoogleBean.class);
                view.googleAuthSuccess("");
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {

                view.hideLoadingPopup();
                view.googleAuthFail(code, toastMessage);
            }
        });
    }
}
