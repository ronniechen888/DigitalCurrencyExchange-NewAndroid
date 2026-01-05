package com.bizzan.ui.innovation.presenter;

import com.bizzan.base.Contract;
import com.bizzan.entity.MyInviteRewardBean;

import java.util.List;

public interface MyInviteRewardContract {

    interface View extends Contract.BaseView<Presenter> {

        void getMyRecordSuccess(List<MyInviteRewardBean> obj);

        void getMyRecordFail(Integer code, String toastMessage);
    }

    interface Presenter extends Contract.BasePresenter {
        void getMyRecord(int pageNo, int pageSize);
    }
}
