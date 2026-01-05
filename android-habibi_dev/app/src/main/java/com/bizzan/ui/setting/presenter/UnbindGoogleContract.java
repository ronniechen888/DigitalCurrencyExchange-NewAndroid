package com.bizzan.ui.setting.presenter;

import com.bizzan.base.Contract;

public interface UnbindGoogleContract {

    interface View extends Contract.BaseView<Presenter> {
        void unbindgoogleSuccess(String string);
        void unbindgoogleFail(Integer code, String toastMessage);
    }

    interface Presenter extends Contract.BasePresenter {
        void unbindgoogle(String token, String codes, String password);
    }
}
