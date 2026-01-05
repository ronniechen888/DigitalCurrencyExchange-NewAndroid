package com.bizzan.ui.innovation.presenter;

import com.bizzan.base.Contract;
import com.bizzan.entity.QueryActivityBean;

public interface InnovationContract {

    interface View extends Contract.BaseView<Presenter> {

        void myActivitySuccess(QueryActivityBean obj);

        void myActivityFail(Integer code, String toastMessage);
    }

    interface Presenter extends Contract.BasePresenter {
        void getQueryActivity(int pageNo, int pageSize, int step);
    }
}
