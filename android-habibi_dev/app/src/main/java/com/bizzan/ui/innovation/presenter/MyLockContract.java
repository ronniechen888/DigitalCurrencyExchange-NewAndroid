package com.bizzan.ui.innovation.presenter;

import com.bizzan.base.Contract;
import com.bizzan.entity.MyLockBean;

public interface MyLockContract {

    interface View extends Contract.BaseView<Presenter> {

        void getMyLockSuccess(MyLockBean myLockBean);

        void getMyLockFail(Integer code, String toastMessage);
    }

    interface Presenter extends Contract.BasePresenter {
        void getMyLock(int pageNo, int pageSize);
    }
}
