package com.bizzan.ui.innovation.presenter;

import com.bizzan.base.Contract;
import com.bizzan.entity.MyMiningBean;

public interface MiningContract {

    interface View extends Contract.BaseView<Presenter> {

        void getMyMiningSuccess(MyMiningBean myMiningBean);

        void getMyMiningFail(Integer code, String toastMessage);
    }

    interface Presenter extends Contract.BasePresenter {
        void getMyMining(int pageNo, int pageSize);
    }
}
