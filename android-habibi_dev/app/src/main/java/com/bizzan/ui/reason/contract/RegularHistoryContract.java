package com.bizzan.ui.reason.contract;


import com.bizzan.base.Contract;
import com.bizzan.ui.reason.model.AllPositionsBean;

import java.util.List;

/**
 * Created by Administrator on 2017/9/25.
 */

public interface RegularHistoryContract {
    interface View extends Contract.BaseView<Presenter> {

        void doneOrderListFail(Integer code, String toastMessage);

        void doneOrderListSuccess(List<AllPositionsBean> obj);
    }
        
    interface Presenter extends Contract.BasePresenter {
        void doneOrderList(String token, int pageNo, int pageSize);
    }
}
