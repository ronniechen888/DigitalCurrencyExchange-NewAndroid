package com.bizzan.ui.innovation.presenter;

import com.bizzan.base.Contract;
import com.bizzan.entity.ParticipatedBean;

public interface ParticipatedContract {

    interface View extends Contract.BaseView<Presenter> {

        void getParticipatedSuccess(ParticipatedBean participatedBean);

        void getParticipatedFail(Integer code, String toastMessage);
    }

    interface Presenter extends Contract.BasePresenter {
        void getParticipated(int pageNo, int pageSize);
    }
}
