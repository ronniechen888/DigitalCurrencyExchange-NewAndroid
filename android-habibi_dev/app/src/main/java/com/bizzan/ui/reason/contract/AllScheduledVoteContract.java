package com.bizzan.ui.reason.contract;


import com.bizzan.base.Contract;
import com.bizzan.ui.reason.model.AllPositionsBean;
import com.bizzan.ui.reason.model.AllScheduledVoteBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public interface AllScheduledVoteContract {
    interface View extends Contract.BaseView<Presenter> {

        void planListFail(Integer code, String toastMessage);

        void planListSuccess(List<AllScheduledVoteBean> obj);

        void planUpdateStatusFail(Integer code, String toastMessage);

        void planUpdateStatusSuccess(String obj);
    }
        
    interface Presenter extends Contract.BasePresenter {
        void planList(String token, int pageNo, int pageSize);

        // status 0开启 1关闭
        void planUpdateStatus(String token, String id, String status);
    }
}
