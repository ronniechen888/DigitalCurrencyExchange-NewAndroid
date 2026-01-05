package com.bizzan.ui.reason.contract;


import com.bizzan.base.Contract;
import com.bizzan.ui.reason.model.AllScheduledVoteBean;
import com.bizzan.ui.reason.model.FixedVoteHistoryBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public interface FixedVoteHistoryContract {
    interface View extends Contract.BaseView<Presenter> {

        void autoInvestOrderListFail(Integer code, String toastMessage);

        void autoInvestOrderListSuccess(List<FixedVoteHistoryBean> obj);
    }
        
    interface Presenter extends Contract.BasePresenter {
        void autoInvestOrderList(String token, int pageNo, int pageSize);
    }
}
