package com.bizzan.ui.reason.contract;


import com.bizzan.base.Contract;
import com.bizzan.ui.reason.model.AllPositionsBean;
import com.bizzan.ui.reason.model.AllScheduledVoteBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public interface MyFixedVoteContract {
    interface View extends Contract.BaseView<Presenter> {

        void planDetailFail(Integer code, String toastMessage);
        void planDetailSuccess(AllScheduledVoteBean obj);
    }
        
    interface Presenter extends Contract.BasePresenter {
        void planDetail(String token, String id);
    }
}
