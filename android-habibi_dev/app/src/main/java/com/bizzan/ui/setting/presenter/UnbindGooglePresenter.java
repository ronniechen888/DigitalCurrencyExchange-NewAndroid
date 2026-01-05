package com.bizzan.ui.setting.presenter;

import com.bizzan.data.DataSource;

public class UnbindGooglePresenter implements UnbindGoogleContract.Presenter {

    private final DataSource dataRepository;
    private final UnbindGoogleContract.View view;

    public UnbindGooglePresenter(DataSource dataRepository, UnbindGoogleContract.View view) {
        this.dataRepository = dataRepository;
        this.view = view;
        view.setPresenter(this);
    }

    @Override
    public void unbindgoogle(String token, String codes, String password) {
        view.displayLoadingPopup();
        dataRepository.jcgoogle(token,codes,password,new DataSource.DataCallback() {
            @Override
            public void onDataLoaded(Object obj) {
                view.hideLoadingPopup();
//                Gson gson = new Gson();
//                SendGoogleBean sendGoogleBean = gson.fromJson(obj.toString(), SendGoogleBean.class);
                view.unbindgoogleSuccess("");
            }

            @Override
            public void onDataNotAvailable(Integer code, String toastMessage) {
                view.hideLoadingPopup();
                view.unbindgoogleFail(code, toastMessage);
            }
        });
    }
}
