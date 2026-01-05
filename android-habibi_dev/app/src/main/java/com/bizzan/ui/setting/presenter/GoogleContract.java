package com.bizzan.ui.setting.presenter;

import com.bizzan.base.Contract;
import com.bizzan.ui.setting.data.SendGoogleBean;

public interface GoogleContract {

    interface View extends Contract.BaseView<Presenter> {

        void sendgoogleSuccess(SendGoogleBean googleBean);
        void sendgoogleFail(Integer code, String toastMessage);

        void googleAuthSuccess(String string);
        void googleAuthFail(Integer code, String toastMessage);
    }

    interface Presenter extends Contract.BasePresenter {
        void sendgoogle(String token);
        void googleAuth(String token,String codes,String secret);
    }
}
